/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.humanintheloop.controllers;

import java.util.HashSet;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ai.gebo.architecture.agents.conditionevents.model.ConditionResponder;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopAnswerAck;
import ai.gebo.architecture.humanintheloop.requests.HumanInTheLoopRequestView;
import ai.gebo.architecture.humanintheloop.requests.IHumanInTheLoopRequestsService;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.NetworkOfAgentsSuspendedStateReaction;

/**
 * The human in the loop requests a user may answer, answered from the human in
 * the loop panel: their own runs', the ones of conversations shared with them,
 * the ones waited from them. Which runs wait is listed by the waiting
 * conditions' users API; going on without a request or abandoning the run are
 * its actions too.
 */
@RestController
@RequestMapping("api/users/HumanInTheLoopRequestsController")
public class HumanInTheLoopRequestsController {
	private final IHumanInTheLoopRequestsService service;

	public HumanInTheLoopRequestsController(IHumanInTheLoopRequestsService service) {
		this.service = service;
	}

	/**
	 * The run's requests the user may answer, in the state the chat's answer
	 * form reads; not found when the run no longer waits, waits for no request
	 * handled as a process, or for none the user may answer and is not theirs.
	 */
	@GetMapping(value = "humanInTheLoopRequest", produces = MediaType.APPLICATION_JSON_VALUE)
	public HumanInTheLoopRequestView humanInTheLoopRequest(@RequestParam String blockCode) {
		return service.requestOf(blockCode, username(), administrator())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	/** Answers requests of the run, as the chat's answer form gives them. */
	@PostMapping(value = "answer", produces = MediaType.APPLICATION_JSON_VALUE)
	public HumanInTheLoopAnswerAck answer(@RequestParam String blockCode,
			@RequestParam(required = false) String requestId,
			@RequestBody NetworkOfAgentsSuspendedStateReaction reaction) {
		return service.answer(blockCode, reaction, requestId, username(), administrator());
	}

	static String username() {
		final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication != null ? authentication.getName() : null;
	}

	static boolean administrator() {
		final Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication.getAuthorities() == null) {
			return false;
		}
		final Set<String> authorities = new HashSet<String>();
		for (GrantedAuthority authority : authentication.getAuthorities()) {
			if (authority != null && authority.getAuthority() != null) {
				authorities.add(authority.getAuthority());
			}
		}
		return ConditionResponder.isAdministrator(authorities);
	}
}
