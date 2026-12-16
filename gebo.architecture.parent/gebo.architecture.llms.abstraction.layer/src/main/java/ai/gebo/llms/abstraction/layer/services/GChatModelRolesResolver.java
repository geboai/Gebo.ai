/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.abstraction.layer.services;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import ai.gebo.llms.abstraction.layer.model.ChatModelsUses;
import ai.gebo.llms.abstraction.layer.model.GBaseChatModelConfig;
import ai.gebo.llms.abstraction.layer.model.GChatModelRolesSupport;
import ai.gebo.llms.models.metainfos.IGModelsLibraryDao;

/**
 * The system roles a chat model may hold, as the models library tells: every chat model
 * may be the system default chat model or the system default service model, only the
 * ones the library tells fit may be the system architect model
 * ({@link ChatModelsUses#ARCHITECT}, the {@code architect} flag of the library's rules).
 * One place for the editors, the setup and the save of a configuration, so that they
 * never disagree.
 */
@Service
public class GChatModelRolesResolver {
	private static final Logger LOGGER = LoggerFactory.getLogger(GChatModelRolesResolver.class);
	private final ObjectProvider<IGModelsLibraryDao> library;
	private final ObjectProvider<IGChatModelConfigurationSupportServiceRepositoryPattern> chatModelTypes;

	public GChatModelRolesResolver(ObjectProvider<IGModelsLibraryDao> library,
			ObjectProvider<IGChatModelConfigurationSupportServiceRepositoryPattern> chatModelTypes) {
		this.library = library;
		this.chatModelTypes = chatModelTypes;
	}

	/**
	 * @param modelTypeCode the chat model type, which tells the provider the library
	 *                      knows the models by
	 * @param modelCodes    the models the requests name; may be null
	 * @return the roles the models may hold: the ones of them fit for the architect role,
	 *         none when the type or the library are not known
	 */
	public GChatModelRolesSupport of(String modelTypeCode, List<String> modelCodes) {
		final List<String> architects = new ArrayList<>();
		if (modelCodes != null) {
			for (String modelCode : modelCodes) {
				if (modelCode != null && !architects.contains(modelCode) && isArchitectFit(modelTypeCode, modelCode)) {
					architects.add(modelCode);
				}
			}
		}
		return new GChatModelRolesSupport(modelTypeCode, architects);
	}

	/** Whether the model of the chat model type may be the system architect model. */
	public boolean isArchitectFit(String modelTypeCode, String modelCode) {
		if (modelTypeCode == null || modelCode == null || modelCode.isBlank()) {
			return false;
		}
		try {
			final IGModelsLibraryDao dao = library.getIfAvailable();
			final IGChatModelConfigurationSupportServiceRepositoryPattern types = chatModelTypes.getIfAvailable();
			final IGChatModelConfigurationSupportService<?, ?> type = types != null ? types.findByCode(modelTypeCode)
					: null;
			final String providerId = type != null && type.getType() != null ? type.getType().getProviderId() : null;
			final boolean fit = dao != null && providerId != null && dao.isArchitectModel(providerId, modelCode);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Model " + modelCode + " of type " + modelTypeCode + " (provider " + providerId + ") "
						+ (fit ? "may" : "may not") + " be the system architect model");
			}
			return fit;
		} catch (RuntimeException unreadable) {
			LOGGER.warn("Whether model " + modelCode + " of type " + modelTypeCode
					+ " may be the system architect model could not be read from the library: " + unreadable);
			return false;
		}
	}

	/**
	 * Why a chat model configuration cannot be saved with the system roles it asks for,
	 * null when it can: the architect role asked for a model the library does not tell
	 * fit for it.
	 */
	public String refusalOf(GBaseChatModelConfig<?> config) {
		if (config == null || config.getForUses() == null || !config.getForUses().contains(ChatModelsUses.ARCHITECT)) {
			return null;
		}
		final String modelCode = config.getChoosedModel() != null ? config.getChoosedModel().getCode() : null;
		if (isArchitectFit(config.getModelTypeCode(), modelCode)) {
			return null;
		}
		return "The model " + (modelCode != null ? "'" + modelCode + "' " : "")
				+ "cannot be the system architect model: the models library does not flag it as fit for this role"
				+ " (a frontier model with a context of about a million tokens)";
	}
}
