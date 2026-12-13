/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

/**
 * The reading and the writing of XML for the SOAP web services. What is read comes
 * from outside: a document with a DOCTYPE is refused, so that no entity of it is
 * expanded and no external file or address is read through it.
 */
final class SoapXml {

	static final String SOAP_11_ENVELOPE = "http://schemas.xmlsoap.org/soap/envelope/";
	static final String SOAP_12_ENVELOPE = "http://www.w3.org/2003/05/soap-envelope";
	static final String XSI = XMLConstants.W3C_XML_SCHEMA_INSTANCE_NS_URI;

	private SoapXml() {
	}

	/** Reads a document, refusing the ones with a DOCTYPE. */
	static Document parse(byte[] content) throws Exception {
		return builder().parse(new ByteArrayInputStream(content));
	}

	/** A new, empty document. */
	static Document newDocument() throws Exception {
		return builder().newDocument();
	}

	private static DocumentBuilder builder() throws Exception {
		// the JDK's own parser, not the one an application library may register: the
		// hardening below is honoured by it, while another one (Xerces) refuses it
		final DocumentBuilderFactory factory = DocumentBuilderFactory.newDefaultInstance();
		factory.setNamespaceAware(true);
		factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
		factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
		factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
		factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
		factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
		factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
		factory.setXIncludeAware(false);
		factory.setExpandEntityReferences(false);
		return factory.newDocumentBuilder();
	}

	/** Writes a document as it is, in UTF-8: nothing is added, a signature in it stays valid. */
	static byte[] write(Document document) throws Exception {
		final TransformerFactory factory = TransformerFactory.newDefaultInstance();
		factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
		factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
		final Transformer transformer = factory.newTransformer();
		transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
		transformer.setOutputProperty(OutputKeys.INDENT, "no");
		final ByteArrayOutputStream out = new ByteArrayOutputStream();
		transformer.transform(new DOMSource(document), new StreamResult(out));
		return out.toByteArray();
	}

	/** The child elements of an element. */
	static List<Element> children(Element parent) {
		final List<Element> found = new ArrayList<>();
		for (Node child = parent.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child instanceof Element element) {
				found.add(element);
			}
		}
		return found;
	}

	/** The child elements of an element with a namespace and a local name. */
	static List<Element> children(Element parent, String namespace, String localName) {
		return children(parent).stream()
				.filter(x -> localName.equals(x.getLocalName()) && namespace.equals(x.getNamespaceURI())).toList();
	}

	static Element child(Element parent, String namespace, String localName) {
		final List<Element> found = children(parent, namespace, localName);
		return found.isEmpty() ? null : found.get(0);
	}

	/** An attribute, null when it is not there. */
	static String attribute(Element element, String name) {
		return element.hasAttribute(name) ? element.getAttribute(name) : null;
	}

	/**
	 * Writes the XML of an element for a person, or a model, to read it: the names
	 * without their namespaces, one element a line, the text of an element on its line.
	 */
	static String readable(List<Element> elements) {
		final StringBuilder out = new StringBuilder();
		for (Element element : elements) {
			readable(element, 0, out);
		}
		return out.toString().stripTrailing();
	}

	private static void readable(Element element, int depth, StringBuilder out) {
		final String name = localName(element);
		out.append("  ".repeat(depth)).append('<').append(name);
		final NamedNodeMap attributes = element.getAttributes();
		for (int i = 0; i < attributes.getLength(); i++) {
			final Attr attribute = (Attr) attributes.item(i);
			if (XMLConstants.XMLNS_ATTRIBUTE_NS_URI.equals(attribute.getNamespaceURI())
					|| XSI.equals(attribute.getNamespaceURI()) && !"nil".equals(attribute.getLocalName())) {
				continue;
			}
			out.append(' ').append(attribute.getLocalName() != null ? attribute.getLocalName() : attribute.getName())
					.append("=\"").append(escape(attribute.getValue()).replace("\"", "&quot;")).append('"');
		}
		final List<Element> children = children(element);
		if (children.isEmpty()) {
			final String text = element.getTextContent() != null ? element.getTextContent().strip() : "";
			if (text.isEmpty()) {
				out.append("/>\n");
			} else {
				out.append('>').append(escape(text)).append("</").append(name).append(">\n");
			}
			return;
		}
		out.append(">\n");
		for (Node child = element.getFirstChild(); child != null; child = child.getNextSibling()) {
			if (child instanceof Element inner) {
				readable(inner, depth + 1, out);
			} else if (child.getNodeType() == Node.TEXT_NODE || child.getNodeType() == Node.CDATA_SECTION_NODE) {
				final String text = child.getNodeValue().strip();
				if (!text.isEmpty()) {
					out.append("  ".repeat(depth + 1)).append(escape(text)).append('\n');
				}
			}
		}
		out.append("  ".repeat(depth)).append("</").append(name).append(">\n");
	}

	private static String localName(Element element) {
		return element.getLocalName() != null ? element.getLocalName() : element.getTagName();
	}

	private static String escape(String text) {
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}
