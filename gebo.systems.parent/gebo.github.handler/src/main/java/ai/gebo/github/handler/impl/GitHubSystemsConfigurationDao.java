/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.config.GitHubSystemsConfig;
import ai.gebo.systems.abstraction.layer.GAbstractContentManagementSystemConfigurationDao;

/**
 * The GitHub systems, declared in the configuration and stored: a declared
 * code wins over a stored one.
 */
@Service
public class GitHubSystemsConfigurationDao extends GAbstractContentManagementSystemConfigurationDao<GGitHubSystem> {
	public GitHubSystemsConfigurationDao(GitHubSystemsConfig config, GitHubSystemDynamicSource dynamic) {
		super(withAddresses(config.getSystems()), dynamic, GitHubContentManagementHandlerImpl.GITHUB);
	}

	/**
	 * Declared systems given an address get their base URI and owner from it; an
	 * address that is not GitHub's stops the startup, as any invalid declaration.
	 */
	static List<GGitHubSystem> withAddresses(List<GGitHubSystem> declared) {
		if (declared != null) {
			for (GGitHubSystem system : declared) {
				if (GGitHubSystem.isOwnerAddressed(system)) {
					try {
						GitHubAddressService.applyAddress(system);
					} catch (IllegalArgumentException e) {
						throw new IllegalStateException(
								"The declared GitHub system " + system.getCode() + " has a wrong address: " + e.getMessage(), e);
					}
				}
			}
		}
		return declared;
	}
}
