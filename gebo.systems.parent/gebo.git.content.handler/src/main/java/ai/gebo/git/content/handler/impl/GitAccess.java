/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.git.content.handler.impl;

import org.eclipse.jgit.api.TransportCommand;
import org.eclipse.jgit.api.TransportConfigCallback;
import org.eclipse.jgit.transport.CredentialsProvider;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.git.content.handler.GGitContentManagementSystem;
import ai.gebo.git.content.handler.GGitProjectEndpoint;
import ai.gebo.git.support.GitRemote;
import ai.gebo.git.support.GitRepositorySync;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.model.GeboUsernamePasswordContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/**
 * How a git data source reaches its remote: public, or with the identity of
 * the data source (the system's default identity when it has none).
 * <ul>
 * <li>A username and password, or a token (with its user, or
 * {@value GitRepositorySync#TOKEN_USER} when it has none), are the credentials
 * of an https remote and the password of an ssh one.</li>
 * <li>An ssh key is used on ssh remotes, written ssh://... or scp-like
 * (git@host:owner/repository.git).</li>
 * </ul>
 * The data source's public access, when not set, is the system's one.
 */
public final class GitAccess {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitAccess.class);
	private final boolean publicAccess;
	private final AbstractGeboSecretContent identity;

	public GitAccess(boolean publicAccess, AbstractGeboSecretContent identity) {
		this.publicAccess = publicAccess;
		this.identity = publicAccess ? null : identity;
	}

	/** The access of a data source of a system. */
	public static GitAccess of(GGitContentManagementSystem system, GGitProjectEndpoint endpoint,
			IGeboSecretsAccessService secretsAccessService) throws GeboCryptSecretException {
		boolean systemPublic = system != null && Boolean.TRUE.equals(system.getPublicAccess());
		boolean publicAccess = endpoint.getPublicAccess() != null ? endpoint.getPublicAccess() : systemPublic;
		String identityCode = null;
		if (!publicAccess) {
			identityCode = endpoint.getIdentityCode() != null && !endpoint.getIdentityCode().isBlank()
					? endpoint.getIdentityCode()
					: system != null ? system.getDefaultIdentityCode() : null;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Git data source {} on {}: public {} (data source {}, system {}), identity {}",
					endpoint.getCode(), endpoint.getRepositoryUri(), publicAccess, endpoint.getPublicAccess(),
					systemPublic, identityCode);
		}
		AbstractGeboSecretContent identity = identityCode != null
				? secretsAccessService.getSecretContentById(identityCode)
				: null;
		return new GitAccess(publicAccess, identity);
	}

	public boolean isPublicAccess() {
		return publicAccess;
	}

	public AbstractGeboSecretContent getIdentity() {
		return identity;
	}

	/** The credentials of a username and password or of a token, null otherwise. */
	public CredentialsProvider credentials() {
		if (identity == null) {
			return null;
		}
		switch (identity.type()) {
		case USERNAME_PASSWORD: {
			GeboUsernamePasswordContent content = (GeboUsernamePasswordContent) identity;
			return new UsernamePasswordCredentialsProvider(content.getUsername(), content.getPassword());
		}
		case TOKEN: {
			GeboTokenContent content = (GeboTokenContent) identity;
			String user = content.getUser() != null && !content.getUser().isBlank() ? content.getUser()
					: GitRepositorySync.TOKEN_USER;
			return new UsernamePasswordCredentialsProvider(user, content.getToken() == null ? "" : content.getToken());
		}
		default:
			return null;
		}
	}

	/**
	 * The ssh set up of the transport, applied by the transport only when the
	 * remote is an ssh one; null for a public remote.
	 */
	public TransportConfigCallback transport(GGitProjectEndpoint endpoint) {
		return publicAccess ? null : new SShTransportConfigCallbackImpl(endpoint, publicAccess, identity);
	}

	/** The remote of a data source, for its local copy. */
	public GitRemote remote(GGitProjectEndpoint endpoint) {
		return new GitRemote(endpoint.getRepositoryUri(), endpoint.getBranch(), credentials(), transport(endpoint));
	}

	/** The credentials and the transport set up on a command reaching the remote. */
	public <C extends TransportCommand<C, ?>> C configure(GGitProjectEndpoint endpoint, C command) {
		return remote(endpoint).configure(command);
	}
}
