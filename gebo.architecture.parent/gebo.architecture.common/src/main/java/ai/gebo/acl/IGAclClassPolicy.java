package ai.gebo.acl;

import java.util.List;

/**
 * What the ACL framework has to know about a kind of resource, said by the
 * module that owns it: where it hangs in its hierarchy, and which ACL it is born
 * with. One bean per kind; a resource no policy supports is left as it is saved.
 *
 * <p>
 * The hierarchy is by copy: a resource saved without an ACL takes its parent's
 * (see {@link IAclInheritingResource}), and when a parent's ACL changes it is
 * copied again to the children that took it. A check therefore always reads the
 * alias numbers of the resource itself.
 * </p>
 */
public interface IGAclClassPolicy {

	/** Whether this policy speaks for the resource. */
	public boolean supports(IAclGrantedResource resource);

	/**
	 * Whether the resources of the given type can have a parent
	 * ({@link #parentOf}). False for the flat kinds.
	 */
	public default boolean isHierarchical(Class<?> type) {
		return false;
	}

	/** The parent the resource takes its ACL from; null when it is a root. */
	public default IAclGrantedResource parentOf(IAclGrantedResource resource) {
		return null;
	}

	/**
	 * The direct children of the resource that can take its ACL. The framework
	 * keeps those that are marked as inheriting.
	 */
	public default List<? extends IAclInheritingResource> childrenOf(IAclGrantedResource resource) {
		return List.of();
	}

	/**
	 * Stores a child returned by {@link #childrenOf} after its ACL was copied from
	 * its parent. It must not run the creation and update rules again.
	 */
	public default void store(IAclInheritingResource child) {
		throw new UnsupportedOperationException(getClass().getName() + " returns children and cannot store them");
	}

	/**
	 * The grants "everyone" receives when a root of this kind is created without an
	 * ACL. Empty: it is created without one, for administrators and its creator
	 * only.
	 */
	public default List<AclGrantType> everyoneGrantsAtCreation(IAclGrantedResource resource) {
		return List.of();
	}

	/**
	 * The grants a user or a group named in the legacy access lists receives when
	 * they are converted to an ACL: the grants the checks on this kind ask for.
	 */
	public default List<AclGrantType> legacyListsGrants(IAclGrantedResource resource) {
		return List.of(AclGrantType.READ, AclGrantType.WRITE, AclGrantType.EXECUTE);
	}
}
