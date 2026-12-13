/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.IGGitHubAccessTokenProvider;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/**
 * Reads the personal access token (classic or fine-grained) a system's TOKEN
 * secret holds.
 */
public class GitHubPersonalAccessTokenProvider implements IGGitHubAccessTokenProvider {
	private final IGeboSecretsAccessService secretService;

	public GitHubPersonalAccessTokenProvider(IGeboSecretsAccessService secretService) {
		this.secretService = secretService;
	}

	@Override
	public String accessToken(GGitHubSystem system) throws GeboCryptSecretException {
		if (system.getSecretCode() == null || system.getSecretCode().isBlank()) {
			throw new IllegalArgumentException("The GitHub system " + system.getCode() + " has no credentials");
		}
		AbstractGeboSecretContent secret = secretService.getSecretContentById(system.getSecretCode());
		if (!(secret instanceof GeboTokenContent token) || token.getToken() == null || token.getToken().isBlank()) {
			throw new IllegalArgumentException("GitHub accepts a personal access token (token credentials), not "
					+ (secret != null ? secret.type() : null) + " credentials");
		}
		return token.getToken();
	}
}
