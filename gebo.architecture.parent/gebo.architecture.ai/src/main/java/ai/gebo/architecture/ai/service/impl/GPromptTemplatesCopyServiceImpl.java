/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.ai.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.ai.config.GPromptTemplateEditingConfig;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.model.GPromptUseInfo;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.architecture.ai.service.IGPromptTemplatesCopyService;
import ai.gebo.architecture.ai.service.IGPromptUseInfoDao;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.OperationStatus;
import ai.gebo.model.base.GCopyDescriptions;
import ai.gebo.model.base.IGHiddenEntity;

/**
 * Default {@link IGPromptTemplatesCopyService} implementation. The prompt
 * templates and the prompt use infos are read through their DAOs, resolved on
 * every call: the prompt use infos DAO is not deployed everywhere this module is.
 */
@Service
public class GPromptTemplatesCopyServiceImpl implements IGPromptTemplatesCopyService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GPromptTemplatesCopyServiceImpl.class);

	private final GPromptTemplateEditingConfig editingConfig;
	private final ObjectProvider<IGPromptConfigDao> promptConfigDao;
	private final ObjectProvider<IGPromptUseInfoDao> promptUseInfoDao;

	public GPromptTemplatesCopyServiceImpl(GPromptTemplateEditingConfig editingConfig,
			ObjectProvider<IGPromptConfigDao> promptConfigDao, ObjectProvider<IGPromptUseInfoDao> promptUseInfoDao) {
		this.editingConfig = editingConfig;
		this.promptConfigDao = promptConfigDao;
		this.promptUseInfoDao = promptUseInfoDao;
	}

	@Override
	public OperationStatus<GPromptTemplateConfig> copyPromptTemplate(String code, String promptUse) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin copyPromptTemplate(...) code:" + code + " promptUse:" + promptUse);
		}
		final List<GUserMessage> messages = new ArrayList<>();
		if (!editingConfig.isEditingEnabled()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("copyPromptTemplate(...) rejected: prompt templates editing is disabled");
			}
			messages.add(GUserMessage.errorMessage("Prompt templates editing is disabled",
					"Prompt templates cannot be copied on this deployment"));
			return reject(messages);
		}
		if (isBlank(code)) {
			messages.add(GUserMessage.errorMessage("Missing prompt template code", "No prompt template code was provided"));
			return reject(messages);
		}
		final String use = promptUse != null ? promptUse.trim() : null;
		if (isBlank(use)) {
			messages.add(GUserMessage.errorMessage("Missing prompt use", "The prompt use of the copy is needed"));
			return reject(messages);
		}
		final IGPromptConfigDao dao = promptConfigDao.getIfAvailable();
		if (dao == null) {
			LOGGER.error("copyPromptTemplate(...) code:" + code + ": no prompt templates DAO is deployed");
			messages.add(GUserMessage.errorMessage("Prompt templates not available",
					"The prompt templates are not available on this deployment"));
			return reject(messages);
		}
		final GPromptTemplateConfig source = dao.findByCode(code);
		if (source == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("copyPromptTemplate(...) rejected: no prompt template with code:" + code);
			}
			messages.add(GUserMessage.errorMessage("Prompt template does not exist",
					"No prompt template with code '" + code + "' exists"));
			return reject(messages);
		}
		if (IGHiddenEntity.isHidden(source)) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("copyPromptTemplate(...) rejected: prompt template code:" + code + " is hidden");
			}
			messages.add(GUserMessage.errorMessage("Prompt template cannot be copied",
					"The prompt template '" + code + "' is a hidden template of the system: it cannot be copied"));
			return reject(messages);
		}
		final String takenBy = promptUseTakenBy(use, dao);
		if (takenBy != null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("copyPromptTemplate(...) rejected: prompt use:" + use + " already in the system (" + takenBy
						+ ")");
			}
			messages.add(GUserMessage.errorMessage("Prompt use already in the system",
					"The prompt use '" + use + "' is already in the system (" + takenBy + "): choose a new one"));
			return reject(messages);
		}
		final GPromptTemplateConfig copy = source.copy();
		// a copy is the administrator's own: stored, editable and never hidden
		copy.setConfigDeclarated(null);
		copy.setHidden(null);
		// its code follows its use
		copy.setPromptUse(use);
		copy.setDescription(GCopyDescriptions
				.copyDescription(GCopyDescriptions.baseDescription(source.getDescription(), describedUse(source)), 1));
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<PROMPT_TEMPLATE_COPY source=" + code + ">");
			LOGGER.trace(String.valueOf(copy));
			LOGGER.trace("</PROMPT_TEMPLATE_COPY>");
		}
		try {
			final GPromptTemplateConfig stored = dao.insert(copy);
			messages.add(GUserMessage.successMessage("Prompt template copied", "Prompt template '" + code
					+ "' has been copied as '" + stored.getCode() + "' for the prompt use '" + use + "'"));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("End copyPromptTemplate(...) code:" + code + " copied as:" + stored.getCode()
						+ " sourceDeclared:" + source.getConfigDeclarated());
			}
			return OperationStatus.of(stored, messages);
		} catch (Throwable e) {
			LOGGER.error("Error copying the prompt template code:" + code + " as prompt use:" + use, e);
			messages.add(GUserMessage.errorMessage("Error copying the prompt template", e));
			return reject(messages);
		}
	}

	/**
	 * What already holds the prompt use, whatever its case (the code of a template
	 * is made of its upper-cased use): a prompt template or a prompt use info; null
	 * when the use is not in the system.
	 */
	private String promptUseTakenBy(String use, IGPromptConfigDao dao) {
		for (GPromptTemplateConfig config : dao.getConfigurations()) {
			if (config != null && use.equalsIgnoreCase(trimmed(config.getPromptUse()))) {
				return "prompt template " + config.getCode();
			}
		}
		final IGPromptUseInfoDao useInfoDao = promptUseInfoDao.getIfAvailable();
		if (useInfoDao == null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("No prompt use infos DAO deployed: the prompt use:" + use
						+ " is checked against the prompt templates only");
			}
			return null;
		}
		for (GPromptUseInfo info : useInfoDao.getConfigurations()) {
			if (info != null && use.equalsIgnoreCase(trimmed(info.getCode()))) {
				return "prompt use " + info.getCode();
			}
		}
		return null;
	}

	/**
	 * What names a template with no description of its own: the description of its
	 * use, as the prompt templates list shows it, else the use itself.
	 */
	private String describedUse(GPromptTemplateConfig source) {
		final IGPromptUseInfoDao useInfoDao = promptUseInfoDao.getIfAvailable();
		final GPromptUseInfo info = useInfoDao != null && source.getPromptUse() != null
				? useInfoDao.findByCode(source.getPromptUse())
				: null;
		return info != null && !isBlank(info.getDescription()) ? info.getDescription() : source.getPromptUse();
	}

	private static String trimmed(String value) {
		return value != null ? value.trim() : null;
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

	private static <T> OperationStatus<T> reject(List<GUserMessage> messages) {
		return OperationStatus.of((T) null, messages);
	}
}
