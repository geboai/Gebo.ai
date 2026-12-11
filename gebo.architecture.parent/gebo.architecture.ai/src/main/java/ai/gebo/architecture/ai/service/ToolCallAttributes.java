/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.ai.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.ai.model.ToolCallAttribute.Kind;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The arguments of a call to a tool as a person reads them, an attribute and its value
 * for each, with what the tool says of it in its input schema. An object is read value
 * by value ({@code customer.name}), and so is a list of objects
 * ({@code lines[1].product}), as long as it stays readable. Nothing the model gave is
 * left out: what is too long to be read value by value is shown as it was given.
 */
public final class ToolCallAttributes {
	/** Beyond these, the values of one argument are shown together as JSON. */
	static final int MAX_VALUES_OF_AN_ARGUMENT = 60;
	private static final int MAX_DEPTH = 6;
	private static final JsonMapper JSON = JsonMapper.builder().build();

	private ToolCallAttributes() {
	}

	/** What is read of a call to a tool that says nothing more of it than its definition. */
	public static List<ToolCallAttribute> of(String toolName, String toolDescription, String inputSchema,
			String toolInput) {
		final List<ToolCallAttribute> attributes = new ArrayList<ToolCallAttribute>();
		attributes.add(ToolCallAttribute.of(Kind.TOOL, "Tool", toolName));
		if (toolDescription != null && !toolDescription.isBlank()) {
			attributes.add(ToolCallAttribute.of(Kind.DESCRIPTION, "What it does", toolDescription.strip()));
		}
		attributes.addAll(parametersOf(inputSchema, toolInput));
		return attributes;
	}

	/** The arguments of a call, each with its description in the input schema of the tool. */
	public static List<ToolCallAttribute> parametersOf(String inputSchema, String toolInput) {
		final List<ToolCallAttribute> attributes = new ArrayList<ToolCallAttribute>();
		if (toolInput == null || toolInput.isBlank()) {
			return attributes;
		}
		final JsonNode given = read(toolInput);
		if (given == null || !given.isObject()) {
			attributes.add(ToolCallAttribute.of(Kind.PARAMETER, "arguments", toolInput));
			return attributes;
		}
		final JsonNode schema = read(inputSchema);
		for (Map.Entry<String, JsonNode> argument : given.properties()) {
			final JsonNode described = propertyOf(schema, schema, argument.getKey());
			final List<ToolCallAttribute> values = new ArrayList<ToolCallAttribute>();
			flatten(values, argument.getKey(), argument.getValue(), described, schema, 0);
			if (values.size() > MAX_VALUES_OF_AN_ARGUMENT) {
				attributes.add(new ToolCallAttribute(Kind.PARAMETER, argument.getKey(), descriptionOf(described),
						argument.getValue().toPrettyString()));
			} else {
				attributes.addAll(values);
			}
		}
		return attributes;
	}

	private static void flatten(List<ToolCallAttribute> into, String name, JsonNode value, JsonNode described,
			JsonNode root, int depth) {
		if (into.size() > MAX_VALUES_OF_AN_ARGUMENT) {
			return;
		}
		if (depth < MAX_DEPTH && value.isObject() && !value.isEmpty()) {
			for (Map.Entry<String, JsonNode> property : value.properties()) {
				flatten(into, name + "." + property.getKey(), property.getValue(),
						propertyOf(described, root, property.getKey()), root, depth + 1);
			}
			return;
		}
		if (depth < MAX_DEPTH && value.isArray() && !value.isEmpty() && !ofPlainValues(value)) {
			final JsonNode items = resolved(described, root) != null ? resolved(described, root).get("items") : null;
			int position = 1;
			for (JsonNode item : value) {
				flatten(into, name + "[" + position++ + "]", item, items, root, depth + 1);
			}
			return;
		}
		into.add(new ToolCallAttribute(Kind.PARAMETER, name, descriptionOf(resolved(described, root)), textOf(value)));
	}

	private static boolean ofPlainValues(JsonNode list) {
		for (JsonNode item : list) {
			if (item.isContainer()) {
				return false;
			}
		}
		return true;
	}

	private static String textOf(JsonNode value) {
		if (value.isArray() && !value.isEmpty() && ofPlainValues(value)) {
			final List<String> items = new ArrayList<String>();
			value.forEach(item -> items.add(textOf(item)));
			// a value with a comma in it is told from two values
			return items.stream().anyMatch(x -> x.contains(",") || x.contains("\n")) ? value.toString()
					: String.join(", ", items);
		}
		return value.isString() ? value.stringValue() : value.isNull() ? "null" : value.toString();
	}

	private static JsonNode propertyOf(JsonNode described, JsonNode root, String name) {
		final JsonNode schema = resolved(described, root);
		final JsonNode properties = schema != null ? schema.get("properties") : null;
		return properties != null ? properties.get(name) : null;
	}

	/** The schema a reference inside the document names; itself when it is none. */
	private static JsonNode resolved(JsonNode schema, JsonNode root) {
		final JsonNode reference = schema != null ? schema.get("$ref") : null;
		if (reference == null || !reference.isString() || root == null || !reference.stringValue().startsWith("#/")) {
			return schema;
		}
		final JsonNode named = root.at(reference.stringValue().substring(1));
		return named.isMissingNode() ? schema : named;
	}

	private static String descriptionOf(JsonNode schema) {
		final JsonNode description = schema != null ? schema.get("description") : null;
		return description != null && description.isString() && !description.stringValue().isBlank()
				? description.stringValue().strip()
				: null;
	}

	private static JsonNode read(String json) {
		if (json == null || json.isBlank()) {
			return null;
		}
		try {
			return JSON.readTree(json);
		} catch (JacksonException notJson) {
			return null;
		}
	}
}
