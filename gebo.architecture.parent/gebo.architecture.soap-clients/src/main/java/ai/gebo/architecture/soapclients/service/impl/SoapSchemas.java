/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.xml.XMLConstants;
import javax.xml.namespace.QName;

import org.apache.ws.commons.schema.XmlSchemaAll;
import org.apache.ws.commons.schema.XmlSchemaAnnotated;
import org.apache.ws.commons.schema.XmlSchemaAnnotationItem;
import org.apache.ws.commons.schema.XmlSchemaAny;
import org.apache.ws.commons.schema.XmlSchemaAttribute;
import org.apache.ws.commons.schema.XmlSchemaAttributeGroup;
import org.apache.ws.commons.schema.XmlSchemaAttributeGroupMember;
import org.apache.ws.commons.schema.XmlSchemaAttributeGroupRef;
import org.apache.ws.commons.schema.XmlSchemaAttributeOrGroupRef;
import org.apache.ws.commons.schema.XmlSchemaChoice;
import org.apache.ws.commons.schema.XmlSchemaCollection;
import org.apache.ws.commons.schema.XmlSchemaComplexContentExtension;
import org.apache.ws.commons.schema.XmlSchemaComplexContentRestriction;
import org.apache.ws.commons.schema.XmlSchemaComplexType;
import org.apache.ws.commons.schema.XmlSchemaContent;
import org.apache.ws.commons.schema.XmlSchemaDocumentation;
import org.apache.ws.commons.schema.XmlSchemaElement;
import org.apache.ws.commons.schema.XmlSchemaEnumerationFacet;
import org.apache.ws.commons.schema.XmlSchemaFacet;
import org.apache.ws.commons.schema.XmlSchemaGroupRef;
import org.apache.ws.commons.schema.XmlSchemaObject;
import org.apache.ws.commons.schema.XmlSchemaParticle;
import org.apache.ws.commons.schema.XmlSchemaSequence;
import org.apache.ws.commons.schema.XmlSchemaSimpleContentExtension;
import org.apache.ws.commons.schema.XmlSchemaSimpleContentRestriction;
import org.apache.ws.commons.schema.XmlSchemaSimpleType;
import org.apache.ws.commons.schema.XmlSchemaSimpleTypeList;
import org.apache.ws.commons.schema.XmlSchemaSimpleTypeRestriction;
import org.apache.ws.commons.schema.XmlSchemaSimpleTypeUnion;
import org.apache.ws.commons.schema.XmlSchemaType;
import org.apache.ws.commons.schema.XmlSchemaUse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import ai.gebo.architecture.soapclients.model.SoapNode;
import ai.gebo.architecture.soapclients.model.SoapNodeKind;
import ai.gebo.architecture.soapclients.model.SoapPart;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/**
 * The XML a message is written as, read from the schemas of a WSDL, and the JSON
 * Schema of the arguments of a tool, read from that XML.
 *
 * <p>
 * Each element, attribute and text of the message is a node, an argument going to
 * it. A type that contains itself is followed once: the element where it comes back
 * is left out, as is what is deeper than the installation reads. What the schema
 * leaves open ({@code xs:any}) is not an argument.
 * </p>
 */
final class SoapSchemas {
	private static final Logger LOGGER = LoggerFactory.getLogger(SoapSchemas.class);
	private static final String XSD = XMLConstants.W3C_XML_SCHEMA_NS_URI;
	private static final int MAX_DESCRIPTION = 300;
	/** What the names of the arguments can have, for every model provider. */
	private static final String NOT_IN_A_NAME = "[^A-Za-z0-9_.-]";
	private static final Set<String> INTEGERS = Set.of("integer", "int", "long", "short", "byte", "nonNegativeInteger",
			"nonPositiveInteger", "positiveInteger", "negativeInteger", "unsignedLong", "unsignedInt",
			"unsignedShort", "unsignedByte");
	private static final Set<String> NUMBERS = Set.of("decimal", "float", "double");

	private final XmlSchemaCollection schemas;
	private final int maxDepth;

	SoapSchemas(XmlSchemaCollection schemas, int maxDepth) {
		this.schemas = schemas;
		this.maxDepth = maxDepth;
	}

	// ------------------------------------------------------------- the XML of a message

	/** The node of a global element; null when the schemas do not declare it. */
	SoapNode element(QName name) {
		final XmlSchemaElement element = schemas.getElementByQName(name);
		if (element == null) {
			return null;
		}
		final SoapNode node = element(element, 0, new HashSet<>());
		if (node != null) {
			node.setMinOccurs(1);
			node.setMaxOccurs(1);
		}
		return node;
	}

	/** The node of an element of a given name and type, not qualified: a part of an RPC message. */
	SoapNode typed(String name, QName type) {
		final SoapNode node = new SoapNode();
		node.setName(name);
		node.setArgument(argumentName(name));
		if (type == null) {
			node.setType("string");
			return node;
		}
		fill(node, type, null, 0, new HashSet<>());
		return node;
	}

	private SoapNode element(XmlSchemaElement declared, int depth, Set<QName> followed) {
		final XmlSchemaElement element = declared.isRef() ? target(declared) : declared;
		if (element == null) {
			LOGGER.debug("The element " + declared.getRef().getTargetQName() + " is not declared: it is left out");
			return null;
		}
		// a global element is always qualified, a local one as its form says
		final QName wire = declared.isRef() || declared.isTopLevel() ? element.getQName() : declared.getWireName();
		final SoapNode node = new SoapNode();
		node.setName(wire.getLocalPart());
		node.setNamespace(wire.getNamespaceURI() == null || wire.getNamespaceURI().isEmpty() ? null
				: wire.getNamespaceURI());
		node.setArgument(argumentName(wire.getLocalPart()));
		node.setMinOccurs((int) Math.min(declared.getMinOccurs(), Integer.MAX_VALUE));
		node.setMaxOccurs(declared.getMaxOccurs() == Long.MAX_VALUE ? -1
				: (int) Math.min(declared.getMaxOccurs(), Integer.MAX_VALUE));
		node.setNillable(element.isNillable() ? Boolean.TRUE : null);
		node.setDescription(documentation(declared.isRef() ? element : declared));
		final QName typeName = element.getSchemaTypeName();
		final XmlSchemaType anonymous = typeName == null ? element.getSchemaType() : null;
		if (typeName != null && !XSD.equals(typeName.getNamespaceURI())) {
			if (!followed.add(typeName)) {
				LOGGER.debug("The type " + typeName + " contains itself: " + wire + " is left out where it comes back");
				return null;
			}
		}
		try {
			if (typeName == null && anonymous == null) {
				// no type: anything, written as text
				node.setType("string");
			} else {
				fill(node, typeName, anonymous, depth, followed);
			}
		} finally {
			if (typeName != null) {
				followed.remove(typeName);
			}
		}
		return node;
	}

	private XmlSchemaElement target(XmlSchemaElement reference) {
		final XmlSchemaElement found = reference.getRef().getTarget();
		return found != null ? found : schemas.getElementByQName(reference.getRef().getTargetQName());
	}

	/** Puts in a node what its type says: its text, or its attributes and its children. */
	private void fill(SoapNode node, QName typeName, XmlSchemaType given, int depth, Set<QName> followed) {
		if (typeName != null && XSD.equals(typeName.getNamespaceURI())) {
			node.setType("anyType".equals(typeName.getLocalPart()) ? "string" : typeName.getLocalPart());
			return;
		}
		final XmlSchemaType type = given != null ? given : schemas.getTypeByQName(typeName);
		if (type == null) {
			LOGGER.debug("The type " + typeName + " is not declared: " + node.getName() + " is written as text");
			node.setType("string");
			return;
		}
		if (node.getDescription() == null) {
			node.setDescription(documentation(type));
		}
		if (type instanceof XmlSchemaSimpleType simple) {
			simple(node, simple, new HashSet<>());
			return;
		}
		final List<SoapNode> children = new ArrayList<>();
		if (depth >= maxDepth) {
			LOGGER.debug("The arguments of " + node.getName() + " are deeper than " + maxDepth + ": they are left out");
		} else {
			complex(children, (XmlSchemaComplexType) type, depth + 1, followed, node);
		}
		if (node.getType() == null) {
			node.setChildren(unique(children));
		}
	}

	private void complex(List<SoapNode> children, XmlSchemaComplexType type, int depth, Set<QName> followed,
			SoapNode node) {
		final XmlSchemaContent content = type.getContentModel() != null ? type.getContentModel().getContent() : null;
		if (content instanceof XmlSchemaComplexContentExtension extension) {
			final QName base = extension.getBaseTypeName();
			if (base != null && !XSD.equals(base.getNamespaceURI())
					&& schemas.getTypeByQName(base) instanceof XmlSchemaComplexType inherited) {
				if (followed.add(base)) {
					try {
						complex(children, inherited, depth, followed, node);
					} finally {
						followed.remove(base);
					}
				}
			}
			particle(children, extension.getParticle(), false, depth, followed);
			attributes(children, extension.getAttributes());
		} else if (content instanceof XmlSchemaComplexContentRestriction restriction) {
			particle(children, restriction.getParticle(), false, depth, followed);
			attributes(children, restriction.getAttributes());
		} else if (content instanceof XmlSchemaSimpleContentExtension extension) {
			children.add(text(extension.getBaseTypeName(), null));
			attributes(children, extension.getAttributes());
		} else if (content instanceof XmlSchemaSimpleContentRestriction restriction) {
			children.add(text(restriction.getBaseTypeName(), restriction.getFacets()));
			attributes(children, restriction.getAttributes());
		} else {
			particle(children, type.getParticle(), false, depth, followed);
			attributes(children, type.getAttributes());
		}
		if (children.size() == 1 && children.get(0).getKind() == SoapNodeKind.TEXT) {
			// an element of simple content without attributes: its text is its value
			node.setType(children.get(0).getType());
			node.setEnumeration(children.get(0).getEnumeration());
		}
	}

	private void particle(List<SoapNode> children, XmlSchemaParticle particle, boolean optional, int depth,
			Set<QName> followed) {
		if (particle == null) {
			return;
		}
		final boolean leftOut = optional || particle.getMinOccurs() == 0;
		if (particle instanceof XmlSchemaElement element) {
			final SoapNode node = element(element, depth, followed);
			if (node != null) {
				if (leftOut) {
					node.setMinOccurs(0);
				}
				children.add(node);
			}
		} else if (particle instanceof XmlSchemaSequence sequence) {
			sequence.getItems().forEach(x -> member(children, x, leftOut, depth, followed));
		} else if (particle instanceof XmlSchemaAll all) {
			all.getItems().forEach(x -> member(children, x, leftOut, depth, followed));
		} else if (particle instanceof XmlSchemaChoice choice) {
			// one of them: none is required
			choice.getItems().forEach(x -> member(children, x, true, depth, followed));
		} else if (particle instanceof XmlSchemaGroupRef group) {
			final XmlSchemaParticle content = group.getParticle() != null ? group.getParticle()
					: schemas.getGroupByQName(group.getRefName()) != null
							? schemas.getGroupByQName(group.getRefName()).getParticle()
							: null;
			particle(children, content, leftOut, depth, followed);
		} else if (particle instanceof XmlSchemaAny) {
			LOGGER.debug("An xs:any is not an argument");
		}
	}

	private void member(List<SoapNode> children, Object member, boolean optional, int depth, Set<QName> followed) {
		if (member instanceof XmlSchemaParticle particle) {
			particle(children, particle, optional, depth, followed);
		}
	}

	private void attributes(List<SoapNode> children, List<? extends XmlSchemaObject> attributes) {
		if (attributes == null) {
			return;
		}
		for (XmlSchemaObject declared : attributes) {
			if (declared instanceof XmlSchemaAttribute attribute) {
				attribute(children, attribute);
			} else if (declared instanceof XmlSchemaAttributeGroupRef group) {
				XmlSchemaAttributeGroup found = group.getRef().getTarget();
				if (found == null && group.getTargetQName() != null) {
					found = schemas.getAttributeGroupByQName(group.getTargetQName());
				}
				if (found != null) {
					final List<XmlSchemaObject> members = new ArrayList<>();
					for (XmlSchemaAttributeGroupMember member : found.getAttributes()) {
						if (member instanceof XmlSchemaObject object) {
							members.add(object);
						}
					}
					attributes(children, members);
				}
			}
		}
	}

	private void attribute(List<SoapNode> children, XmlSchemaAttribute declared) {
		XmlSchemaAttribute attribute = declared;
		if (declared.isRef()) {
			attribute = declared.getRef().getTarget() != null ? declared.getRef().getTarget()
					: schemas.getAttributeByQName(declared.getRef().getTargetQName());
			if (attribute == null) {
				return;
			}
		}
		if (declared.getUse() == XmlSchemaUse.PROHIBITED) {
			return;
		}
		final QName wire = declared.isRef() ? attribute.getQName() : declared.getWireName();
		final SoapNode node = new SoapNode();
		node.setKind(SoapNodeKind.ATTRIBUTE);
		node.setName(wire.getLocalPart());
		node.setNamespace(wire.getNamespaceURI() == null || wire.getNamespaceURI().isEmpty() ? null
				: wire.getNamespaceURI());
		node.setArgument(argumentName(wire.getLocalPart()));
		node.setMinOccurs(declared.getUse() == XmlSchemaUse.REQUIRED ? 1 : 0);
		node.setDescription(documentation(declared));
		final QName typeName = attribute.getSchemaTypeName();
		if (typeName != null && XSD.equals(typeName.getNamespaceURI())) {
			node.setType(typeName.getLocalPart());
		} else {
			final XmlSchemaType type = typeName != null ? schemas.getTypeByQName(typeName) : attribute.getSchemaType();
			node.setType("string");
			if (type instanceof XmlSchemaSimpleType simple) {
				simple(node, simple, new HashSet<>());
			}
		}
		children.add(node);
	}

	/** The text of an element of simple content. */
	private SoapNode text(QName base, List<XmlSchemaFacet> facets) {
		final SoapNode node = new SoapNode();
		node.setKind(SoapNodeKind.TEXT);
		node.setName("value");
		node.setArgument("value");
		node.setType("string");
		if (base != null && XSD.equals(base.getNamespaceURI())) {
			node.setType(base.getLocalPart());
		} else if (base != null) {
			final XmlSchemaType type = schemas.getTypeByQName(base);
			if (type instanceof XmlSchemaSimpleType simple) {
				simple(node, simple, new HashSet<>());
			} else if (type instanceof XmlSchemaComplexType complex && complex.getContentModel() != null
					&& complex.getContentModel().getContent() instanceof XmlSchemaSimpleContentExtension extension) {
				return text(extension.getBaseTypeName(), facets);
			}
		}
		final List<String> values = enumeration(facets);
		if (!values.isEmpty()) {
			node.setEnumeration(values);
		}
		return node;
	}

	/** The built-in type a simple type is of, and the values it lists. */
	private void simple(SoapNode node, XmlSchemaSimpleType type, Set<QName> followed) {
		if (type.getQName() != null && XSD.equals(type.getQName().getNamespaceURI())) {
			node.setType(type.getQName().getLocalPart());
			return;
		}
		if (type.getQName() != null && !followed.add(type.getQName())) {
			node.setType("string");
			return;
		}
		if (type.getContent() instanceof XmlSchemaSimpleTypeRestriction restriction) {
			final List<String> values = enumeration(restriction.getFacets());
			if (!values.isEmpty() && node.getEnumeration() == null) {
				node.setEnumeration(values);
			}
			final QName base = restriction.getBaseTypeName();
			if (base != null && XSD.equals(base.getNamespaceURI())) {
				node.setType(base.getLocalPart());
			} else {
				final XmlSchemaType baseType = base != null ? schemas.getTypeByQName(base) : restriction.getBaseType();
				if (baseType instanceof XmlSchemaSimpleType simple) {
					simple(node, simple, followed);
				} else {
					node.setType("string");
				}
			}
		} else if (type.getContent() instanceof XmlSchemaSimpleTypeList list) {
			// a list of values separated by spaces, written from a list
			final SoapNode item = new SoapNode();
			final QName itemName = list.getItemTypeName();
			if (itemName != null && XSD.equals(itemName.getNamespaceURI())) {
				item.setType(itemName.getLocalPart());
			} else if ((itemName != null ? schemas.getTypeByQName(itemName)
					: list.getItemType()) instanceof XmlSchemaSimpleType simple) {
				simple(item, simple, followed);
			} else {
				item.setType("string");
			}
			node.setType("list:" + item.getType());
			node.setEnumeration(item.getEnumeration());
		} else if (type.getContent() instanceof XmlSchemaSimpleTypeUnion) {
			node.setType("string");
		} else {
			node.setType("string");
		}
	}

	private static List<String> enumeration(List<XmlSchemaFacet> facets) {
		final List<String> values = new ArrayList<>();
		if (facets != null) {
			for (XmlSchemaFacet facet : facets) {
				if (facet instanceof XmlSchemaEnumerationFacet && facet.getValue() != null) {
					values.add(facet.getValue().toString());
				}
			}
		}
		return values;
	}

	/** What the schema says of an item, in a line. */
	private static String documentation(XmlSchemaAnnotated annotated) {
		if (annotated == null || annotated.getAnnotation() == null) {
			return null;
		}
		final StringBuilder text = new StringBuilder();
		for (XmlSchemaAnnotationItem item : annotated.getAnnotation().getItems()) {
			if (item instanceof XmlSchemaDocumentation documentation && documentation.getMarkup() != null) {
				final NodeList markup = documentation.getMarkup();
				for (int i = 0; i < markup.getLength(); i++) {
					final Node node = markup.item(i);
					if (node.getTextContent() != null) {
						text.append(node.getTextContent()).append(' ');
					}
				}
			}
		}
		final String plain = text.toString().replaceAll("\\s+", " ").strip();
		if (plain.isEmpty()) {
			return null;
		}
		return plain.length() > MAX_DESCRIPTION ? plain.substring(0, MAX_DESCRIPTION - 1) + "…" : plain;
	}

	/** Two children of an element cannot have the same argument: the attribute, then the later ones, are renamed. */
	private static List<SoapNode> unique(List<SoapNode> children) {
		final Set<String> taken = new HashSet<>();
		children.stream().filter(x -> x.getKind() == SoapNodeKind.ELEMENT).map(SoapNode::getArgument)
				.forEach(taken::add);
		final Set<String> used = new LinkedHashSet<>();
		for (SoapNode child : children) {
			String name = child.getArgument();
			if (child.getKind() != SoapNodeKind.ELEMENT && taken.contains(name)) {
				name = (child.getKind() == SoapNodeKind.ATTRIBUTE ? "attr_" : "text_") + name;
			}
			String candidate = name;
			for (int i = 2; !used.add(candidate); i++) {
				candidate = name + "_" + i;
			}
			child.setArgument(candidate);
		}
		return children;
	}

	static String argumentName(String xmlName) {
		final String plain = xmlName.replaceAll(NOT_IN_A_NAME, "_");
		return plain.length() > 64 ? plain.substring(0, 64) : plain;
	}

	// ------------------------------------------------------------- the JSON Schema of the arguments

	/**
	 * The JSON Schema of the arguments of an operation: the children of the element of
	 * its only part in the body, or an argument for each part.
	 */
	static String inputSchema(List<SoapPart> parts) {
		final JsonNodeFactory json = JsonNodeFactory.instance;
		final ObjectNode schema = json.objectNode();
		schema.put("type", "object");
		final ObjectNode properties = schema.putObject("properties");
		final ArrayNode required = json.arrayNode();
		for (SoapPart part : parts) {
			if (part.getArgument() == null) {
				final ObjectNode unwrapped = schemaOf(part.getNode());
				if (unwrapped.has("properties")) {
					properties.setAll((ObjectNode) unwrapped.get("properties"));
				}
				if (unwrapped.has("required")) {
					required.addAll((ArrayNode) unwrapped.get("required"));
				}
			} else {
				properties.set(part.getArgument(), schemaOf(part.getNode()));
				required.add(part.getArgument());
			}
		}
		if (!required.isEmpty()) {
			schema.set("required", required);
		}
		return schema.toString();
	}

	private static ObjectNode schemaOf(SoapNode node) {
		final ObjectNode one = node.getType() != null ? valueSchema(node.getType(), node.getEnumeration())
				: objectSchema(node);
		if (node.getDescription() != null) {
			one.put("description", node.getDescription());
		}
		if (!node.repeated()) {
			return one;
		}
		final ObjectNode many = JsonNodeFactory.instance.objectNode();
		many.put("type", "array");
		many.set("items", one);
		if (node.getMinOccurs() > 1) {
			many.put("minItems", node.getMinOccurs());
		}
		if (node.getMaxOccurs() > 1) {
			many.put("maxItems", node.getMaxOccurs());
		}
		return many;
	}

	private static ObjectNode objectSchema(SoapNode node) {
		final ObjectNode schema = JsonNodeFactory.instance.objectNode();
		schema.put("type", "object");
		final ObjectNode properties = schema.putObject("properties");
		final ArrayNode required = JsonNodeFactory.instance.arrayNode();
		for (SoapNode child : node.getChildren() != null ? node.getChildren() : List.<SoapNode>of()) {
			properties.set(child.getArgument(), schemaOf(child));
			if (child.getMinOccurs() > 0) {
				required.add(child.getArgument());
			}
		}
		if (!required.isEmpty()) {
			schema.set("required", required);
		}
		return schema;
	}

	private static ObjectNode valueSchema(String type, List<String> enumeration) {
		final ObjectNode schema = JsonNodeFactory.instance.objectNode();
		if (type.startsWith("list:")) {
			schema.put("type", "array");
			schema.set("items", valueSchema(type.substring(5), enumeration));
			return schema;
		}
		if ("boolean".equals(type)) {
			schema.put("type", "boolean");
		} else if (INTEGERS.contains(type)) {
			schema.put("type", "integer");
		} else if (NUMBERS.contains(type)) {
			schema.put("type", "number");
		} else {
			schema.put("type", "string");
			switch (type) {
			case "date" -> schema.put("format", "date");
			case "dateTime" -> schema.put("format", "date-time");
			case "time" -> schema.put("format", "time");
			case "base64Binary" -> schema.put("description", "base64");
			default -> {
				// a text
			}
			}
		}
		if (enumeration != null && !enumeration.isEmpty()) {
			final ArrayNode values = schema.putArray("enum");
			for (String value : enumeration) {
				if ("integer".equals(schema.path("type").asString()) && value.matches("-?\\d+")) {
					values.add(Long.parseLong(value));
				} else if ("number".equals(schema.path("type").asString()) && value.matches("-?\\d+(\\.\\d+)?")) {
					values.add(Double.parseDouble(value));
				} else if ("boolean".equals(schema.path("type").asString())) {
					values.add(Boolean.parseBoolean(value));
				} else {
					values.add(value);
				}
			}
			if (!"string".equals(schema.path("type").asString())) {
				// a schema of a number with its values as text is refused by some providers
				schema.remove("enum");
			}
		}
		return schema;
	}

	/** Whether a built-in type is written as a whole number. */
	static boolean isInteger(String type) {
		return type != null && INTEGERS.contains(type);
	}
}
