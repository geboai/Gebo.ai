/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services;

import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.UsersGroup;

/**
 * A subscriber to the changes {@link IGUsersAdminService} makes to the platform's
 * users and groups: another subsystem that keeps its own view of them (a process
 * engine's identities, an external directory) is told of each change once it is
 * stored.
 *
 * Every implementation registered as a bean is found by
 * {@link IGUserAdminHookServiceRepositoryPattern}, which the users administration
 * service calls after each successful change. A hook is called in the thread of the
 * change, AFTER it is written: it cannot veto it, and an exception it throws is
 * logged and does not undo the change nor stop the other hooks. A hook that must
 * not miss a change therefore also reconciles on its own (at startup, for
 * instance).
 *
 * Every callback has an empty default, so that a hook implements only the events it
 * cares about.
 */
public interface IGUserAdminHookService {

	/**
	 * @return the unique id of this hook, its code in the repository pattern
	 */
	public String getId();

	/**
	 * A user was created: by an administrator, or at its first single sign-on
	 * (automatic onboarding). A user created already disabled comes here too, with
	 * {@link UserInfos#getDisabled()} true.
	 *
	 * @param user the user as stored
	 */
	public default void onUserCreated(UserInfos user) {
	}

	/**
	 * A user was changed: its data, its roles, its login configuration, the e-mail
	 * or permanent id a sign-in recorded, or it was enabled again. A change that
	 * disables the user is reported by {@link #onUserDisabled(UserInfos)} instead.
	 *
	 * @param user the user as stored after the change
	 */
	public default void onUserModified(UserInfos user) {
	}

	/**
	 * A change disabled a user that was enabled.
	 *
	 * @param user the user as stored after the change
	 */
	public default void onUserDisabled(UserInfos user) {
	}

	/**
	 * A user was deleted.
	 *
	 * @param username the username of the deleted user
	 */
	public default void onUserDeleted(String username) {
	}

	/**
	 * A group was created.
	 *
	 * @param group the group as stored, with its members
	 */
	public default void onGroupCreated(UsersGroup group) {
	}

	/**
	 * A group was changed, its members included.
	 *
	 * @param group the group as stored after the change
	 */
	public default void onGroupModified(UsersGroup group) {
	}

	/**
	 * A group was deleted.
	 *
	 * @param code the code of the deleted group
	 */
	public default void onGroupDeleted(String code) {
	}
}
