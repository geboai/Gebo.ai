/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.model;


import lombok.Data;

/** A SOAP port the WSDL declares: an address, and the binding its operations are called with. */
@Data
public class SoapDescribedPort {
	/** The service of the WSDL that has the port. */
	private String serviceName = null;
	private String portName = null;
	private String bindingName = null;
	private SoapVersion soapVersion = null;
	/** Where the port is, as the WSDL declares it. */
	private String address = null;
	/** Whether the binding of the port uses WS-Addressing, as its policy says. */
	private Boolean addressing = null;
}
