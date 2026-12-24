/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.setup.services;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import ai.gebo.llms.chat.abstraction.layer.model.GChatProfileConfiguration;
import ai.gebo.llms.chat.abstraction.layer.services.IGChatProfileManagementService;
import ai.gebo.security.services.IGeboSystemUserService;

/**
 * The default chat profile is asked for until it exists: on a cluster just started
 * the first attempts may be refused. Once it does, it is not asked for again.
 */
class DefaultChatProfileInitializationServiceTest {

	@Test
	void theProfileIsAskedForUntilItExistsAndThenNoMore() throws Exception {
		final IGChatProfileManagementService profiles = mock(IGChatProfileManagementService.class);
		final IGeboSystemUserService systemUser = mock(IGeboSystemUserService.class);
		when(systemUser.getUsername()).thenReturn("system");
		when(systemUser.getRoles()).thenReturn(List.of("ADMIN"));
		when(profiles.getOrCreateDefaultChatProfile()).thenThrow(new IllegalStateException("refused"))
				.thenReturn(new GChatProfileConfiguration());
		final DefaultChatProfileInitializationService service = new DefaultChatProfileInitializationService(profiles,
				systemUser);

		service.onTick();
		service.onTick();
		service.onTick();

		verify(profiles, times(2)).getOrCreateDefaultChatProfile();
	}
}
