/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.git.content.handler.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.util.HashMap;
import java.util.Map;

import org.apache.sshd.common.config.keys.writer.openssh.OpenSSHKeyEncryptionContext;
import org.apache.sshd.common.config.keys.writer.openssh.OpenSSHKeyPairResourceWriter;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.junit.ssh.SshTestGitServer;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.transport.CredentialItem;
import org.eclipse.jgit.transport.CredentialsProvider;
import org.eclipse.jgit.transport.SshTransport;
import org.eclipse.jgit.transport.Transport;
import org.eclipse.jgit.transport.URIish;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.git.content.handler.GGitContentManagementSystem;
import ai.gebo.git.content.handler.GGitProjectEndpoint;
import ai.gebo.git.support.GitRepositorySync;
import ai.gebo.git.support.GitSyncResult;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboSshKeySecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.model.GeboUsernamePasswordContent;
import ai.gebo.secrets.services.IGeboSecretsAccessService;

/**
 * Which identity a git data source uses, the credentials each kind of secret
 * gives and the ssh keys, tried on an in-process ssh git server.
 */
class GitAccessTest {
	@TempDir
	Path temp;

	private static IGeboSecretsAccessService secrets(Map<String, AbstractGeboSecretContent> stored) {
		return (IGeboSecretsAccessService) java.lang.reflect.Proxy.newProxyInstance(
				GitAccessTest.class.getClassLoader(), new Class<?>[] { IGeboSecretsAccessService.class },
				(proxy, method, args) -> {
					if (method.getName().equals("getSecretContentById")) {
						return stored.get((String) args[0]);
					}
					throw new UnsupportedOperationException(method.getName());
				});
	}

	private static GGitContentManagementSystem system(Boolean publicAccess, String defaultIdentity) {
		GGitContentManagementSystem system = new GGitContentManagementSystem();
		system.setPublicAccess(publicAccess);
		system.setDefaultIdentityCode(defaultIdentity);
		return system;
	}

	private static GGitProjectEndpoint endpoint(String uri, Boolean publicAccess, String identity) {
		GGitProjectEndpoint endpoint = new GGitProjectEndpoint();
		endpoint.setRepositoryUri(uri);
		endpoint.setBranch("main");
		endpoint.setPublicAccess(publicAccess);
		endpoint.setIdentityCode(identity);
		return endpoint;
	}

	private static String[] userAndPassword(CredentialsProvider provider) {
		CredentialItem.Username user = new CredentialItem.Username();
		CredentialItem.Password password = new CredentialItem.Password();
		assertTrue(provider.get(new URIish(), user, password));
		return new String[] { user.getValue(), new String(password.getValue()) };
	}

	@Test
	void theDataSourceInheritsTheSystemAccessWhenItHasNone() throws GeboCryptSecretException {
		GeboUsernamePasswordContent systemIdentity = new GeboUsernamePasswordContent();
		systemIdentity.setUsername("system");
		systemIdentity.setPassword("pwd");
		GeboUsernamePasswordContent ownIdentity = new GeboUsernamePasswordContent();
		ownIdentity.setUsername("own");
		ownIdentity.setPassword("pwd");
		Map<String, AbstractGeboSecretContent> stored = new HashMap<>();
		stored.put("system-id", systemIdentity);
		stored.put("own-id", ownIdentity);
		IGeboSecretsAccessService secrets = secrets(stored);
		String uri = "https://example.org/r.git";

		assertTrue(GitAccess.of(system(true, null), endpoint(uri, null, null), secrets).isPublicAccess(),
				"not set: the system's public access");
		GitAccess inherited = GitAccess.of(system(false, "system-id"), endpoint(uri, null, null), secrets);
		assertFalse(inherited.isPublicAccess());
		assertSame(systemIdentity, inherited.getIdentity(), "not set: the system's default identity");
		assertSame(ownIdentity,
				GitAccess.of(system(false, "system-id"), endpoint(uri, false, "own-id"), secrets).getIdentity());
		assertSame(systemIdentity,
				GitAccess.of(system(true, "system-id"), endpoint(uri, false, null), secrets).getIdentity());
		GitAccess open = GitAccess.of(system(false, "system-id"), endpoint(uri, true, "own-id"), secrets);
		assertTrue(open.isPublicAccess());
		assertNull(open.getIdentity());
		assertNull(open.credentials());
		assertNull(open.transport(endpoint(uri, true, null)));
	}

	@Test
	void credentialsOfEachKindOfSecret() {
		GeboTokenContent token = new GeboTokenContent();
		token.setToken("t0k3n");
		assertEquals("x-access-token", userAndPassword(new GitAccess(false, token).credentials())[0]);
		assertEquals("t0k3n", userAndPassword(new GitAccess(false, token).credentials())[1]);
		token.setUser("oauth2");
		assertEquals("oauth2", userAndPassword(new GitAccess(false, token).credentials())[0]);
		GeboUsernamePasswordContent password = new GeboUsernamePasswordContent();
		password.setUsername("me");
		password.setPassword("secret");
		assertEquals("me", userAndPassword(new GitAccess(false, password).credentials())[0]);
		assertNull(new GitAccess(false, new GeboSshKeySecretContent()).credentials());
	}

	@Test
	void theSshSetUpReachesScpLikeRemotesAndLeavesTheOthers() throws Exception {
		GGitProjectEndpoint endpoint = endpoint("git@example.org:owner/repository.git", false, null);
		GitAccess access = new GitAccess(false, new GeboSshKeySecretContent());
		try (Git git = Git.init().setDirectory(temp.resolve("local").toFile()).call()) {
			Repository repository = git.getRepository();
			try (Transport scpLike = Transport.open(repository, new URIish(endpoint.getRepositoryUri()))) {
				assertTrue(scpLike instanceof SshTransport);
				access.transport(endpoint).configure(scpLike);
				assertTrue(((SshTransport) scpLike).getSshSessionFactory() instanceof
						org.eclipse.jgit.transport.sshd.SshdSessionFactory);
			}
			try (Transport local = Transport.open(repository, new URIish(repository.getDirectory().getAbsolutePath()))) {
				access.transport(endpoint).configure(local); // not an ssh transport: left as it is
			}
		}
	}

	private static String openSsh(KeyPair pair, String passphrase) throws Exception {
		OpenSSHKeyEncryptionContext encryption = null;
		if (passphrase != null) {
			encryption = new OpenSSHKeyEncryptionContext();
			encryption.setPassword(passphrase);
			encryption.setCipherName("AES");
			encryption.setCipherType("256");
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		OpenSSHKeyPairResourceWriter.INSTANCE.writePrivateKey(pair, "test@example.org", encryption, out);
		return out.toString(StandardCharsets.UTF_8);
	}

	private void cloneOverSsh(KeyPair userKey, String passphrase, String name) throws Exception {
		Path served = temp.resolve(name + "-served");
		try (Git remote = Git.init().setDirectory(served.toFile()).setInitialBranch("main").call()) {
			Files.writeString(served.resolve("README.md"), "over ssh " + name);
			remote.add().addFilepattern("README.md").call();
			remote.commit().setMessage("first").setSign(false).setAuthor("t", "t@example.org")
					.setCommitter("t", "t@example.org").call();
			KeyPairGenerator hostKeys = KeyPairGenerator.getInstance("RSA");
			hostKeys.initialize(2048);
			SshTestGitServer server = new SshTestGitServer("git", userKey.getPublic(), remote.getRepository(),
					hostKeys.generateKeyPair());
			int port = server.start();
			try {
				GeboSshKeySecretContent secret = new GeboSshKeySecretContent();
				secret.setEmail("test@example.org");
				secret.setKey(openSsh(userKey, passphrase));
				secret.setPassphrase(passphrase);
				GGitProjectEndpoint endpoint = endpoint("ssh://git@localhost:" + port + "/repository.git", false,
						null);
				File copy = temp.resolve(name + "-copy").toFile();
				GitSyncResult synced = GitRepositorySync.sync(new GitAccess(false, secret).remote(endpoint), copy);
				assertTrue(synced.cloned());
				assertEquals("over ssh " + name, Files.readString(copy.toPath().resolve("README.md")));
				assertNotNull(synced.headCommit());
				assertFalse(GitRepositorySync.sync(new GitAccess(false, secret).remote(endpoint), copy).cloned());
			} finally {
				server.stop();
			}
		}
	}

	@Test
	void anEd25519KeyOverSsh() throws Exception {
		// as an OpenSSH ed25519 key text is read: through BouncyCastle
		cloneOverSsh(KeyPairGenerator.getInstance("Ed25519", new org.bouncycastle.jce.provider.BouncyCastleProvider())
				.generateKeyPair(), null, "ed25519");
	}

	@Test
	void anRsaKeyOverSsh() throws Exception {
		KeyPairGenerator rsa = KeyPairGenerator.getInstance("RSA");
		rsa.initialize(3072);
		cloneOverSsh(rsa.generateKeyPair(), null, "rsa");
	}

	@Test
	void aKeyWithAPassphraseOverSsh() throws Exception {
		KeyPairGenerator rsa = KeyPairGenerator.getInstance("RSA");
		rsa.initialize(3072);
		cloneOverSsh(rsa.generateKeyPair(), "a passphrase", "encrypted");
	}
}
