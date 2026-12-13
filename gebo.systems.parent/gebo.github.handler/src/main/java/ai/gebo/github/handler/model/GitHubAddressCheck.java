/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.model;

import ai.gebo.model.virtualfs.VFilesystemReference;

/**
 * What a GitHub address stands for, as GitHub confirmed it: the server, the
 * owner (user or organization) and, for a repository address, the repository.
 * Fields GitHub could not confirm stay null.
 */
public class GitHubAddressCheck {
	/** GITHUB_COM, GHE_COM (Enterprise Cloud with data residency) or ENTERPRISE_SERVER. */
	public String server = null;
	/** The web address of the server, such as https://github.com. */
	public String webBaseUri = null;
	/** The REST API address of the server, the system's base URI. */
	public String apiBaseUri = null;
	/** The web address of the owner: the system's address. */
	public String address = null;
	/** The owner's login. */
	public String owner = null;
	/** The owner's display name, when it has one. */
	public String ownerName = null;
	/** User or Organization, as GitHub answers. */
	public String ownerType = null;
	/** How many public repositories the owner has, as GitHub counts them. */
	public Integer publicRepositories = null;
	/** Whether the credentials read at least one private repository of the owner; null when not checked. */
	public Boolean privateRepositoriesVisible = null;
	/** The account the token belongs to; null without a token or for an installation. */
	public String accountLogin = null;
	/** Whether the credentials are a GitHub App installation. */
	public Boolean installation = null;
	/** The repository name, for a repository address. */
	public String repository = null;
	/** The repository visibility (public, private or internal) when GitHub showed it. */
	public String repositoryVisibility = null;
	/** The web address of the repository. */
	public String repositoryWebUri = null;
	/** The repository as a data source selection, when GitHub showed it. */
	public VFilesystemReference repositoryReference = null;
	/** The code of another system already reading this owner on this server. */
	public String duplicateOf = null;
}
