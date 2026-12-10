/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.documents.cache.service.impl;

import java.util.List;

import org.springframework.stereotype.Component;

import ai.gebo.application.messaging.GAbstractTimedOutMessageReceiverFactory;
import ai.gebo.application.messaging.IGBatchMessagesReceiver;
import ai.gebo.application.messaging.IGMessageEmitter;
import ai.gebo.application.messaging.IGTimedOutMessageReceiver;
import ai.gebo.application.messaging.SystemComponentType;
import ai.gebo.application.messaging.model.GInternalDeletionMessagePayload;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.documents.cache.config.GeboDocumentsCacheConfig;
import ai.gebo.architecture.patterns.IGRuntimeBinder;
import ai.gebo.core.messages.GChangedContentEventPayload;
import ai.gebo.core.messages.GChangesSubscriptionRemovedPayload;
import ai.gebo.core.messages.GContentsProcessingStatusUpdatePayload;
import ai.gebo.core.messages.GDeletedKnowledgeBasePayload;
import ai.gebo.core.messages.GDeletedProjectEndpointPayload;
import ai.gebo.core.messages.GDeletedProjectPayload;
import ai.gebo.core.messages.GDocumentReferencePayload;

/**
 * Receives the documents a CHECK_DOCUMENTS_CHANGES job discovers and hands them, in
 * batches, to the {@link DocumentsChangesCheckBatchReceiver}. It is a component of
 * the tokenizer module, where the documents cache is: a changed document read here
 * is in the cache for who handles its change. The snapshots are its own, so it is
 * also told, in the same queue, what they are to be deleted for: a subscription
 * removed, a data source, a project or a knowledge base deleted.
 */
@Component
public class DocumentsChangesCheckReceiverFactoryComponent extends GAbstractTimedOutMessageReceiverFactory
		implements IGMessageEmitter {
	private final IGRuntimeBinder runtimeBinder;

	public class DocumentsChangesCheckBatchGrouperReceiver extends GNestedBatchAggregatorMessageReceiver {
		public DocumentsChangesCheckBatchGrouperReceiver(IGBatchMessagesReceiver nested, int flushThreshold) {
			super(nested, flushThreshold);
		}
	}

	public DocumentsChangesCheckReceiverFactoryComponent(GeboDocumentsCacheConfig config,
			IGRuntimeBinder runtimeBinder) {
		super(config.getDocumentsChangesCheckReceiverConfig());
		this.runtimeBinder = runtimeBinder;
	}

	@Override
	public List<String> getEmittedPayloadTypes() {
		return List.of(GChangedContentEventPayload.class.getName(),
				GContentsProcessingStatusUpdatePayload.class.getName());
	}

	@Override
	public String getMessagingModuleId() {
		return GStandardModulesConstraints.TOKENIZER_MODULE;
	}

	@Override
	public String getMessagingSystemId() {
		return GStandardModulesConstraints.DOCUMENTS_CHANGES_CHECK_COMPONENT;
	}

	@Override
	public SystemComponentType getComponentType() {
		return SystemComponentType.APPLICATION_COMPONENT;
	}

	@Override
	public List<String> getAcceptedPayloadTypes() {
		return List.of(GDocumentReferencePayload.class.getName(), GChangesSubscriptionRemovedPayload.class.getName(),
				GDeletedProjectEndpointPayload.class.getName(), GInternalDeletionMessagePayload.class.getName(),
				GDeletedProjectPayload.class.getName(), GDeletedKnowledgeBasePayload.class.getName());
	}

	@Override
	public boolean isAcceptEveryPayloadType() {
		return false;
	}

	@Override
	public IGTimedOutMessageReceiver create() {
		return new DocumentsChangesCheckBatchGrouperReceiver(
				runtimeBinder.getImplementationOf(DocumentsChangesCheckBatchReceiver.class),
				factoryConfig.getFlushThreshold());
	}
}
