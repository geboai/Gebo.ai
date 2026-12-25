/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services;

import ai.gebo.architecture.patterns.IGImplementationsRepositoryPattern;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.UsersGroup;

/**
 * The {@link IGUserAdminHookService} implementations of the application, and the
 * calls that hand one change to all of them.
 *
 * Each notify method calls the matching callback of every hook, in turn. A hook
 * that throws is logged and skipped: the change is already stored, and the other
 * hooks are still told of it.
 */
public interface IGUserAdminHookServiceRepositoryPattern
		extends IGImplementationsRepositoryPattern<IGUserAdminHookService> {

	public void notifyUserCreated(UserInfos user);

	public void notifyUserModified(UserInfos user);

	public void notifyUserDisabled(UserInfos user);

	public void notifyUserDeleted(String username);

	public void notifyGroupCreated(UsersGroup group);

	public void notifyGroupModified(UsersGroup group);

	public void notifyGroupDeleted(String code);
}
