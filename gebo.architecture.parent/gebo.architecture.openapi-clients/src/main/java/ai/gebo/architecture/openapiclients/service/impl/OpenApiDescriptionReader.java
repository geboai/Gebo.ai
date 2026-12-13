/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import static ai.gebo.architecture.openapiclients.service.impl.OpenApiSchemas.resolve;
import static ai.gebo.architecture.openapiclients.service.impl.OpenApiSchemas.text;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.architecture.openapiclients.model.OpenApiArgument;
import ai.gebo.architecture.openapiclients.model.OpenApiArgumentPlace;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.model.OpenApiDescribedAuthentication;
import ai.gebo.architecture.openapiclients.model.OpenApiKeyLocation;
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.service.OpenApiDescriptionException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.dataformat.yaml.YAMLFactory;
import tools.jackson.dataformat.yaml.YAMLMapper;

/**
 * Reads an OpenAPI description, in JSON or YAML, of the versions 2.0 (Swagger) and
 * 3.x: the addresses of the service, how it is authenticated, and its operations,
 * each with the arguments its tool takes.
 * <p>
 * The arguments of a tool are one flat list: the parameters of the operation, and the
 * properties of its body when the body is an object. A model fills one object more
 * easily than one inside the other, and so does a person in a form.
 */
final class OpenApiDescriptionReader {
	private static final Logger LOGGER = LoggerFactory.getLogger(OpenApiDescriptionReader.class);
	private static final JsonMapper JSON = JsonMapper.builder().build();
	private static final List<String> METHODS = List.of("get", "post", "put", "patch", "delete", "query");
	/** The longest name of a tool without its prefix: with 16 characters of prefix, the 64 every model provider takes. */
	static final int MAX_NAME = 48;
	private static final int MAX_ARGUMENT_NAME = 64;
	private static final String FORM = "application/x-www-form-urlencoded";
	private static final String MULTIPART = "multipart/form-data";
	private static final String FILE_ARGUMENT = "The file to send, by where it is in this conversation, "
			+ "as location:path (for example generated:letter.pdf).";

	private final JsonNode document;
	private final boolean swagger2;
	private final Set<String> keyParameters = new HashSet<>();

	private OpenApiDescriptionReader(JsonNode document, boolean swagger2) {
		this.document = document;
		this.swagger2 = swagger2;
	}

	/**
	 * Reads a description.
	 *
	 * @param text its text
	 * @param from the address it was read at, null for a document given: the
	 *             addresses it declares can be relative to it
	 */
	static OpenApiDescription read(String text, URI from) throws OpenApiDescriptionException {
		final JsonNode document = parse(text);
		final String swagger = text(document, "swagger");
		final String openapi = text(document, "openapi");
		if (openapi == null && swagger == null) {
			throw new OpenApiDescriptionException("It is not an OpenAPI description: it declares neither an \"openapi\""
					+ " nor a \"swagger\" version");
		}
		if (openapi != null ? !openapi.startsWith("3.") : !swagger.startsWith("2.")) {
			throw new OpenApiDescriptionException("The version " + (openapi != null ? openapi : swagger)
					+ " of OpenAPI is not read: the versions read are 2.0 and 3.x");
		}
		return new OpenApiDescriptionReader(document, openapi == null).read(from);
	}

	static JsonNode parse(String text) throws OpenApiDescriptionException {
		final String trimmed = text != null ? text.strip() : "";
		if (trimmed.isEmpty()) {
			throw new OpenApiDescriptionException("The OpenAPI description is empty");
		}
		final boolean json = trimmed.startsWith("{");
		if (trimmed.startsWith("<")) {
			throw new OpenApiDescriptionException("It is a web page, not an OpenAPI description: give the address of"
					+ " the description itself, in JSON or YAML (it often ends with openapi.json, swagger.json or"
					+ " /v3/api-docs)");
		}
		try {
			final JsonNode document = json ? JSON.readTree(trimmed)
					: YAMLMapper
							.builder(YAMLFactory.builder()
									.loadSettings(org.snakeyaml.engine.v2.api.LoadSettings.builder()
											.setCodePointLimit(Integer.MAX_VALUE).build())
									.build())
							.build().readTree(trimmed);
			if (document == null || !document.isObject()) {
				throw new OpenApiDescriptionException("It is not an OpenAPI description, in JSON or YAML");
			}
			return document;
		} catch (RuntimeException unreadable) {
			throw new OpenApiDescriptionException("It cannot be read as " + (json ? "JSON" : "YAML") + ": "
					+ firstLine(unreadable.getMessage()), unreadable);
		}
	}

	private static String firstLine(String message) {
		return message == null ? "" : message.lines().findFirst().orElse("");
	}

	private OpenApiDescription read(URI from) {
		final List<OpenApiDescribedAuthentication> authentications = authentications();
		final List<OpenApiOperation> operations = operations();
		final JsonNode info = document.path("info");
		final OpenApiDescription description = new OpenApiDescription(
				swagger2 ? text(document, "swagger") : text(document, "openapi"), text(info, "title"),
				text(info, "version"), addresses(from), operations, authentications);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("OpenAPI " + description.specification() + " description of " + description.title() + ": "
					+ operations.size() + " operation(s), " + authentications.size() + " way(s) to authenticate, at "
					+ description.addresses());
		}
		return description;
	}

	// ------------------------------------------------------------- where the service is

	private List<String> addresses(URI from) {
		final Set<String> found = new LinkedHashSet<>();
		if (swagger2) {
			final String host = text(document, "host");
			final String base = text(document, "basePath");
			if (host != null) {
				final List<String> schemes = new ArrayList<>();
				document.path("schemes").forEach(x -> schemes.add(x.asString()));
				if (schemes.isEmpty()) {
					schemes.add(from != null ? from.getScheme() : "https");
				}
				// the secure one first: it is the one proposed
				schemes.sort((a, b) -> Boolean.compare("https".equals(b), "https".equals(a)));
				schemes.stream().filter(x -> x.startsWith("http"))
						.forEach(x -> found.add(x + "://" + host + (base != null ? base : "")));
			} else {
				addAddress(found, base != null ? base : "/", from);
			}
		} else {
			final boolean declared = addServers(found, document.path("servers"), from);
			// a path or an operation can be at an address of its own, which overrides the
			// ones of the description for it: with none of the description, it is the one
			// to propose, before the address the description was read at
			final int before = found.size();
			for (Map.Entry<String, JsonNode> entry : document.path("paths").properties()) {
				final JsonNode item = resolve(document, entry.getValue());
				if (item == null) {
					continue;
				}
				addServers(found, item.path("servers"), from);
				for (String method : METHODS) {
					final JsonNode operation = item.get(method);
					if (operation != null) {
						addServers(found, operation.path("servers"), from);
					}
				}
			}
			if (found.size() > before && LOGGER.isDebugEnabled()) {
				LOGGER.debug((found.size() - before) + " address(es) declared by the paths or the operations of the"
						+ " description, " + (declared ? "after the ones of the description" : "proposed first"));
			}
			if (!declared) {
				addAddress(found, "/", from);
			}
		}
		return found.stream().map(x -> x.endsWith("/") ? x.substring(0, x.length() - 1) : x).distinct().toList();
	}

	/** Adds the addresses of a list of servers of OpenAPI 3, its variables replaced by their defaults: whether it has one. */
	private static boolean addServers(Set<String> found, JsonNode servers, URI from) {
		if (!servers.isArray() || servers.isEmpty()) {
			return false;
		}
		for (JsonNode server : servers) {
			String url = text(server, "url");
			if (url == null) {
				continue;
			}
			for (Map.Entry<String, JsonNode> variable : server.path("variables").properties()) {
				final String value = text(variable.getValue(), "default");
				url = url.replace("{" + variable.getKey() + "}", value != null ? value : "");
			}
			addAddress(found, url, from);
		}
		return true;
	}

	private static void addAddress(Set<String> found, String url, URI from) {
		try {
			URI address = URI.create(url);
			if (!address.isAbsolute()) {
				if (from == null) {
					return;
				}
				address = from.resolve(address);
			}
			if (address.getHost() != null && address.getScheme().toLowerCase(Locale.ROOT).startsWith("http")) {
				found.add(address.toString());
			}
		} catch (IllegalArgumentException notAnAddress) {
			LOGGER.debug("The address " + url + " of the description is not one: " + notAnAddress.getMessage());
		}
	}

	// ------------------------------------------------------------- how it is authenticated

	private List<OpenApiDescribedAuthentication> authentications() {
		final List<OpenApiDescribedAuthentication> found = new ArrayList<>();
		final JsonNode schemes = swagger2 ? document.path("securityDefinitions")
				: document.path("components").path("securitySchemes");
		for (Map.Entry<String, JsonNode> entry : schemes.properties()) {
			final JsonNode scheme = resolve(document, entry.getValue());
			if (scheme == null) {
				continue;
			}
			final OpenApiDescribedAuthentication way = new OpenApiDescribedAuthentication();
			way.setName(entry.getKey());
			way.setDescription(text(scheme, "description"));
			switch (String.valueOf(text(scheme, "type"))) {
			case "basic" -> way.setType(OpenApiAuthenticationType.BASIC);
			case "http" -> {
				final String http = String.valueOf(text(scheme, "scheme")).toLowerCase(Locale.ROOT);
				way.setType("basic".equals(http) ? OpenApiAuthenticationType.BASIC
						: "bearer".equals(http) ? OpenApiAuthenticationType.BEARER : null);
			}
			case "apiKey" -> {
				way.setApiKeyName(text(scheme, "name"));
				way.setApiKeyLocation(switch (String.valueOf(text(scheme, "in"))) {
				case "query" -> OpenApiKeyLocation.QUERY;
				case "cookie" -> OpenApiKeyLocation.COOKIE;
				default -> OpenApiKeyLocation.HEADER;
				});
				// the signature of AWS is described as a key in the Authorization header
				final String kind = text(scheme, "x-amazon-apigateway-authtype");
				way.setType("awsSigv4".equalsIgnoreCase(kind) ? OpenApiAuthenticationType.AWS_SIGNATURE
						: OpenApiAuthenticationType.API_KEY);
				if (way.getApiKeyName() != null) {
					keyParameters.add(String.valueOf(text(scheme, "in")) + ":"
							+ way.getApiKeyName().toLowerCase(Locale.ROOT));
				}
			}
			case "oauth2" -> {
				final JsonNode flow = swagger2 ? "application".equals(text(scheme, "flow")) ? scheme : null
						: scheme.path("flows").get("clientCredentials");
				if (flow != null) {
					way.setType(OpenApiAuthenticationType.OAUTH2_CLIENT_CREDENTIALS);
					way.setTokenUrl(text(flow, "tokenUrl"));
					way.setScopes(new ArrayList<>(flow.path("scopes").propertyNames()));
				}
			}
			default -> LOGGER.debug("The way to authenticate " + entry.getKey() + " is one the platform does not have");
			}
			found.add(way);
		}
		return found;
	}

	// ------------------------------------------------------------- what it does

	private List<OpenApiOperation> operations() {
		final List<OpenApiOperation> found = new ArrayList<>();
		final Set<String> names = new HashSet<>();
		for (Map.Entry<String, JsonNode> entry : document.path("paths").properties()) {
			final JsonNode item = resolve(document, entry.getValue());
			if (item == null || !entry.getKey().startsWith("/")) {
				continue;
			}
			for (String method : METHODS) {
				if (item.path(method).isObject()) {
					final OpenApiOperation operation = operation(entry.getKey(), method, item, item.get(method));
					operation.setName(unique(nameOf(entry.getKey(), method, item.get(method)), names));
					found.add(operation);
				}
			}
		}
		return found;
	}

	/** A name no other has yet: the same with a number after it. */
	static String unique(String name, Set<String> taken) {
		String candidate = name;
		for (int i = 2; !taken.add(candidate); i++) {
			final String suffix = "_" + i;
			candidate = name.substring(0, Math.min(name.length(), MAX_NAME - suffix.length())) + suffix;
		}
		return candidate;
	}

	private static String nameOf(String path, String method, JsonNode operation) {
		final String id = text(operation, "operationId");
		String name = (id != null ? id : method + "_" + path).replaceAll("[^A-Za-z0-9_-]+", "_")
				.replaceAll("_{2,}", "_").replaceAll("^_|_$", "");
		if (name.isEmpty()) {
			name = method;
		}
		return name.length() > MAX_NAME ? name.substring(0, MAX_NAME) : name;
	}

	private OpenApiOperation operation(String path, String method, JsonNode item, JsonNode described) {
		final OpenApiOperation operation = new OpenApiOperation();
		operation.setMethod(method.toUpperCase(Locale.ROOT));
		operation.setPath(path);
		operation.setGroup(described.path("tags").isArray() && !described.get("tags").isEmpty()
				? described.get("tags").get(0).asString()
				: null);
		operation.setDescription(descriptionOf(described, item));
		operation.setDeprecated(described.path("deprecated").asBoolean(false) ? Boolean.TRUE : null);
		final Arguments arguments = new Arguments();
		JsonNode swaggerBody = null;
		final Map<String, JsonNode> formFields = new LinkedHashMap<>();
		for (JsonNode parameter : parametersOf(item, described)) {
			final String in = String.valueOf(text(parameter, "in"));
			if (swagger2 && "body".equals(in)) {
				swaggerBody = parameter;
			} else if (swagger2 && "formData".equals(in)) {
				formFields.put(text(parameter, "name"), parameter);
			} else {
				arguments.parameter(operation, parameter, in);
			}
		}
		if (swagger2) {
			final List<String> consumes = mediaTypes(described.has("consumes") ? described : document, "consumes");
			if (swaggerBody != null) {
				arguments.body(operation, chooseBody(new LinkedHashSet<>(consumes), "application/json"),
						swaggerBody.get("schema"), swaggerBody.path("required").asBoolean(false),
						text(swaggerBody, "description"), null);
			} else if (!formFields.isEmpty()) {
				arguments.swaggerForm(operation, formFields, consumes.contains(MULTIPART));
			}
			operation.setAnswerContentTypes(mediaTypes(described.has("produces") ? described : document, "produces"));
		} else {
			final JsonNode body = resolve(document, described.get("requestBody"));
			if (body != null && body.path("content").isObject() && !body.get("content").isEmpty()) {
				final JsonNode content = body.get("content");
				final String mediaType = chooseBody(content.propertyNames(), null);
				arguments.body(operation, mediaType, content.get(mediaType).get("schema"),
						body.path("required").asBoolean(false), text(body, "description"),
						content.get(mediaType).get("encoding"));
			} else if (described.has("requestBody") && body == null) {
				operation.setNotUsableWhy("Its body is described in another document");
			}
			operation.setAnswerContentTypes(answers(described.path("responses")));
		}
		// a path that names a parameter the description forgot could only be called wrong
		for (String name : placeholders(path)) {
			if (arguments.list.stream().noneMatch(
					x -> x.getPlace() == OpenApiArgumentPlace.PATH && name.equals(x.getWireName()))) {
				operation.setNotUsableWhy("The parameter " + name + " of its path is not described");
			}
		}
		operation.setArguments(arguments.list);
		operation.setInputSchema(arguments.schema());
		return operation;
	}

	static List<String> placeholders(String path) {
		final List<String> names = new ArrayList<>();
		final java.util.regex.Matcher found = java.util.regex.Pattern.compile("\\{([^}/]+)\\}").matcher(path);
		while (found.find()) {
			names.add(found.group(1));
		}
		return names;
	}

	private static String descriptionOf(JsonNode described, JsonNode item) {
		final ObjectNode sentences = JsonNodeFactory.instance.objectNode();
		final String summary = text(described, "summary") != null ? text(described, "summary") : text(item, "summary");
		final String description = text(described, "description");
		OpenApiSchemas.describe(sentences, summary,
				description != null && summary != null && description.startsWith(summary)
						? description.substring(summary.length()).replaceFirst("^[.\\s]+", "")
						: description);
		return text(sentences, "description");
	}

	/** The parameters of an operation: the ones of its path, unless it describes them again. */
	private List<JsonNode> parametersOf(JsonNode item, JsonNode described) {
		final Map<String, JsonNode> found = new LinkedHashMap<>();
		for (JsonNode list : new JsonNode[] { item.path("parameters"), described.path("parameters") }) {
			for (JsonNode given : list) {
				final JsonNode parameter = resolve(document, given);
				if (parameter != null && text(parameter, "name") != null) {
					found.put(text(parameter, "in") + ":" + text(parameter, "name"), parameter);
				}
			}
		}
		return new ArrayList<>(found.values());
	}

	private static List<String> mediaTypes(JsonNode node, String field) {
		final List<String> found = new ArrayList<>();
		node.path(field).forEach(x -> found.add(x.asString()));
		return found;
	}

	private List<String> answers(JsonNode responses) {
		final Set<String> found = new LinkedHashSet<>();
		for (Map.Entry<String, JsonNode> response : responses.properties()) {
			if (response.getKey().startsWith("2") || "default".equals(response.getKey()) && found.isEmpty()) {
				final JsonNode resolved = resolve(document, response.getValue());
				if (resolved != null) {
					found.addAll(resolved.path("content").propertyNames());
				}
			}
		}
		return new ArrayList<>(found);
	}

	/** The media type a body is sent as, among the ones the service takes: JSON when it can be. */
	private static String chooseBody(java.util.Collection<String> offered, String none) {
		for (String wanted : List.of("application/json", "json", FORM, MULTIPART, "text/plain", "text/")) {
			for (String mediaType : offered) {
				final String plain = plain(mediaType);
				if (plain.equals(wanted) || "json".equals(wanted) && isJson(plain)
						|| "text/".equals(wanted) && plain.startsWith("text/")) {
					return mediaType;
				}
			}
		}
		return offered.isEmpty() ? none : offered.iterator().next();
	}

	static String plain(String mediaType) {
		final int parameters = mediaType.indexOf(';');
		return (parameters >= 0 ? mediaType.substring(0, parameters) : mediaType).trim().toLowerCase(Locale.ROOT);
	}

	static boolean isJson(String mediaType) {
		final String plain = plain(mediaType);
		return plain.equals("application/json") || plain.equals("text/json") || plain.endsWith("+json")
				|| plain.equals("*/*") || plain.equals("application/*");
	}

	static boolean isText(String mediaType) {
		final String plain = plain(mediaType);
		return plain.startsWith("text/") || isJson(plain) || plain.equals(FORM) || plain.endsWith("+xml")
				|| List.of("application/xml", "application/yaml", "application/x-yaml", "application/javascript",
						"application/graphql", "application/x-ndjson", "application/sql").contains(plain);
	}

	static boolean isForm(String mediaType) {
		return plain(mediaType).equals(FORM);
	}

	static boolean isMultipart(String mediaType) {
		return plain(mediaType).startsWith("multipart/");
	}

	// ------------------------------------------------------------- the arguments of a tool

	/** The arguments of an operation, gathered. */
	private final class Arguments {
		private final List<OpenApiArgument> list = new ArrayList<>();
		private final ObjectNode properties = JsonNodeFactory.instance.objectNode();
		private final Set<String> names = new HashSet<>();
		private final OpenApiSchemas schemas = new OpenApiSchemas(document);

		private OpenApiArgument add(String wireName, OpenApiArgumentPlace place, boolean required, ObjectNode schema) {
			final OpenApiArgument argument = new OpenApiArgument();
			argument.setWireName(wireName);
			argument.setPlace(place);
			argument.setRequired(required ? Boolean.TRUE : null);
			String name = wireName.replaceAll("[^A-Za-z0-9_.-]+", "_").replaceAll("^_+|_+$", "");
			if (name.isEmpty()) {
				name = "value";
			}
			if (name.length() > MAX_ARGUMENT_NAME) {
				name = name.substring(0, MAX_ARGUMENT_NAME);
			}
			if (names.contains(name)) {
				// the same name in two places of the request: the second says its own
				final String where = place == OpenApiArgumentPlace.BODY_PROPERTY || place == OpenApiArgumentPlace.BODY
						? "body"
						: place.name().toLowerCase(Locale.ROOT);
				name = where + "_" + name;
			}
			String candidate = name;
			for (int i = 2; !names.add(candidate); i++) {
				candidate = name + "_" + i;
			}
			argument.setName(candidate);
			list.add(argument);
			properties.set(candidate, schema);
			return argument;
		}

		private void parameter(OpenApiOperation operation, JsonNode parameter, String in) {
			final String name = text(parameter, "name");
			final boolean required = parameter.path("required").asBoolean(false);
			final OpenApiArgumentPlace place = switch (in) {
			case "path" -> OpenApiArgumentPlace.PATH;
			case "query" -> OpenApiArgumentPlace.QUERY;
			case "header" -> OpenApiArgumentPlace.HEADER;
			case "cookie" -> OpenApiArgumentPlace.COOKIE;
			default -> null;
			};
			if (place == null) {
				if (required) {
					operation.setNotUsableWhy("Its parameter " + name + " goes in a place that is not known: " + in);
				}
				return;
			}
			// these are written by whoever makes the call: the credentials, and what is sent and taken
			if (place == OpenApiArgumentPlace.HEADER
					&& Set.of("accept", "content-type", "authorization").contains(name.toLowerCase(Locale.ROOT))
					|| keyParameters.contains(in + ":" + name.toLowerCase(Locale.ROOT))) {
				return;
			}
			String contentType = null;
			JsonNode schema = swagger2 ? parameter : parameter.get("schema");
			if (schema == null && parameter.path("content").isObject() && !parameter.get("content").isEmpty()) {
				contentType = parameter.get("content").propertyNames().iterator().next();
				schema = parameter.get("content").get(contentType).get("schema");
			}
			final ObjectNode converted = schemas.convert(schema);
			final String described = text(parameter, "description");
			if (described != null) {
				converted.put("description", described);
			}
			final OpenApiArgument argument = add(name, place, required || place == OpenApiArgumentPlace.PATH, converted);
			argument.setContentType(contentType);
			argument.setAllowReserved(parameter.path("allowReserved").asBoolean(false) ? Boolean.TRUE : null);
			if (swagger2) {
				collectionFormat(argument, text(parameter, "collectionFormat"));
			} else {
				argument.setStyle(text(parameter, "style"));
				argument.setExplode(parameter.has("explode") ? parameter.get("explode").asBoolean() : null);
			}
		}

		/** How Swagger 2.0 says a list is written. */
		private void collectionFormat(OpenApiArgument argument, String format) {
			argument.setExplode("multi".equals(format));
			argument.setStyle("ssv".equals(format) ? "spaceDelimited" : "pipes".equals(format) ? "pipeDelimited" : null);
		}

		private void body(OpenApiOperation operation, String mediaType, JsonNode described, boolean required,
				String description, JsonNode encoding) {
			operation.setBodyContentType(isJson(mediaType) && mediaType.contains("*") ? "application/json" : mediaType);
			operation.setBodyRequired(required ? Boolean.TRUE : null);
			final boolean form = isForm(mediaType) || isMultipart(mediaType);
			final ObjectNode schema = schemas.convert(described);
			if ((isJson(mediaType) || form) && "object".equals(OpenApiSchemas.typeOf(schema))
					&& schema.path("properties").isObject() && !schema.get("properties").isEmpty()
					&& !schema.has("oneOf") && !schema.has("anyOf") && !schema.path("additionalProperties").isObject()) {
				final Set<String> needed = new HashSet<>();
				schema.path("required").forEach(x -> needed.add(x.asString()));
				for (Map.Entry<String, JsonNode> property : new ArrayList<>(schema.get("properties").properties())) {
					final ObjectNode value = (ObjectNode) property.getValue();
					final boolean file = isMultipart(mediaType) && (isFile(value) || isFile(value.path("items")));
					final OpenApiArgument argument = add(property.getKey(), OpenApiArgumentPlace.BODY_PROPERTY,
							required && needed.contains(property.getKey()), file ? fileSchema(value) : value);
					argument.setFile(file ? Boolean.TRUE : null);
					if (form) {
						final JsonNode written = encoding != null ? encoding.path(property.getKey())
								: JsonNodeFactory.instance.objectNode();
						argument.setContentType(text(written, "contentType"));
						argument.setStyle(text(written, "style"));
						argument.setExplode(written.has("explode") ? written.get("explode").asBoolean() : null);
					}
				}
				return;
			}
			if (form) {
				operation.setNotUsableWhy("The fields of its form are not described");
				return;
			}
			final boolean file = !isText(mediaType);
			if (!isJson(mediaType)) {
				schema.removeAll();
				schema.put("type", "string");
			}
			OpenApiSchemas.describe(schema, description != null ? description : text(schema, "description"),
					file ? FILE_ARGUMENT
							: isJson(mediaType) ? null : "The whole body of the request, written as " + mediaType + ".");
			add("body", OpenApiArgumentPlace.BODY, required, schema).setFile(file ? Boolean.TRUE : null);
		}

		/** The fields of a form as Swagger 2.0 describes them: as parameters. */
		private void swaggerForm(OpenApiOperation operation, Map<String, JsonNode> fields, boolean multipart) {
			final boolean files = fields.values().stream().anyMatch(x -> "file".equals(text(x, "type")));
			operation.setBodyContentType(multipart || files ? MULTIPART : FORM);
			for (Map.Entry<String, JsonNode> field : fields.entrySet()) {
				final boolean file = "file".equals(text(field.getValue(), "type"));
				final ObjectNode schema = schemas.convert(field.getValue());
				final boolean required = field.getValue().path("required").asBoolean(false);
				final OpenApiArgument argument = add(field.getKey(), OpenApiArgumentPlace.BODY_PROPERTY, required,
						file ? fileSchema(schema) : schema);
				argument.setFile(file ? Boolean.TRUE : null);
				collectionFormat(argument, text(field.getValue(), "collectionFormat"));
				if (required) {
					operation.setBodyRequired(Boolean.TRUE);
				}
			}
		}

		private static boolean isFile(JsonNode schema) {
			return "binary".equals(text(schema, "format"))
					|| "string".equals(text(schema, "type")) && schema.has("contentMediaType");
		}

		/** A file is given by where it is: neither a model nor a person writes its bytes. */
		private static ObjectNode fileSchema(ObjectNode described) {
			final ObjectNode schema = JsonNodeFactory.instance.objectNode();
			if ("array".equals(text(described, "type"))) {
				schema.put("type", "array");
				schema.putObject("items").put("type", "string");
			} else {
				schema.put("type", "string");
			}
			OpenApiSchemas.describe(schema, text(described, "description"), FILE_ARGUMENT);
			return schema;
		}

		private String schema() {
			final ObjectNode schema = JsonNodeFactory.instance.objectNode();
			schema.put("type", "object");
			schema.set("properties", properties);
			final ArrayNode required = JsonNodeFactory.instance.arrayNode();
			list.stream().filter(x -> Boolean.TRUE.equals(x.getRequired())).forEach(x -> required.add(x.getName()));
			if (!required.isEmpty()) {
				schema.set("required", required);
			}
			return schema.toString();
		}
	}
}
