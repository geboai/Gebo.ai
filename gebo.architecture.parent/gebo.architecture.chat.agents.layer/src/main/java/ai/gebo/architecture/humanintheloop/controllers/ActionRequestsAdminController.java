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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.humanintheloop.actions.ActionRequestView;
import ai.gebo.architecture.humanintheloop.actions.IActionRequestsService;

/** What came of the action requests of every user, for the administrators. */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("api/admin/ActionRequestsAdminController")
public class ActionRequestsAdminController {
	private final IActionRequestsService service;

	public ActionRequestsAdminController(IActionRequestsService service) {
		this.service = service;
	}

	/** The decided ones, the latest first. */
	@GetMapping(value = "allDecidedActionRequests", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<ActionRequestView> allDecidedActionRequests() {
		return service.allDecided();
	}
}
