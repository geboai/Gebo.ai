/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Query;

import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.architecture.persistence.IGBaseMongoDBRepository;

public interface OpenApiServiceConfigRepository extends IGBaseMongoDBRepository<OpenApiServiceConfig> {
	@Override
	default Class<OpenApiServiceConfig> getManagedType() {
		return OpenApiServiceConfig.class;
	}

	/** The services that have tools, without the text of their description. */
	@Query(value = "{ 'operations.exported' : true }", fields = "{ 'descriptionContent' : 0 }")
	List<OpenApiServiceConfig> findAllWithTools();

	/** A page of the services, without the text of their description. */
	@Query(value = "{}", fields = "{ 'descriptionContent' : 0 }")
	Page<OpenApiServiceConfig> findPageWithoutDescription(Pageable pageable);
}
