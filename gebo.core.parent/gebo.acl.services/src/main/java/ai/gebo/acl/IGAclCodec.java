package ai.gebo.acl;

import java.util.Collection;
import java.util.List;

/**
 * Translates an ACL between its two forms.
 *
 * <ul>
 * <li><b>In clear</b>: a list of {@link GAclEntry}, each a principal
 * ({@code user:<username>}, {@code group:<code>},
 * {@link IAclGrantedAccess#EVERYONE_ACL_UNIQUE_ID},
 * {@link IAclGrantedAccess#NONE_ACL_UNIQUE_ID}) and a grant. This is the form
 * people and clients read and write.</li>
 * <li><b>Stored</b>: the list of alias numbers a resource keeps in
 * {@link IAclGrantedResource#getAclAliases()}, which the content filters
 * compare.</li>
 * </ul>
 *
 * An empty ACL is a valid ACL in both forms: the resource has none of its own.
 */
public interface IGAclCodec {

	/** The prefix of a user principal: {@code user:<username>}. */
	public static final String USER_PREFIX = "user:";
	/** The prefix of a group principal: {@code group:<code>}. */
	public static final String GROUP_PREFIX = "group:";

	/**
	 * The stored form of the given entries, without repetitions, in the order of
	 * the entries. The alias record of an entry is created when the principal
	 * exists and has no record for that grant yet.
	 *
	 * @param entries the ACL in clear; null or empty gives the empty list
	 * @return the alias numbers, never null
	 * @throws IllegalArgumentException when an entry has no principal or no grant,
	 *                                  or names a principal that does not exist and
	 *                                  has no alias record from when it did
	 */
	public List<Integer> toAliases(List<GAclEntry> entries);

	/**
	 * The entries the given alias numbers stand for.
	 *
	 * @param aliases the stored ACL; null or empty gives an empty result
	 * @return the entries found, and the numbers no record answers to any more
	 */
	public AclDecoding toEntries(List<Integer> aliases);

	/**
	 * The ACL the legacy access lists stand for: one entry per grant for
	 * "everyone" when {@code accessibleToAll} is true, and for each user and group
	 * listed. Names are not checked here; {@link #toAliases(List)} does that.
	 *
	 * @param accessibleToAll  the legacy "everyone" flag; null counts as false
	 * @param accessibleUsers  usernames; null counts as none
	 * @param accessibleGroups group codes; null counts as none
	 * @param grants           the grants each of them receives
	 * @return the entries, without repetitions, never null
	 */
	public List<GAclEntry> fromLists(Boolean accessibleToAll, Collection<String> accessibleUsers,
			Collection<String> accessibleGroups, Collection<AclGrantType> grants);

	/** The principal of a user. */
	public static String userPrincipal(String username) {
		return USER_PREFIX + username;
	}

	/** The principal of a group. */
	public static String groupPrincipal(String groupCode) {
		return GROUP_PREFIX + groupCode;
	}
}
