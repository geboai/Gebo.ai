/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.chat.abstraction.layer.services.impl;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;

import java.lang.reflect.Constructor;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;

import ai.gebo.llms.chat.abstraction.layer.config.GeboChatSessionLifeCycleConfig;

/**
 * Work done in the background for a user resolves them through the security
 * directory. The primary {@link UserDetailsService} reads the local user store, which
 * on the microservices only the service owning the users has: elsewhere it finds
 * nobody.
 */
class BackgroundUserLookupTest {

	@ParameterizedTest
	@CsvSource({ "ai.gebo.llms.chat.abstraction.layer.services.impl.SessionShrinkMessagesReceiver, users",
			"ai.gebo.architecture.humanintheloop.actions.ActionRequestPerformer, accounts",
			"ai.gebo.architecture.agents.conditionevents.services.impl.ConditionEventDispatcher, accounts" })
	void theUserIsResolvedThroughTheSecurityDirectory(String className, String field) throws Exception {
		final Class<?> type = Class.forName(className);
		final UserDetailsService directory = mock(UserDetailsService.class);
		try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
			context.registerBean("customUserDetailsService", UserDetailsService.class,
					() -> mock(UserDetailsService.class), definition -> definition.setPrimary(true));
			context.registerBean("directoryBackedUserDetailsService", UserDetailsService.class, () -> directory);
			registerCollaborators(context, type);
			context.registerBean("subject", type);
			context.refresh();

			final ObjectProvider<?> used = (ObjectProvider<?>) ReflectionTestUtils.getField(context.getBean("subject"),
					field);

			assertSame(directory, used.getIfAvailable());
		}
	}

	/** A mock of every other bean the public constructor asks for. */
	private static void registerCollaborators(AnnotationConfigApplicationContext context, Class<?> type) {
		final Constructor<?> constructor = type.getConstructors()[0];
		for (Class<?> parameter : constructor.getParameterTypes()) {
			if (parameter == GeboChatSessionLifeCycleConfig.class) {
				context.registerBean(GeboChatSessionLifeCycleConfig.class);
			} else if (parameter != ObjectProvider.class) {
				registerMock(context, parameter);
			}
		}
	}

	private static <T> void registerMock(AnnotationConfigApplicationContext context, Class<T> type) {
		context.registerBean(type, () -> mock(type));
	}
}
