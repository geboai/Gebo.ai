/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;

import java.util.List;
import java.util.Map;

import ai.gebo.architecture.soapclients.model.SoapDescribedPort;
import ai.gebo.architecture.soapclients.model.SoapOperation;

/**
 * What a WSDL says: its name, its SOAP ports, and the operations of the binding of
 * each port, by the name of the binding.
 *
 * @param usernameToken     the bindings whose policy asks for a UsernameToken
 * @param x509Token         the bindings whose policy asks for an X.509 signature
 * @param clientCertificate the bindings whose policy asks for a client certificate
 */
record SoapDescription(String title, String namespace, List<SoapDescribedPort> ports,
		Map<String, List<SoapOperation>> operationsByBinding, List<String> usernameToken, List<String> x509Token,
		List<String> clientCertificate) {

	/** The operations of the binding of a port; none when it is not known. */
	List<SoapOperation> operationsOf(SoapDescribedPort port) {
		return port == null ? List.of() : operationsByBinding.getOrDefault(port.getBindingName(), List.of());
	}
}
