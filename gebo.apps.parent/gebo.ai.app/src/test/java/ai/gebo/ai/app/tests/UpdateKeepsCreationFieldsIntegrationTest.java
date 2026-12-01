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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Date;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import ai.gebo.core.controllers.KnowledgeBaseController;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;

/**
 * An entity editor sends back the record as its form holds it, without the
 * creation author and date it does not show: an update through the knowledge
 * base editor's endpoint keeps the stored ones, and records who changed it.
 */
public class UpdateKeepsCreationFieldsIntegrationTest extends AbstractMongoOnlyBaseIntegrationTest {

	private static final String EDITOR = "another-admin";

	@Autowired
	KnowledgeBaseController controller;

	@Test
	public void anEditorUpdateKeepsTheCreationAuthorAndDate() throws Exception {
		GKnowledgeBase kb = new GKnowledgeBase();
		kb.setDescription("KB whose creation fields an editor leaves out");
		String code = controller.insertKnowledgeBase(kb).getCode();
		GKnowledgeBase created = persistentObjectManager.findById(GKnowledgeBase.class, code);
		assertEquals(DEFAULT_ALL_ROLES_USER, created.getUserCreated());
		assertNotNull(created.getDateCreated());

		// another admin edits it; the screen sends no creation author or date
		SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(EDITOR,
				"NOPASSWORD", ALL_ROLES.stream().map(SimpleGrantedAuthority::new).toList()));
		GKnowledgeBase edited = persistentObjectManager.findById(GKnowledgeBase.class, code);
		edited.setDescription("edited");
		edited.setUserCreated(null);
		edited.setDateCreated(null);
		Date before = new Date();
		controller.updateKnowledgeBase(edited);

		GKnowledgeBase stored = persistentObjectManager.findById(GKnowledgeBase.class, code);
		assertEquals("edited", stored.getDescription());
		assertEquals(DEFAULT_ALL_ROLES_USER, stored.getUserCreated(), "the creator is the stored one");
		assertEquals(created.getDateCreated(), stored.getDateCreated(), "the creation date is the stored one");
		assertEquals(EDITOR, stored.getUserModified());
		assertTrue(!stored.getDateModified().before(new Date(before.getTime() - 1000)),
				"the modification date is the update's");

		persistentObjectManager.delete(stored);
	}
}
