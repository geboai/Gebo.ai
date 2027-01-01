/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.architect.agents.configmonster.services;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.llms.chat.pipelines.model.ConversationOpeningMode;
import ai.gebo.llms.chat.pipelines.model.ui.PipelineChatMenu;
import ai.gebo.llms.chat.pipelines.model.ui.PipelineChatMenuItem;
import ai.gebo.llms.chat.pipelines.service.IPipelineConversationOpeningProviderService;
import ai.gebo.llms.chat.pipelines.service.IPipelineUserMenuProviderService;

/**
 * A chat pipeline of the config monster: a bean implementing this interface is all
 * it takes to have one. The pipeline is registered by the code declaring it, hidden,
 * and goes straight to the network of agents it names.
 * <p>
 * The network is declared as any other one, by an
 * {@link ai.gebo.architecture.agents.services.IDynamicAgentsNetworkDataSource} bean,
 * with its {@code hidden} flag set
 * ({@link ai.gebo.architecture.agents.model.GAgentsNetwork#getHidden()}) so that it is
 * neither listed nor copied in the administration screens.
 * <p>
 * The bean is the provider of the chat menu of its pipeline too: the agentic chat alone.
 */
public interface IConfigurationMonsterPipeline extends IPipelineUserMenuProviderService {
	String AGENTIC_CHAT_MENU_ID = "agenticChat";
	String AGENTIC_CHAT_DESCRIPTION = "Agentic chat";
	String AGENTIC_CHAT_ICON = "pi pi-microchip-ai";

	/** The code of the chat pipeline, unique among every pipeline of the installation. */
	@Override
	String getPipelineId();

	/** What the administrator chooses it by. */
	String getTitle();

	/**
	 * What the administrator is told under the title: what to tell the assistant and what
	 * it does with it; null for nothing. The user interface translates the title and the
	 * subtitle by the code of the pipeline, and shows these texts where it has none.
	 */
	default String getSubtitle() {
		return null;
	}

	/** The code of the network of agents every request of the pipeline is handed to. */
	String getAgentsNetworkCode();

	/**
	 * How the pipeline opens a conversation nobody wrote in yet, put in the
	 * configuration it is registered with; null for nothing. The texts are told by the
	 * pipeline's {@link IPipelineConversationOpeningProviderService} bean.
	 */
	default ConversationOpeningMode getConversationOpeningMode() {
		return null;
	}

	@Override
	default List<PipelineChatMenu> getUIMenu(String chatProfileCode) {
		final PipelineChatMenuItem item = new PipelineChatMenuItem();
		item.setDefaultOption(true);
		item.setOptionId(AGENTIC_CHAT_MENU_ID);
		item.setIcon(AGENTIC_CHAT_ICON);
		item.setDescription(AGENTIC_CHAT_DESCRIPTION);
		item.setRouteOption(null);
		item.setPipelineId(getPipelineId());
		final PipelineChatMenu menu = new PipelineChatMenu();
		menu.setMenuId(AGENTIC_CHAT_MENU_ID);
		menu.setPipelineId(getPipelineId());
		menu.setOrder(1);
		menu.setDescription(AGENTIC_CHAT_DESCRIPTION);
		menu.setIcon(AGENTIC_CHAT_ICON);
		menu.setItems(new ArrayList<>(List.of(item)));
		return List.of(menu);
	}
}
