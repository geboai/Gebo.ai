package ai.gebo.acl;

import java.util.List;

public interface IAclGrantedAccess {
	public static final String EVERYONE_ACL_UNIQUE_ID = "everyone:everyone@gebo.ai";
	/**
	 * The principal nobody is: no user, group or "everyone" holds it. An ACL made
	 * only of entries of this principal has entries, so it is an ACL of its own,
	 * and matches no user: the object is for administrators only.
	 */
	public static final String NONE_ACL_UNIQUE_ID = "none:none@gebo.ai";

	public String getAclUniqueId();

	public String getObjectType();

	public List<Integer> getOwnedAclAliases();
}
