package ai.gebo.acl;

/**
 * A resource that takes the ACL of its parent when it is given none of its own,
 * and records which of the two it has.
 *
 * <p>
 * The alias numbers it stores are always the ones that decide
 * ({@link #getAclAliases()}); the marker only says whether they are a copy of the
 * parent's, to be copied again when the parent's ACL changes, or the resource's
 * own, left alone.
 * </p>
 */
public interface IAclInheritingResource extends IAclGrantedResource {

	/**
	 * Whether the ACL was taken from the parent of the resource, and so follows the
	 * parent when the parent's ACL changes. False or null: the ACL is its own.
	 */
	public Boolean getAclInherited();

	public void setAclInherited(Boolean aclInherited);
}
