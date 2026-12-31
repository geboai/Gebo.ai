/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.controllers;

import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.core.contents.security.aclupdate.IGContentsAclUpdateService;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateStatus;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.security.services.ConfigurationAuditSupport;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import lombok.AllArgsConstructor;
import lombok.Data;
import reactor.core.publisher.Flux;

/**
 * Brings the contents already ingested to the ACL of their data source after it
 * changed, on it or on the project or knowledge base it takes it from.
 */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("api/admin/ContentsAclUpdateController")
@AllArgsConstructor
public class ContentsAclUpdateController {
	private final IGContentsAclUpdateService contentsAclUpdateService;
	private final IGSecurityAuditLoggerService securityAuditLoggerService;

	/** Names an update. */
	@Data
	public static class ContentsAclUpdateJobParam {
		private String jobId = null;
		/** When stopping it: whether the contents updated so far get back the ACL they had. */
		private boolean restore = false;
	}

	/** Whether contents below a knowledge base, project or data source still have the ACL of before. */
	@PostMapping(value = "getContentsAclUpdateStatus", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public ContentsAclUpdateStatus getContentsAclUpdateStatus(@RequestBody GObjectRef<GBaseObject> changed)
			throws GeboPersistenceException {
		return contentsAclUpdateService.getStatus(changed);
	}

	/** Starts the update of the contents below a knowledge base, project or data source. */
	@PostMapping(value = "startContentsAclUpdate", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<ContentsAclUpdateProgress> startContentsAclUpdate(
			@RequestBody GObjectRef<GBaseObject> changed) throws GeboPersistenceException {
		return ConfigurationAuditSupport.audited(securityAuditLoggerService,
				securityAuditLoggerService.newSecurityEvent(), SecurityAuditTaxonomy.EventType.KNOWLEDGE_CONFIGURATION,
				SecurityAuditTaxonomy.Action.KNOWLEDGE_CONTENTS_ACL_UPDATE, changed.getClassName(), changed.getCode(),
				null, () -> {
					try {
						return OperationStatus.of(contentsAclUpdateService.start(changed));
					} catch (IllegalStateException refused) {
						final OperationStatus<ContentsAclUpdateProgress> status = new OperationStatus<>();
						status.getMessages().clear();
						status.getMessages().add(GUserMessage.errorMessage(
								"The access rights of the contents cannot be updated now", refused.getMessage()));
						return status;
					}
				});
	}

	/** Stops an update, keeping or restoring what it did so far. */
	@PostMapping(value = "stopContentsAclUpdate", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public ContentsAclUpdateProgress stopContentsAclUpdate(@RequestBody ContentsAclUpdateJobParam job) {
		return ConfigurationAuditSupport.audited(securityAuditLoggerService,
				securityAuditLoggerService.newSecurityEvent(), SecurityAuditTaxonomy.EventType.KNOWLEDGE_CONFIGURATION,
				SecurityAuditTaxonomy.Action.KNOWLEDGE_CONTENTS_ACL_UPDATE_STOP, "contentsAclUpdate", job.getJobId(),
				null, () -> contentsAclUpdateService.stop(job.getJobId(), job.isRestore()));
	}

	/** Follows an update until it ends; empty when it is not known. */
	@PostMapping(value = "streamContentsAclUpdateProgress", produces = MediaType.TEXT_EVENT_STREAM_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public Flux<ServerSentEvent<ContentsAclUpdateProgress>> streamContentsAclUpdateProgress(
			@RequestBody ContentsAclUpdateJobParam job) {
		return contentsAclUpdateService.getProgress(job.getJobId())
				.map(progress -> ServerSentEvent.<ContentsAclUpdateProgress>builder().data(progress).build());
	}
}
