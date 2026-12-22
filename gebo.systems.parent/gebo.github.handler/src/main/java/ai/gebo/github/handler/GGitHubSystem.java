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
import ai.gebo.model.annotations.EntityDescription;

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
 * <p>
 * With {@link #getPublicAccess() public access} the system has no credentials:
 * it reads the public repositories of the declared owners only, without their
 * Discussions (GraphQL needs a token) and without the logs of Actions jobs
 * (their download needs a signed-in user), within GitHub's limit of 60
 * requests an hour for an address.
 * </p>
 * <p>
 * A system with an {@link #getAddress() address} reads one owner: the user or
 * organization of that web address (https://github.com/acme,
 * https://git.acme.local/platform), whose server gives the base URI and whose
 * login is the only owner; its tree shows that owner alone, not the other
 * accounts the token reaches. Systems without an address keep the base URI and
 * owners they were given.
 * </p>
 */
@Document
@EntityDescription(description = "A GitHub server (github.com or GitHub Enterprise Server) with the stored secret its REST, GraphQL and git APIs are called with", entityCategory = GContentManagementSystem.class)
public class GGitHubSystem extends GContentManagementSystem {
	/** Code of the secret holding the credentials, never the credentials. */
	private String secretCode = null;
	/** Owners (user or organization logins) listed besides the token's own ones. */
	private List<String> owners = new ArrayList<String>();
	/** Read without credentials, the public contents of the declared owners only. */
	private Boolean publicAccess = null;
	/** Web address of the one owner the system reads; null for systems given a base URI and owners. */
	private String address = null;

	public GGitHubSystem() {
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	/** Whether the system reads the one owner of its address. */
	public static boolean isOwnerAddressed(GGitHubSystem system) {
		return system != null && system.getAddress() != null && !system.getAddress().isBlank();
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

	public Boolean getPublicAccess() {
		return publicAccess;
	}

	public void setPublicAccess(Boolean publicAccess) {
		this.publicAccess = publicAccess;
	}

	/** Whether the system reads without credentials. */
	public static boolean isPublicAccess(GGitHubSystem system) {
		return system != null && Boolean.TRUE.equals(system.getPublicAccess());
	}
}
