/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services;

import java.util.Collection;
import java.util.List;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclGrantedResource;

/**
 * What the code that writes and reads ACLs needs beside the checks of
 * {@link IGSecurityService}: the alias numbers of the people a resource is
 * given to, the check for a user who is not the current one, and who an ACL
 * names, for a reader.
 */
public interface IGAclSupport {

	/**
	 * Who an ACL names, read for a person or a log; alias numbers that stand for
	 * nothing are left out.
	 */
	public record AclDescription(boolean everyone, List<String> users, List<String> groups, boolean nobody) {
		/** Whether the ACL names no one at all. */
		public boolean isEmpty() {
			return !everyone && users.isEmpty() && groups.isEmpty() && !nobody;
		}
	}

	public record AclGrantDescription(AclDescription aclDescription, AclGrantType grant) {

	}

	/**
	 * The alias numbers granting the given grants to everyone (when asked), to the
	 * users and to the groups named. A user or a group that does not exist is left
	 * out and logged: one stale name must not fail the whole grant.
	 *
	 * @return the alias numbers, without repetitions, never null
	 */
	public List<Integer> aliasesFor(boolean everyone, Collection<String> usernames, Collection<String> groupCodes,
			AclGrantType... grants);

	/**
	 * Which of the users and of the groups named are there now. The alias numbers do not
	 * tell it: {@link #aliasesFor} keeps the ones of a user or a group removed since it was
	 * granted something, so that an old ACL can still be saved. Who writes a new grant from
	 * names it was given, as a model's, asks this first.
	 */
	public default AclDescription existing(Collection<String> usernames, Collection<String> groupCodes) {
		return describe(aliasesFor(false, usernames, groupCodes, AclGrantType.READ), AclGrantType.READ);
	}

	/** The alias numbers granting the grants to everyone. */
	public default List<Integer> everyone(AclGrantType... grants) {
		return aliasesFor(true, null, null, grants);
	}

	/**
	 * Applies the creation rule to a resource that is not stored through the
	 * persistence manager (declared in code, or inserted by its own repository): it
	 * takes its parent's ACL, or the one its kind is born with, when it has none.
	 */
	public void applyCreationRule(IAclGrantedResource resource);

	/** The two ACLs as one, without repetitions; null counts as empty. */
	public List<Integer> merge(List<Integer> acl, List<Integer> more);

	/**
	 * Whether the named user is granted one of the grants by the ACL of the
	 * resource. The check {@link IGSecurityService#isCanDoAction} makes for the
	 * current user, for any user; a role opens nothing here.
	 */
	public boolean isGranted(String username, IAclGrantedResource resource, AclGrantType... grants);

	/** Who the ACL of the resource names for the grant; null grant: for any. */
	public AclDescription describe(IAclGrantedResource resource, AclGrantType grant);

	/** Who the alias numbers name for the grant; null grant: for any. */
	public AclDescription describe(List<Integer> aliases, AclGrantType grant);

	public List<AclGrantDescription> grantsFor(IAclGrantedResource resource);
}
