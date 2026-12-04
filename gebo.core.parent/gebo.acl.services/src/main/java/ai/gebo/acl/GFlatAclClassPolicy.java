package ai.gebo.acl;

import java.util.List;

/**
 * The policy of a kind of resource that is a root with nothing below it: it says
 * only which ACL the kind is born with and which grants its legacy access lists
 * stood for. A module declares one bean of it per class it owns.
 */
public class GFlatAclClassPolicy implements IGAclClassPolicy {
	private final Class<?> type;
	private final List<AclGrantType> everyoneGrantsAtCreation;
	private final List<AclGrantType> legacyListsGrants;

	/**
	 * @param type                     the class, with its subclasses
	 * @param everyoneGrantsAtCreation what "everyone" may do on a new one created
	 *                                 without an ACL; empty for none
	 * @param legacyListsGrants        what a member of the legacy lists could do
	 */
	public GFlatAclClassPolicy(Class<?> type, List<AclGrantType> everyoneGrantsAtCreation,
			List<AclGrantType> legacyListsGrants) {
		this.type = type;
		this.everyoneGrantsAtCreation = List.copyOf(everyoneGrantsAtCreation);
		this.legacyListsGrants = List.copyOf(legacyListsGrants);
	}

	@Override
	public boolean supports(IAclGrantedResource resource) {
		return type.isInstance(resource);
	}

	@Override
	public List<AclGrantType> everyoneGrantsAtCreation(IAclGrantedResource resource) {
		return everyoneGrantsAtCreation;
	}

	@Override
	public List<AclGrantType> legacyListsGrants(IAclGrantedResource resource) {
		return legacyListsGrants;
	}
}
