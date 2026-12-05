/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl;

import java.util.List;
import java.util.function.Consumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.patterns.GAbstractImplementationsRepositoryPattern;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.services.IGUserAdminHookService;
import ai.gebo.security.services.IGUserAdminHookServiceRepositoryPattern;

/**
 * Finds every {@link IGUserAdminHookService} bean and hands each users
 * administration change to all of them. With no hook at all (the community
 * platform alone) every notify is a no-op.
 */
@Service
public class GUserAdminHookServiceRepositoryPatternImpl
		extends GAbstractImplementationsRepositoryPattern<IGUserAdminHookService>
		implements IGUserAdminHookServiceRepositoryPattern {

	public GUserAdminHookServiceRepositoryPatternImpl(
			@Autowired(required = false) List<IGUserAdminHookService> implementations) {
		super(implementations);
	}

	@Override
	public String getCodeValue(IGUserAdminHookService x) {
		return x.getId();
	}

	@Override
	public void notifyUserCreated(UserInfos user) {
		notifyAll("onUserCreated", user != null ? user.getUsername() : null, x -> x.onUserCreated(user));
	}

	@Override
	public void notifyUserModified(UserInfos user) {
		notifyAll("onUserModified", user != null ? user.getUsername() : null, x -> x.onUserModified(user));
	}

	@Override
	public void notifyUserDisabled(UserInfos user) {
		notifyAll("onUserDisabled", user != null ? user.getUsername() : null, x -> x.onUserDisabled(user));
	}

	@Override
	public void notifyUserDeleted(String username) {
		notifyAll("onUserDeleted", username, x -> x.onUserDeleted(username));
	}

	@Override
	public void notifyGroupCreated(UsersGroup group) {
		notifyAll("onGroupCreated", group != null ? group.getCode() : null, x -> x.onGroupCreated(group));
	}

	@Override
	public void notifyGroupModified(UsersGroup group) {
		notifyAll("onGroupModified", group != null ? group.getCode() : null, x -> x.onGroupModified(group));
	}

	@Override
	public void notifyGroupDeleted(String code) {
		notifyAll("onGroupDeleted", code, x -> x.onGroupDeleted(code));
	}

	/**
	 * Calls every hook in turn. One that throws is logged and the next is called:
	 * the change it is told of is already stored and must reach the others.
	 */
	private void notifyAll(String callback, String subject, Consumer<IGUserAdminHookService> call) {
		for (IGUserAdminHookService hook : getImplementations()) {
			try {
				call.accept(hook);
			} catch (RuntimeException e) {
				LOGGER.error("The users administration hook " + hook.getId() + " failed in " + callback + " for "
						+ subject, e);
			}
		}
	}
}
