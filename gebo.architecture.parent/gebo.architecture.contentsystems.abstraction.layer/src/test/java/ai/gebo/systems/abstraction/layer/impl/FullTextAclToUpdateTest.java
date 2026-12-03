/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.systems.abstraction.layer.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.acl.ContentAccessPolicy;
import ai.gebo.application.messaging.model.GContentAclHandshakePayload;
import ai.gebo.application.messaging.workflow.GStandardWorkflow;
import ai.gebo.application.messaging.workflow.GStandardWorkflowStep;
import ai.gebo.application.messaging.workflow.GWorkflowType;
import ai.gebo.application.messaging.workflow.IWorkflowStepEnabledHandler;
import ai.gebo.application.messaging.workflow.IWorkflowStepEnabledHandlerRepositoryPattern;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.systems.abstraction.layer.impl.repository.ContentAclStateRepository;
import ai.gebo.systems.abstraction.layer.model.ContentAclState;
import ai.gebo.systems.abstraction.layer.model.ContentHandshakeData;

/**
 * Pins when a crawl asks the full-text index to change a content's chunk ACL in
 * place: in ACL mode only, with full-text indexing enabled, when the ACL the index
 * confirmed differs from the reported one, or was never confirmed for a content
 * already ingested; and how the index's confirmations are recorded.
 */
class FullTextAclToUpdateTest {
	private static final String CODE = "kb/pj/docs/a.pdf";

	private ContentAclStateRepository aclStates;
	private IGSecurityService security;
	private IWorkflowStepEnabledHandler fullTextStep;
	private GContentDispatchingEvaluatorImpl evaluator;
	private final WorkflowContext context = new WorkflowContext("kb", "pj", null);

	@BeforeEach
	void setUp() {
		aclStates = mock(ContentAclStateRepository.class);
		when(aclStates.findById(anyString())).thenReturn(Optional.empty());
		security = mock(IGSecurityService.class);
		when(security.getPlatformContentAccessPolicy()).thenReturn(ContentAccessPolicy.ACL_BASED);
		fullTextStep = mock(IWorkflowStepEnabledHandler.class);
		when(fullTextStep.isEnabled(GStandardWorkflow.INGESTION.name(), GStandardWorkflowStep.FULLTEXT_INDEXING.name(),
				context)).thenReturn(true);
		IWorkflowStepEnabledHandlerRepositoryPattern stepEnablers = mock(
				IWorkflowStepEnabledHandlerRepositoryPattern.class);
		when(stepEnablers.findByWorkflowsTypeAndWorkflowIdAndWorkflowStepId(GWorkflowType.STANDARD,
				GStandardWorkflow.INGESTION.name(), GStandardWorkflowStep.FULLTEXT_INDEXING.name()))
				.thenReturn(fullTextStep);
		evaluator = new GContentDispatchingEvaluatorImpl();
		evaluator.aclStateRepository = aclStates;
		evaluator.securityService = providerOf(security);
		evaluator.stepEnablers = providerOf(stepEnablers);
	}

	/** A provider as Spring injects it: resolved at call time, empty when absent. */
	@SuppressWarnings("unchecked")
	private static <T> ObjectProvider<T> providerOf(T bean) {
		ObjectProvider<T> provider = mock(ObjectProvider.class);
		when(provider.getIfAvailable()).thenReturn(bean);
		return provider;
	}

	private static GDocumentReference document(List<Integer> acl) {
		GDocumentReference docref = new GDocumentReference();
		docref.setCode(CODE);
		docref.setAclAliases(acl);
		return docref;
	}

	private void confirmed(List<Integer> acl) {
		ContentAclState state = new ContentAclState();
		state.setContentCode(CODE);
		state.setFullTextAclAliases(acl);
		when(aclStates.findById(CODE)).thenReturn(Optional.of(state));
	}

	@Test
	void anAclDifferentFromTheConfirmedOneIsUpdated() {
		confirmed(List.of(3, 7));

		assertTrue(evaluator.isFullTextAclToUpdate(document(List.of(3, 8)), new ContentHandshakeData(), context));
	}

	@Test
	void theSameAclInAnotherOrderOrRepeatedIsNotUpdated() {
		confirmed(List.of(3, 7));

		assertFalse(evaluator.isFullTextAclToUpdate(document(Arrays.asList(7, 3, 7, null)), new ContentHandshakeData(),
				context));
	}

	@Test
	void noAclIsTheEmptyAcl() {
		confirmed(List.of());

		assertFalse(evaluator.isFullTextAclToUpdate(document(null), new ContentHandshakeData(), context));
		assertTrue(evaluator.isFullTextAclToUpdate(document(List.of(1)), new ContentHandshakeData(), context));
	}

	@Test
	void aContentIngestedBeforeTheAclWasConfirmedIsUpdatedOnce() {
		assertTrue(evaluator.isFullTextAclToUpdate(document(List.of(3)), new ContentHandshakeData(), context));
	}

	@Test
	void aContentNeverIngestedGetsItsAclWhenIndexed() {
		assertFalse(evaluator.isFullTextAclToUpdate(document(List.of(3)), null, context));
	}

	@Test
	void outsideTheAclModeNothingIsUpdated() {
		confirmed(List.of(1));
		when(security.getPlatformContentAccessPolicy()).thenReturn(ContentAccessPolicy.GROUP_BASED);

		assertFalse(evaluator.isFullTextAclToUpdate(document(List.of(3)), new ContentHandshakeData(), context));
		verify(aclStates, never()).findById(anyString());
	}

	@Test
	void withoutASecurityServiceNothingIsUpdated() {
		evaluator.securityService = providerOf(null);

		assertFalse(evaluator.isFullTextAclToUpdate(document(List.of(3)), new ContentHandshakeData(), context));
	}

	@Test
	void withoutFullTextIndexingNothingIsUpdated() {
		confirmed(List.of(1));
		when(fullTextStep.isEnabled(any(), any(), eq(context))).thenReturn(false);

		assertFalse(evaluator.isFullTextAclToUpdate(document(List.of(3)), new ContentHandshakeData(), context));
		evaluator.stepEnablers = providerOf(null);
		assertFalse(evaluator.isFullTextAclToUpdate(document(List.of(3)), new ContentHandshakeData(), context));
	}

	@Test
	void aConfirmationIsRecordedNormalized() {
		evaluator.evaluateAclHandshake(new GContentAclHandshakePayload(CODE, GContentAclHandshakePayload.FULLTEXT_STORE,
				Arrays.asList(9, 2, 9), 4L));

		ArgumentCaptor<ContentAclState> saved = ArgumentCaptor.forClass(ContentAclState.class);
		verify(aclStates).save(saved.capture());
		assertEquals(CODE, saved.getValue().getContentCode());
		assertEquals(List.of(2, 9), saved.getValue().getFullTextAclAliases());
		assertNotNull(saved.getValue().getFullTextConfirmedDate());
	}

	@Test
	void aConfirmationReplacesThePreviousOne() {
		confirmed(List.of(1));

		evaluator.evaluateAclHandshake(
				new GContentAclHandshakePayload(CODE, GContentAclHandshakePayload.FULLTEXT_STORE, List.of(), 0L));

		ArgumentCaptor<ContentAclState> saved = ArgumentCaptor.forClass(ContentAclState.class);
		verify(aclStates).save(saved.capture());
		assertEquals(List.of(), saved.getValue().getFullTextAclAliases());
	}

	@Test
	void aConfirmationOfAnUnknownStoreOrWithoutCodeIsIgnored() {
		evaluator.evaluateAclHandshake(new GContentAclHandshakePayload(CODE, "elsewhere", List.of(1), 1L));
		evaluator.evaluateAclHandshake(
				new GContentAclHandshakePayload(null, GContentAclHandshakePayload.FULLTEXT_STORE, List.of(1), 1L));

		verify(aclStates, never()).save(any());
	}
}
