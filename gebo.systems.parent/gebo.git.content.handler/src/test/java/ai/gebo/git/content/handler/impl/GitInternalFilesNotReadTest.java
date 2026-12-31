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
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;

import org.eclipse.jgit.api.Git;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import ai.gebo.architecture.contenthandling.interfaces.IGContentConsumer;
import ai.gebo.architecture.contenthandling.interfaces.IGDocumentReferenceFactory;
import ai.gebo.architecture.contenthandling.interfaces.IGUserMessagesConsumer;
import ai.gebo.git.content.handler.GGitContentManagementSystem;
import ai.gebo.git.content.handler.GGitProjectEndpoint;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.model.base.GBaseVersionableObject;
import ai.gebo.systems.abstraction.layer.IGContentsAccessErrorConsumer;
import ai.gebo.systems.abstraction.layer.IGKnowledgeBaseHierarchyLookupService;
import ai.gebo.systems.abstraction.layer.IGLocalPersistentFolderDiscoveryService;

/**
 * A git data source publishes the files of the branch: what git keeps for itself in
 * the .git folder of the local copy is neither a document nor a folder of the
 * knowledge base, while the files of the project whose name only starts as that one
 * are read.
 */
class GitInternalFilesNotReadTest {
	@TempDir
	Path temp;

	@Test
	void theFilesOfTheBranchAreReadAndNotThoseOfGit() throws Exception {
		Path origin = temp.resolve("origin");
		try (Git git = Git.init().setDirectory(origin.toFile()).setInitialBranch("main").call()) {
			for (String file : new String[] { "README.md", ".gitignore", ".github/workflows/build.yml",
					"src/Main.java" }) {
				Files.createDirectories(origin.resolve(file).getParent());
				Files.writeString(origin.resolve(file), "content of " + file);
			}
			git.add().addFilepattern(".").call();
			git.commit().setMessage("first").setSign(false).setAuthor("t", "t@example.org")
					.setCommitter("t", "t@example.org").call();
		}
		Path copy = temp.resolve("copy");
		GGitContentManagementSystem system = new GGitContentManagementSystem();
		system.setPublicAccess(true);
		GGitProjectEndpoint endpoint = new GGitProjectEndpoint();
		endpoint.setCode("source");
		endpoint.setParentProjectCode("project");
		endpoint.setRepositoryUri(origin.toUri().toString());
		endpoint.setBranch("main");

		IGLocalPersistentFolderDiscoveryService folders = mock(IGLocalPersistentFolderDiscoveryService.class);
		when(folders.getLocalPersistentFolder(any(), any())).thenReturn(copy.toString());
		IGDocumentReferenceFactory references = mock(IGDocumentReferenceFactory.class);
		when(references.createReference(any(Path.class), any(), any(), any(), any(), any(), any(), any()))
				.thenAnswer(call -> {
					GDocumentReference document = new GDocumentReference();
					document.setCode(call.getArgument(1) + "/" + call.<Path>getArgument(0).getFileName());
					return document;
				});
		GProject project = new GProject();
		project.setCode("project");
		project.setRootKnowledgeBaseCode("kb");
		GDefaultGitContentManagementSystemHandler handler = new GDefaultGitContentManagementSystemHandler(references,
				null, null, null, folders, null, null, null);
		IGKnowledgeBaseHierarchyLookupService hierarchy = mock(IGKnowledgeBaseHierarchyLookupService.class);
		when(hierarchy.findProjectByCode("project")).thenReturn(project);
		ReflectionTestUtils.setField(handler, "knowledgeBaseHierarchyLookupService", hierarchy);

		Set<String> read = new TreeSet<>();
		Set<String> readFolders = new TreeSet<>();
		IGContentsAccessErrorConsumer errors = IGContentsAccessErrorConsumer.defaultImplementation();
		handler.consumeImplementation(system, endpoint, null, new IGContentConsumer() {
			@Override
			public void accept(GBaseVersionableObject item) {
				(item instanceof GVirtualFolder ? readFolders : read)
						.add(item.getCode().substring("kb/project/source".length()));
			}

			@Override
			public void endConsuming() {
			}
		}, mock(IGUserMessagesConsumer.class), errors);

		assertTrue(Files.isDirectory(copy.resolve(".git")), "the local copy holds what git keeps for itself");
		assertEquals(Set.of("/README.md", "/.gitignore", "/.github/workflows/build.yml", "/src/Main.java"), read);
		assertEquals(Set.of("", "/.github", "/.github/workflows", "/src"), readFolders);
		assertFalse(errors.hasErrors());
	}
}
