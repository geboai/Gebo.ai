/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.ragsystem.content.fulltext.processor.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GContentAclHandshakePayload;
import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;

/**
 * Tells the content handler a content came from which ACL its full-text chunks carry
 * now, so that it sends an ACL change only when the source reports another one. Sent
 * after the indexer wrote the chunks, and after an ACL change was applied; never
 * after a failure, so that the change is sent again at the next crawl.
 */
final class FullTextAclAcknowledgements {
	private static final Logger LOGGER = LoggerFactory.getLogger(FullTextAclAcknowledgements.class);

	private FullTextAclAcknowledgements() {
	}

	/** The ACL as the chunks carry it: distinct, sorted, without nulls; empty for none. */
	static List<Integer> normalized(List<Integer> aclAliases) {
		if (aclAliases == null) {
			return new ArrayList<Integer>();
		}
		return new ArrayList<Integer>(aclAliases.stream().filter(Objects::nonNull).distinct().sorted().toList());
	}

	/**
	 * Acknowledges the ACL of a content just indexed, to the content handler of the
	 * document, as the vectorizator acknowledges an embedding: the document's own
	 * messaging module, else its origin component's.
	 */
	static void afterIndexing(GContentFullTextEmitterComponent emitter, GDocumentReference document,
			GMessageEnvelope<?> received) {
		final String module = document.getMessagingModuleId() != null ? document.getMessagingModuleId()
				: (document.getOriginComponent() != null ? document.getOriginComponent().getMessagingModuleId()
						: null);
		send(emitter, document.getCode(), normalized(document.getAclAliases()), null,
				module != null ? module : received.getSourceModule(),
				module != null ? GStandardModulesConstraints.MODULE_IOC_DISPATCHER_COMPONENT
						: received.getSourceComponent());
	}

	/** Acknowledges an ACL change to the component that asked for it. */
	static void afterChange(GContentFullTextEmitterComponent emitter, String contentCode, List<Integer> aclAliases,
			long chunksChanged, GMessageEnvelope<?> request) {
		send(emitter, contentCode, normalized(aclAliases), chunksChanged, request.getSourceModule(),
				request.getSourceComponent());
	}

	private static void send(GContentFullTextEmitterComponent emitter, String contentCode, List<Integer> acl,
			Long chunksChanged, String targetModule, String targetComponent) {
		if (emitter == null || contentCode == null || targetModule == null || targetComponent == null) {
			LOGGER.warn("Cannot acknowledge the full-text ACL of " + contentCode + ": "
					+ (emitter == null ? "no emitter" : "no content handler to answer to"));
			return;
		}
		final GContentAclHandshakePayload ack = new GContentAclHandshakePayload(contentCode,
				GContentAclHandshakePayload.FULLTEXT_STORE, acl, chunksChanged);
		final GMessageEnvelope<GContentAclHandshakePayload> envelope = GMessageEnvelope.newMessageFrom(emitter, ack);
		envelope.setTargetModule(targetModule);
		envelope.setTargetComponent(targetComponent);
		envelope.setTargetType(SystemComponentType.APPLICATION_COMPONENT);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Acknowledging the full-text ACL of " + contentCode + " to module:" + targetModule
					+ " component:" + targetComponent);
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("Full-text ACL of " + contentCode + " acknowledged as " + acl);
		}
		emitter.send(envelope);
	}
}
