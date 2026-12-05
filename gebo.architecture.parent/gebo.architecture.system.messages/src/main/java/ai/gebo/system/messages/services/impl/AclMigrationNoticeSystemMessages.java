/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.system.messages.services.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ai.gebo.acl.IGAclMigrationNotice;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.system.messages.model.SystemMessageAudience;
import ai.gebo.system.messages.services.IGSystemMessagesService;
import ai.gebo.system.messages.services.SystemMessagePublication;

/**
 * What the passage to the ACL-only model leaves the administrators to do, told
 * as a system message for the administrators: shown until each of them
 * dismisses it.
 */
@Component
public class AclMigrationNoticeSystemMessages implements IGAclMigrationNotice {
	private static final Logger LOGGER = LoggerFactory.getLogger(AclMigrationNoticeSystemMessages.class);
	/** The source of the system messages published by the migration. */
	public static final String MESSAGES_SOURCE = "acl-migration";
	private final IGSystemMessagesService messages;

	public AclMigrationNoticeSystemMessages(IGSystemMessagesService messages) {
		this.messages = messages;
	}

	@Override
	public void tellAdministrators(String key, String summary, String detail) {
		LOGGER.debug("ACL migration notice {} for the administrators: {}", key, summary);
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("ACL migration notice {} detail: {}", key, detail);
		}
		messages.publish(new SystemMessagePublication(MESSAGES_SOURCE, key, MsgServerity.warn, summary, detail,
				SystemMessageAudience.ADMINS, true, null));
	}
}
