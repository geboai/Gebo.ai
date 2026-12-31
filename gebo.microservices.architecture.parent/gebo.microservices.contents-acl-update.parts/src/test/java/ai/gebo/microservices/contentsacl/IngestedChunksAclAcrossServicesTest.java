/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.contentsacl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import ai.gebo.acl.IGIngestedChunksAclUpdater;
import ai.gebo.acl.IGIngestedChunksAclUpdater.StoreKind;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.microservices.chunksacl.controller.IngestedChunksAclClusterController;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import ai.gebo.microservices.topology.GeboMicroservice;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;

/** A content service changes the ACL of chunks kept by another one, over HTTP. */
class IngestedChunksAclAcrossServicesTest {
	private static final String BASE_PATH = "api/cluster/IngestedChunksAclController";
	private static final List<String> DOCUMENTS = List.of("kb/a b+c.pdf", "kb/d.pdf");

	/** One chunk per document, in memory. */
	private static class Chunks implements IGIngestedChunksAclUpdater {
		private final Map<String, List<Integer>> acls = new ConcurrentHashMap<>(
				Map.of("kb/a b+c.pdf", List.of(1), "kb/d.pdf", List.of(1), "kb/other.pdf", List.of(1)));

		@Override
		public StoreKind getStoreKind() {
			return StoreKind.VECTORS;
		}

		@Override
		public void setAcl(List<String> documentCodes, List<Integer> aclAliases) {
			documentCodes.forEach(code -> acls.put(code, aclAliases));
		}

		@Override
		public long countWithOtherAcl(List<String> documentCodes, List<Integer> aclAliases) {
			return documentCodes.stream().filter(x -> !acls.get(x).equals(aclAliases)).count();
		}
	}

	@EnableWebMvc
	static class Mvc {
	}

	private final Chunks chunks = new Chunks();
	private final GeboClusterParticipants participants = mock(GeboClusterParticipants.class);
	private Tomcat server;
	private GeboMicroserviceUrlResolver resolver;

	@BeforeEach
	void start() throws Exception {
		when(participants.isParticipantAddress(any())).thenReturn(true);
		final StaticListableBeanFactory stores = new StaticListableBeanFactory(Map.of("vectors", chunks));
		final var context = new AnnotationConfigWebApplicationContext();
		context.register(Mvc.class);
		context.addBeanFactoryPostProcessor(factory -> factory.registerSingleton("controller",
				new IngestedChunksAclClusterController(stores.getBeanProvider(IGIngestedChunksAclUpdater.class),
						participants)));
		server = new Tomcat();
		server.setPort(0);
		server.setBaseDir(java.nio.file.Files.createTempDirectory("chunks-acl").toString());
		final var root = server.addContext("/vectorizator", null);
		Tomcat.addServlet(root, "mvc", new DispatcherServlet(context)).setLoadOnStartup(1);
		root.addServletMappingDecoded("/*", "mvc");
		server.start();
		final String url = "http://localhost:" + server.getConnector().getLocalPort() + "/vectorizator";
		// no service of this cluster has a full-text index
		final GeboMicroservicesTopology topology = GeboMicroservicesTopology
				.of(List.of(GeboMicroservice.named("vectorizator_gebo_ai")
						.module(GStandardModulesConstraints.VECTORIZATOR_MODULE, "vectorization-component").build()));
		resolver = GeboMicroserviceUrlResolver.direct(topology, Map.of("vectorizator_gebo_ai", url));
	}

	@AfterEach
	void stop() throws Exception {
		server.stop();
		server.destroy();
	}

	private RestIngestedChunksAclUpdater updater(StoreKind kind, String module) {
		return new RestIngestedChunksAclUpdater(kind, module, BASE_PATH, WebClient.create(), resolver,
				() -> "a-token");
	}

	@Test
	void theChunksOfTheDocumentsTakeTheAcl() {
		final RestIngestedChunksAclUpdater vectors = updater(StoreKind.VECTORS,
				GStandardModulesConstraints.VECTORIZATOR_MODULE);
		assertEquals(2, vectors.countWithOtherAcl(DOCUMENTS, List.of(9)));

		vectors.setAcl(DOCUMENTS, List.of(9));

		assertEquals(0, vectors.countWithOtherAcl(DOCUMENTS, List.of(9)));
		assertEquals(List.of(9), chunks.acls.get("kb/a b+c.pdf"));
		assertEquals(List.of(1), chunks.acls.get("kb/other.pdf"));
	}

	@Test
	void aFullTextIndexNobodyHasIsNoErrorAMissingVectorStoreIs() {
		for (String module : List.of(GStandardModulesConstraints.FULLTEXT_MODULE,
				GStandardModulesConstraints.VECTORIZATOR_MODULE)) {
			final RestIngestedChunksAclUpdater fullText = updater(StoreKind.FULL_TEXT, module);
			fullText.setAcl(DOCUMENTS, List.of(9));
			assertEquals(0, fullText.countWithOtherAcl(DOCUMENTS, List.of(9)));
		}
		assertThrows(IllegalStateException.class,
				() -> updater(StoreKind.VECTORS, GStandardModulesConstraints.FULLTEXT_MODULE).setAcl(DOCUMENTS,
						List.of(9)));
	}

	@Test
	void whoIsNotInTheClusterChangesNothing() {
		when(participants.isParticipantAddress(any())).thenReturn(false);
		final RestIngestedChunksAclUpdater vectors = updater(StoreKind.VECTORS,
				GStandardModulesConstraints.VECTORIZATOR_MODULE);

		assertThrows(WebClientResponseException.Forbidden.class, () -> vectors.setAcl(DOCUMENTS, List.of(9)));
		assertEquals(List.of(1), chunks.acls.get("kb/d.pdf"));
	}
}
