/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.abstraction.layer.functions;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.data.domain.Example;

import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.repository.UserRepository;
import ai.gebo.security.repository.UsersGroupRepository;
import ai.gebo.security.services.IGSecurityService;

/** A wrong group code is told to the model, not answered as a group with nobody. */
class UsersFunctionsWrongGroupTest {
	private static ToolCallback colleaguesOfAnnaInSales() {
		final UsersGroup sales = new UsersGroup();
		sales.setCode("sales");
		sales.setDescription("Sales people");
		sales.setUserIds(List.of("anna"));
		final UserInfos anna = mock(UserInfos.class);
		when(anna.getUsername()).thenReturn("anna");
		final UsersFunctions functions = new UsersFunctions();
		functions.securityService = mock(IGSecurityService.class);
		functions.groupsRepository = mock(UsersGroupRepository.class);
		functions.usersRepository = mock(UserRepository.class);
		when(functions.securityService.getCurrentUser()).thenReturn(anna);
		when(functions.groupsRepository.findByUserIdsIn("anna")).thenReturn(List.of(sales));
		when(functions.groupsRepository.findAll(any(Example.class))).thenReturn(List.of(sales));
		return functions.getToolCallbacks().stream()
				.filter(x -> x.getToolDefinition().name().equals("searchCurrentUsersTeamsColleagues")).findFirst()
				.orElseThrow();
	}

	@Test
	void aGroupTheUserIsNotInIsToldWithTheOnesTheyAreIn() {
		final String told = colleaguesOfAnnaInSales().call("{\"groupCode\":\"sale\"}", new ToolContext(Map.of()));

		assertTrue(told.contains("no group with the code sale.") && told.contains("sales (Sales people)"), told);
	}

	@Test
	void theirOwnGroupIsSearched() {
		final String told = colleaguesOfAnnaInSales().call("{\"groupCode\":\"sales\"}", new ToolContext(Map.of()));

		assertFalse(told.contains("no group"), told);
		assertTrue(told.startsWith("["), "the list of the colleagues: " + told);
	}
}
