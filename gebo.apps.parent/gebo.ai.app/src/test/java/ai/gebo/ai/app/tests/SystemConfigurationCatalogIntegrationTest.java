/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ai.app.tests;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import ai.gebo.acl.AclGrantType;
import ai.gebo.config.architect.oss.services.IGSystemConfigurationCatalogService;
import ai.gebo.filesystem.content.handler.GFilesystemContentManagementSystem;
import ai.gebo.filesystem.content.handler.GFilesystemProjectEndpoint;
import ai.gebo.filesystem.content.handler.IGFilesystemContentManagementSystemHandler;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.llms.chat.abstraction.layer.model.GChatProfileConfiguration;
import ai.gebo.security.config.GeboAISecurityConfig;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.repository.UsersGroupRepository;

/**
 * The photograph of the configuration the configuration architect agent is given
 * ({@link IGSystemConfigurationCatalogService}), read on the running monolith: the
 * content handlers with their systems, the directory, the knowledge bases down to
 * their data sources and the chat profiles, each entry by its code and with who its
 * ACL gives it to. An administrator reads everything; anybody else what the ACLs let
 * them read, and of the directory only themselves and their own groups.
 */
public class SystemConfigurationCatalogIntegrationTest extends AbstractBaseIntegrationTest {
	private static final String READER = "catalog-reader@gebo.ai";
	private static final String STRANGER = "catalog-stranger@gebo.ai";
	@Autowired
	private IGSystemConfigurationCatalogService catalog;
	@Autowired
	private IGFilesystemContentManagementSystemHandler filesystemHandler;
	@Autowired
	private UsersGroupRepository groupRepository;

	@Test
	public void theCatalogsTellTheConfigurationToWhoMayReadIt() throws Exception {
		final String readers = "CATALOG_READERS_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
		knownUser(READER);
		knownUser(STRANGER);
		final UsersGroup group = new UsersGroup();
		group.setCode(readers);
		group.setDescription("Readers of the catalog test");
		group.setUserIds(List.of(READER));
		groupRepository.save(group);

		// a knowledge base given to the group, with a project and a filesystem data source
		final GFilesystemProjectEndpoint dataSource = createAndPersist("Catalog test source",
				GFilesystemProjectEndpoint.class);
		final GFilesystemContentManagementSystem system = filesystemHandler.getSystem(dataSource);
		final GProject project = persistentObjectManager.findById(GProject.class, dataSource.getParentProjectCode());
		GKnowledgeBase shared = persistentObjectManager.findById(GKnowledgeBase.class,
				project.getRootKnowledgeBaseCode());
		shared.setAclAliases(aclOf(null, List.of(readers), AclGrantType.READ));
		shared = persistentObjectManager.update(shared);
		// and one given to somebody else only
		GKnowledgeBase reserved = new GKnowledgeBase();
		reserved.setDescription("Catalog test reserved KB");
		reserved.setAclAliases(aclOf(List.of(STRANGER), null, AclGrantType.READ));
		reserved = persistentObjectManager.insert(reserved);
		GChatProfileConfiguration profile = new GChatProfileConfiguration();
		profile.setDescription("Catalog test profile");
		profile.setKnowledgeBaseCodes(List.of(shared.getCode()));
		profile.setAclAliases(aclOf(List.of(READER), null, AclGrantType.READ));
		profile = persistentObjectManager.insert(profile);
		GChatProfileConfiguration reservedProfile = new GChatProfileConfiguration();
		reservedProfile.setDescription("Catalog test reserved profile");
		reservedProfile.setAclAliases(aclOf(List.of(STRANGER), null, AclGrantType.READ));
		reservedProfile = persistentObjectManager.insert(reservedProfile);
		final String filesystemType = filesystemHandler.getHandledSystemType().getCode();

		// the administrator reads everything
		final String systems = catalog.getSystemsCatalog();
		assertTrue(systems.contains("- system type code: " + filesystemType), systems);
		assertTrue(systems.contains("- system code: " + system.getCode()), systems);

		final String directory = catalog.getUsersGroupsCatalog();
		assertTrue(directory.contains("- group code: " + readers), directory);
		assertTrue(directory.contains("members: " + READER), directory);
		assertTrue(directory.contains("- user username: " + DEFAULT_ALL_ROLES_USER), directory);
		assertTrue(directory.contains("- user username: " + STRANGER), directory);
		assertTrue(lineOf(directory, "- user username: " + READER).contains("groups: " + readers), directory);
		assertTrue(lineOf(directory, "- user username: " + READER).contains("authentication provider: local"),
				directory);

		final String knowledge = catalog.getKnowledgeBasesCatalog();
		final String sharedLine = lineOf(knowledge, "- knowledge base code: " + shared.getCode());
		assertTrue(sharedLine.contains("access: READ to groups " + readers), knowledge);
		assertTrue(knowledge.contains("- knowledge base code: " + reserved.getCode()), knowledge);
		// every node of the hierarchy tells its ACL, and the data sources hang from their project
		final String projectLine = lineOf(knowledge, "  - project code: " + project.getCode());
		assertTrue(projectLine.contains("access: "), knowledge);
		final String sourceLine = lineOf(knowledge, "    - data source code: " + dataSource.getCode());
		assertTrue(sourceLine.contains("access: "), knowledge);
		final List<String> lines = knowledge.lines().toList();
		assertTrue(lines.indexOf(sharedLine) < lines.indexOf(projectLine)
				&& lines.indexOf(projectLine) < lines.indexOf(sourceLine), knowledge);
		LOGGER.info("The knowledge bases catalog as the administrator reads it:\n" + knowledge);
		assertTrue(sourceLine.contains("system type: " + filesystemType), knowledge);
		assertTrue(sourceLine.contains("system: " + system.getCode()), knowledge);

		final String profiles = catalog.getChatProfilesCatalog();
		final String profileLine = lineOf(profiles, "- chat profile code: " + profile.getCode());
		assertTrue(profileLine.contains("knowledge bases: " + shared.getCode()), profiles);
		assertTrue(profileLine.contains("access: READ to users " + READER), profiles);
		assertTrue(profiles.contains("- chat profile code: " + reservedProfile.getCode()), profiles);

		// whoever is not an administrator reads what the ACLs give them
		impersonate(READER, GeboAISecurityConfig.USER_ROLE);
		final String readerDirectory = catalog.getUsersGroupsCatalog();
		assertTrue(readerDirectory.contains("- user username: " + READER), readerDirectory);
		assertTrue(readerDirectory.contains("- group code: " + readers), readerDirectory);
		assertFalse(readerDirectory.contains(STRANGER), readerDirectory);
		assertFalse(readerDirectory.contains(DEFAULT_ALL_ROLES_USER), readerDirectory);

		final String readerKnowledge = catalog.getKnowledgeBasesCatalog();
		assertTrue(readerKnowledge.contains("- knowledge base code: " + shared.getCode()), readerKnowledge);
		assertFalse(readerKnowledge.contains(reserved.getCode()), readerKnowledge);

		final String readerProfiles = catalog.getChatProfilesCatalog();
		assertTrue(readerProfiles.contains("- chat profile code: " + profile.getCode()), readerProfiles);
		assertFalse(readerProfiles.contains(reservedProfile.getCode()), readerProfiles);
	}

	/** The line of the catalog that starts, after its indentation, as told. */
	private static String lineOf(String catalog, String start) {
		return catalog.lines().filter(x -> x.startsWith(start + " ") || x.equals(start)).findFirst()
				.orElseThrow(() -> new AssertionError("No line starting with <" + start + "> in:\n" + catalog));
	}

	private static void impersonate(String username, String... roles) {
		final List<SimpleGrantedAuthority> authorities = List.of(roles).stream().map(SimpleGrantedAuthority::new)
				.toList();
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(username, "NOPASSWORD", authorities));
	}
}
