/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.DockerImageName;

import ai.gebo.git.content.handler.GGitContentManagementSystem;
import ai.gebo.git.content.handler.GGitProjectEndpoint;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.model.GeboUsernamePasswordContent;

/**
 * Full integration test of the Git ingestion through the
 * {@code gebo.git.content.handler} module: the LLMs are the fake ones of the base
 * class, the ingestion, chunking and embedding pipeline is the real one.
 * <p>
 * The data source is a real Git server started as a container (Gitea, on its
 * default SQLite database) holding a private repository that refuses anonymous
 * reads, with a {@code main} branch and a {@code docs} branch that adds a file.
 * A data source with no identity of its own reads the {@code docs} branch with the
 * system's user and password; another reads {@code main} with an access token of
 * its own. Each ingests the files of its branch, and only those: one test each,
 * since the vector store of the fake models is new for every test.
 */
public class GitIngestionIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final int HTTP_PORT = 3000;
	private static final String USER = "gebo-test";
	private static final String PASSWORD = "GeboGitTest123!";
	private static final String REPOSITORY = "handbook";
	/** The context the setup's secrets editor files Git identities under. */
	private static final String GIT_SECRETS_CONTEXT = "DEFAULT.GIT.CONTENT.HANDLER";

	@Container
	static final GenericContainer<?> GITEA = new GenericContainer<>(DockerImageName.parse("gitea/gitea:1.25.3"))
			.withExposedPorts(HTTP_PORT).withEnv("GITEA__security__INSTALL_LOCK", "true")
			.withEnv("GITEA__database__DB_TYPE", "sqlite3").withStartupAttempts(2)
			.waitingFor(Wait.forHttp("/api/healthz").forPort(HTTP_PORT));

	@TempDir
	Path temp;

	/** The access token seeded with the repository, once for both tests. */
	private static String token;

	@Test
	public void theDocsBranchIsReadWithTheIdentityOfTheSystem() throws Exception {
		String repositoryUri = seeded();
		GeboUsernamePasswordContent password = new GeboUsernamePasswordContent();
		password.setUsername(USER);
		password.setPassword(PASSWORD);
		String passwordId = secretsAccessService.storeSecret(password, "Git test user", GIT_SECRETS_CONTEXT);
		// private, the user and password as its default identity
		GGitContentManagementSystem system = system(passwordId);
		GGitProjectEndpoint docs = createAndPersist("Git docs branch test", GGitProjectEndpoint.class);
		docs.setContentManagementSystem(system.getCode());
		docs.setRepositoryUri(repositoryUri);
		docs.setBranch("docs");
		docs = persistentObjectManager.update(docs);

		runAndWaitDoneCheckingResults(docs, 3, true);
		assertEquals(Set.of("README.md", "release-notes.md", "setup.md"), namesOf(docs),
				"The docs branch: its added guide/setup.md as well");
		assertEquals(Set.of("README.md", "release-notes.md", "guide/setup.md"), recorded(GDocumentReference.class, docs),
				"The documents recorded: none of what git keeps in the .git folder of the local copy");
		assertEquals(Set.of("guide"), recorded(GVirtualFolder.class, docs), "The folders recorded: not the .git one");

		cleanPersistent(docs);
		persistentObjectManager.delete(system);
		secretsAccessService.deleteSecret(passwordId);
	}

	@Test
	public void theMainBranchIsReadWithAnAccessTokenOfItsOwn() throws Exception {
		String repositoryUri = seeded();
		GeboTokenContent accessToken = new GeboTokenContent();
		accessToken.setUser(USER);
		accessToken.setToken(token);
		String tokenId = secretsAccessService.storeSecret(accessToken, "Git test access token", GIT_SECRETS_CONTEXT);
		// private, with no identity: the data source brings its own
		GGitContentManagementSystem system = system(null);
		GGitProjectEndpoint main = createAndPersist("Git main branch test", GGitProjectEndpoint.class);
		main.setContentManagementSystem(system.getCode());
		main.setRepositoryUri(repositoryUri);
		main.setBranch("main");
		main.setIdentityCode(tokenId);
		main = persistentObjectManager.update(main);

		runAndWaitDoneCheckingResults(main, 2, true);
		assertEquals(Set.of("README.md", "release-notes.md"), namesOf(main),
				"The main branch: not the file only the docs branch has");

		cleanPersistent(main);
		persistentObjectManager.delete(system);
		secretsAccessService.deleteSecret(tokenId);
	}

	private GGitContentManagementSystem system(String defaultIdentityCode) throws Exception {
		GGitContentManagementSystem system = new GGitContentManagementSystem();
		system.setDescription("Test Gitea system");
		system.setBaseUri(baseUri());
		system.setPublicAccess(false);
		system.setDefaultIdentityCode(defaultIdentityCode);
		return persistentObjectManager.insert(system);
	}

	private static String baseUri() {
		return "http://" + GITEA.getHost() + ":" + GITEA.getMappedPort(HTTP_PORT);
	}

	/** The repository's address, seeded the first time and refusing anonymous reads. */
	private String seeded() throws Exception {
		if (!GITEA.isRunning()) {
			GITEA.start();
		}
		String repositoryUri = baseUri() + "/" + USER + "/" + REPOSITORY + ".git";
		if (token == null) {
			LOGGER.info("Gitea reachable at " + baseUri());
			token = seed(baseUri(), repositoryUri);
		}
		HttpResponse<Void> anonymous = HttpClient.newHttpClient().send(
				HttpRequest.newBuilder(URI.create(repositoryUri + "/info/refs?service=git-upload-pack")).GET().build(),
				HttpResponse.BodyHandlers.discarding());
		assertEquals(401, anonymous.statusCode(), "The repository refuses anonymous reads");
		return repositoryUri;
	}

	/** The paths, in the repository, of the documents or of the folders recorded for the data source. */
	private Set<String> recorded(Class<? extends GAbstractVirtualFilesystemObject> type, GGitProjectEndpoint endpoint)
			throws Exception {
		String root = "/" + endpoint.getCode() + "/";
		return persistentObjectManager.findAll(type).stream().map(item -> item.getCode())
				.filter(code -> code.contains(root))
				.map(code -> code.substring(code.indexOf(root) + root.length())).collect(Collectors.toSet());
	}

	/** The names of the files of the data source that were vectorized. */
	private Set<String> namesOf(GGitProjectEndpoint endpoint) {
		List<String> codes = getTestVectorStore().getHandledGeboDocumentCodes().stream()
				.filter(code -> code.contains("/" + endpoint.getCode() + "/")).toList();
		LOGGER.info("Vectorized documents of " + endpoint.getCode() + ": " + codes);
		return codes.stream().map(code -> code.substring(code.lastIndexOf('/') + 1)).collect(Collectors.toSet());
	}

	/**
	 * The user, its private repository with the two branches pushed, and a read
	 * access token: what the server answers is checked, so a failing setup is not
	 * taken for a failing ingestion.
	 */
	private String seed(String baseUri, String repositoryUri) throws Exception {
		// the command line of Gitea refuses root: run as the git user of the image
		ExecResult user = GITEA.execInContainer("su-exec", "git", "gitea", "admin", "user", "create", "--admin",
				"--username", USER, "--password", PASSWORD, "--email", USER + "@example.org",
				"--must-change-password=false");
		assertEquals(0, user.getExitCode(), "Gitea user created: " + user.getStdout() + user.getStderr());
		HttpClient http = HttpClient.newHttpClient();
		String basic = "Basic "
				+ Base64.getEncoder().encodeToString((USER + ":" + PASSWORD).getBytes(StandardCharsets.UTF_8));
		HttpResponse<String> repository = http.send(HttpRequest.newBuilder(URI.create(baseUri + "/api/v1/user/repos"))
				.header("Authorization", basic).header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString("{\"name\":\"" + REPOSITORY + "\",\"private\":true}"))
				.build(), HttpResponse.BodyHandlers.ofString());
		assertEquals(201, repository.statusCode(), "Private repository created: " + repository.body());

		Path work = temp.resolve("work");
		try (Git git = Git.init().setDirectory(work.toFile()).setInitialBranch("main").call()) {
			commit(git, work, "README.md", "# Handbook\nHow the team works.", "main");
			commit(git, work, "release-notes.md", "# Release notes\nThe mail relay drops messages over 10MB.",
					"release notes");
			git.checkout().setCreateBranch(true).setName("docs").call();
			commit(git, work, "guide/setup.md", "# Setup\nInstall the relay with the 10MB limit raised.", "setup guide");
			git.push().setRemote(repositoryUri).setRefSpecs(new RefSpec("main:main"), new RefSpec("docs:docs"))
					.setCredentialsProvider(new UsernamePasswordCredentialsProvider(USER, PASSWORD)).call();
		}

		HttpResponse<String> created = http.send(
				HttpRequest.newBuilder(URI.create(baseUri + "/api/v1/users/" + USER + "/tokens"))
						.header("Authorization", basic).header("Content-Type", "application/json")
						.POST(HttpRequest.BodyPublishers
								.ofString("{\"name\":\"gebo-ingestion-test\",\"scopes\":[\"read:repository\"]}"))
						.build(),
				HttpResponse.BodyHandlers.ofString());
		assertEquals(201, created.statusCode(), "Access token created: " + created.body());
		Matcher sha1 = Pattern.compile("\"sha1\"\\s*:\\s*\"([^\"]+)\"").matcher(created.body());
		assertTrue(sha1.find(), "The token is in the answer");
		return sha1.group(1);
	}

	private static void commit(Git git, Path work, String file, String content, String message) throws Exception {
		Path path = work.resolve(file);
		Files.createDirectories(path.getParent());
		Files.writeString(path, content);
		git.add().addFilepattern(file).call();
		git.commit().setMessage(message).setSign(false).setAuthor("test", "test@example.org")
				.setCommitter("test", "test@example.org").call();
	}
}
