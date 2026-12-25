/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import ai.gebo.secrets.model.GeboSecretType;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.model.SecretInfo;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/** Only a TOKEN secret of the huggingface context is ever sent to Hugging Face. */
class JinferHubCredentialsTest {
	private final IGeboSecretsAccessService secrets = mock(IGeboSecretsAccessService.class);
	private final JinferHubCredentials credentials = new JinferHubCredentials(secrets);

	private void secret(String code, String context, GeboSecretType type) throws Exception {
		final SecretInfo info = new SecretInfo();
		info.setCode(code);
		info.setContextCode(context);
		info.setSecretType(type);
		when(secrets.getSecretInfoById(code)).thenReturn(info);
		final GeboTokenContent token = new GeboTokenContent();
		token.setToken("hf_" + code);
		when(secrets.getSecretContentById(code)).thenReturn(token);
	}

	@Test
	void noCodeIsNoToken() {
		assertNull(credentials.token(null));
		assertNull(credentials.token(" "));
	}

	@Test
	void aHuggingFaceTokenIsRead() throws Exception {
		secret("hf", JinferHubCredentials.SECRET_CONTEXT, GeboSecretType.TOKEN);
		assertEquals("hf_hf", credentials.token(" hf "));
	}

	@Test
	void aSecretOfAnotherProviderIsNeverRead() throws Exception {
		secret("openai-key", "openai", GeboSecretType.TOKEN);
		assertThrows(IllegalArgumentException.class, () -> credentials.token("openai-key"));
		verify(secrets, never()).getSecretContentById("openai-key");
	}

	@Test
	void aSecretThatIsNotATokenIsRefused() throws Exception {
		secret("hf-user", JinferHubCredentials.SECRET_CONTEXT, GeboSecretType.USERNAME_PASSWORD);
		assertThrows(IllegalArgumentException.class, () -> credentials.token("hf-user"));
		verify(secrets, never()).getSecretContentById("hf-user");
	}

	@Test
	void anUnknownSecretIsRefused() {
		assertThrows(IllegalArgumentException.class, () -> credentials.token("missing"));
	}
}
