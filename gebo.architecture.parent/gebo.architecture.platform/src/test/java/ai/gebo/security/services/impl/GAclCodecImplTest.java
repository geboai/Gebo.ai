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
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.acl.AclDecoding;
import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GAclEntry;
import ai.gebo.acl.IAclAliasesDao;
import ai.gebo.acl.IGAclCodec;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.services.IGSecurityDirectory;

/**
 * An ACL is written and read in clear, and stored as alias numbers: the codec is
 * the one place that goes from one form to the other.
 */
class GAclCodecImplTest {

	/** An alias store in memory: numbers from 1, one per principal and grant. */
	private static class AliasStore implements IAclAliasesDao {
		final Map<Integer, GAclEntry> records = new LinkedHashMap<>();
		int added = 0;

		@Override
		public int addAcl(GAclEntry entry) {
			added++;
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
	private IGSecurityDirectory directory;
	private GAclCodecImpl codec;

	@BeforeEach
	void setUp() {
		store = new AliasStore();
		directory = mock(IGSecurityDirectory.class);
		when(directory.findUserByUsername("ada")).thenReturn(mock(UserInfos.class));
		UsersGroup sales = new UsersGroup();
		sales.setCode("sales");
		when(directory.findAllGroups()).thenReturn(List.of(sales));
		codec = new GAclCodecImpl(store, directory);
	}

	private static GAclEntry entry(String principal, AclGrantType grant) {
		return new GAclEntry(principal, grant);
	}

	@Test
	void anEmptyAclIsAValidAclInBothForms() {
		assertThat(codec.toAliases(null)).isEmpty();
		assertThat(codec.toAliases(List.of())).isEmpty();
		assertThat(codec.toEntries(null).getEntries()).isEmpty();
		assertThat(codec.toEntries(List.of()).getUnresolvedAliases()).isEmpty();
		verify(directory, never()).findAllGroups();
	}

	@Test
	void everyKindOfPrincipalIsEncodedAndItsAliasCreatedOnce() {
		List<GAclEntry> acl = List.of(entry("user:ada", AclGrantType.READ), entry("group:sales", AclGrantType.READ),
				entry("group:sales", AclGrantType.WRITE), GAclEntry.EVERYONE_READ_ACCESS,
				GAclEntry.NONE_READ_ACCESS);

		List<Integer> aliases = codec.toAliases(acl);
		List<Integer> again = codec.toAliases(acl);

		assertThat(aliases).hasSize(5).doesNotHaveDuplicates();
		assertThat(again).as("the same entries give the same aliases").isEqualTo(aliases);
		assertThat(store.added).as("an alias record is created once").isEqualTo(5);
		assertThat(codec.toEntries(aliases).getEntries()).containsExactlyElementsOf(acl);
	}

	@Test
	void aRepeatedEntryGivesOneAlias() {
		List<Integer> aliases = codec
				.toAliases(List.of(entry("user:ada", AclGrantType.READ), entry("user:ada", AclGrantType.READ)));

		assertThat(aliases).hasSize(1);
	}

	@Test
	void theGroupsAreAskedOnceAndOnlyWhenAGroupIsNamed() {
		codec.toAliases(List.of(entry("user:ada", AclGrantType.READ)));
		verify(directory, never()).findAllGroups();

		codec.toAliases(List.of(entry("group:sales", AclGrantType.READ), entry("group:sales", AclGrantType.EXECUTE)));
		verify(directory, times(1)).findAllGroups();
	}

	@Test
	void anUnknownPrincipalIsRefusedAndNothingIsCreatedForIt() {
		for (String unknown : List.of("user:nobody-here", "group:not-a-group", "user:", "robot:r2", "ada")) {
			assertThatThrownBy(() -> codec.toAliases(List.of(entry(unknown, AclGrantType.READ))))
					.as(unknown).isInstanceOf(IllegalArgumentException.class).hasMessageContaining(unknown);
		}
		assertThat(store.records).isEmpty();
	}

	@Test
	void anEntryGrantedBeforeItsUserWasRemovedIsStillEncoded() {
		List<GAclEntry> acl = List.of(entry("user:ada", AclGrantType.READ));
		List<Integer> aliases = codec.toAliases(acl);
		when(directory.findUserByUsername("ada")).thenReturn(null);

		assertThat(codec.toAliases(acl)).as("the object stays saveable").isEqualTo(aliases);
		assertThatThrownBy(() -> codec.toAliases(List.of(entry("user:ada", AclGrantType.WRITE))))
				.as("but nothing new is granted to it").isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void anEntryWithoutPrincipalOrGrantIsRefused() {
		assertThatThrownBy(() -> codec.toAliases(List.of(entry(null, AclGrantType.READ))))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> codec.toAliases(List.of(entry("user:ada", null))))
				.isInstanceOf(IllegalArgumentException.class).hasMessageContaining("user:ada");
		List<GAclEntry> withNull = new ArrayList<>();
		withNull.add(null);
		assertThatThrownBy(() -> codec.toAliases(withNull)).isInstanceOf(IllegalArgumentException.class);
		verify(directory, never()).findUserByUsername(anyString());
	}

	@Test
	void anAliasWithoutRecordIsReportedNotShown() {
		List<Integer> aliases = codec.toAliases(List.of(entry("user:ada", AclGrantType.READ)));
		List<Integer> stored = new ArrayList<>(aliases);
		stored.add(999);
		stored.add(null);

		AclDecoding decoding = codec.toEntries(stored);

		assertThat(decoding.getEntries()).containsExactly(entry("user:ada", AclGrantType.READ));
		assertThat(decoding.getUnresolvedAliases()).containsExactly(999);
	}

	@Test
	void theAccessListsBecomeOneEntryPerPrincipalAndGrant() {
		List<GAclEntry> acl = codec.fromLists(true, List.of("ada", " ", "ada"), List.of("sales"),
				List.of(AclGrantType.READ, AclGrantType.EXECUTE));

		assertThat(acl).containsExactly(GAclEntry.EVERYONE_READ_ACCESS, GAclEntry.EVERYONE_EXECUTE_ACCESS,
				entry(IGAclCodec.userPrincipal("ada"), AclGrantType.READ),
				entry(IGAclCodec.userPrincipal("ada"), AclGrantType.EXECUTE),
				entry(IGAclCodec.groupPrincipal("sales"), AclGrantType.READ),
				entry(IGAclCodec.groupPrincipal("sales"), AclGrantType.EXECUTE));
	}

	@Test
	void emptyAccessListsOrNoGrantGiveAnEmptyAcl() {
		assertThat(codec.fromLists(null, null, null, List.of(AclGrantType.READ))).isEmpty();
		assertThat(codec.fromLists(false, List.of(), List.of(), List.of(AclGrantType.READ))).isEmpty();
		assertThat(codec.fromLists(true, List.of("ada"), null, List.of())).isEmpty();
		assertThat(codec.fromLists(true, List.of("ada"), null, null)).isEmpty();
	}

	@Test
	void aNameRemovedSinceItWasGrantedKeepsItsAliasButIsNotThere() {
		final UserInfos ada = mock(UserInfos.class);
		when(ada.getUsername()).thenReturn("ada");
		when(directory.findUserByUsername("ada")).thenReturn(ada);
		when(directory.findUserByUsername("Ada")).thenReturn(ada);
		final GAclSupportImpl support = new GAclSupportImpl(codec, store, null, directory, null);
		store.addAcl(entry("group:retired", AclGrantType.READ));
		store.addAcl(entry("user:left", AclGrantType.READ));

		assertThat(support.aliasesFor(false, List.of("left"), List.of("retired"), AclGrantType.READ))
				.as("an old ACL naming them is still saved").hasSize(2);
		final var there = support.existing(List.of("ada", "Ada", "left"), List.of("sales", "retired"));
		assertThat(there.users()).containsExactly("ada");
		assertThat(there.groups()).containsExactly("sales");
	}
}
