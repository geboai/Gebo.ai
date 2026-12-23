/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.conditionevents.services.impl;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.Set;

import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.security.services.IGAclSupport;
import ai.gebo.security.services.IGSecurityDirectory;

/**
 * The people the conversations of a test are shared with: stands for the ACL of
 * the conversations, which names users, groups or everyone and is read through
 * {@link IGAclSupport#isGranted}. Who an ACL grants is that service's matter;
 * here a test only says who is granted.
 */
final class SharedConversations {
	/** The usernames the ACL of every conversation grants. */
	final Set<String> users = new HashSet<>();
	private final IGAclSupport acl = mock(IGAclSupport.class,
			invocation -> "isGranted".equals(invocation.getMethod().getName())
					? (Object) users.contains(invocation.getArgument(0))
					: null);

	/** The responders' check reading the sharing from here. */
	ConditionRespondersAuthorizationImpl responders(ObjectProvider<IGSecurityDirectory> directory) {
		@SuppressWarnings("unchecked")
		final ObjectProvider<IGAclSupport> provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(acl);
		return new ConditionRespondersAuthorizationImpl(directory, provider);
	}
}
