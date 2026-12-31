/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.contentsacl;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.core.contents.security.aclupdate.IGContentsAclUpdatePartService;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePartProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateScope;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateStatus;
import ai.gebo.microservices.cluster.ClusterParticipantsGuard;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import jakarta.servlet.http.HttpServletRequest;

/**
 * The part of an update of the contents ACL done on the data sources of this service,
 * for brain that coordinates it: only the services of the cluster are answered.
 */
@RestController
@RequestMapping("${ai.gebo.acl.contents-update.parts-cluster-base-path:api/cluster/ContentsAclUpdatePartController}")
public class ContentsAclUpdatePartClusterController {
	private final IGContentsAclUpdatePartService parts;
	private final GeboClusterParticipants participants;

	public ContentsAclUpdatePartClusterController(IGContentsAclUpdatePartService parts,
			GeboClusterParticipants participants) {
		this.parts = parts;
		this.participants = participants;
	}

	@PostMapping(value = "getContentsAclUpdatePartStatus", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ContentsAclUpdateStatus infrastructureGetContentsAclUpdatePartStatus(
			@RequestBody ContentsAclUpdateScope scope, HttpServletRequest request) throws GeboPersistenceException {
		ClusterParticipantsGuard.check(participants, request);
		return parts.getPartStatus(scope);
	}

	/** Starts the part; 409 with the reason when it is refused. */
	@PostMapping(value = "startContentsAclUpdatePart", consumes = MediaType.APPLICATION_JSON_VALUE,
			produces = MediaType.APPLICATION_JSON_VALUE)
	public ContentsAclUpdatePartProgress infrastructureStartContentsAclUpdatePart(
			@RequestBody ContentsAclUpdateScope scope, HttpServletRequest request) throws GeboPersistenceException {
		ClusterParticipantsGuard.check(participants, request);
		return parts.startPart(scope);
	}

	/** The progress of the part; empty when it is not known. */
	@GetMapping(value = "getContentsAclUpdatePartProgress", produces = MediaType.APPLICATION_JSON_VALUE)
	public ContentsAclUpdatePartProgress infrastructureGetContentsAclUpdatePartProgress(
			@RequestParam("jobId") String jobId, HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		return parts.getPartProgress(jobId);
	}

	@PostMapping(value = "stopContentsAclUpdatePart", produces = MediaType.APPLICATION_JSON_VALUE)
	public ContentsAclUpdatePartProgress infrastructureStopContentsAclUpdatePart(@RequestParam("jobId") String jobId,
			@RequestParam("restore") boolean restore, HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		return parts.stopPart(jobId, restore);
	}

	@PostMapping(value = "completeContentsAclUpdatePart", produces = MediaType.APPLICATION_JSON_VALUE)
	public ContentsAclUpdatePartProgress infrastructureCompleteContentsAclUpdatePart(
			@RequestParam("jobId") String jobId, HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		return parts.completePart(jobId);
	}

	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<String> refused(IllegalStateException refused) {
		return ResponseEntity.status(HttpStatus.CONFLICT).contentType(MediaType.TEXT_PLAIN).body(refused.getMessage());
	}
}
