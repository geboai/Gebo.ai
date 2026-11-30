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

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.knlowledgebase.model.systems.GSystemRole;
import ai.gebo.redmine.handler.GRedmineSystem;

/**
 * The query by example of the content systems (the {@code findSystemByQbe} of
 * the systems controllers) on MongoDB: a client's empty example {@code {}}
 * carries the defaults of a new system (not read-only, no capabilities) and
 * must still list the systems an admin screen saved without those properties.
 */
public class QueryByExampleDefaultsIntegrationTest extends AbstractMongoOnlyBaseIntegrationTest {

	private GRedmineSystem fromScreen, fastSetup, readonly;

	@Override
	protected void beforeEachCallback() throws Exception {
		// a screen sends the properties it leaves empty as null: they are not stored
		fromScreen = system("from screen");
		fromScreen.setReadonly(null);
		fromScreen.setUsedCapabilities(null);
		fromScreen = persistentObjectManager.insert(fromScreen);
		// the fast setup stores the capability it uses
		fastSetup = system("fast setup");
		fastSetup.setUsedCapabilities(List.of(GSystemRole.DOCUMENTS_MANAGEMENT));
		fastSetup = persistentObjectManager.insert(fastSetup);
		readonly = system("read only");
		readonly.setReadonly(true);
		readonly = persistentObjectManager.insert(readonly);
	}

	private static GRedmineSystem system(String description) {
		GRedmineSystem system = new GRedmineSystem();
		system.setDescription(description);
		return system;
	}

	private Set<String> found(GRedmineSystem example) throws GeboPersistenceException {
		return persistentObjectManager.findByQbe(example).stream().map(GRedmineSystem::getCode)
				.collect(Collectors.toSet());
	}

	@Test
	public void anEmptyExampleListsTheSystemsStoredWithoutTheDefaultedProperties() throws GeboPersistenceException {
		// what {} deserialises to
		assertEquals(Set.of(fromScreen.getCode(), fastSetup.getCode()), found(new GRedmineSystem()),
				"the system saved by a screen and the one with a capability are listed; the read-only one holds"
						+ " another value than the default and stays out, as before");
	}

	@Test
	public void anExplicitReadonlyStillFilters() throws GeboPersistenceException {
		GRedmineSystem example = new GRedmineSystem();
		example.setReadonly(true);
		assertEquals(Set.of(readonly.getCode()), found(example));
	}
}
