/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.architecture.openapiclients.repository.OpenApiServiceConfigRepository;
import ai.gebo.architecture.openapiclients.service.IGWebServiceToolNames;
import lombok.AllArgsConstructor;

/** The names of the tools of the web services registered from their OpenAPI description. */
@Component
@AllArgsConstructor
public class OpenApiToolNames implements IGWebServiceToolNames {
	private final OpenApiServiceConfigRepository repository;

	@Override
	public Map<String, String> toolNames(String exceptCode) {
		final Map<String, String> names = new LinkedHashMap<>();
		for (OpenApiServiceConfig service : repository.findAllWithTools()) {
			if (service.getCode().equals(exceptCode)) {
				continue;
			}
			service.getOperations().stream().filter(OpenApiOperation::offered)
					.forEach(x -> names.put(OpenApiToolCallback.exposedName(service, x), service.getDescription()));
		}
		return names;
	}
}
