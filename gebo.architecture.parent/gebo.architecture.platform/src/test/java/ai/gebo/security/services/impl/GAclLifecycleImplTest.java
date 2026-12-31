/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GAclEntry;
import ai.gebo.acl.IAclAliasesDao;
import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.acl.IGAclClassPolicy;
import ai.gebo.acl.IGAclCodec;
import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.services.IGSecurityDirectory;

/**
 * The rules an ACL follows when its record is created, changed and stored: a
 * root is born with the ACL of its kind, a child takes its parent's and follows
 * it until it is given its own.
 */
class GAclLifecycleImplTest {

	/** A record in a tree, carrying an ACL. */
	private static class Node implements IAclInheritingResource {
		final String name;
		final Node parent;
		final List<Node> children = new ArrayList<>();
		List<Integer> aclAliases = null;
		Boolean aclInherited = null;

		Node(String name, Node parent) {
			this.name = name;
			this.parent = parent;
			if (parent != null) {
				parent.children.add(this);
			}
		}

		@Override
		public List<Integer> getAclAliases() {
			return aclAliases;
		}

		@Override
		public void setAclAliases(List<Integer> acl) {
			this.aclAliases = acl;
		}

		@Override
		public Boolean getAclInherited() {
			return aclInherited;
		}

		@Override
		public void setAclInherited(Boolean inherited) {
			this.aclInherited = inherited;
		}
	}

	/** Something secured no policy speaks for. */
	private static class Stranger implements IAclGrantedResource {
		List<Integer> aclAliases = null;

		@Override
		public List<Integer> getAclAliases() {
			return aclAliases;
		}

		@Override
		public void setAclAliases(List<Integer> acl) {
			this.aclAliases = acl;
		}
	}

	/** An alias store in memory. */
	private static class AliasStore implements IAclAliasesDao {
		final Map<Integer, GAclEntry> records = new LinkedHashMap<>();

		@Override
		public int addAcl(GAclEntry entry) {
			int alias = records.size() + 1;
			records.put(alias, new GAclEntry(entry.getAclGrantedUniqueId(), entry.getGrant()));
			return alias;
		}

		@Override
		public GAclEntry findAcl(int alias) {
			return records.get(alias);
		}

		@Override
		public Integer findAlias(GAclEntry entry) {
			return records.entrySet().stream().filter(record -> record.getValue().equals(entry))
					.map(Map.Entry::getKey).findFirst().orElse(null);
		}

		@Override
		public void removeAcl(int alias) {
			records.remove(alias);
		}

		@Override
		public List<Integer> findAliasesByAclGrantedUniqueId(String id) {
			throw new UnsupportedOperationException();
		}

		@Override
		public List<Integer> findAliasesByAclGrantedUniqueIdAndAclGrantType(String id, AclGrantType grant) {
			throw new UnsupportedOperationException();
		}

		@Override
		public List<Integer> findAliasesByAclGrantedUniqueIdIn(List<String> ids) {
			throw new UnsupportedOperationException();
		}

		@Override
		public List<Integer> findAliasesByAclGrantedUniqueIdInAndAclGrantType(List<String> ids, AclGrantType grant) {
			throw new UnsupportedOperationException();
		}
	}

	private AliasStore store;
	private final List<Node> stored = new ArrayList<>();
	private GAclLifecycleImpl lifecycle;
	private GAclCodecImpl codec;

	@SuppressWarnings("unchecked")
	private static <T> ObjectProvider<T> provider(T bean) {
		final ObjectProvider<T> provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(bean);
		when(provider.iterator()).thenAnswer(call -> List.of(bean).iterator());
		return provider;
	}

	@BeforeEach
	void setUp() {
		store = new AliasStore();
		final IGSecurityDirectory directory = mock(IGSecurityDirectory.class);
		when(directory.findUserByUsername("ada")).thenReturn(mock(UserInfos.class));
		final UsersGroup sales = new UsersGroup();
		sales.setCode("sales");
		when(directory.findAllGroups()).thenReturn(List.of(sales));
		codec = new GAclCodecImpl(store, directory);
		final IGAclClassPolicy policy = new IGAclClassPolicy() {
			@Override
			public boolean supports(IAclGrantedResource resource) {
				return resource instanceof Node;
			}

			@Override
			public boolean isHierarchical(Class<?> type) {
				return Node.class.isAssignableFrom(type);
			}

			@Override
			public IAclGrantedResource parentOf(IAclGrantedResource resource) {
				return ((Node) resource).parent;
			}

			@Override
			public List<? extends IAclInheritingResource> childrenOf(IAclGrantedResource resource) {
				return ((Node) resource).children;
			}

			@Override
			public void store(IAclInheritingResource child) {
				stored.add((Node) child);
			}

			@Override
			public List<AclGrantType> everyoneGrantsAtCreation(IAclGrantedResource resource) {
				return List.of(AclGrantType.READ, AclGrantType.EXECUTE);
			}

			@Override
			public List<AclGrantType> legacyListsGrants(IAclGrantedResource resource) {
				return List.of(AclGrantType.READ);
			}
		};
		lifecycle = new GAclLifecycleImpl(provider(policy), provider((IAclAliasesDao) store),
				provider((IGAclCodec) codec));
	}

	private List<GAclEntry> entries(IAclGrantedResource resource) {
		return codec.toEntries(resource.getAclAliases()).getEntries();
	}

	private List<Integer> aliases(GAclEntry... acl) {
		return codec.toAliases(List.of(acl));
	}

	private static GAclEntry ada(AclGrantType grant) {
		return new GAclEntry(IGAclCodec.userPrincipal("ada"), grant);
	}

	@Test
	void aRootCreatedWithoutAclIsBornWithTheOneOfItsKind() {
		final Node root = new Node("root", null);

		lifecycle.beforeInsert(root);

		assertThat(entries(root)).containsExactly(GAclEntry.EVERYONE_READ_ACCESS, GAclEntry.EVERYONE_EXECUTE_ACCESS);
		assertThat(root.aclInherited).isFalse();
	}

	@Test
	void aRootCreatedWithAnAclKeepsIt() {
		final Node root = new Node("root", null);
		root.aclAliases = aliases(ada(AclGrantType.READ));

		lifecycle.beforeInsert(root);

		assertThat(entries(root)).containsExactly(ada(AclGrantType.READ));
		assertThat(root.aclInherited).isFalse();
	}

	@Test
	void aRootClosedToEverybodyStaysClosed() {
		final Node root = new Node("root", null);
		root.aclAliases = lifecycle.nobodyAliases();

		lifecycle.beforeInsert(root);

		assertThat(entries(root)).containsExactly(GAclEntry.NONE_READ_ACCESS);
	}

	@Test
	void aChildCreatedWithoutAclTakesItsParentsAndACopyOfIt() {
		final Node root = new Node("root", null);
		root.aclAliases = aliases(ada(AclGrantType.READ));
		final Node child = new Node("child", root);

		lifecycle.beforeInsert(child);

		assertThat(child.aclAliases).isEqualTo(root.aclAliases).isNotSameAs(root.aclAliases);
		assertThat(child.aclInherited).isTrue();
	}

	@Test
	void aChildCreatedWithItsOwnAclKeepsIt() {
		final Node root = new Node("root", null);
		root.aclAliases = aliases(GAclEntry.EVERYONE_READ_ACCESS);
		final Node child = new Node("child", root);
		child.aclAliases = aliases(ada(AclGrantType.READ));

		lifecycle.beforeInsert(child);

		assertThat(entries(child)).containsExactly(ada(AclGrantType.READ));
		assertThat(child.aclInherited).isFalse();
	}

	@Test
	void aResourceWithItsOwnAclIsStoredWithoutReadingItsParent() {
		final IGAclClassPolicy unreachable = new IGAclClassPolicy() {
			@Override
			public boolean supports(IAclGrantedResource resource) {
				return true;
			}

			@Override
			public IAclGrantedResource parentOf(IAclGrantedResource resource) {
				throw new IllegalStateException("the parent is kept by a service that is down");
			}
		};
		final GAclLifecycleImpl rules = new GAclLifecycleImpl(provider(unreachable), provider((IAclAliasesDao) store),
				provider((IGAclCodec) codec));
		final Node own = new Node("own", null);
		own.aclAliases = aliases(ada(AclGrantType.READ));

		rules.beforeInsert(own);
		rules.beforeUpdate(own, own);

		assertThat(entries(own)).containsExactly(ada(AclGrantType.READ));
		assertThat(own.aclInherited).isFalse();
		own.aclInherited = Boolean.TRUE;
		assertThatThrownBy(() -> rules.beforeUpdate(own, own)).as("one that inherits needs it")
				.isInstanceOf(IllegalStateException.class);
	}

	@Test
	void onAChangeAnInheritingChildTakesItsParentsAgainAndAnEmptiedRootStaysEmpty() {
		final Node root = new Node("root", null);
		root.aclAliases = new ArrayList<>();
		root.aclInherited = Boolean.FALSE;
		lifecycle.beforeUpdate(root, root);
		assertThat(root.aclAliases).as("an emptied root is not born again").isEmpty();

		root.aclAliases = aliases(ada(AclGrantType.READ));
		final Node child = new Node("child", root);
		child.aclAliases = aliases(GAclEntry.EVERYONE_READ_ACCESS);
		child.aclInherited = Boolean.TRUE;
		lifecycle.beforeUpdate(child, child);
		assertThat(entries(child)).containsExactly(ada(AclGrantType.READ));

		child.aclAliases = new ArrayList<>();
		child.aclInherited = Boolean.FALSE;
		lifecycle.beforeUpdate(child, child);
		assertThat(entries(child)).as("an emptied child goes back to its parent's").containsExactly(ada(AclGrantType.READ));
		assertThat(child.aclInherited).isTrue();
	}

	@Test
	void aChangedAclIsCopiedToEveryLevelThatInheritsAndNotToTheOnesWithTheirOwn() {
		final Node root = new Node("root", null);
		final Node follower = new Node("follower", root);
		final Node grandchild = new Node("grandchild", follower);
		final Node own = new Node("own", root);
		final Node belowOwn = new Node("below-own", own);
		root.aclAliases = aliases(GAclEntry.EVERYONE_READ_ACCESS);
		lifecycle.beforeInsert(follower);
		lifecycle.beforeInsert(grandchild);
		own.aclAliases = aliases(ada(AclGrantType.READ));
		lifecycle.beforeInsert(own);
		lifecycle.beforeInsert(belowOwn);
		final Node before = new Node("before", null);
		before.aclAliases = new ArrayList<>(root.aclAliases);

		root.aclAliases = aliases(ada(AclGrantType.WRITE));
		lifecycle.afterStore(root, before);

		assertThat(entries(follower)).containsExactly(ada(AclGrantType.WRITE));
		assertThat(entries(grandchild)).containsExactly(ada(AclGrantType.WRITE));
		assertThat(entries(own)).containsExactly(ada(AclGrantType.READ));
		assertThat(entries(belowOwn)).containsExactly(ada(AclGrantType.READ));
		assertThat(stored).containsExactly(follower, grandchild);
	}

	@Test
	void anUnchangedAclIsNotCopiedAgain() {
		final Node root = new Node("root", null);
		root.aclAliases = aliases(GAclEntry.EVERYONE_READ_ACCESS);
		final Node child = new Node("child", root);
		lifecycle.beforeInsert(child);
		final Node before = new Node("before", null);
		before.aclAliases = new ArrayList<>(root.aclAliases);

		lifecycle.afterStore(root, before);

		assertThat(stored).isEmpty();
	}

	@Test
	void theAccessListsBecomeTheGrantsTheKindChecksAndAVanishedNameIsLeftOut() {
		final Node root = new Node("root", null);

		final List<Integer> acl = lifecycle.aliasesOfLegacyLists(root, true, List.of("ada", "gone"), List.of("sales"));

		assertThat(codec.toEntries(acl).getEntries()).containsExactly(GAclEntry.EVERYONE_READ_ACCESS,
				ada(AclGrantType.READ), new GAclEntry(IGAclCodec.groupPrincipal("sales"), AclGrantType.READ));
		assertThat(lifecycle.aliasesOfLegacyLists(root, false, null, null)).isEmpty();
	}

	@Test
	void theParentRuleAloneLeavesARootWithoutAclAsItIs() {
		final Node root = new Node("root", null);
		final Node child = new Node("child", root);

		assertThat(lifecycle.inheritFromParent(root)).isFalse();
		assertThat(root.aclAliases).isNull();
		assertThat(lifecycle.inheritFromParent(child)).as("its parent has no ACL to give").isFalse();

		root.aclAliases = aliases(ada(AclGrantType.READ));
		assertThat(lifecycle.inheritFromParent(child)).isTrue();
		assertThat(entries(child)).containsExactly(ada(AclGrantType.READ));
		assertThat(child.aclInherited).isTrue();
		assertThat(lifecycle.isHierarchical(Node.class)).isTrue();
		assertThat(lifecycle.isHierarchical(Stranger.class)).isFalse();
	}

	@Test
	void aRecordNoPolicySpeaksForIsLeftAlone() {
		final Stranger stranger = new Stranger();

		lifecycle.beforeInsert(stranger);
		lifecycle.beforeUpdate(stranger, stranger);
		lifecycle.afterStore(stranger, null);

		assertThat(stranger.aclAliases).isNull();
	}

	@Test
	void theContentsOfAPublicationTakeTheAclAboveThemUnlessTheyHaveTheirOwn() {
		final Stranger folder = new Stranger();
		folder.aclAliases = List.of(4, 5);
		final Stranger document = new Stranger();

		assertThat(IGAclLifecycle.inherit(document, folder)).isTrue();
		assertThat(document.aclAliases).containsExactly(4, 5).isNotSameAs(folder.aclAliases);

		final Stranger own = new Stranger();
		own.aclAliases = List.of(9);
		assertThat(IGAclLifecycle.inherit(own, folder)).isFalse();
		assertThat(own.aclAliases).containsExactly(9);
		assertThat(IGAclLifecycle.inherit(new Stranger(), new Stranger())).isFalse();
	}
}
