/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl;

import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.security.services.ConfigurationAuditSupport;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.acl.AclAccessCheck;
import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GAclEntry;
import ai.gebo.acl.IAclAliasesDao;
import ai.gebo.acl.IAclGrantedAccess;
import ai.gebo.acl.IAclGrantedAccessor;
import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.acl.IGAclCodec;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IAclGrantedAccessorService;
import ai.gebo.security.services.IGAclSupport;
import ai.gebo.security.services.IGSecurityDirectory;

/**
 * {@link IGAclSupport} over the codec, the alias records and the directory.
 */
@Service
public class GAclSupportImpl implements IGAclSupport {
	private static final Logger LOGGER = LoggerFactory.getLogger(GAclSupportImpl.class);
	private final IGAclCodec codec;
	private final IAclAliasesDao aliasesDao;
	private final IAclGrantedAccessorService accessors;
	private final IGSecurityDirectory directory;
	private final IGAclLifecycle lifecycle;

	public GAclSupportImpl(IGAclCodec codec, IAclAliasesDao aliasesDao, IAclGrantedAccessorService accessors,
			IGSecurityDirectory directory, IGAclLifecycle lifecycle) {
		this.lifecycle = lifecycle;
		this.codec = codec;
		this.aliasesDao = aliasesDao;
		this.accessors = accessors;
		this.directory = directory;
		// the audit events of the configuration changes say who an ACL names
		ConfigurationAuditSupport.setAclDescriber(aliases -> describe(aliases, null));
	}

	@Override
	public List<Integer> aliasesFor(boolean everyone, Collection<String> usernames, Collection<String> groupCodes,
			AclGrantType... grants) {
		final Set<Integer> aliases = new LinkedHashSet<>();
		if (grants == null || grants.length == 0) {
			return new ArrayList<>();
		}
		final List<GAclEntry> entries = codec.fromLists(everyone, usernames, groupCodes, List.of(grants));
		for (GAclEntry entry : entries) {
			try {
				// one by one, so that a name that no longer exists costs only its own entry
				aliases.addAll(codec.toAliases(List.of(entry)));
			} catch (IllegalArgumentException unknown) {
				LOGGER.warn("ACL entry left out: {}", unknown.getMessage());
			}
		}
		LOGGER.debug("ACL for everyone:{} users:{} groups:{} grants:{} => {} aliases", everyone,
				usernames != null ? usernames.size() : 0, groupCodes != null ? groupCodes.size() : 0, grants.length,
				aliases.size());
		return new ArrayList<>(aliases);
	}

	@Override
	public void applyCreationRule(IAclGrantedResource resource) {
		if (resource != null) {
			lifecycle.beforeInsert(resource);
		}
	}

	@Override
	public List<Integer> merge(List<Integer> acl, List<Integer> more) {
		final Set<Integer> merged = new LinkedHashSet<>();
		if (acl != null) {
			merged.addAll(acl);
		}
		if (more != null) {
			merged.addAll(more);
		}
		return new ArrayList<>(merged);
	}

	@Override
	public boolean isGranted(String username, IAclGrantedResource resource, AclGrantType... grants) {
		if (username == null || username.isBlank() || resource == null || grants == null || grants.length == 0) {
			return false;
		}
		final UserInfos user = directory.findUserByUsername(username);
		if (user == null) {
			LOGGER.debug("ACL check for an unknown user: refused");
			return false;
		}
		final IAclGrantedAccessor accessor = accessors.fromUser(user);
		for (AclGrantType grant : grants) {
			if (AclAccessCheck.hasAccess(aliasesDao, accessor, resource, grant, false)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public AclDescription existing(Collection<String> usernames, Collection<String> groupCodes) {
		final List<String> users = new ArrayList<>();
		if (usernames != null) {
			// spelled as it is stored: the grant is given to the name as it is written
			usernames.stream().filter(name -> name != null && !name.isBlank()).filter(name -> {
				final UserInfos user = directory.findUserByUsername(name);
				return user != null && name.equals(user.getUsername());
			}).forEach(users::add);
		}
		final List<String> groups = new ArrayList<>();
		if (groupCodes != null && !groupCodes.isEmpty()) {
			final Set<String> there = new LinkedHashSet<>();
			directory.findAllGroups().forEach(group -> there.add(group.getCode()));
			groupCodes.stream().filter(there::contains).forEach(groups::add);
		}
		LOGGER.debug("ACL names looked for in the directory: {} of {} users and {} of {} groups are there",
				users.size(), usernames != null ? usernames.size() : 0, groups.size(),
				groupCodes != null ? groupCodes.size() : 0);
		return new AclDescription(false, users, groups, false);
	}

	@Override
	public AclDescription describe(IAclGrantedResource resource, AclGrantType grant) {
		return describe(resource != null ? resource.getAclAliases() : null, grant);
	}

	@Override
	public AclDescription describe(List<Integer> aliases, AclGrantType grant) {
		boolean everyone = false;
		boolean nobody = false;
		final Set<String> users = new LinkedHashSet<>();
		final Set<String> groups = new LinkedHashSet<>();
		for (GAclEntry entry : codec.toEntries(aliases).getEntries()) {
			if (grant != null && entry.getGrant() != grant) {
				continue;
			}
			final String principal = entry.getAclGrantedUniqueId();
			if (IAclGrantedAccess.EVERYONE_ACL_UNIQUE_ID.equals(principal)) {
				everyone = true;
			} else if (IAclGrantedAccess.NONE_ACL_UNIQUE_ID.equals(principal)) {
				nobody = true;
			} else if (principal != null && principal.startsWith(IGAclCodec.USER_PREFIX)) {
				users.add(principal.substring(IGAclCodec.USER_PREFIX.length()));
			} else if (principal != null && principal.startsWith(IGAclCodec.GROUP_PREFIX)) {
				groups.add(principal.substring(IGAclCodec.GROUP_PREFIX.length()));
			}
		}
		return new AclDescription(everyone, new ArrayList<>(users), new ArrayList<>(groups), nobody);
	}

	@Override
	public List<AclGrantDescription> grantsFor(IAclGrantedResource resource) {
		List<AclGrantDescription> descs = new ArrayList<IGAclSupport.AclGrantDescription>();
		for (AclGrantType grant : AclGrantType.values()) {
			AclDescription description = describe(resource, grant);
			if (!description.isEmpty()) {
				descs.add(new AclGrantDescription(description, grant));
			}
		}
		return descs;
	}
}
