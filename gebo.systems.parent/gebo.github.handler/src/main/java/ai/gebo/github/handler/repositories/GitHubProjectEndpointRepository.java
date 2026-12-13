/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.repositories;

import ai.gebo.knowledgebase.repositories.IGBaseMongoDBProjectEndpointRepository;
import ai.gebo.github.handler.GGitHubProjectEndpoint;

public interface GitHubProjectEndpointRepository
		extends IGBaseMongoDBProjectEndpointRepository<GGitHubProjectEndpoint> {
	@Override
	default Class<GGitHubProjectEndpoint> getManagedType() {
		return GGitHubProjectEndpoint.class;
	}
}
