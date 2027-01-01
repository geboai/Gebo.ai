/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.config.architect.oss.pipelines;

import ai.gebo.architecture.architect.agents.configmonster.services.IConfigurationMonsterPipeline;
import ai.gebo.config.architect.oss.config.OssConfigurationArchitectConfiguration;
import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;

/**
 * The admin-level pipeline of the main configuration architect of the community
 * version: registered hidden by the architect agents layer, it hands every request of
 * the administrator to the hidden network of the architect
 * ({@link OssConfigurationArchitectConfiguration#OSS_CONFIGURATION_ARCHITECT_NETWORK}).
 */
public class OssConfigurationArchitectPipeline implements IConfigurationMonsterPipeline {
	/** The code of the pipeline, unique among every chat pipeline. */
	public static final String OSS_CONFIGURATION_ARCHITECT_PIPELINE = "oss-configuration-architect";
	public static final String OSS_CONFIGURATION_ARCHITECT_TITLE = "AI Implementation Consultant";
	public static final String OSS_CONFIGURATION_ARCHITECT_SUBTITLE = "Describe your company, its business and the"
			+ " processes you run: the assistant will guide you through configuring the system, all its integrations"
			+ " and its security.";
	private final ConversationOpeningMode conversationOpening;

	/** The pipeline opening its conversations as the mode says; with nothing for null. */
	public OssConfigurationArchitectPipeline(ConversationOpeningMode conversationOpening) {
		this.conversationOpening = conversationOpening;
	}

	@Override
	public String getPipelineId() {
		return OSS_CONFIGURATION_ARCHITECT_PIPELINE;
	}

	@Override
	public String getTitle() {
		return OSS_CONFIGURATION_ARCHITECT_TITLE;
	}

	@Override
	public String getSubtitle() {
		return OSS_CONFIGURATION_ARCHITECT_SUBTITLE;
	}

	/**
	 * What the conversation opens with is told by
	 * {@link ai.gebo.config.architect.oss.opening.OssConfigurationArchitectOpeningProvider}.
	 */
	@Override
	public ConversationOpeningMode getConversationOpeningMode() {
		return conversationOpening;
	}

	@Override
	public String getAgentsNetworkCode() {
		return OssConfigurationArchitectConfiguration.OSS_CONFIGURATION_ARCHITECT_NETWORK;
	}
}
