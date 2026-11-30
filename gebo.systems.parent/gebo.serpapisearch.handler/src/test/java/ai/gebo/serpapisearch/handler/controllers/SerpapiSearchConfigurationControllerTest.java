/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.serpapisearch.handler.controllers;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import org.junit.jupiter.api.Test;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;

import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.model.OperationStatus;
import ai.gebo.restintegration.abstraction.layer.GeboInvalidAccessException;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.serpapisearch.handler.impl.SerpapiSearchTestService;
import ai.gebo.serpapisearch.handler.impl.SerpapiTestClients;
import ai.gebo.serpapisearch.handler.model.GSerpapiSearchApiCredentials;
import ai.gebo.serpapisearch.handler.model.SerpapiSearchConfig;
import ai.gebo.serpapisearch.handler.repository.GSerpapiSearchApiCredentialsRepository;

class SerpapiSearchConfigurationControllerTest {

	static final class RefusingRest extends RestTemplateWrapperService {
		@Override
		public <T> ResponseEntity<T> exchange(RequestEntity<Object> requestEntity,
				ParameterizedTypeReference<T> returnType) throws GeboRestIntegrationException {
			throw new GeboInvalidAccessException("401 UNAUTHORIZED");
		}
	}

	@Test
	void refusedSettingsAreNotStored() throws Exception {
		GSerpapiSearchApiCredentialsRepository repository = mock(GSerpapiSearchApiCredentialsRepository.class);
		IGPersistentObjectManager persistence = mock(IGPersistentObjectManager.class);
		IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
		IGSecurityAuditLoggerService audit = mock(IGSecurityAuditLoggerService.class);
		SerpapiSearchTestService testService = SerpapiTestClients.testService(new RefusingRest(), secrets);
		SerpapiSearchConfigurationController controller = new SerpapiSearchConfigurationController(repository,
				persistence, secrets, testService, audit);

		SerpapiSearchConfig config = new SerpapiSearchConfig();
		config.setApiKey("BAD_KEY");
		config.setEnabled(true);
		OperationStatus<GSerpapiSearchApiCredentials> status = controller.fastInsertSerpapiSearchApiCredentials(config);

		assertTrue(status.isHasErrorMessages());
		assertNull(status.getResult());
		// no secret stored, nothing saved, no configuration change audited
		verifyNoInteractions(secrets, persistence, repository, audit);
	}
}
