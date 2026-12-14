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

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.DockerImageName;

import ai.gebo.awss3.content.handler.GAwsS3ProjectEndpoint;
import ai.gebo.awss3.content.handler.GAwsS3System;
import ai.gebo.awss3.content.handler.impl.GAwsS3SystemContentHandlerImpl;
import ai.gebo.model.virtualfs.GVirtualFilesystemRoot;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.secrets.model.GeboAwsConnectionCredentials;
import ai.gebo.secrets.model.GeboAwsConnectionCredentials.AwsRegion;

/**
 * Full integration test of the AWS S3 ingestion through the
 * {@code gebo.aws-s3.content.handler} module: the LLMs are the fake ones of the
 * base class, the ingestion, chunking and embedding pipeline is the real one.
 * <p>
 * The data source is a real server of the S3 API started as a container: Adobe's
 * S3Mock, made for tests, reached through the system's custom endpoint the way
 * an S3 compatible store is (path style). The bucket holds two files at its top
 * and one under the {@code docs/} prefix: a data source selecting the whole
 * bucket must walk the prefix as a folder and ingest the three of them.
 */
public class AwsS3IngestionIntegrationTest extends AbstractBaseTestLLmsIntegrationTests {
	private static final String BUCKET = "gebo-ingestion";
	private static final int S3_PORT = 9090;

	@Container
	static final GenericContainer<?> S3_SERVER = new GenericContainer<>(DockerImageName.parse("adobe/s3mock:5.0.0"))
			.withExposedPorts(S3_PORT).withEnv("COM_ADOBE_TESTING_S3MOCK_STORE_INITIAL_BUCKETS", BUCKET)
			.withStartupAttempts(2).waitingFor(Wait.forHttp("/" + BUCKET).forPort(S3_PORT));

	@Test
	public void testAwsS3Ingestion() throws Exception {
		if (!S3_SERVER.isRunning()) {
			S3_SERVER.start();
		}
		String endpointUri = "http://" + S3_SERVER.getHost() + ":" + S3_SERVER.getMappedPort(S3_PORT);
		LOGGER.info("S3 API reachable at " + endpointUri);
		HttpClient http = HttpClient.newHttpClient();
		put(http, endpointUri, "v4man.pdf", "application/pdf", TEST_001_PDF_FILE);
		put(http, endpointUri, "demo.docx",
				"application/vnd.openxmlformats-officedocument.wordprocessingml.document", TEST_001_DOCX_FILE);
		HttpResponse<String> notes = http.send(
				HttpRequest.newBuilder(URI.create(endpointUri + "/" + BUCKET + "/docs/notes.md"))
						.header("Content-Type", "text/markdown")
						.PUT(HttpRequest.BodyPublishers.ofString("# Notes\nThe mail relay drops messages over 10MB."))
						.build(),
				HttpResponse.BodyHandlers.ofString());
		assertEquals(200, notes.statusCode(), "docs/notes.md stored in the bucket");

		// 1) the access key as an AWS connection secret, the only kind the S3
		// connection factory takes; S3Mock takes any key: a test pair, never a real
		// account
		GeboAwsConnectionCredentials credentials = new GeboAwsConnectionCredentials();
		credentials.setAccessKeyId("gebo-test-access-key");
		credentials.setSecretAccessKey("gebo-test-secret-key");
		credentials.setRegion(AwsRegion.US_EAST_1);
		String secretId = secretsAccessService.storeSecret(credentials, "S3 ingestion test account",
				GAwsS3SystemContentHandlerImpl.AWS_S3_HANDLER);

		// 2) the system, on the custom endpoint
		GAwsS3System system = new GAwsS3System();
		system.setDescription("Test S3 system");
		system.setAwsEndpoint(endpointUri);
		system.setS3SecretCode(secretId);
		system = persistentObjectManager.insert(system);

		// 3) the data source selecting the whole bucket, as the browsing gives it
		GAwsS3ProjectEndpoint endpoint = createAndPersist("S3 ingestion test", GAwsS3ProjectEndpoint.class);
		endpoint.setS3SystemCode(system.getCode());
		GVirtualFilesystemRoot root = new GVirtualFilesystemRoot();
		root.setCode(BUCKET);
		root.setAbsolutePath(BUCKET);
		root.setDescription(BUCKET);
		VFilesystemReference bucket = new VFilesystemReference();
		bucket.root = root;
		endpoint.setPaths(List.of(bucket));
		endpoint = persistentObjectManager.update(endpoint);

		// 4) the real ingestion workflow: the three files, the one under the prefix
		// as well
		runAndWaitDoneCheckingResults(endpoint, 3, true);

		Set<String> codes = getTestVectorStore().getHandledGeboDocumentCodes().stream().collect(Collectors.toSet());
		LOGGER.info("Vectorized S3 documents: " + codes);
		for (String name : List.of("v4man.pdf", "demo.docx", "notes.md")) {
			assertTrue(codes.stream().anyMatch(code -> code.endsWith(name)),
					name + " must have been vectorized: " + codes);
		}
		assertTrue(codes.stream().anyMatch(code -> code.contains("docs") && code.endsWith("notes.md")),
				"The file under the docs/ prefix is read in its folder: " + codes);

		cleanPersistent(endpoint);
		persistentObjectManager.delete(system);
		secretsAccessService.deleteSecret(secretId);
	}

	private static void put(HttpClient http, String endpointUri, String key, String contentType, String resource)
			throws Exception {
		try (InputStream content = AwsS3IngestionIntegrationTest.class.getClassLoader().getResourceAsStream(resource)) {
			HttpResponse<String> response = http.send(
					HttpRequest.newBuilder(URI.create(endpointUri + "/" + BUCKET + "/" + key))
							.header("Content-Type", contentType)
							.PUT(HttpRequest.BodyPublishers.ofByteArray(content.readAllBytes())).build(),
					HttpResponse.BodyHandlers.ofString());
			assertEquals(200, response.statusCode(), key + " stored in the bucket");
		}
	}
}
