/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.acl;

/**
 * A user or a group now exists in this installation and can be named by an ACL.
 * Published in the application that created it, after its alias numbers were
 * registered, so that what was waiting for the name - a record declared in the
 * configuration that grants it - can be granted at once and not at the next
 * start.
 *
 * @param aclUniqueId the principal: {@code user:<username>} or
 *                    {@code group:<code>}
 */
public record AclPrincipalCreatedEvent(String aclUniqueId) {

	/** Whether the principal is the user of that name; usernames are compared without case. */
	public boolean isUser(String username) {
		return username != null && aclUniqueId != null
				&& aclUniqueId.equalsIgnoreCase(IGAclCodec.userPrincipal(username.trim()));
	}

	/** Whether the principal is the group of that code. */
	public boolean isGroup(String groupCode) {
		return groupCode != null && aclUniqueId != null
				&& aclUniqueId.equals(IGAclCodec.groupPrincipal(groupCode.trim()));
	}
}
