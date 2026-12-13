/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.git.content.handler.impl;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;

import org.apache.sshd.common.NamedResource;
import org.apache.sshd.common.config.keys.FilePasswordProvider;
import org.apache.sshd.common.config.keys.KeyUtils;
import org.apache.sshd.common.util.security.SecurityUtils;
import org.eclipse.jgit.api.TransportConfigCallback;
import org.eclipse.jgit.transport.CredentialsProvider;
import org.eclipse.jgit.transport.SshTransport;
import org.eclipse.jgit.transport.Transport;
import org.eclipse.jgit.transport.sshd.ServerKeyDatabase;
import org.eclipse.jgit.transport.sshd.SshdSessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.git.content.handler.GGitProjectEndpoint;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboSecretType;
import ai.gebo.secrets.model.GeboSshKeySecretContent;

/**
 * Sets up the ssh transport of a git command (Apache MINA sshd): with an ssh
 * key secret, its key (decrypted with its passphrase) is the identity offered;
 * a username and password, or a token, is the password the command's
 * credentials give. Remotes that are not ssh ones (https, file) are left as
 * they are, so the callback can be set on any command. The server's host key
 * is accepted without a known_hosts check.
 */
public class SShTransportConfigCallbackImpl implements TransportConfigCallback {
	private static final Logger LOGGER = LoggerFactory.getLogger(SShTransportConfigCallbackImpl.class);
	// The Git project endpoint
	GGitProjectEndpoint endpoint = null;
	// Flag indicating if the repository access is public
	boolean publicAccess = false;
	// Secret credentials for authentication
	AbstractGeboSecretContent secret = null;

	/**
	 * Constructor for SSH transport configuration.
	 *
	 * @param endpoint     The Git project endpoint to connect to
	 * @param publicAccess Flag indicating if the repository has public access
	 * @param secret       The secret credentials for authentication (SSH key,
	 *                     username/password or token)
	 */
	public SShTransportConfigCallbackImpl(GGitProjectEndpoint endpoint, boolean publicAccess,
			AbstractGeboSecretContent secret) {
		this.endpoint = endpoint;
		this.secret = secret;
		this.publicAccess = publicAccess;
	}

	/** Accepts every server host key, as the transport always did. */
	private static final ServerKeyDatabase ACCEPT_ANY_HOST = new ServerKeyDatabase() {
		@Override
		public List<PublicKey> lookup(String connectAddress, InetSocketAddress remoteAddress,
				Configuration config) {
			return List.of();
		}

		@Override
		public boolean accept(String connectAddress, InetSocketAddress remoteAddress, PublicKey serverKey,
				Configuration config, CredentialsProvider provider) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Accepting the ssh host key {} of {}", KeyUtils.getFingerPrint(serverKey), connectAddress);
			}
			return true;
		}
	};

	/** The key pairs of an ssh key secret. */
	static List<KeyPair> keyPairs(GeboSshKeySecretContent content) throws IOException, GeneralSecurityException {
		if (content.getKey() == null || content.getKey().isBlank()) {
			throw new IOException("The ssh key secret has no private key");
		}
		String passphrase = content.getPassphrase();
		FilePasswordProvider passwords = passphrase != null && !passphrase.isEmpty() ? FilePasswordProvider.of(passphrase)
				: FilePasswordProvider.EMPTY;
		List<KeyPair> pairs = new ArrayList<KeyPair>();
		Iterable<KeyPair> loaded = SecurityUtils.loadKeyPairIdentities(null,
				NamedResource.ofName(content.getEmail() != null ? content.getEmail() : "gebo-ssh-key"),
				new ByteArrayInputStream(content.getKey().getBytes(StandardCharsets.UTF_8)), passwords);
		if (loaded != null) {
			loaded.forEach(pairs::add);
		}
		if (pairs.isEmpty()) {
			throw new IOException("The ssh key secret holds no private key that can be read");
		}
		return pairs;
	}

	private final SshdSessionFactory sshSessionFactory = new SshdSessionFactory() {
		@Override
		protected ServerKeyDatabase getServerKeyDatabase(File homeDir, File sshDir) {
			return ACCEPT_ANY_HOST;
		}

		@Override
		protected Iterable<KeyPair> getDefaultKeys(File sshDir) {
			if (secret != null && secret.type() == GeboSecretType.SSH_KEY) {
				try {
					List<KeyPair> pairs = keyPairs((GeboSshKeySecretContent) secret);
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Offering {} ssh key(s) of the secret to {}", pairs.size(),
								endpoint != null ? endpoint.getRepositoryUri() : null);
					}
					return pairs;
				} catch (IOException | GeneralSecurityException | RuntimeException e) {
					LOGGER.error("Cannot read the ssh key of the secret for "
							+ (endpoint != null ? endpoint.getRepositoryUri() : null), e);
					return List.of();
				}
			}
			return super.getDefaultKeys(sshDir);
		}
	};

	/**
	 * Configures an ssh transport with the session factory; other transports are
	 * left as they are.
	 *
	 * @param transport The Git transport to configure
	 */
	@Override
	public void configure(Transport transport) {
		if (transport instanceof SshTransport sshTransport) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Ssh transport to {} with {}", transport.getURI(),
						secret != null ? secret.type() : "no secret");
			}
			sshTransport.setSshSessionFactory(sshSessionFactory);
		}
	}
}
