/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.controllers;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.humanintheloop.actions.ActionRequestView;
import ai.gebo.architecture.humanintheloop.actions.IActionRequestsService;

/**
 * The action requests a user follows: what came of the decided ones, and the ones of a
 * conversation. The ones that wait are listed with the other human in the loop requests,
 * and decided on as they are ({@link HumanInTheLoopRequestsController}).
 */
@RestController
@RequestMapping("api/users/ActionRequestsController")
public class ActionRequestsController {
	private final IActionRequestsService service;

	public ActionRequestsController(IActionRequestsService service) {
		this.service = service;
	}

	/** The decided ones: the agents worked for the user, or the user decided. The latest first. */
	@GetMapping(value = "decidedActionRequests", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<ActionRequestView> decidedActionRequests() {
		return service.decidedOf(HumanInTheLoopRequestsController.username());
	}

	/** The ones of a conversation the user may open, decided or not, the latest first. */
	@GetMapping(value = "conversationActionRequests", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<ActionRequestView> conversationActionRequests(@RequestParam String conversationCode) {
		return service.ofConversation(conversationCode, HumanInTheLoopRequestsController.username(),
				HumanInTheLoopRequestsController.administrator());
	}
}
