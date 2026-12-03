/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.application.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;

/**
 * Pins where an ACL change goes: to the full-text index's store component, the one
 * store holding the ACL on its chunks that can change it in place, and nowhere when
 * it is not deployed.
 */
class GStoreAclUpdatersTest {

	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Test
	void anAclChangeIsAddressedToTheFullTextIndex() {
		IGMessageBroker broker = mock(IGMessageBroker.class);
		when(broker.checkReceivingComponentPresent(anyString(), anyString())).thenReturn(true);

		assertEquals(1, GStoreAclUpdaters.send(broker, () -> new GMessageEnvelope()));

		ArgumentCaptor<GMessageEnvelope> sent = ArgumentCaptor.forClass(GMessageEnvelope.class);
		verify(broker).accept(sent.capture());
		assertEquals(GStandardModulesConstraints.FULLTEXT_MODULE, sent.getValue().getTargetModule());
		assertEquals(GStandardModulesConstraints.FULLTEXT_DISPOSE_COMPONENT, sent.getValue().getTargetComponent());
		assertTrue(GStoreAclUpdaters.anyReachable(broker));
	}

	@Test
	void withoutTheFullTextIndexNothingIsSent() {
		IGMessageBroker broker = mock(IGMessageBroker.class);

		assertEquals(0, GStoreAclUpdaters.send(broker, () -> new GMessageEnvelope<>()));
		verify(broker, never()).accept(any());
		assertFalse(GStoreAclUpdaters.anyReachable(broker));
	}
}
