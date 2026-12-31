/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl;

import java.util.Collection;
import ai.gebo.acl.IGAclCodec;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GAclEntry;
import ai.gebo.acl.IAclAliasesDao;
import ai.gebo.acl.IAclGrantedAccess;
import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.acl.IGAclClassPolicy;
import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.model.IGObjectWithSecurity;

/**
 * The creation, change and copy-down rules of the ACLs (see
 * {@link IGAclLifecycle}), over the policies the modules register for their
 * kinds of resource ({@link IGAclClassPolicy}).
 */
@Service
public class GAclLifecycleImpl implements IGAclLifecycle {
	private static final Logger LOGGER = LoggerFactory.getLogger(GAclLifecycleImpl.class);
	/** A chain of parents longer than this is a loop in the data, not a hierarchy. */
	static final int MAX_DEPTH = 64;
	private final ObjectProvider<IGAclClassPolicy> policies;
	private final ObjectProvider<IAclAliasesDao> aliasesDao;
	private final java.util.Map<AclGrantType, Integer> everyoneAliases = new java.util.concurrent.ConcurrentHashMap<>();

	private final ObjectProvider<IGAclCodec> codec;

	public GAclLifecycleImpl(ObjectProvider<IGAclClassPolicy> policies, ObjectProvider<IAclAliasesDao> aliasesDao,
			ObjectProvider<IGAclCodec> codec) {
		this.policies = policies;
		this.aliasesDao = aliasesDao;
		this.codec = codec;
	}

	private IGAclClassPolicy policyOf(IAclGrantedResource resource) {
		if (resource == null) {
			return null;
		}
		for (IGAclClassPolicy policy : policies) {
			if (policy.supports(resource)) {
				return policy;
			}
		}
		return null;
	}

	private static boolean empty(List<Integer> aliases) {
		return aliases == null || aliases.isEmpty();
	}

	private static String describe(IAclGrantedResource resource) {
		return resource.getClass().getSimpleName();
	}

	@Override
	public void beforeInsert(IAclGrantedResource resource) {
		final IGAclClassPolicy policy = policyOf(resource);
		if (policy == null) {
			return;
		}
		if (!takesItsParentAcl(resource)) {
			markOwn(resource);
			return;
		}
		final IAclGrantedResource parent = policy.parentOf(resource);
		if (followsParent(resource, parent)) {
			return;
		}
		if (parent == null && empty(resource.getAclAliases())) {
			final List<Integer> born = everyoneAliases(policy.everyoneGrantsAtCreation(resource));
			if (!born.isEmpty()) {
				resource.setAclAliases(born);
				LOGGER.debug("New {} without ACL: born with the one of its kind, {} aliases", describe(resource),
						born.size());
			} else {
				LOGGER.debug("New {} without ACL: its kind is born with none", describe(resource));
			}
		}
		markOwn(resource);
	}

	@Override
	public void beforeUpdate(IAclGrantedResource resource, IAclGrantedResource stored) {
		final IGAclClassPolicy policy = policyOf(resource);
		if (policy == null) {
			return;
		}
		if (takesItsParentAcl(resource) && followsParent(resource, policy.parentOf(resource))) {
			return;
		}
		markOwn(resource);
	}

	/**
	 * Whether the resource takes the ACL of its parent, if it has one: it has no ACL
	 * or is marked as inheriting. Asked first, for the parent may be kept by another
	 * service: a resource with an ACL of its own is stored without reading it.
	 */
	private static boolean takesItsParentAcl(IAclGrantedResource resource) {
		return empty(resource.getAclAliases()) || resource instanceof IAclInheritingResource inheriting
				&& Boolean.TRUE.equals(inheriting.getAclInherited());
	}

	/**
	 * Gives the resource its parent's ACL when it has a parent and either has no ACL
	 * or is marked as inheriting. True when it did.
	 */
	private boolean followsParent(IAclGrantedResource resource, IAclGrantedResource parent) {
		if (parent == null || !takesItsParentAcl(resource)) {
			return false;
		}
		resource.setAclAliases(parent.getAclAliases() != null ? new ArrayList<>(parent.getAclAliases()) : null);
		if (resource instanceof IAclInheritingResource inheriting) {
			inheriting.setAclInherited(Boolean.TRUE);
		}
		LOGGER.debug("{} takes the ACL of its parent {}: {} aliases", describe(resource), describe(parent),
				parent.getAclAliases() != null ? parent.getAclAliases().size() : 0);
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("{} inherited aliases: {}", describe(resource), resource.getAclAliases());
		}
		return true;
	}

	private static void markOwn(IAclGrantedResource resource) {
		if (resource instanceof IAclInheritingResource inheriting && inheriting.getAclInherited() == null) {
			inheriting.setAclInherited(Boolean.FALSE);
		}
	}

	/** The alias numbers of "everyone" for the grants, created when missing. */
	private List<Integer> everyoneAliases(List<AclGrantType> grants) {
		final List<Integer> aliases = new ArrayList<>();
		final IAclAliasesDao dao = aliasesDao.getIfAvailable();
		if (dao == null || grants == null) {
			return aliases;
		}
		for (AclGrantType grant : grants) {
			// the alias of a preset never changes: asked to the store once per grant
			Integer alias = everyoneAliases.get(grant);
			if (alias == null) {
				final GAclEntry entry = new GAclEntry(IAclGrantedAccess.EVERYONE_ACL_UNIQUE_ID, grant);
				alias = dao.findAlias(entry);
				if (alias == null) {
					alias = dao.addAcl(entry);
				}
				everyoneAliases.put(grant, alias);
			}
			if (!aliases.contains(alias)) {
				aliases.add(alias);
			}
		}
		return aliases;
	}

	@Override
	public boolean inheritFromParent(IAclGrantedResource resource) {
		final IGAclClassPolicy policy = policyOf(resource);
		if (policy == null || !empty(resource.getAclAliases())) {
			return false;
		}
		final IAclGrantedResource parent = policy.parentOf(resource);
		if (parent == null || empty(parent.getAclAliases())) {
			LOGGER.debug("{} without ACL: no parent with an ACL to take, left without", describe(resource));
			return false;
		}
		return followsParent(resource, parent);
	}

	@Override
	public boolean isHierarchical(Class<?> type) {
		for (IGAclClassPolicy policy : policies) {
			if (policy.isHierarchical(type)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public IAclGrantedResource parentOf(IAclGrantedResource resource) {
		final IGAclClassPolicy policy = policyOf(resource);
		return policy != null ? policy.parentOf(resource) : null;
	}

	@Override
	public List<Integer> aliasesOnceMigrated(IAclGrantedResource resource) {
		IAclGrantedResource current = resource;
		for (int depth = 0; current != null && depth <= MAX_DEPTH; depth++) {
			if (!empty(current.getAclAliases())) {
				return new ArrayList<>(current.getAclAliases());
			}
			if (current instanceof IGObjectWithSecurity lists) {
				final List<Integer> ofTheLists = aliasesOfLegacyLists(current, lists.getAccessibleToAll(),
						lists.getAccessibleUsers(), lists.getAccessibleGroups());
				if (!ofTheLists.isEmpty()) {
					return ofTheLists;
				}
			}
			// neither an ACL nor lists that name anybody: it takes its parent's
			current = parentOf(current);
		}
		return new ArrayList<>();
	}

	@Override
	public List<Integer> nobodyAliases() {
		final List<Integer> aliases = new ArrayList<>();
		final IAclAliasesDao dao = aliasesDao.getIfAvailable();
		if (dao != null) {
			Integer alias = dao.findAlias(GAclEntry.NONE_READ_ACCESS);
			if (alias == null) {
				alias = dao.addAcl(GAclEntry.NONE_READ_ACCESS);
			}
			aliases.add(alias);
		}
		return aliases;
	}

	@Override
	public List<Integer> aliasesOfLegacyLists(IAclGrantedResource resource, Boolean accessibleToAll,
			Collection<String> accessibleUsers, Collection<String> accessibleGroups) {
		final List<Integer> aliases = new ArrayList<>();
		final IGAclCodec translator = codec.getIfAvailable();
		if (translator == null || resource == null) {
			return aliases;
		}
		final IGAclClassPolicy policy = policyOf(resource);
		final List<AclGrantType> grants = policy != null ? policy.legacyListsGrants(resource)
				: List.of(AclGrantType.READ, AclGrantType.WRITE, AclGrantType.EXECUTE);
		int unknown = 0;
		for (GAclEntry entry : translator.fromLists(accessibleToAll, accessibleUsers, accessibleGroups, grants)) {
			try {
				// one by one: a name that no longer exists costs its own entries only
				for (Integer alias : translator.toAliases(List.of(entry))) {
					if (!aliases.contains(alias)) {
						aliases.add(alias);
					}
				}
			} catch (IllegalArgumentException gone) {
				unknown++;
				LOGGER.warn("Access lists of a {}: entry left out, {}", describe(resource), gone.getMessage());
			}
		}
		LOGGER.debug("Access lists of a {} (everyone:{}, {} users, {} groups) stand for {} aliases, {} entries left out",
				describe(resource), Boolean.TRUE.equals(accessibleToAll),
				accessibleUsers != null ? accessibleUsers.size() : 0,
				accessibleGroups != null ? accessibleGroups.size() : 0, aliases.size(), unknown);
		return aliases;
	}

	@Override
	public void afterStore(IAclGrantedResource resource, IAclGrantedResource previous) {
		if (resource == null) {
			return;
		}
		if (previous != null && IGAclLifecycle.sameAcl(resource.getAclAliases(), previous.getAclAliases())) {
			return;
		}
		final int copied = copyDown(resource, 0);
		if (copied > 0) {
			LOGGER.debug("The ACL of {} was copied to {} resources below it that inherit", describe(resource), copied);
		}
	}

	private int copyDown(IAclGrantedResource parent, int depth) {
		final IGAclClassPolicy policy = policyOf(parent);
		if (policy == null) {
			return 0;
		}
		if (depth > MAX_DEPTH) {
			LOGGER.error("The hierarchy below a {} is deeper than {} levels: the copy of the ACL stops here",
					describe(parent), MAX_DEPTH);
			return 0;
		}
		int copied = 0;
		for (IAclInheritingResource child : policy.childrenOf(parent)) {
			if (!Boolean.TRUE.equals(child.getAclInherited())) {
				continue;
			}
			if (!IGAclLifecycle.sameAcl(child.getAclAliases(), parent.getAclAliases())) {
				child.setAclAliases(parent.getAclAliases() != null ? new ArrayList<>(parent.getAclAliases()) : null);
				final IGAclClassPolicy childPolicy = policyOf(child);
				(childPolicy != null ? childPolicy : policy).store(child);
				copied++;
				if (LOGGER.isTraceEnabled()) {
					LOGGER.trace("{} follows its parent {}: aliases {}", describe(child), describe(parent),
							child.getAclAliases());
				}
			}
			// its own children may still hold an older copy, whether or not this one did
			copied += copyDown(child, depth + 1);
		}
		return copied;
	}
}
