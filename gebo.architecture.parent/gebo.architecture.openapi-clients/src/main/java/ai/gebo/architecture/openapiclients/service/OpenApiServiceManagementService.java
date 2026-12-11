/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.model.OperationStatus;

/** The administration of the registered web services. */
public interface OpenApiServiceManagementService {

	/**
	 * Reads the OpenAPI description of a registration, saved or not, and gives the
	 * registration with what it says: the addresses, the ways to authenticate, all the
	 * operations. What the administrator set is kept; what was not set yet is
	 * proposed. An operation already known keeps its name, its choice and its access; a
	 * new one is not chosen; one that is gone is marked. Nothing is saved.
	 */
	OperationStatus<OpenApiServiceConfig> readDescription(OpenApiServiceConfig config);

	OperationStatus<OpenApiServiceConfig> insert(OpenApiServiceConfig config);

	OperationStatus<OpenApiServiceConfig> update(OpenApiServiceConfig config);

	OperationStatus<Boolean> delete(OpenApiServiceConfig config);

	OperationStatus<OpenApiServiceConfig> findByCode(String code);

	/** A page of the registrations, without the text of their descriptions. */
	Page<OpenApiServiceConfig> list(Pageable pageable);
}
