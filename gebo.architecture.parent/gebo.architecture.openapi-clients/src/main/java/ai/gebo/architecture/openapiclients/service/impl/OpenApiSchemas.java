/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/**
 * The schemas of an OpenAPI description as the JSON Schema of a tool: every
 * reference put in its place, since not every model provider follows them; the parts
 * of an {@code allOf} in one object; what only a reader of the service's answers
 * needs left out. A structure that contains itself, or is too deep or too large, is
 * given down to a point and described by its kind from there on.
 * <p>
 * One is used for the arguments of one operation: its size is counted whole.
 */
final class OpenApiSchemas {
	private static final int MAX_DEPTH = 12;
	private static final int MAX_NODES = 2500;
	/** What an OpenAPI schema and a JSON Schema say with the same words, copied as it is. */
	private static final List<String> COPIED = List.of("format", "pattern", "minLength", "maxLength", "minItems",
			"maxItems", "uniqueItems", "minimum", "maximum", "multipleOf", "minProperties", "maxProperties", "default",
			"const");
	private static final int MAX_EXAMPLE = 120;

	private final JsonNode document;
	private final Deque<String> following = new ArrayDeque<>();
	private int nodes = 0;

	OpenApiSchemas(JsonNode document) {
		this.document = document;
	}

	/**
	 * What a node of the description stands for: itself, or what its {@code $ref}
	 * names in the same document, whatever the number of steps. Null when it names
	 * nothing, or something outside the document, which is never fetched.
	 */
	static JsonNode resolve(JsonNode document, JsonNode node) {
		JsonNode at = node;
		for (int steps = 0; at != null && at.has("$ref") && at.get("$ref").isString(); steps++) {
			final String reference = at.get("$ref").asString();
			if (steps > 20 || !reference.startsWith("#")) {
				return null;
			}
			JsonNode target = document;
			for (String token : reference.substring(1).split("/")) {
				if (token.isEmpty()) {
					continue;
				}
				final String name = java.net.URLDecoder
						.decode(token.replace("+", "%2B"), java.nio.charset.StandardCharsets.UTF_8).replace("~1", "/")
						.replace("~0", "~");
				target = target == null ? null : target.isArray() && name.matches("\\d{1,6}")
						? target.get(Integer.parseInt(name))
						: target.get(name);
			}
			at = target;
		}
		return at;
	}

	/** The JSON Schema of a schema of the description. */
	ObjectNode convert(JsonNode schema) {
		return convert(schema, 0);
	}

	private ObjectNode convert(JsonNode schema, int depth) {
		final ObjectNode out = JsonNodeFactory.instance.objectNode();
		if (schema == null || !schema.isObject()) {
			return out;
		}
		nodes++;
		final String reference = schema.has("$ref") && schema.get("$ref").isString() ? schema.get("$ref").asString()
				: null;
		if (reference != null) {
			final JsonNode target = resolve(document, schema);
			if (target == null) {
				describe(out, text(schema, "description"),
						"Its structure is described elsewhere: " + nameOf(reference) + ".");
				return out;
			}
			if (following.contains(reference)) {
				return cut(target, "The same structure as " + nameOf(reference) + ", again.");
			}
			following.push(reference);
			try {
				final ObjectNode resolved = convert(target, depth);
				// the words beside the reference are about this use of the structure
				if (text(schema, "description") != null) {
					resolved.put("description", text(schema, "description"));
				}
				return resolved;
			} finally {
				following.pop();
			}
		}
		if (depth > MAX_DEPTH || nodes > MAX_NODES) {
			return cut(schema, "Its details are left out here.");
		}
		final String type = typeOf(schema);
		if (type != null) {
			out.put("type", type);
		}
		final String description = text(schema, "description");
		final String example = exampleOf(schema);
		if (description != null || example != null) {
			describe(out, description != null ? description : text(schema, "title"),
					example != null ? "For example: " + example : null);
		}
		if (schema.path("enum").isArray()) {
			final ArrayNode values = out.putArray("enum");
			for (JsonNode value : schema.get("enum")) {
				if (!value.isNull()) {
					values.add(value);
				}
			}
			if (values.isEmpty()) {
				out.remove("enum");
			}
		}
		for (String word : COPIED) {
			if (schema.has(word) && !schema.get(word).isNull()) {
				out.set(word, schema.get(word));
			}
		}
		exclusive(schema, out, "exclusiveMinimum", "minimum");
		exclusive(schema, out, "exclusiveMaximum", "maximum");
		properties(schema, out, depth);
		if ("array".equals(type) || schema.has("items")) {
			out.set("items", convert(schema.get("items"), depth + 1));
		}
		for (String choice : List.of("oneOf", "anyOf")) {
			alternatives(schema, out, choice, depth);
		}
		if (schema.path("allOf").isArray()) {
			for (JsonNode part : schema.get("allOf")) {
				merge(out, convert(part, depth));
			}
		}
		return out;
	}

	private void properties(JsonNode schema, ObjectNode out, int depth) {
		final Set<String> hidden = new LinkedHashSet<>();
		if (schema.path("properties").isObject()) {
			final ObjectNode properties = JsonNodeFactory.instance.objectNode();
			for (Map.Entry<String, JsonNode> property : schema.get("properties").properties()) {
				final JsonNode resolved = resolve(document, property.getValue());
				// what only the service writes is not asked for
				if (resolved != null && resolved.path("readOnly").asBoolean(false)
						|| property.getValue().path("readOnly").asBoolean(false)) {
					hidden.add(property.getKey());
					continue;
				}
				properties.set(property.getKey(), convert(property.getValue(), depth + 1));
			}
			out.set("properties", properties);
		}
		if (schema.path("required").isArray()) {
			final ArrayNode required = JsonNodeFactory.instance.arrayNode();
			for (JsonNode name : schema.get("required")) {
				if (name.isString() && !hidden.contains(name.asString())) {
					required.add(name.asString());
				}
			}
			if (!required.isEmpty()) {
				out.set("required", required);
			}
		}
		final JsonNode others = schema.get("additionalProperties");
		if (others != null && others.isObject() && !others.isEmpty()) {
			out.set("additionalProperties", convert(others, depth + 1));
		} else if (others != null && others.isBoolean()) {
			out.put("additionalProperties", others.asBoolean());
		}
	}

	/** The alternatives of a value; the only one that is left takes its place, as for {@code T or null}. */
	private void alternatives(JsonNode schema, ObjectNode out, String word, int depth) {
		if (!schema.path(word).isArray()) {
			return;
		}
		final List<ObjectNode> choices = new ArrayList<>();
		for (JsonNode choice : schema.get(word)) {
			if (!"null".equals(choice.path("type").asString(""))) {
				choices.add(convert(choice, depth + 1));
			}
		}
		if (choices.size() == 1) {
			merge(out, choices.get(0));
		} else if (!choices.isEmpty()) {
			final ArrayNode all = out.putArray(word);
			choices.forEach(all::add);
		}
	}

	/** Puts in a schema what another one adds to it, as {@code allOf} means. */
	private static void merge(ObjectNode out, ObjectNode part) {
		for (Map.Entry<String, JsonNode> entry : part.properties()) {
			final JsonNode there = out.get(entry.getKey());
			if (there == null) {
				out.set(entry.getKey(), entry.getValue());
			} else if ("properties".equals(entry.getKey()) && there instanceof ObjectNode properties) {
				for (Map.Entry<String, JsonNode> property : entry.getValue().properties()) {
					properties.set(property.getKey(), property.getValue());
				}
			} else if ("required".equals(entry.getKey()) && there instanceof ArrayNode required) {
				final Set<String> names = new LinkedHashSet<>();
				required.forEach(x -> names.add(x.asString()));
				entry.getValue().forEach(x -> {
					if (names.add(x.asString())) {
						required.add(x.asString());
					}
				});
			}
		}
	}

	/** In OpenAPI 3.0 an exclusive limit is a yes or no beside the limit; in JSON Schema it is the limit itself. */
	private static void exclusive(JsonNode schema, ObjectNode out, String exclusive, String limit) {
		final JsonNode value = schema.get(exclusive);
		if (value == null) {
			return;
		}
		if (value.isNumber()) {
			out.set(exclusive, value);
		} else if (value.asBoolean(false) && out.has(limit)) {
			out.set(exclusive, out.remove(limit));
		}
	}

	/** A structure that goes no further: its kind and why. */
	private static ObjectNode cut(JsonNode schema, String why) {
		final ObjectNode out = JsonNodeFactory.instance.objectNode();
		final String type = typeOf(schema);
		if (type != null) {
			out.put("type", type);
		}
		if ("array".equals(type)) {
			out.putObject("items");
		}
		describe(out, text(schema, "description"), why);
		return out;
	}

	/** The type of a value; the one beside null when it can be null, none when it can be of several. */
	static String typeOf(JsonNode schema) {
		final JsonNode type = schema.get("type");
		if (type != null && type.isString()) {
			return type.asString();
		}
		if (type != null && type.isArray()) {
			final List<String> types = new ArrayList<>();
			type.forEach(x -> {
				if (!"null".equals(x.asString())) {
					types.add(x.asString());
				}
			});
			return types.size() == 1 ? types.get(0) : null;
		}
		if (schema.has("properties") || schema.has("additionalProperties")) {
			return "object";
		}
		return schema.has("items") ? "array" : null;
	}

	private static String exampleOf(JsonNode schema) {
		JsonNode example = schema.get("example");
		if (example == null && schema.path("examples").isArray() && !schema.get("examples").isEmpty()) {
			example = schema.get("examples").get(0);
		}
		if (example == null || example.isNull() || example.isContainer()) {
			return null;
		}
		final String text = example.asString().trim();
		return text.isEmpty() || text.length() > MAX_EXAMPLE ? null : text;
	}

	static void describe(ObjectNode out, String... sentences) {
		final StringBuilder description = new StringBuilder();
		for (String sentence : sentences) {
			if (sentence != null && !sentence.isBlank()) {
				if (description.length() > 0) {
					description.append(description.charAt(description.length() - 1) == '.' ? " " : ". ");
				}
				description.append(sentence.trim());
			}
		}
		if (description.length() > 0) {
			out.put("description", description.toString());
		}
	}

	static String text(JsonNode node, String field) {
		final JsonNode value = node != null ? node.get(field) : null;
		return value != null && value.isValueNode() && !value.isNull() && !value.asString().isBlank()
				? value.asString().trim()
				: null;
	}

	private static String nameOf(String reference) {
		return reference.substring(reference.lastIndexOf('/') + 1);
	}
}
