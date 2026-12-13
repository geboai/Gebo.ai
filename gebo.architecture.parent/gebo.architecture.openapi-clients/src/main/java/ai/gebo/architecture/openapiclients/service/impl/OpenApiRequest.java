/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.springframework.web.util.UriUtils;

import ai.gebo.architecture.openapiclients.model.OpenApiArgument;
import ai.gebo.architecture.openapiclients.model.OpenApiArgumentPlace;
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/**
 * A call to an operation of a web service, written from the arguments its tool was
 * given. The address is the one the administrator registered: an argument is always
 * encoded, so that what it holds stays a value and never becomes another path,
 * another parameter or another host.
 */
public final class OpenApiRequest {

	/** A file an argument names, read. */
	record SentFile(String name, String contentType, byte[] content) {
	}

	/** Finds the file an argument names. */
	@FunctionalInterface
	interface FileReader {
		SentFile read(String where) throws Exception;
	}

	/** A name and its value, both already encoded for where they go. */
	private record Pair(String name, String value) {
		@Override
		public String toString() {
			return name + "=" + value;
		}
	}

	private final String method;
	private final String address;
	private final List<Pair> query = new ArrayList<>();
	private final Map<String, String> headers = new LinkedHashMap<>();
	private final List<Pair> cookies = new ArrayList<>();
	private byte[] body = null;

	private OpenApiRequest(String method, String address) {
		this.method = method;
		this.address = address;
	}

	public String method() {
		return method;
	}

	public byte[] body() {
		return body;
	}

	/** The headers, the cookies among them. */
	public Map<String, String> headers() {
		final Map<String, String> all = new LinkedHashMap<>(headers);
		if (!cookies.isEmpty()) {
			all.put("Cookie", String.join("; ", cookies.stream().map(Pair::toString).toList()));
		}
		return all;
	}

	public URI uri() {
		return URI.create(query.isEmpty() ? address
				: address + "?" + String.join("&", query.stream().map(Pair::toString).toList()));
	}

	/** Sets a header, in the place of the one of the same name an argument gave. */
	public void header(String name, String value) {
		headers.keySet().removeIf(x -> x.equalsIgnoreCase(name));
		headers.put(name, value);
	}

	/** Sets a parameter of the query, in the place of the ones of the same name. */
	void queryParameter(String name, String value) {
		query.removeIf(x -> x.name().equals(encode(name)));
		query.add(new Pair(encode(name), encode(value)));
	}

	void cookie(String name, String value) {
		cookies.removeIf(x -> x.name().equals(encode(name)));
		cookies.add(new Pair(encode(name), encode(value)));
	}

	/** A request without arguments: the reading of a description. */
	public static OpenApiRequest get(String address) {
		return new OpenApiRequest("GET", address);
	}

	/** A request that posts a body already written, of a given media type, to an address. */
	public static OpenApiRequest post(String address, String contentType, byte[] body) {
		final OpenApiRequest request = new OpenApiRequest("POST", address);
		request.header("Content-Type", contentType);
		request.body = body;
		return request;
	}

	/**
	 * Writes the request of an operation.
	 *
	 * @throws IllegalArgumentException saying what is missing or wrong in the
	 *                                  arguments, for who gave them
	 */
	static OpenApiRequest of(String baseUrl, OpenApiOperation operation, JsonNode given, FileReader files)
			throws Exception {
		final List<OpenApiArgument> arguments = operation.getArguments() != null ? operation.getArguments()
				: List.of();
		final List<String> missing = arguments.stream()
				.filter(x -> Boolean.TRUE.equals(x.getRequired()) && isAbsent(given.get(x.getName())))
				.map(OpenApiArgument::getName).toList();
		if (!missing.isEmpty()) {
			throw new IllegalArgumentException("these arguments are required and were not given: "
					+ String.join(", ", missing));
		}
		String path = operation.getPath();
		for (OpenApiArgument argument : arguments) {
			if (argument.getPlace() == OpenApiArgumentPlace.PATH) {
				path = path.replace("{" + argument.getWireName() + "}", inPath(argument, given.get(argument.getName())));
			}
		}
		final OpenApiRequest request = new OpenApiRequest(operation.getMethod(), addressOf(baseUrl, path));
		for (OpenApiArgument argument : arguments) {
			final JsonNode value = given.get(argument.getName());
			if (isAbsent(value)) {
				continue;
			}
			switch (argument.getPlace()) {
			case QUERY -> request.query.addAll(pairs(argument, value));
			case COOKIE -> request.cookies.addAll(pairs(argument, value));
			case HEADER -> request.headers.put(argument.getWireName(), inHeader(argument, value));
			default -> {
				// the path is written already, the body below
			}
			}
		}
		if (operation.getBodyContentType() != null) {
			request.body(operation, arguments, given, files);
		}
		return request;
	}

	/** The address of a path of the service. */
	static String addressOf(String baseUrl, String path) {
		return (baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl) + path;
	}

	private static boolean isAbsent(JsonNode value) {
		return value == null || value.isNull();
	}

	// ------------------------------------------------------------- how a value is written

	/** Everything that is not a letter, a digit or one of {@code - . _ ~} encoded. */
	static String encode(String value) {
		return UriUtils.encode(value, StandardCharsets.UTF_8);
	}

	private static String plain(JsonNode value) {
		return value.isContainer() ? value.toString() : value.asString();
	}

	private static String inPath(OpenApiArgument argument, JsonNode value) {
		final boolean explode = Boolean.TRUE.equals(argument.getExplode());
		final boolean label = "label".equals(argument.getStyle());
		final boolean matrix = "matrix".equals(argument.getStyle());
		final String name = encode(argument.getWireName());
		final List<String> parts = new ArrayList<>();
		if (argument.getContentType() != null || value.isValueNode()) {
			parts.add(encode(plain(value)));
		} else if (value.isArray()) {
			value.forEach(x -> parts.add((matrix && explode ? name + "=" : "") + encode(plain(x))));
		} else {
			for (Map.Entry<String, JsonNode> entry : value.properties()) {
				parts.add(encode(entry.getKey()) + (explode ? "=" : ",") + encode(plain(entry.getValue())));
			}
		}
		final String joined = String.join(label && explode ? "." : matrix && explode ? ";" : ",", parts);
		// an empty or a dotted value would make the path the one of another resource
		if (joined.isEmpty() || joined.equals(".") || joined.equals("..")) {
			throw new IllegalArgumentException("the argument " + argument.getName() + " cannot be '" + plain(value)
					+ "': it is a part of the path of the service");
		}
		return label ? "." + joined : matrix ? ";" + (explode && !value.isValueNode() ? joined : name + "=" + joined)
				: joined;
	}

	private static String inHeader(OpenApiArgument argument, JsonNode value) {
		final String written;
		if (argument.getContentType() != null || value.isValueNode()) {
			written = plain(value);
		} else if (value.isArray()) {
			final List<String> parts = new ArrayList<>();
			value.forEach(x -> parts.add(plain(x)));
			written = String.join(",", parts);
		} else {
			final List<String> parts = new ArrayList<>();
			for (Map.Entry<String, JsonNode> entry : value.properties()) {
				parts.add(entry.getKey() + (Boolean.TRUE.equals(argument.getExplode()) ? "=" : ",")
						+ plain(entry.getValue()));
			}
			written = String.join(",", parts);
		}
		if (written.chars().anyMatch(x -> x < 32 && x != 9 || x == 127)) {
			throw new IllegalArgumentException("the argument " + argument.getName()
					+ " goes in a header: it cannot have line breaks or control characters");
		}
		return written;
	}

	/** A value in a query, in a cookie or in a form, as the names and the values it takes there. */
	private static List<Pair> pairs(OpenApiArgument argument, JsonNode value) {
		final List<Pair> pairs = new ArrayList<>();
		final String name = encode(argument.getWireName());
		final boolean reserved = Boolean.TRUE.equals(argument.getAllowReserved());
		if (argument.getContentType() != null || value.isValueNode()) {
			final String text = plain(value);
			pairs.add(new Pair(name,
					reserved ? UriUtils.encodeQueryParam(text, StandardCharsets.UTF_8).replace("+", "%2B")
							: encode(text)));
			return pairs;
		}
		if ("deepObject".equals(argument.getStyle())) {
			deep(pairs, argument.getWireName(), value);
			return pairs;
		}
		final String separator = "spaceDelimited".equals(argument.getStyle()) ? "%20"
				: "pipeDelimited".equals(argument.getStyle()) ? "%7C" : ",";
		// written apart unless the service says otherwise, as OpenAPI does for a query and a form
		final boolean explode = argument.getExplode() != null ? argument.getExplode() : ",".equals(separator);
		final List<String> parts = new ArrayList<>();
		if (value.isArray()) {
			for (JsonNode item : value) {
				if (explode) {
					pairs.add(new Pair(name, encode(plain(item))));
				} else {
					parts.add(encode(plain(item)));
				}
			}
		} else {
			for (Map.Entry<String, JsonNode> entry : value.properties()) {
				if (explode) {
					pairs.add(new Pair(encode(entry.getKey()), encode(plain(entry.getValue()))));
				} else {
					parts.add(encode(entry.getKey()));
					parts.add(encode(plain(entry.getValue())));
				}
			}
		}
		if (!parts.isEmpty()) {
			pairs.add(new Pair(name, String.join(separator, parts)));
		}
		return pairs;
	}

	private static void deep(List<Pair> pairs, String name, JsonNode value) {
		if (value.isObject()) {
			for (Map.Entry<String, JsonNode> entry : value.properties()) {
				deep(pairs, name + "[" + entry.getKey() + "]", entry.getValue());
			}
		} else if (value.isArray()) {
			for (int i = 0; i < value.size(); i++) {
				deep(pairs, name + "[" + i + "]", value.get(i));
			}
		} else if (!value.isNull()) {
			pairs.add(new Pair(encode(name), encode(plain(value))));
		}
	}

	// ------------------------------------------------------------- the body

	private void body(OpenApiOperation operation, List<OpenApiArgument> arguments, JsonNode given, FileReader files)
			throws Exception {
		final String mediaType = operation.getBodyContentType();
		final List<OpenApiArgument> sent = arguments.stream()
				.filter(x -> (x.getPlace() == OpenApiArgumentPlace.BODY
						|| x.getPlace() == OpenApiArgumentPlace.BODY_PROPERTY)
						&& !isAbsent(given.get(x.getName())))
				.toList();
		if (sent.isEmpty() && !Boolean.TRUE.equals(operation.getBodyRequired())) {
			return;
		}
		final OpenApiArgument whole = sent.stream().filter(x -> x.getPlace() == OpenApiArgumentPlace.BODY).findFirst()
				.orElse(null);
		if (whole != null) {
			final JsonNode value = given.get(whole.getName());
			if (Boolean.TRUE.equals(whole.getFile())) {
				final SentFile file = files.read(plain(value));
				body = file.content();
				header("Content-Type", mediaType.contains("*") ? file.contentType() : mediaType);
				return;
			}
			body = (OpenApiDescriptionReader.isJson(mediaType) ? value.toString() : plain(value))
					.getBytes(StandardCharsets.UTF_8);
			header("Content-Type", mediaType);
			return;
		}
		if (OpenApiDescriptionReader.isMultipart(mediaType)) {
			multipart(mediaType, sent, given, files);
		} else if (OpenApiDescriptionReader.isForm(mediaType)) {
			final List<Pair> fields = new ArrayList<>();
			for (OpenApiArgument argument : sent) {
				fields.addAll(pairs(argument, given.get(argument.getName())));
			}
			body = String.join("&", fields.stream().map(Pair::toString).toList()).getBytes(StandardCharsets.UTF_8);
			header("Content-Type", mediaType);
		} else {
			final ObjectNode object = JsonNodeFactory.instance.objectNode();
			for (OpenApiArgument argument : sent) {
				object.set(argument.getWireName(), given.get(argument.getName()));
			}
			body = object.toString().getBytes(StandardCharsets.UTF_8);
			header("Content-Type", mediaType);
		}
	}

	private void multipart(String mediaType, List<OpenApiArgument> sent, JsonNode given, FileReader files)
			throws Exception {
		final String boundary = "gebo-" + UUID.randomUUID();
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		for (OpenApiArgument argument : sent) {
			final JsonNode value = given.get(argument.getName());
			final List<JsonNode> values = new ArrayList<>();
			if (value.isArray() && argument.getContentType() == null) {
				value.forEach(values::add);
			} else {
				values.add(value);
			}
			for (JsonNode one : values) {
				if (Boolean.TRUE.equals(argument.getFile())) {
					final SentFile file = files.read(plain(one));
					part(out, boundary, argument.getWireName(), file.name(), file.contentType(), file.content());
				} else {
					part(out, boundary, argument.getWireName(), null,
							argument.getContentType() != null ? argument.getContentType()
									: one.isContainer() ? "application/json" : null,
							plain(one).getBytes(StandardCharsets.UTF_8));
				}
			}
		}
		out.write(("--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));
		body = out.toByteArray();
		header("Content-Type", OpenApiDescriptionReader.plain(mediaType) + "; boundary=" + boundary);
	}

	private static void part(ByteArrayOutputStream out, String boundary, String name, String file, String contentType,
			byte[] content) throws java.io.IOException {
		final StringBuilder head = new StringBuilder("--").append(boundary)
				.append("\r\nContent-Disposition: form-data; name=\"").append(quoted(name)).append("\"");
		if (file != null) {
			head.append("; filename=\"").append(quoted(file)).append("\"");
		}
		if (contentType != null) {
			head.append("\r\nContent-Type: ").append(contentType.replaceAll("[\\r\\n]", ""));
		}
		out.write(head.append("\r\n\r\n").toString().getBytes(StandardCharsets.UTF_8));
		out.write(content);
		out.write("\r\n".getBytes(StandardCharsets.UTF_8));
	}

	private static String quoted(String text) {
		return text.replace("\"", "%22").replace("\r", "%0D").replace("\n", "%0A");
	}

	/** The request as a log may say it: without its query, its headers and its body. */
	@Override
	public String toString() {
		return method.toUpperCase(Locale.ROOT) + " " + address;
	}
}
