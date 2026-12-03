/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.application.messaging;

import java.util.List;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.application.messaging.model.GMessageEnvelope;
import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.model.base.GeboComponentInfo;

/**
 * Where a change of a content's ACL is sent: to the stores that hold the ACL on the
 * content's chunks, as {@link GStoreDisposers} sends deletions. Today the full-text
 * index; the vector stores join when they can change the ACL of their chunks in
 * place. The knowledge graph holds no ACL and is never sent one.
 */
public final class GStoreAclUpdaters {
	private static final Logger LOGGER = LoggerFactory.getLogger(GStoreAclUpdaters.class);

	/** The components applying an ACL change, by module and component id. */
	public static final List<GeboComponentInfo> COMPONENTS = List.of(new GeboComponentInfo(
			GStandardModulesConstraints.FULLTEXT_MODULE, GStandardModulesConstraints.FULLTEXT_DISPOSE_COMPONENT));

	private GStoreAclUpdaters() {
	}

	/**
	 * Whether some store holding the ACL on its chunks is reachable from this node.
	 */
	public static boolean anyReachable(IGMessageBroker broker) {
		for (GeboComponentInfo updater : COMPONENTS) {
			if (broker.checkReceivingComponentPresent(updater.getMessagingModuleId(),
					updater.getMessagingComponentId())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Sends an ACL change to every store this node can reach.
	 *
	 * @param broker   the broker delivering the messages
	 * @param envelope builds the envelope of the change, one per store, from its sender
	 *                 and with its payload: the target is set here
	 * @return how many stores the change was sent to
	 */
	public static int send(IGMessageBroker broker, Supplier<GMessageEnvelope<?>> envelope) {
		int sent = 0;
		for (GeboComponentInfo updater : COMPONENTS) {
			if (!broker.checkReceivingComponentPresent(updater.getMessagingModuleId(),
					updater.getMessagingComponentId())) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Store ACL updater " + updater.getCompleteComponentId()
							+ " is not reachable from this node, ACL change not sent there");
				}
				continue;
			}
			final GMessageEnvelope<?> message = envelope.get();
			message.setTargetModule(updater.getMessagingModuleId());
			message.setTargetComponent(updater.getMessagingComponentId());
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Sending ACL change " + message.getPayloadType() + " to store "
						+ updater.getCompleteComponentId());
			}
			broker.accept(message);
			sent++;
		}
		return sent;
	}
}
