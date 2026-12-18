/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.architect.agents.configmonster;

/**
 * Identifiers of the config monster: the administrators' chats with the networks of
 * agents that assist in the configuration of the software.
 */
public interface ConfigMonsterConstants {
	/**
	 * Context code of every config monster conversation: it keeps them out of the
	 * chats of the user, which are the ones with no context.
	 */
	String CONFIG_MONSTER_CONTEXT = "config-monster";
	/** The steps shared by every config monster pipeline: each run carries its own pipeline. */
	String CONFIG_MONSTER_ROUTING_STEP = "config-monster-routing-step";
	String CONFIG_MONSTER_NETWORK_STREAMING_STEP = "config-monster-network-streaming-step";
	String CONFIG_MONSTER_NETWORK_RESPAWN_STEP = "config-monster-network-respawn-step";
	/** The routing decision told to the client. */
	String CONFIG_MONSTER_AGENTIC_ANSWER = "CONFIG_MONSTER_AGENTIC_ANSWER";
}
