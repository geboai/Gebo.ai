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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.xml.XMLConstants;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import ai.gebo.architecture.soapclients.model.SoapBindingStyle;
import ai.gebo.architecture.soapclients.model.SoapNode;
import ai.gebo.architecture.soapclients.model.SoapNodeKind;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapPart;
import ai.gebo.architecture.soapclients.model.SoapVersion;
import tools.jackson.databind.JsonNode;

/**
 * Writes the envelope of a call from the arguments of its tool, in the order and
 * with the names the schemas of the WSDL want. An argument is always a value: what
 * it holds is the text or the attribute of an element, and never becomes XML.
 */
final class SoapEnvelopeWriter {
	static final String WSA = "http://www.w3.org/2005/08/addressing";
	private static final String ANONYMOUS = WSA + "/anonymous";

	/** An envelope written, and the parts of it the security of the message needs. */
	record Envelope(Document document, SoapVersion version, Element header, Element body, List<Element> addressing) {
		String namespace() {
			return namespaceOf(version);
		}
	}

	private final Document document;
	private final SoapVersion version;
	private final Map<String, String> prefixes = new LinkedHashMap<>();
	private final List<String> missing = new ArrayList<>();
	private final Element envelope;

	private SoapEnvelopeWriter(Document document, SoapVersion version) {
		this.document = document;
		this.version = version;
		this.envelope = document.createElementNS(namespaceOf(version), "soap:Envelope");
		envelope.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:soap", namespaceOf(version));
		document.appendChild(envelope);
	}

	static String namespaceOf(SoapVersion version) {
		return version == SoapVersion.SOAP_12 ? SoapXml.SOAP_12_ENVELOPE : SoapXml.SOAP_11_ENVELOPE;
	}

	/**
	 * Writes the envelope of a call.
	 *
	 * @param address    where the call is sent: WS-Addressing says it
	 * @param addressing whether the header says the action, the address and the identifier
	 * @throws IllegalArgumentException saying what is missing or wrong in the arguments
	 */
	static Envelope write(SoapVersion version, SoapOperation operation, JsonNode given, String address,
			boolean addressing) throws Exception {
		final SoapEnvelopeWriter writer = new SoapEnvelopeWriter(SoapXml.newDocument(), version);
		return writer.write(operation, given, address, addressing);
	}

	private Envelope write(SoapOperation operation, JsonNode given, String address, boolean addressing) {
		final Element header = element(namespaceOf(version), "Header");
		final Element body = element(namespaceOf(version), "Body");
		envelope.appendChild(header);
		envelope.appendChild(body);
		final List<Element> addressingHeaders = new ArrayList<>();
		if (addressing) {
			addressingHeaders.addAll(addressing(header, operation, address));
		}
		Element rpc = null;
		if (operation.getStyle() == SoapBindingStyle.RPC) {
			final String namespace = operation.getRpcNamespace() != null && !operation.getRpcNamespace().isBlank()
					? operation.getRpcNamespace().trim()
					: null;
			rpc = element(namespace, operation.getOperationName());
			body.appendChild(rpc);
		}
		for (SoapPart part : operation.getInputParts() != null ? operation.getInputParts() : List.<SoapPart>of()) {
			final JsonNode value = part.getArgument() == null ? given : given.get(part.getArgument());
			final Element parent = Boolean.TRUE.equals(part.getHeader()) ? header : rpc != null ? rpc : body;
			final SoapNode node = part.getNode();
			if (part.getArgument() == null) {
				// the arguments are the children of the element of the part
				final Element element = element(node.getNamespace(), node.getName());
				parent.appendChild(element);
				content(element, node, value, "");
			} else {
				node(parent, node, value, part.getArgument(), true);
			}
		}
		if (!missing.isEmpty()) {
			throw new IllegalArgumentException(
					"these arguments are required and were not given: " + String.join(", ", missing));
		}
		if (!header.hasChildNodes()) {
			envelope.removeChild(header);
		}
		for (Map.Entry<String, String> prefix : prefixes.entrySet()) {
			envelope.setAttributeNS(XMLConstants.XMLNS_ATTRIBUTE_NS_URI, "xmlns:" + prefix.getValue(), prefix.getKey());
		}
		return new Envelope(document, version, header.getParentNode() != null ? header : null, body,
				addressingHeaders);
	}

	/** The WS-Addressing headers: the action, the address, the identifier of the message, where to answer. */
	private List<Element> addressing(Element header, SoapOperation operation, String address) {
		final String action = operation.getAddressingAction() != null && !operation.getAddressingAction().isBlank()
				? operation.getAddressingAction()
				: operation.getSoapAction() != null ? operation.getSoapAction() : "";
		final Element actionElement = element(WSA, "Action");
		actionElement.setTextContent(action);
		actionElement.setAttributeNS(namespaceOf(version), "soap:mustUnderstand",
				version == SoapVersion.SOAP_12 ? "true" : "1");
		final Element to = element(WSA, "To");
		to.setTextContent(address);
		final Element id = element(WSA, "MessageID");
		id.setTextContent("urn:uuid:" + UUID.randomUUID());
		final Element replyTo = element(WSA, "ReplyTo");
		final Element replyAddress = element(WSA, "Address");
		replyAddress.setTextContent(ANONYMOUS);
		replyTo.appendChild(replyAddress);
		final List<Element> all = List.of(actionElement, to, id, replyTo);
		all.forEach(header::appendChild);
		return all;
	}

	/** Writes a node from its argument: an element, once or for each value of a list, or an attribute. */
	private void node(Element parent, SoapNode node, JsonNode value, String path, boolean required) {
		final boolean absent = value == null || value.isMissingNode();
		if (absent || value.isNull() && !Boolean.TRUE.equals(node.getNillable())) {
			if (required && node.getMinOccurs() > 0 && node.getKind() != SoapNodeKind.TEXT) {
				missing.add(path);
			}
			return;
		}
		if (node.getKind() == SoapNodeKind.ATTRIBUTE) {
			final String text = text(node, value, path);
			if (node.getNamespace() != null) {
				parent.setAttributeNS(node.getNamespace(), prefixOf(node.getNamespace()) + ":" + node.getName(), text);
			} else {
				parent.setAttribute(node.getName(), text);
			}
			return;
		}
		if (node.getKind() == SoapNodeKind.TEXT) {
			parent.appendChild(document.createTextNode(text(node, value, path)));
			return;
		}
		if (node.repeated() && value.isArray()) {
			int i = 0;
			for (JsonNode item : value) {
				one(parent, node, item, path + "[" + i++ + "]");
			}
			if (i < node.getMinOccurs()) {
				throw new IllegalArgumentException(path + " has " + i + " values, it needs at least " + node.getMinOccurs());
			}
			return;
		}
		one(parent, node, value, path);
	}

	private void one(Element parent, SoapNode node, JsonNode value, String path) {
		final Element element = element(node.getNamespace(), node.getName());
		parent.appendChild(element);
		if (value == null || value.isNull()) {
			element.setAttributeNS(SoapXml.XSI, prefixOf(SoapXml.XSI) + ":nil", "true");
			return;
		}
		if (node.getType() != null) {
			element.setTextContent(text(node, value, path));
			return;
		}
		content(element, node, value, path);
	}

	/** Writes the attributes, the text and the children of an element from an object of arguments. */
	private void content(Element element, SoapNode node, JsonNode value, String path) {
		final List<SoapNode> children = node.getChildren() != null ? node.getChildren() : List.of();
		if (value == null || value.isMissingNode() || value.isNull()) {
			children.stream().filter(x -> x.getMinOccurs() > 0 && x.getKind() != SoapNodeKind.TEXT)
					.forEach(x -> missing.add(join(path, x.getArgument())));
			return;
		}
		if (!value.isObject()) {
			final SoapNode text = children.stream().filter(x -> x.getKind() == SoapNodeKind.TEXT).findFirst()
					.orElse(null);
			if (text == null) {
				throw new IllegalArgumentException(
						(path.isEmpty() ? "the arguments" : path) + " is an object of arguments, not a value");
			}
			element.appendChild(document.createTextNode(text(text, value, path)));
			return;
		}
		for (SoapNode child : children) {
			node(element, child, value.get(child.getArgument()), join(path, child.getArgument()), true);
		}
	}

	private static String join(String path, String name) {
		return path.isEmpty() ? name : path + "." + name;
	}

	/** The text of a value, as its type writes it. */
	private static String text(SoapNode node, JsonNode value, String path) {
		final String type = node.getType() != null ? node.getType() : "string";
		if (type.startsWith("list:") && value.isArray()) {
			final List<String> items = new ArrayList<>();
			for (JsonNode item : value) {
				items.add(scalar(type.substring(5), item, path));
			}
			return String.join(" ", items);
		}
		return scalar(type, value, path);
	}

	private static String scalar(String type, JsonNode value, String path) {
		if (value.isObject() || value.isArray()) {
			throw new IllegalArgumentException(path + " is a value, not " + (value.isArray() ? "a list" : "an object"));
		}
		if (value.isNumber()) {
			if (SoapSchemas.isInteger(type) && value.isFloatingPointNumber()) {
				if (value.decimalValue().stripTrailingZeros().scale() > 0) {
					throw new IllegalArgumentException(path + " is a whole number, not " + value);
				}
				return value.decimalValue().toBigInteger().toString();
			}
			return value.isFloatingPointNumber() ? value.decimalValue().toPlainString() : value.asString();
		}
		return value.asString();
	}

	private Element element(String namespace, String localName) {
		if (namespace == null || namespace.isEmpty()) {
			return document.createElementNS(null, localName);
		}
		return document.createElementNS(namespace, prefixOf(namespace) + ":" + localName);
	}

	/** The prefix of a namespace, declared on the envelope. */
	private String prefixOf(String namespace) {
		if (namespaceOf(version).equals(namespace)) {
			return "soap";
		}
		return prefixes.computeIfAbsent(namespace, x -> SoapXml.XSI.equals(x) ? "xsi"
				: WSA.equals(x) ? "wsa" : "ns" + (prefixes.size() + 1));
	}
}
