/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;

/**
 * A GitHub server: github.com (base URI https://api.github.com) or a GitHub
 * Enterprise Server (https://&lt;host&gt;/api/v3), and the stored secret its
 * REST API, GraphQL API and git transport are called with: a personal access
 * token (TOKEN secret, classic or fine-grained).
 * <p>
 * The roots of the system are the owners whose repositories it reads: the
 * account of the token, the organizations it belongs to, and the
 * {@link #getOwners() owners} declared here, users or organizations the
 * token can read without being a member (public repositories, or the owner of
 * a fine-grained token).
 * </p>
 */
@Document
public class GGitHubSystem extends GContentManagementSystem {
	/** Code of the secret holding the credentials, never the credentials. */
	private String secretCode = null;
	/** Owners (user or organization logins) listed besides the token's own ones. */
	private List<String> owners = new ArrayList<String>();

	public GGitHubSystem() {
	}

	public String getSecretCode() {
		return secretCode;
	}

	public void setSecretCode(String secretCode) {
		this.secretCode = secretCode;
	}

	public List<String> getOwners() {
		return owners;
	}

	public void setOwners(List<String> owners) {
		this.owners = owners;
	}
}
