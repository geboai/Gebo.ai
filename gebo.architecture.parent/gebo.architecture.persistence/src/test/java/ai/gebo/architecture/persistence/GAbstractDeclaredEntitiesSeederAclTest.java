/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationContext;

import ai.gebo.acl.AclPrincipalCreatedEvent;
import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.model.IGObjectWithSecurity;
import ai.gebo.model.base.GBaseObject;

/**
 * The access a record declared in the configuration states with users and
 * groups is translated to its ACL: at the start, and again when a user or a
 * group it names is created.
 */
class GAbstractDeclaredEntitiesSeederAclTest {

	private static final List<Integer> NOBODY = List.of(-1);

	/** A declarable record with an access declaration. */
	public static class Secured extends GBaseObject implements IGObjectWithSecurity {
		private static final long serialVersionUID = 1L;
		Boolean readonly;
		Boolean accessibleToAll;
		List<String> accessibleUsers;
		List<String> accessibleGroups;
		List<Integer> aclAliases;

		@Override
		public String owner() {
			return null;
		}

		@Override
		public Boolean getAccessibleToAll() {
			return accessibleToAll;
		}

		@Override
		public List<String> getAccessibleUsers() {
			return accessibleUsers;
		}

		@Override
		public List<String> getAccessibleGroups() {
			return accessibleGroups;
		}

		@Override
		public List<Integer> getAclAliases() {
			return aclAliases;
		}

		@Override
		public void setAclAliases(List<Integer> acl) {
			this.aclAliases = acl;
		}
	}

	@SuppressWarnings("rawtypes")
	private interface Repository extends IGBaseMongoDBRepository<Secured> {
	}

	private static class Seeder extends GAbstractDeclaredEntitiesSeeder<Secured, Repository> {
		private final List<Secured> declarations;

		Seeder(List<Secured> declarations, Repository repository, ApplicationContext context) {
			super(repository, context);
			this.declarations = declarations;
		}

		@Override
		protected List<Secured> getDeclarations() {
			return declarations;
		}

		@Override
		protected void setReadonly(Secured entity, Boolean value) {
			entity.readonly = value;
		}

		@Override
		protected Boolean getReadonly(Secured entity) {
			return entity.readonly;
		}

		@Override
		protected String describeKind() {
			return "test record";
		}

		@Override
		public int getOrder() {
			return PROJECT_ORDER;
		}
	}

	/** The groups and the users of the installation, and the alias each one has. */
	private final Map<String, Integer> existing = new HashMap<>();
	private final Map<String, List<Integer>> stored = new HashMap<>();
	private IGAclLifecycle lifecycle;
	private Repository repository;
	private ApplicationContext context;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		lifecycle = mock(IGAclLifecycle.class);
		when(lifecycle.nobodyAliases()).thenReturn(NOBODY);
		when(lifecycle.aliasesOfLegacyLists(any(), any(), any(), any())).thenAnswer(call -> {
			List<Integer> aliases = new ArrayList<>();
			Set<String> names = new HashSet<>();
			Collection<String> users = call.getArgument(2);
			Collection<String> groups = call.getArgument(3);
			if (users != null) {
				users.forEach(user -> names.add("user:" + user));
			}
			if (groups != null) {
				groups.forEach(group -> names.add("group:" + group));
			}
			names.stream().filter(existing::containsKey).map(existing::get).sorted().forEach(aliases::add);
			return aliases;
		});
		ObjectProvider<IGAclLifecycle> provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(lifecycle);
		context = mock(ApplicationContext.class);
		when(context.getBeanProvider(IGAclLifecycle.class)).thenReturn(provider);
		repository = mock(Repository.class);
		when(repository.findById(any())).thenAnswer(call -> {
			List<Integer> aliases = stored.get(call.getArgument(0));
			if (aliases == null) {
				return Optional.empty();
			}
			Secured record = new Secured();
			record.setCode(call.getArgument(0));
			record.readonly = Boolean.TRUE;
			record.aclAliases = aliases;
			return Optional.of(record);
		});
		when(repository.save(any())).thenAnswer(call -> {
			Secured saved = call.getArgument(0);
			stored.put(saved.getCode(), saved.aclAliases != null ? List.copyOf(saved.aclAliases) : List.of());
			return saved;
		});
		when(repository.findAll()).thenReturn(List.of());
	}

	private static Secured declared(String code, List<String> users, List<String> groups) {
		Secured secured = new Secured();
		secured.setCode(code);
		secured.accessibleUsers = users;
		secured.accessibleGroups = groups;
		return secured;
	}

	@Test
	void aDeclarationNamingOnlyNamesThatDoNotExistIsClosedNotOpen() {
		new Seeder(List.of(declared("FINANCE-KB", null, List.of("finance"))), repository, context).seed();

		assertEquals(NOBODY, stored.get("FINANCE-KB"));
	}

	@Test
	void theNamesThatExistAreGrantedAndTheOthersLeftOut() {
		existing.put("group:sales", 12);

		new Seeder(List.of(declared("SHARED-KB", null, List.of("finance", "sales"))), repository, context).seed();

		assertEquals(List.of(12), stored.get("SHARED-KB"));
	}

	@Test
	void aGroupCreatedLaterIsGrantedWhenItIsCreated() {
		Seeder seeder = new Seeder(List.of(declared("FINANCE-KB", null, List.of("finance")),
				declared("OTHER-KB", null, List.of("legal"))), repository, context);
		seeder.seed();
		assertEquals(NOBODY, stored.get("FINANCE-KB"));

		existing.put("group:finance", 31);
		seeder.onAclPrincipalCreated(new AclPrincipalCreatedEvent("group:finance"));

		assertEquals(List.of(31), stored.get("FINANCE-KB"), "granted at once, not at the next start");
		assertEquals(NOBODY, stored.get("OTHER-KB"));
		verify(repository, times(3)).save(any());
		// the stored ACL of before is what the lifecycle compares with, to reach the children
		verify(lifecycle, times(3)).afterStore(any(), any());
	}

	@Test
	void aUserCreatedLaterIsGrantedWhateverTheCaseOfItsName() {
		Seeder seeder = new Seeder(List.of(declared("ADA-KB", List.of("Ada@Acme.com"), null)), repository, context);
		seeder.seed();

		existing.put("user:Ada@Acme.com", 44);
		seeder.onAclPrincipalCreated(new AclPrincipalCreatedEvent("user:ada@acme.com"));

		assertEquals(List.of(44), stored.get("ADA-KB"));
	}

	@Test
	void aPrincipalNoDeclarationNamesChangesNothing() {
		Seeder seeder = new Seeder(List.of(declared("FINANCE-KB", null, List.of("finance"))), repository, context);
		seeder.seed();

		seeder.onAclPrincipalCreated(new AclPrincipalCreatedEvent("group:marketing"));

		verify(repository, times(1)).save(any());
	}

	@Test
	void aRecordOfTheSameCodeCreatedByHandIsNotTouched() {
		Seeder seeder = new Seeder(List.of(declared("FINANCE-KB", null, List.of("finance"))), repository, context);
		when(repository.findById("FINANCE-KB")).thenReturn(Optional.of(new Secured()));

		seeder.onAclPrincipalCreated(new AclPrincipalCreatedEvent("group:finance"));

		verify(repository, never()).save(any());
	}
}
