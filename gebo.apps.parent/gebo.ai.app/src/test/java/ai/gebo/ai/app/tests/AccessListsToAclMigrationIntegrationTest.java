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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Query;

import ai.gebo.acl.AclGrantType;
import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.filesystem.content.handler.GFilesystemProjectEndpoint;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.security.services.IGAclSupport.AclDescription;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.impl.AccessListsToAclMigration;
import ai.gebo.system.messages.model.GSystemMessage;
import ai.gebo.system.messages.services.IGSystemMessagesService;
import ai.gebo.system.messages.services.impl.AclMigrationNoticeSystemMessages;
import ai.gebo.systems.abstraction.layer.impl.RepublicationNoticeAclMigrationStep;
import ai.gebo.systems.abstraction.layer.model.ContentHandshakeData;

/**
 * The passage of a database of before the ACL-only model: records written the way
 * the versions before wrote them (users/groups lists, no ACL) are stored straight
 * in their collections, the migration runs, and each record must carry the ACL its
 * lists stood for, or its parent's.
 */
public class AccessListsToAclMigrationIntegrationTest extends AbstractBaseIntegrationTest {
	private static final String READER = "acl-migration-reader@gebo.ai";
	private static final String TEAM = "ACL_MIGRATION_TEAM";

	@Autowired
	private AccessListsToAclMigration migration;
	@Autowired
	private MongoOperations mongo;
	@Autowired
	private IGSecurityService securityService;
	@Autowired
	private IGSystemMessagesService systemMessages;

	/** Nothing is recorded as migrated yet, and who the lists name is in the directory. */
	@BeforeEach
	public void aDatabaseOfBeforeTheUpgrade() {
		mongo.remove(new Query(), AccessListsToAclMigration.STATE_COLLECTION);
		knownUser(READER);
		knownGroup(TEAM);
	}

	private static String code(String kind) {
		return "acl-migration-" + kind + "-" + UUID.randomUUID();
	}

	private AclDescription who(List<Integer> aliases, AclGrantType grant) {
		assertNotNull(aliases, "the record has an ACL");
		assertFalse(aliases.isEmpty(), "the record has an ACL");
		return securityService.acl().describe(aliases, grant);
	}

	private GKnowledgeBase knowledgeBase(String description) {
		GKnowledgeBase knowledgeBase = new GKnowledgeBase();
		knowledgeBase.setCode(code("kb"));
		knowledgeBase.setDescription(description);
		return knowledgeBase;
	}

	@Test
	public void theListsBecomeTheAclAndTheLevelsBelowTakeIt() {
		GKnowledgeBase knowledgeBase = knowledgeBase("Knowledge base shared with a user and a group");
		knowledgeBase.setAccessibleToAll(false);
		knowledgeBase.setAccessibleUsers(List.of(READER));
		knowledgeBase.setAccessibleGroups(List.of(TEAM));
		mongo.save(knowledgeBase);
		// the levels below carry nothing of their own, as in an installation that never used ACLs
		GProject project = new GProject();
		project.setCode(code("project"));
		project.setDescription("Project without lists");
		project.setRootKnowledgeBaseCode(knowledgeBase.getCode());
		mongo.save(project);
		GFilesystemProjectEndpoint dataSource = new GFilesystemProjectEndpoint();
		dataSource.setCode(code("datasource"));
		dataSource.setDescription("Data source without an ACL");
		dataSource.setParentProjectCode(project.getCode());
		mongo.save(dataSource);
		GObjectRef<GProjectEndpoint> ofTheDataSource = new GObjectRef<>(dataSource);
		GVirtualFolder folder = new GVirtualFolder();
		folder.setCode(code("folder"));
		folder.setProjectEndpointReference(ofTheDataSource);
		mongo.save(folder);
		GDocumentReference document = new GDocumentReference();
		document.setCode(code("document"));
		document.setProjectEndpointReference(ofTheDataSource);
		mongo.save(document);
		// a document whose connector gave it an ACL of its own
		List<Integer> ownAcl = aclOf(List.of(DEFAULT_ALL_ROLES_USER), null, AclGrantType.READ);
		GDocumentReference withItsOwn = new GDocumentReference();
		withItsOwn.setCode(code("document-own"));
		withItsOwn.setProjectEndpointReference(ofTheDataSource);
		withItsOwn.setAclAliases(new ArrayList<>(ownAcl));
		mongo.save(withItsOwn);

		Map<String, Long> done = migration.migrate();
		assertFalse(done.isEmpty(), "the migration ran");

		GKnowledgeBase migrated = mongo.findById(knowledgeBase.getCode(), GKnowledgeBase.class);
		AclDescription readers = who(migrated.getAclAliases(), AclGrantType.READ);
		assertFalse(readers.everyone());
		assertEquals(List.of(READER), readers.users());
		assertEquals(List.of(TEAM), readers.groups());
		assertEquals(Boolean.FALSE, migrated.getAclInherited(), "the ACL of its lists is its own");

		GProject migratedProject = mongo.findById(project.getCode(), GProject.class);
		assertEquals(migrated.getAclAliases(), migratedProject.getAclAliases(), "the project takes the knowledge base's");
		assertEquals(Boolean.TRUE, migratedProject.getAclInherited());
		GFilesystemProjectEndpoint migratedSource = mongo.findById(dataSource.getCode(),
				GFilesystemProjectEndpoint.class);
		assertEquals(migrated.getAclAliases(), migratedSource.getAclAliases(), "the data source takes the project's");
		assertEquals(Boolean.TRUE, migratedSource.getAclInherited());
		assertEquals(migrated.getAclAliases(), mongo.findById(folder.getCode(), GVirtualFolder.class).getAclAliases(),
				"a folder already published takes the data source's");
		assertEquals(migrated.getAclAliases(),
				mongo.findById(document.getCode(), GDocumentReference.class).getAclAliases(),
				"a document already published takes the data source's");
		assertEquals(ownAcl, mongo.findById(withItsOwn.getCode(), GDocumentReference.class).getAclAliases(),
				"a document with an ACL keeps it");
	}

	@Test
	public void whatWasOpenStaysOpenAndASharedChatIsReadAndWritten() {
		GKnowledgeBase open = knowledgeBase("Knowledge base for everyone");
		open.setAccessibleToAll(true);
		mongo.save(open);
		GKnowledgeBase closed = knowledgeBase("Knowledge base with no lists at all");
		mongo.save(closed);
		GAgentConfig agent = new GAgentConfig();
		agent.setCode(code("agent"));
		agent.setDescription("Agent for everyone");
		agent.setAccessibleToAll(true);
		mongo.save(agent);
		GUserChatSession chat = new GUserChatSession();
		chat.setCode(code("chat"));
		chat.setUsername(DEFAULT_ALL_ROLES_USER);
		chat.setAccessibleUsers(List.of(READER));
		mongo.save(chat);

		migration.migrate();

		assertTrue(who(mongo.findById(open.getCode(), GKnowledgeBase.class).getAclAliases(), AclGrantType.READ)
				.everyone());
		List<Integer> ofTheClosed = mongo.findById(closed.getCode(), GKnowledgeBase.class).getAclAliases();
		assertTrue(ofTheClosed == null || ofTheClosed.isEmpty(),
				"nobody was listed: it stays for the administrators only");
		List<Integer> ofTheAgent = mongo.findById(agent.getCode(), GAgentConfig.class).getAclAliases();
		assertTrue(who(ofTheAgent, AclGrantType.READ).everyone());
		assertTrue(who(ofTheAgent, AclGrantType.EXECUTE).everyone(), "an agent is used with EXECUTE");
		List<Integer> ofTheChat = mongo.findById(chat.getCode(), GUserChatSession.class).getAclAliases();
		assertEquals(List.of(READER), who(ofTheChat, AclGrantType.READ).users());
		assertEquals(List.of(READER), who(ofTheChat, AclGrantType.WRITE).users(),
				"who a chat is shared with also writes in it");
	}

	@Test
	public void aProjectWithTheListsOfItsKnowledgeBaseFollowsItAndOneWithItsOwnDoesNot() {
		GKnowledgeBase knowledgeBase = knowledgeBase("Knowledge base for everyone, with projects");
		knowledgeBase.setAccessibleToAll(true);
		mongo.save(knowledgeBase);
		GProject sameLists = new GProject();
		sameLists.setCode(code("project-same"));
		sameLists.setDescription("Project for everyone, as its knowledge base");
		sameLists.setRootKnowledgeBaseCode(knowledgeBase.getCode());
		sameLists.setAccessibleToAll(true);
		mongo.save(sameLists);
		GProject ownLists = new GProject();
		ownLists.setCode(code("project-own"));
		ownLists.setDescription("Project for a group only");
		ownLists.setRootKnowledgeBaseCode(knowledgeBase.getCode());
		ownLists.setAccessibleGroups(List.of(TEAM));
		mongo.save(ownLists);
		// a project under a project that follows the knowledge base, with the same lists again
		GProject below = new GProject();
		below.setCode(code("project-below"));
		below.setDescription("Sub-project for everyone, as its project");
		below.setRootKnowledgeBaseCode(knowledgeBase.getCode());
		below.setParentProjectCode(sameLists.getCode());
		below.setAccessibleToAll(true);
		mongo.save(below);

		migration.migrate();

		List<Integer> ofTheKnowledgeBase = mongo.findById(knowledgeBase.getCode(), GKnowledgeBase.class)
				.getAclAliases();
		assertTrue(who(ofTheKnowledgeBase, AclGrantType.READ).everyone());
		assertFalse(securityService.acl().describe(ofTheKnowledgeBase, AclGrantType.WRITE).everyone(),
				"a knowledge base is only read: its lists stand for READ");
		assertFalse(securityService.acl().describe(ofTheKnowledgeBase, AclGrantType.EXECUTE).everyone());
		GProject same = mongo.findById(sameLists.getCode(), GProject.class);
		assertEquals(ofTheKnowledgeBase, same.getAclAliases());
		assertEquals(Boolean.TRUE, same.getAclInherited(), "lists equal to the parent's: it follows the parent");
		GProject own = mongo.findById(ownLists.getCode(), GProject.class);
		assertEquals(List.of(TEAM), who(own.getAclAliases(), AclGrantType.READ).groups());
		assertEquals(Boolean.FALSE, own.getAclInherited(), "lists of its own: the ACL is its own");
		GProject under = mongo.findById(below.getCode(), GProject.class);
		assertEquals(ofTheKnowledgeBase, under.getAclAliases());
		assertEquals(Boolean.TRUE, under.getAclInherited());
	}

	@Test
	public void theAdministratorsAreToldWhichDataSourcesToPublishAgain() {
		GKnowledgeBase knowledgeBase = knowledgeBase("Knowledge base with a published data source");
		knowledgeBase.setAccessibleToAll(true);
		mongo.save(knowledgeBase);
		GProject project = new GProject();
		project.setCode(code("project"));
		project.setDescription("Project with a published data source");
		project.setRootKnowledgeBaseCode(knowledgeBase.getCode());
		mongo.save(project);
		GFilesystemProjectEndpoint published = new GFilesystemProjectEndpoint();
		published.setCode(code("datasource-published"));
		published.setDescription("Data source published before the upgrade");
		published.setParentProjectCode(project.getCode());
		mongo.save(published);
		GFilesystemProjectEndpoint never = new GFilesystemProjectEndpoint();
		never.setCode(code("datasource-never"));
		never.setDescription("Data source never published");
		never.setParentProjectCode(project.getCode());
		mongo.save(never);
		GDocumentReference document = new GDocumentReference();
		document.setCode(code("document"));
		document.setProjectEndpointReference(new GObjectRef<>(published));
		mongo.save(document);
		// ingested the way the versions before did: the acknowledgement records no ACL
		ContentHandshakeData acknowledgement = new ContentHandshakeData();
		acknowledgement.setId(code("ack"));
		acknowledgement.setContentCode(document.getCode());
		mongo.save(acknowledgement);

		migration.migrate();

		GSystemMessage told = systemMessages.findVisibleFor(DEFAULT_ALL_ROLES_USER, true).stream()
				.filter(x -> AclMigrationNoticeSystemMessages.MESSAGES_SOURCE.equals(x.getSource())
						&& RepublicationNoticeAclMigrationStep.NOTICE_KEY.equals(x.getKey()))
				.findFirst().orElse(null);
		assertNotNull(told, "the administrators are told");
		assertTrue(told.getDetail().contains("Data source published before the upgrade"), told.getDetail());
		assertFalse(told.getDetail().contains("Data source never published"), told.getDetail());
		assertTrue(systemMessages.findVisibleFor(READER, false).stream()
				.noneMatch(x -> AclMigrationNoticeSystemMessages.MESSAGES_SOURCE.equals(x.getSource())),
				"a user who is not an administrator is told nothing");
	}

	@Test
	public void anAclAlreadyThereIsKeptAndNothingIsDoneTwice() {
		List<Integer> chosen = aclOf(List.of(READER), null, AclGrantType.READ);
		GKnowledgeBase alreadyOnAcl = knowledgeBase("Knowledge base with lists and an ACL");
		alreadyOnAcl.setAccessibleGroups(List.of(TEAM));
		alreadyOnAcl.setAclAliases(new ArrayList<>(chosen));
		mongo.save(alreadyOnAcl);

		assertFalse(migration.migrate().isEmpty());
		assertEquals(chosen, mongo.findById(alreadyOnAcl.getCode(), GKnowledgeBase.class).getAclAliases(),
				"the lists do not overwrite an ACL");

		// what an administrator empties after the migration is not filled again from the lists
		GKnowledgeBase later = knowledgeBase("Knowledge base written with lists after the migration");
		later.setAccessibleToAll(true);
		mongo.save(later);
		assertTrue(migration.migrate().isEmpty(), "every collection and step is done once");
		List<Integer> ofTheLater = mongo.findById(later.getCode(), GKnowledgeBase.class).getAclAliases();
		assertTrue(ofTheLater == null || ofTheLater.isEmpty());
	}
}
