/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.acl.AclDecoding;
import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GAclEntry;
import ai.gebo.acl.IAclAliasesDao;
import ai.gebo.acl.IAclGrantedAccess;
import ai.gebo.acl.IGAclCodec;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.services.IGSecurityDirectory;

/**
 * The one place an ACL is translated between entries in clear and stored alias
 * numbers.
 *
 * <p>
 * It asks the directory whether a user or a group exists, so it works unchanged
 * on a service that reaches the user store remotely, and it keeps the alias
 * records through {@link IAclAliasesDao}, which is local or remote in the same
 * way.
 * </p>
 */
@Service
public class GAclCodecImpl implements IGAclCodec {
	private static final Logger LOGGER = LoggerFactory.getLogger(GAclCodecImpl.class);
	private final IAclAliasesDao aliasesDao;
	private final IGSecurityDirectory directory;

	public GAclCodecImpl(IAclAliasesDao aliasesDao, IGSecurityDirectory directory) {
		this.aliasesDao = aliasesDao;
		this.directory = directory;
	}

	@Override
	public List<Integer> toAliases(List<GAclEntry> entries) {
		final Set<Integer> aliases = new LinkedHashSet<>();
		if (entries == null || entries.isEmpty()) {
			LOGGER.debug("ACL encoding: no entries, the ACL is empty");
			return new ArrayList<>();
		}
		// asked once, and only when an entry names a group
		List<UsersGroup> groups = null;
		for (GAclEntry entry : entries) {
			if (entry == null || entry.getAclGrantedUniqueId() == null || entry.getAclGrantedUniqueId().isBlank()) {
				throw new IllegalArgumentException("An ACL entry without a principal");
			}
			if (entry.getGrant() == null) {
				throw new IllegalArgumentException(
						"The ACL entry of '" + entry.getAclGrantedUniqueId() + "' has no grant");
			}
			final String principal = entry.getAclGrantedUniqueId();
			Integer alias = aliasesDao.findAlias(entry);
			if (alias == null) {
				// Only a principal with no alias record yet is asked to the directory: an entry
				// that has one was valid when it was granted, and an object whose ACL still
				// names a user or a group removed since must stay saveable.
				if (principal.startsWith(GROUP_PREFIX) && groups == null) {
					groups = directory.findAllGroups();
				}
				if (!exists(principal, groups)) {
					throw new IllegalArgumentException("The ACL entry names '" + principal
							+ "', which is not a user, a group, 'everyone' or 'none' of this installation");
				}
				alias = aliasesDao.addAcl(new GAclEntry(principal, entry.getGrant()));
				LOGGER.debug("ACL encoding: alias {} created for {} {}", alias, principal, entry.getGrant());
			}
			aliases.add(alias);
		}
		LOGGER.debug("ACL encoding: {} entries encoded as {} aliases", entries.size(), aliases.size());
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("ACL encoding: {} => {}", entries, aliases);
		}
		return new ArrayList<>(aliases);
	}

	/** Whether the principal is one this installation knows. */
	private boolean exists(String principal, List<UsersGroup> groups) {
		if (IAclGrantedAccess.EVERYONE_ACL_UNIQUE_ID.equals(principal)
				|| IAclGrantedAccess.NONE_ACL_UNIQUE_ID.equals(principal)) {
			return true;
		}
		if (principal.startsWith(USER_PREFIX)) {
			final String username = principal.substring(USER_PREFIX.length());
			return !username.isBlank() && directory.findUserByUsername(username) != null;
		}
		if (principal.startsWith(GROUP_PREFIX)) {
			final String code = principal.substring(GROUP_PREFIX.length());
			return groups != null && groups.stream().anyMatch(group -> code.equals(group.getCode()));
		}
		return false;
	}

	@Override
	public AclDecoding toEntries(List<Integer> aliases) {
		final AclDecoding decoding = new AclDecoding();
		if (aliases == null || aliases.isEmpty()) {
			LOGGER.debug("ACL decoding: no aliases, the ACL is empty");
			return decoding;
		}
		for (Integer alias : new LinkedHashSet<>(aliases)) {
			final GAclEntry entry = alias != null ? aliasesDao.findAcl(alias.intValue()) : null;
			if (entry != null) {
				decoding.getEntries().add(entry);
			} else if (alias != null) {
				decoding.getUnresolvedAliases().add(alias);
			}
		}
		LOGGER.debug("ACL decoding: {} aliases decoded as {} entries, {} answer to no record", aliases.size(),
				decoding.getEntries().size(), decoding.getUnresolvedAliases().size());
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("ACL decoding: {} => {} unresolved {}", aliases, decoding.getEntries(),
					decoding.getUnresolvedAliases());
		}
		return decoding;
	}

	@Override
	public List<GAclEntry> fromLists(Boolean accessibleToAll, Collection<String> accessibleUsers,
			Collection<String> accessibleGroups, Collection<AclGrantType> grants) {
		final Set<GAclEntry> entries = new LinkedHashSet<>();
		if (grants == null || grants.isEmpty()) {
			LOGGER.debug("ACL from the access lists: no grant asked, the ACL is empty");
			return new ArrayList<>();
		}
		final List<String> principals = new ArrayList<>();
		if (Boolean.TRUE.equals(accessibleToAll)) {
			principals.add(IAclGrantedAccess.EVERYONE_ACL_UNIQUE_ID);
		}
		if (accessibleUsers != null) {
			accessibleUsers.stream().filter(name -> name != null && !name.isBlank())
					.forEach(name -> principals.add(IGAclCodec.userPrincipal(name)));
		}
		if (accessibleGroups != null) {
			accessibleGroups.stream().filter(code -> code != null && !code.isBlank())
					.forEach(code -> principals.add(IGAclCodec.groupPrincipal(code)));
		}
		for (String principal : principals) {
			for (AclGrantType grant : grants) {
				entries.add(new GAclEntry(principal, grant));
			}
		}
		LOGGER.debug("ACL from the access lists: everyone={}, {} users, {} groups, {} grants => {} entries",
				Boolean.TRUE.equals(accessibleToAll), accessibleUsers != null ? accessibleUsers.size() : 0,
				accessibleGroups != null ? accessibleGroups.size() : 0, grants.size(), entries.size());
		return new ArrayList<>(entries);
	}
}
