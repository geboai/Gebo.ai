/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboSecretType;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/**
 * The optional Hugging Face access token of a jinfer model configuration: a TOKEN secret of the
 * {@value #SECRET_CONTEXT} context, chosen in the model editors. No token is needed for public
 * repositories; one is needed for gated or private repositories, and it raises the hub's rate
 * limits.
 */
@Service
public class JinferHubCredentials {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferHubCredentials.class);
	/** The secrets context of the Hugging Face tokens. */
	public static final String SECRET_CONTEXT = "huggingface";

	private final IGeboSecretsAccessService secrets;

	public JinferHubCredentials(IGeboSecretsAccessService secrets) {
		this.secrets = secrets;
	}

	/** The clear token a secret code names, or null for no code; refused when the secret is not a token. */
	public String token(String secretCode) {
		if (secretCode == null || secretCode.isBlank()) {
			return null;
		}
		try {
			final AbstractGeboSecretContent secret = secrets.getSecretContentById(secretCode.trim());
			if (secret == null) {
				throw new IllegalArgumentException("The Hugging Face token secret " + secretCode + " does not exist");
			}
			if (secret.type() != GeboSecretType.TOKEN) {
				throw new IllegalArgumentException(
						"The Hugging Face secret " + secretCode + " is a " + secret.type() + ", not a TOKEN");
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Using the Hugging Face token secret " + secretCode);
			}
			return ((GeboTokenContent) secret).getToken();
		} catch (GeboCryptSecretException e) {
			throw new IllegalArgumentException("The Hugging Face token secret " + secretCode + " cannot be read", e);
		}
	}
}
