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
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.xml.XMLConstants;
import javax.xml.namespace.QName;

import org.apache.ws.commons.schema.XmlSchemaCollection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import ai.gebo.architecture.soapclients.model.SoapBindingStyle;
import ai.gebo.architecture.soapclients.model.SoapDescribedPort;
import ai.gebo.architecture.soapclients.model.SoapNode;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapPart;
import ai.gebo.architecture.soapclients.model.SoapVersion;
import ai.gebo.architecture.soapclients.service.SoapDescriptionException;

/**
 * Reads a WSDL 1.1: its SOAP ports, the operations of their bindings, and, from its
 * XML schemas, the XML each operation is called with and the arguments of its tool.
 *
 * <p>
 * The documents it imports - other WSDLs, XML schemas - are read through a fetcher,
 * which says where they can be read from: a WSDL given as a document imports
 * nothing. A document with a DOCTYPE is refused.
 * </p>
 */
final class WsdlReader {
	private static final Logger LOGGER = LoggerFactory.getLogger(WsdlReader.class);

	static final String WSDL = "http://schemas.xmlsoap.org/wsdl/";
	private static final String WSDL_20 = "http://www.w3.org/ns/wsdl";
	static final String SOAP_11 = "http://schemas.xmlsoap.org/wsdl/soap/";
	static final String SOAP_12 = "http://schemas.xmlsoap.org/wsdl/soap12/";
	private static final String HTTP_TRANSPORT = "http://schemas.xmlsoap.org/soap/http";
	private static final String XSD = XMLConstants.W3C_XML_SCHEMA_NS_URI;
	private static final List<String> ADDRESSING_METADATA = List.of("http://www.w3.org/2007/05/addressing/metadata",
			"http://www.w3.org/2006/05/addressing/wsdl", "http://www.w3.org/2006/02/addressing/wsdl");
	/** The longest name of a tool without the prefix of its service: 16 characters leave the 48. */
	static final int MAX_NAME = 48;
	private static final int MAX_DESCRIPTION = 1000;

	/** Reads a document a WSDL imports. */
	@FunctionalInterface
	interface Fetcher {
		byte[] fetch(URI location) throws SoapDescriptionException;
	}

	private record Definitions(Element root, URI base) {
	}

	private record Part(String name, QName element, QName type) {
	}

	private record PortOperation(String name, QName input, String action, String documentation) {
	}

	private record Header(QName message, String part) {
	}

	private record BindingOperation(String name, String soapAction, String style, String use, List<String> bodyParts,
			String bodyNamespace, List<Header> headers) {
	}

	private record Binding(QName name, QName portType, SoapVersion version, String style, boolean http,
			List<BindingOperation> operations, Element element) {
	}

	private final Fetcher fetcher;
	private final int maxDocuments;
	private final int maxDepth;
	private int documents = 0;

	private final List<Definitions> definitions = new ArrayList<>();
	private final Map<QName, List<Part>> messages = new LinkedHashMap<>();
	private final Map<QName, Map<String, PortOperation>> portTypes = new LinkedHashMap<>();
	private final Map<QName, Binding> bindings = new LinkedHashMap<>();

	private WsdlReader(Fetcher fetcher, int maxDocuments, int maxDepth) {
		this.fetcher = fetcher;
		this.maxDocuments = maxDocuments;
		this.maxDepth = maxDepth;
	}

	/**
	 * Reads a WSDL.
	 *
	 * @param wsdl the WSDL
	 * @param from where it was read; null when it was given as a document
	 */
	static SoapDescription read(byte[] wsdl, URI from, Fetcher fetcher, int maxDocuments, int maxDepth)
			throws SoapDescriptionException {
		return new WsdlReader(fetcher, maxDocuments, maxDepth).read(wsdl, from);
	}

	private SoapDescription read(byte[] wsdl, URI from) throws SoapDescriptionException {
		final Element root = parse(wsdl, from).getDocumentElement();
		if (WSDL_20.equals(root.getNamespaceURI())) {
			throw new SoapDescriptionException(
					"It is a WSDL 2.0: only WSDL 1.1 is read. Most services give their WSDL 1.1 as well");
		}
		if (!WSDL.equals(root.getNamespaceURI()) || !"definitions".equals(root.getLocalName())) {
			throw new SoapDescriptionException("It is not a WSDL: its root is "
					+ (root.getLocalName() != null ? root.getLocalName() : root.getTagName()) + ", not definitions");
		}
		final XmlSchemaCollection schemas = new XmlSchemaCollection();
		schemas.setSchemaResolver((namespace, location, base) -> {
			try {
				final URI at = resolve(base != null && !base.startsWith("urn:gebo:") ? URI.create(base) : null,
						location);
				final byte[] content = fetch(at);
				final InputSource source = new InputSource(new ByteArrayInputStream(content));
				source.setSystemId(at.toString());
				return source;
			} catch (SoapDescriptionException refused) {
				throw new SchemaNotRead(refused);
			}
		});
		collect(root, from);
		int index = 0;
		try {
			for (Definitions read : definitions) {
				final Element types = SoapXml.child(read.root(), WSDL, "types");
				for (Element schema : types != null ? SoapXml.children(types, XSD, "schema") : List.<Element>of()) {
					index++;
					final String systemId = read.base() != null ? read.base() + "#schema" + index
							: "urn:gebo:wsdl:schema" + index;
					schemas.read(schema, systemId);
				}
			}
		} catch (SchemaNotRead refused) {
			throw refused.reason;
		} catch (RuntimeException unreadable) {
			throw new SoapDescriptionException("Its XML schemas cannot be read: " + why(unreadable), unreadable);
		}
		for (Definitions read : definitions) {
			messages(read.root());
			portTypes(read.root());
			bindings(read.root());
		}
		final SoapSchemas schemaReader = new SoapSchemas(schemas, maxDepth);
		final Map<String, List<SoapOperation>> operations = new LinkedHashMap<>();
		final List<String> usernameToken = new ArrayList<>();
		final List<String> x509Token = new ArrayList<>();
		final List<String> clientCertificate = new ArrayList<>();
		for (Binding binding : bindings.values()) {
			if (binding.version() == null) {
				continue;
			}
			operations.put(binding.name().getLocalPart(), operations(binding, schemaReader));
			final Set<String> policy = policyOf(binding);
			if (policy.contains("UsernameToken")) {
				usernameToken.add(binding.name().getLocalPart());
			}
			if (policy.contains("X509Token")) {
				x509Token.add(binding.name().getLocalPart());
			}
			if (policy.contains("RequireClientCertificate")) {
				clientCertificate.add(binding.name().getLocalPart());
			}
		}
		final List<SoapDescribedPort> ports = ports(from);
		final Element service = definitions.stream().flatMap(x -> SoapXml.children(x.root(), WSDL, "service").stream())
				.findFirst().orElse(null);
		final String title = service != null && !service.getAttribute("name").isBlank() ? service.getAttribute("name")
				: !root.getAttribute("name").isBlank() ? root.getAttribute("name") : null;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("WSDL " + (from != null ? from : "given as a document") + ": " + documents
					+ " document(s) imported, " + ports.size() + " SOAP port(s), "
					+ operations.values().stream().mapToInt(List::size).sum() + " operation(s)");
		}
		return new SoapDescription(title, SoapXml.attribute(root, "targetNamespace"), ports, operations, usernameToken,
				x509Token, clientCertificate);
	}

	/** The reason an import of a schema was not read, through the reader of the schemas. */
	private static final class SchemaNotRead extends RuntimeException {
		private static final long serialVersionUID = 1L;
		private final transient SoapDescriptionException reason;

		SchemaNotRead(SoapDescriptionException reason) {
			super(reason.getMessage(), reason);
			this.reason = reason;
		}
	}

	// ------------------------------------------------------------- the documents

	private Document parse(byte[] content, URI from) throws SoapDescriptionException {
		if (hasDoctype(content)) {
			throw new SoapDescriptionException((from != null ? from + " has" : "It has")
					+ " a DOCTYPE, which is not read: a WSDL or an XML schema needs none");
		}
		try {
			return SoapXml.parse(content);
		} catch (Exception unreadable) {
			throw new SoapDescriptionException(
					(from != null ? from + " is" : "It is") + " not well-formed XML: " + why(unreadable), unreadable);
		}
	}

	private static boolean hasDoctype(byte[] content) {
		return new String(content, StandardCharsets.ISO_8859_1).toUpperCase(Locale.ROOT).contains("<!DOCTYPE");
	}

	private byte[] fetch(URI location) throws SoapDescriptionException {
		if (++documents > maxDocuments) {
			throw new SoapDescriptionException(
					"It imports more than the " + maxDocuments + " documents this installation reads");
		}
		final byte[] content = fetcher.fetch(location);
		// read once by the hardened parser, whatever its encoding: an imported schema is then
		// parsed by XmlSchema's own parser, which is given nothing with a DOCTYPE
		parse(content, location);
		return content;
	}

	private static URI resolve(URI base, String location) throws SoapDescriptionException {
		final URI given;
		try {
			given = URI.create(location.trim());
		} catch (IllegalArgumentException wrong) {
			throw new SoapDescriptionException("It imports " + location + ", which is not an address");
		}
		if (given.isAbsolute()) {
			return given;
		}
		if (base == null) {
			throw new SoapDescriptionException("It imports " + location
					+ ", which can be read only next to the WSDL: give the address of the WSDL instead of the document");
		}
		return base.resolve(given);
	}

	/** The WSDL and the WSDLs it imports, each once. */
	private void collect(Element root, URI from) throws SoapDescriptionException {
		final Deque<Definitions> pending = new ArrayDeque<>();
		final Set<String> read = new HashSet<>();
		pending.add(new Definitions(root, from));
		if (from != null) {
			read.add(from.toString());
		}
		while (!pending.isEmpty()) {
			final Definitions next = pending.poll();
			definitions.add(next);
			for (Element imported : SoapXml.children(next.root(), WSDL, "import")) {
				final String location = SoapXml.attribute(imported, "location");
				if (location == null || location.isBlank()) {
					continue;
				}
				final URI at = resolve(next.base(), location);
				if (!read.add(at.toString())) {
					continue;
				}
				final Element importedRoot = parse(fetch(at), at).getDocumentElement();
				if (WSDL.equals(importedRoot.getNamespaceURI())) {
					pending.add(new Definitions(importedRoot, at));
				} else if (XSD.equals(importedRoot.getNamespaceURI())) {
					// a schema imported as a WSDL: read as the schemas of its types
					final Document holder = importedRoot.getOwnerDocument();
					final Element definitionsElement = holder.createElementNS(WSDL, "definitions");
					final Element types = holder.createElementNS(WSDL, "types");
					holder.replaceChild(definitionsElement, importedRoot);
					definitionsElement.appendChild(types);
					types.appendChild(importedRoot);
					definitions.add(new Definitions(definitionsElement, at));
				}
			}
		}
	}

	// ------------------------------------------------------------- messages, port types, bindings

	private void messages(Element root) {
		final String namespace = root.getAttribute("targetNamespace");
		for (Element message : SoapXml.children(root, WSDL, "message")) {
			final List<Part> parts = new ArrayList<>();
			for (Element part : SoapXml.children(message, WSDL, "part")) {
				parts.add(new Part(part.getAttribute("name"), qname(part, SoapXml.attribute(part, "element")),
						qname(part, SoapXml.attribute(part, "type"))));
			}
			messages.put(new QName(namespace, message.getAttribute("name")), parts);
		}
	}

	private void portTypes(Element root) {
		final String namespace = root.getAttribute("targetNamespace");
		for (Element portType : SoapXml.children(root, WSDL, "portType")) {
			final Map<String, PortOperation> operations = new LinkedHashMap<>();
			for (Element operation : SoapXml.children(portType, WSDL, "operation")) {
				final Element input = SoapXml.child(operation, WSDL, "input");
				String action = null;
				if (input != null) {
					for (String metadata : ADDRESSING_METADATA) {
						if (input.hasAttributeNS(metadata, "Action")) {
							action = input.getAttributeNS(metadata, "Action");
						}
					}
				}
				operations.putIfAbsent(operation.getAttribute("name"),
						new PortOperation(operation.getAttribute("name"),
								input != null ? qname(input, SoapXml.attribute(input, "message")) : null, action,
								documentation(operation)));
			}
			portTypes.put(new QName(namespace, portType.getAttribute("name")), operations);
		}
	}

	private void bindings(Element root) {
		final String namespace = root.getAttribute("targetNamespace");
		for (Element binding : SoapXml.children(root, WSDL, "binding")) {
			Element soap = SoapXml.child(binding, SOAP_11, "binding");
			SoapVersion version = soap != null ? SoapVersion.SOAP_11 : null;
			if (soap == null) {
				soap = SoapXml.child(binding, SOAP_12, "binding");
				version = soap != null ? SoapVersion.SOAP_12 : null;
			}
			final String soapNs = version == SoapVersion.SOAP_12 ? SOAP_12 : SOAP_11;
			final List<BindingOperation> operations = new ArrayList<>();
			for (Element operation : SoapXml.children(binding, WSDL, "operation")) {
				final Element soapOperation = SoapXml.child(operation, soapNs, "operation");
				final Element input = SoapXml.child(operation, WSDL, "input");
				final Element body = input != null ? SoapXml.child(input, soapNs, "body") : null;
				final List<Header> headers = new ArrayList<>();
				if (input != null) {
					for (Element header : SoapXml.children(input, soapNs, "header")) {
						headers.add(new Header(qname(header, SoapXml.attribute(header, "message")),
								header.getAttribute("part")));
					}
				}
				final String parts = body != null ? SoapXml.attribute(body, "parts") : null;
				operations.add(new BindingOperation(operation.getAttribute("name"),
						soapOperation != null ? SoapXml.attribute(soapOperation, "soapAction") : null,
						soapOperation != null ? SoapXml.attribute(soapOperation, "style") : null,
						body != null ? SoapXml.attribute(body, "use") : null,
						parts != null ? Arrays.stream(parts.trim().split("\\s+")).filter(x -> !x.isEmpty()).toList()
								: null,
						body != null ? SoapXml.attribute(body, "namespace") : null, headers));
			}
			final String transport = soap != null ? SoapXml.attribute(soap, "transport") : null;
			bindings.put(new QName(namespace, binding.getAttribute("name")),
					new Binding(new QName(namespace, binding.getAttribute("name")),
							qname(binding, SoapXml.attribute(binding, "type")), version,
							soap != null ? SoapXml.attribute(soap, "style") : null,
							transport == null || HTTP_TRANSPORT.equals(transport.trim()), operations, binding));
		}
	}

	private List<SoapDescribedPort> ports(URI from) {
		final List<SoapDescribedPort> ports = new ArrayList<>();
		for (Definitions read : definitions) {
			for (Element service : SoapXml.children(read.root(), WSDL, "service")) {
				for (Element port : SoapXml.children(service, WSDL, "port")) {
					final Binding binding = bindings.get(qname(port, SoapXml.attribute(port, "binding")));
					if (binding == null || binding.version() == null || !binding.http()) {
						LOGGER.debug("The port " + port.getAttribute("name") + " is not a SOAP port over HTTP");
						continue;
					}
					final Element address = SoapXml.child(port,
							binding.version() == SoapVersion.SOAP_12 ? SOAP_12 : SOAP_11, "address");
					final SoapDescribedPort described = new SoapDescribedPort();
					described.setServiceName(service.getAttribute("name"));
					described.setPortName(port.getAttribute("name"));
					described.setBindingName(binding.name().getLocalPart());
					described.setSoapVersion(binding.version());
					described.setAddress(addressOf(address != null ? SoapXml.attribute(address, "location") : null,
							from));
					final Set<String> policy = policyOf(binding);
					described.setAddressing(
							policy.contains("UsingAddressing") || policy.contains("Addressing") ? Boolean.TRUE : null);
					ports.add(described);
				}
			}
		}
		return ports;
	}

	private static String addressOf(String location, URI from) {
		if (location == null || location.isBlank()) {
			return null;
		}
		try {
			final URI given = URI.create(location.trim());
			return given.isAbsolute() || from == null ? given.toString() : from.resolve(given).toString();
		} catch (IllegalArgumentException wrong) {
			return location.trim();
		}
	}

	// ------------------------------------------------------------- the operations of a binding

	private List<SoapOperation> operations(Binding binding, SoapSchemas schemas) {
		final List<SoapOperation> found = new ArrayList<>();
		final Map<String, PortOperation> declared = portTypes.getOrDefault(binding.portType(), Map.of());
		final Set<String> names = new HashSet<>();
		final Set<String> keys = new HashSet<>();
		for (BindingOperation bound : binding.operations()) {
			if (!keys.add(bound.name())) {
				LOGGER.debug("The operation " + bound.name() + " of " + binding.name()
						+ " is overloaded: the first one is read");
				continue;
			}
			final SoapOperation operation = new SoapOperation();
			operation.setOperationName(bound.name());
			operation.setName(unique(toolName(bound.name()), names));
			operation.setSoapAction(bound.soapAction());
			final String style = bound.style() != null ? bound.style() : binding.style();
			operation.setStyle("rpc".equalsIgnoreCase(style) ? SoapBindingStyle.RPC : SoapBindingStyle.DOCUMENT);
			operation.setRpcNamespace(bound.bodyNamespace());
			final PortOperation described = declared.get(bound.name());
			operation.setDescription(described != null && described.documentation() != null
					? described.documentation()
					: bound.name() + " of the SOAP web service");
			operation.setAddressingAction(described != null ? described.action() : null);
			try {
				operation.setNotUsableWhy(parts(operation, bound, described, schemas));
			} catch (RuntimeException unreadable) {
				LOGGER.warn("The operation " + bound.name() + " cannot be read from the WSDL", unreadable);
				operation.setNotUsableWhy("its messages cannot be read from the WSDL: " + why(unreadable));
			}
			if (operation.getNotUsableWhy() != null) {
				operation.setInputParts(null);
			} else {
				operation.setInputSchema(SoapSchemas.inputSchema(operation.getInputParts()));
			}
			found.add(operation);
		}
		return found;
	}

	/** Puts in the operation the parts of its input: why it cannot be a tool, null when it can. */
	private String parts(SoapOperation operation, BindingOperation bound, PortOperation described,
			SoapSchemas schemas) {
		if (described == null) {
			return "its port type does not declare it";
		}
		if (described.input() == null) {
			return "it has no input: the service sends it, it is not called";
		}
		if ("encoded".equalsIgnoreCase(bound.use())) {
			return "its messages are written with the SOAP encoding (use=\"encoded\"), which is not supported";
		}
		final List<Part> input = messages.get(described.input());
		if (input == null) {
			return "its input message " + described.input().getLocalPart() + " is not declared";
		}
		final boolean rpc = operation.getStyle() == SoapBindingStyle.RPC;
		final List<SoapPart> parts = new ArrayList<>();
		final Set<String> inHeader = new HashSet<>();
		final List<SoapPart> headers = new ArrayList<>();
		for (Header header : bound.headers()) {
			final List<Part> message = messages.get(header.message());
			final Part part = message == null ? null
					: message.stream().filter(x -> x.name().equals(header.part())).findFirst().orElse(null);
			if (part == null) {
				return "the part " + header.part() + " of its header is not declared";
			}
			if (header.message().equals(described.input())) {
				inHeader.add(part.name());
			}
			final SoapNode node = part.element() != null ? schemas.element(part.element())
					: schemas.typed(part.name(), part.type());
			if (node == null) {
				return "the element " + part.element() + " of its header is not declared";
			}
			final SoapPart soapPart = new SoapPart();
			soapPart.setName(part.name());
			soapPart.setHeader(Boolean.TRUE);
			soapPart.setNode(node);
			headers.add(soapPart);
		}
		for (Part part : input) {
			if (inHeader.contains(part.name())
					|| bound.bodyParts() != null && !bound.bodyParts().contains(part.name())) {
				continue;
			}
			final SoapNode node;
			if (!rpc) {
				if (part.element() == null) {
					return "the part " + part.name()
							+ " of its document message has a type and no element: the WSDL is not WS-I compliant";
				}
				node = schemas.element(part.element());
				if (node == null) {
					return "the element " + part.element() + " is not declared in the schemas of the WSDL";
				}
			} else {
				node = part.element() != null ? schemas.element(part.element())
						: schemas.typed(part.name(), part.type());
				if (node == null) {
					return "the element " + part.element() + " is not declared in the schemas of the WSDL";
				}
			}
			final SoapPart soapPart = new SoapPart();
			soapPart.setName(part.name());
			soapPart.setNode(node);
			parts.add(soapPart);
		}
		// the arguments: the children of the only part of the body, or one for each part
		final Set<String> arguments = new HashSet<>();
		if (parts.size() == 1 && parts.get(0).getNode().getType() == null) {
			final SoapNode only = parts.get(0).getNode();
			if (only.getChildren() != null) {
				only.getChildren().forEach(x -> arguments.add(x.getArgument()));
			}
		} else {
			for (SoapPart part : parts) {
				part.setArgument(unique(SoapSchemas.argumentName(part.getName()), arguments));
			}
		}
		for (SoapPart header : headers) {
			header.setArgument(unique(SoapSchemas.argumentName(header.getName()), arguments));
		}
		final List<SoapPart> all = new ArrayList<>(headers);
		all.addAll(parts);
		operation.setInputParts(all);
		return null;
	}

	/**
	 * The names of the elements of the policies of a binding: its own, and the ones it
	 * refers to. They say whether it uses WS-Addressing, and the tokens it asks for.
	 */
	private Set<String> policyOf(Binding binding) {
		final Set<String> names = new HashSet<>();
		final Deque<Element> pending = new ArrayDeque<>();
		final Set<Element> seen = new HashSet<>();
		pending.add(binding.element());
		while (!pending.isEmpty()) {
			final Element element = pending.poll();
			if (!seen.add(element)) {
				continue;
			}
			final NodeList all = element.getElementsByTagNameNS("*", "*");
			for (int i = -1; i < all.getLength(); i++) {
				final Element one = i < 0 ? element : (Element) all.item(i);
				if (one.getLocalName() == null) {
					continue;
				}
				names.add(one.getLocalName());
				if ("HttpsToken".equals(one.getLocalName())
						&& "true".equalsIgnoreCase(one.getAttribute("RequireClientCertificate"))) {
					names.add("RequireClientCertificate");
				}
				if ("PolicyReference".equals(one.getLocalName())) {
					final String uri = one.getAttribute("URI");
					if (uri.startsWith("#")) {
						final Element policy = policy(uri.substring(1));
						if (policy != null) {
							pending.add(policy);
						}
					}
				}
			}
		}
		return names;
	}

	private Element policy(String id) {
		for (Definitions read : definitions) {
			for (Element policy : SoapXml.children(read.root())) {
				if (!"Policy".equals(policy.getLocalName())) {
					continue;
				}
				final NamedNodeMap attributes = policy.getAttributes();
				for (int i = 0; i < attributes.getLength(); i++) {
					final Attr attribute = (Attr) attributes.item(i);
					if (("Id".equals(attribute.getLocalName()) || "id".equals(attribute.getLocalName()))
							&& id.equals(attribute.getValue())) {
						return policy;
					}
				}
			}
		}
		return null;
	}

	// ------------------------------------------------------------- names

	/** A qualified name written as prefix:name, its prefix declared where it is written. */
	private static QName qname(Element where, String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		final String trimmed = value.trim();
		final int colon = trimmed.indexOf(':');
		final String prefix = colon > 0 ? trimmed.substring(0, colon) : null;
		final String namespace = where.lookupNamespaceURI(prefix);
		return new QName(namespace != null ? namespace : "", colon > 0 ? trimmed.substring(colon + 1) : trimmed);
	}

	private static String documentation(Element element) {
		final Element documentation = SoapXml.child(element, WSDL, "documentation");
		if (documentation == null || documentation.getTextContent() == null) {
			return null;
		}
		final String text = documentation.getTextContent().replaceAll("\\s+", " ").strip();
		if (text.isEmpty()) {
			return null;
		}
		return text.length() > MAX_DESCRIPTION ? text.substring(0, MAX_DESCRIPTION - 1) + "…" : text;
	}

	static String toolName(String operationName) {
		String name = operationName.replaceAll("[^A-Za-z0-9_-]+", "_").replaceAll("_{2,}", "_").replaceAll("^_|_$",
				"");
		if (name.isEmpty()) {
			name = "operation";
		}
		return name.length() > MAX_NAME ? name.substring(0, MAX_NAME) : name;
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

	private static String why(Throwable failed) {
		Throwable at = failed;
		while (at.getCause() != null && at.getCause() != at) {
			at = at.getCause();
		}
		return at.getMessage() != null ? at.getMessage() : at.getClass().getSimpleName();
	}
}
