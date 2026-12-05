package ai.gebo.acl;

/**
 * The rules the ACL of a resource follows when the resource is created and
 * changed. Called by the persistence layer around its inserts and updates, and
 * by the code that stores a resource by other means (seeders, publication).
 *
 * <ul>
 * <li><b>Created without an ACL</b>: it takes its parent's and is marked as
 * inheriting; a root takes the ACL its kind is born with.</li>
 * <li><b>Changed</b>: a child left without an ACL, or marked as inheriting, takes
 * its parent's again.</li>
 * <li><b>After a change of its ACL</b>: the children that inherit take the new
 * one, and theirs in turn.</li>
 * </ul>
 */
public interface IGAclLifecycle {

	/** Applies the creation rule to a resource about to be stored for the first time. */
	public void beforeInsert(IAclGrantedResource resource);

	/**
	 * Applies the change rule to a resource about to be stored again.
	 *
	 * @param resource the resource as it is going to be stored
	 * @param stored   the resource as it is stored now; null when unknown
	 */
	public void beforeUpdate(IAclGrantedResource resource, IAclGrantedResource stored);

	/**
	 * Copies the ACL of a stored resource to the children that inherit it, when it
	 * differs from the one it had.
	 *
	 * @param resource the resource as it was just stored
	 * @param previous the resource as it was stored before; null when it is new or
	 *                 unknown, which copies down in any case
	 */
	public void afterStore(IAclGrantedResource resource, IAclGrantedResource previous);

	/**
	 * The ACL the legacy access lists of a resource stood for: the grants its kind
	 * gave a member of the lists ({@link IGAclClassPolicy#legacyListsGrants}), for
	 * everyone when the flag is true and for each user and group named. A user or a
	 * group that no longer exists is left out and logged.
	 *
	 * @return the alias numbers; empty when the lists name nobody
	 */
	public java.util.List<Integer> aliasesOfLegacyLists(IAclGrantedResource resource, Boolean accessibleToAll,
			java.util.Collection<String> accessibleUsers, java.util.Collection<String> accessibleGroups);

	/**
	 * The parent rule alone, for the records stored before the ACL-only model: a
	 * resource with no ACL takes a copy of its parent's when the parent has one,
	 * and is marked as inheriting. A root is left as it is, without the ACL its kind
	 * is born with: it was readable by nobody. Nothing is stored.
	 *
	 * @return true when the resource took its parent's ACL
	 */
	public boolean inheritFromParent(IAclGrantedResource resource);

	/** Whether the resources of this type have a parent they can take the ACL from. */
	public boolean isHierarchical(Class<?> type);

	/** The parent the resource takes its ACL from; null when it is a root or its kind has no rules. */
	public IAclGrantedResource parentOf(IAclGrantedResource resource);

	/**
	 * The ACL a record stored before the ACL-only model ends with once it is
	 * ported: its own when it has one, else the one its legacy access lists stand
	 * for, else the one its parent ends with. Nothing is stored.
	 *
	 * @return the alias numbers; empty when nothing up to the root names anybody
	 */
	public java.util.List<Integer> aliasesOnceMigrated(IAclGrantedResource resource);

	/**
	 * The ACL that names nobody ({@link IAclGrantedAccess#NONE_ACL_UNIQUE_ID}): what
	 * closes to everybody but the administrators a resource that would otherwise be
	 * born open, or take its parent's ACL.
	 */
	public java.util.List<Integer> nobodyAliases();

	/**
	 * The copy-down of the contents built at publication (folders and documents,
	 * made anew by every crawl and so never stored with a marker): a child with no
	 * ACL of its own takes a copy of its parent's.
	 *
	 * @return true when the child took the parent's ACL
	 */
	public static boolean inherit(IAclGrantedResource child, IAclGrantedResource parent) {
		if (child == null || parent == null || parent.getAclAliases() == null || parent.getAclAliases().isEmpty()
				|| (child.getAclAliases() != null && !child.getAclAliases().isEmpty())) {
			return false;
		}
		child.setAclAliases(new java.util.ArrayList<>(parent.getAclAliases()));
		return true;
	}

	/** Whether two ACLs hold the same alias numbers, whatever their order; null is empty. */
	public static boolean sameAcl(java.util.List<Integer> one, java.util.List<Integer> other) {
		final java.util.Set<Integer> a = one != null ? new java.util.HashSet<>(one) : java.util.Set.of();
		final java.util.Set<Integer> b = other != null ? new java.util.HashSet<>(other) : java.util.Set.of();
		return a.equals(b);
	}
}
