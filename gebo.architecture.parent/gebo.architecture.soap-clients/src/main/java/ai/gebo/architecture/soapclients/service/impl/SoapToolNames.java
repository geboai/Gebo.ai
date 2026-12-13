/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.service.impl;


import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import ai.gebo.architecture.openapiclients.service.IGWebServiceToolNames;
import ai.gebo.architecture.soapclients.model.SoapOperation;
import ai.gebo.architecture.soapclients.model.SoapServiceConfig;
import ai.gebo.architecture.soapclients.repository.SoapServiceConfigRepository;
import lombok.AllArgsConstructor;

/** The names of the tools of the SOAP web services. */
@Component
@AllArgsConstructor
public class SoapToolNames implements IGWebServiceToolNames {
	private final SoapServiceConfigRepository repository;

	@Override
	public Map<String, String> toolNames(String exceptCode) {
		final Map<String, String> names = new LinkedHashMap<>();
		for (SoapServiceConfig service : repository.findAllWithTools()) {
			if (service.getCode().equals(exceptCode)) {
				continue;
			}
			service.getOperations().stream().filter(SoapOperation::offered)
					.forEach(x -> names.put(SoapToolCallback.exposedName(service, x), service.getDescription()));
		}
		return names;
	}
}
