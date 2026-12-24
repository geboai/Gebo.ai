/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.chat.client.rest.controllers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.ai.config.GPromptTemplateEditingConfig;
import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.model.GPromptTemplateLightView;
import ai.gebo.architecture.ai.model.GPromptUseInfo;
import ai.gebo.architecture.ai.service.IGPromptConfigDao;
import ai.gebo.architecture.ai.service.IGPromptTemplatesCopyService;
import ai.gebo.architecture.ai.service.IGPromptUseInfoDao;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.model.OperationStatus;
import ai.gebo.model.base.IGHiddenEntity;
import org.springframework.beans.factory.ObjectProvider;
import ai.gebo.architecture.ai.service.IGPromptPlaceholdersCatalog;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * AI generated comments
 * 
 * REST controller for managing prompt configurations. This controller provides
 * endpoints for CRUD operations on GPromptConfig objects. Access is restricted
 * to users with ADMIN role.
 */
@RestController
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping(path = "api/admin/GeboAdminPromptsController")
@AllArgsConstructor
public class GeboAdminPromptsController {
	private static final Logger LOGGER = LoggerFactory.getLogger(GeboAdminPromptsController.class);

	/**
	 * Persistence manager for database operations.
	 */

	final IGPromptConfigDao promptConfigDao;

	/**
	 * Catalog (description/module/placeholders metadata) of the prompt uses.
	 */
	final IGPromptUseInfoDao promptUseInfoDao;

	/**
	 * Deployment switch telling whether prompt templates may be edited from the UI.
	 */
	final GPromptTemplateEditingConfig editingConfig;

	/** What a prompt may name and be sure somebody fills; absent where no provider is deployed. */
	final ObjectProvider<IGPromptPlaceholdersCatalog> placeholdersCatalog;

	/** Copies a prompt template under a new prompt use. */
	final IGPromptTemplatesCopyService promptTemplatesCopyService;

	/** The placeholders a prompt may name: what the renderer fills on every call, and what is filled on demand. */
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class KnownPromptPlaceholders {
		private List<String> builtIn = new ArrayList<String>();
		private List<String> onDemand = new ArrayList<String>();
	}

	/**
	 * The placeholders any prompt may name, beside the ones of its own use (see
	 * {@link #findGPromptUseInfoByUseCode}): a prompt saved with another one is refused.
	 */
	@GetMapping(value = "getKnownPromptPlaceholders", produces = MediaType.APPLICATION_JSON_VALUE)
	public KnownPromptPlaceholders getKnownPromptPlaceholders() {
		final IGPromptPlaceholdersCatalog catalog = placeholdersCatalog != null ? placeholdersCatalog.getIfAvailable()
				: null;
		final KnownPromptPlaceholders known = new KnownPromptPlaceholders();
		if (catalog != null) {
			known.setBuiltIn(catalog.builtInPlaceholders().stream().sorted().toList());
			known.setOnDemand(catalog.knownPlaceholders().stream().sorted().toList());
		}
		return known;
	}

	/** The placeholders a saved prompt of a use may name, as the save checks them. */
	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class AllowedPromptPlaceholders {
		/** Whether the save checks the names of such a prompt at all. */
		private boolean checked = false;
		private List<String> allowed = new ArrayList<String>();
	}

	/**
	 * What a saved prompt of this use may name: the save refuses a prompt naming
	 * anything else, so the editor can say it while the prompt is written.
	 */
	@GetMapping(value = "getAllowedPromptPlaceholders", produces = MediaType.APPLICATION_JSON_VALUE)
	public AllowedPromptPlaceholders getAllowedPromptPlaceholders(@RequestParam("promptUse") String promptUse,
			@RequestParam(value = "agentPrompt", required = false) Boolean agentPrompt) {
		final java.util.Set<String> allowed = promptConfigDao.allowedPlaceholders(promptUse, agentPrompt);
		return allowed == null ? new AllowedPromptPlaceholders()
				: new AllowedPromptPlaceholders(true, allowed.stream().sorted().toList());
	}

	/**
	 * Tells the UI whether prompt template editing (save/delete) is enabled for
	 * this deployment. When false the admin editor keeps save and delete disabled
	 * regardless of the other rules.
	 *
	 * @return true when {@code ai.gebo.prompt-templates.editingEnabled} is set
	 */
	@GetMapping(value = "isPromptTemplateEditingEnabled", produces = MediaType.APPLICATION_JSON_VALUE)
	public boolean isPromptTemplateEditingEnabled() {
		return editingConfig.isEditingEnabled();
	}

	/**
	 * Returns a lightweight view (use code, language, description) of every prompt
	 * template known at runtime (static library ones plus their mongo overrides),
	 * for the prompt templates list. The full template texts are not shipped. The
	 * hidden templates ({@link IGHiddenEntity}) are left out: a code is hidden when
	 * its library template or its stored override is.
	 *
	 * @return the light views of all prompt templates
	 */
	@GetMapping(value = "getAllPromptConfigsLightList", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GPromptTemplateLightView> getAllPromptConfigsLightList() {
		// getConfigurations() unions the static library templates with their mongo
		// copies; a static template and its override share the same code, and the
		// override is the one that actually resolves, so collapse duplicates by code
		// keeping the non-static (mongo) one when both are present.
		java.util.LinkedHashMap<String, GPromptTemplateConfig> byCode = new java.util.LinkedHashMap<>();
		final Set<String> hiddenCodes = new HashSet<>();
		for (GPromptTemplateConfig config : promptConfigDao.getConfigurations()) {
			if (IGHiddenEntity.isHidden(config)) {
				hiddenCodes.add(config.getCode());
			}
			GPromptTemplateConfig existing = byCode.get(config.getCode());
			boolean isDynamic = config.getConfigDeclarated() == null || !config.getConfigDeclarated();
			if (existing == null || isDynamic) {
				byCode.put(config.getCode(), config);
			}
		}
		byCode.keySet().removeAll(hiddenCodes);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("getAllPromptConfigsLightList listing " + byCode.size() + " prompt template(s), "
					+ hiddenCodes.size() + " hidden left out");
		}
		return byCode.values().stream().map(config -> {
			GPromptTemplateLightView view = GPromptTemplateLightView.of(config);
			// Most static library templates carry no description of their own; fall back
			// to the GPromptUseInfo catalog entry so the list stays informative.
			if ((view.getDescription() == null || view.getDescription().trim().isEmpty())
					&& view.getPromptUse() != null) {
				GPromptUseInfo useInfo = promptUseInfoDao.findByCode(view.getPromptUse());
				if (useInfo != null && useInfo.getDescription() != null) {
					view.setDescription(useInfo.getDescription());
				}
			}
			return view;
		}).toList();
	}

	/**
	 * Retrieves a prompt configuration by its code.
	 *
	 * @param code The unique identifier for the prompt configuration
	 * @return The found GPromptConfig object
	 * @throws GeboPersistenceException If there's an error during the database
	 *                                  operation
	 */
	@GetMapping(value = "findPromptConfigByCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GPromptTemplateConfig findPromptConfigByCode(@RequestParam("code") String code)
			throws GeboPersistenceException {
		return promptConfigDao.findByCode(code);
	}

	/**
	 * Retrieves the {@link GPromptUseInfo} catalog entry (description, owning
	 * module and documented placeholders) for a given prompt use code, so the
	 * prompt-editing UI can render the placeholders reference and validate that
	 * every documented placeholder is present in the edited templates.
	 *
	 * @param useCode The prompt use code (the {@code promptUse} of a template)
	 * @return The matching GPromptUseInfo, or {@code null} if none is declared
	 */
	@GetMapping(value = "findGPromptUseInfoByUseCode", produces = MediaType.APPLICATION_JSON_VALUE)
	public GPromptUseInfo findGPromptUseInfoByUseCode(@RequestParam("useCode") String useCode) {
		return promptUseInfoDao.findByCode(useCode);
	}

	/**
	 * Creates a new prompt configuration.
	 * 
	 * @param Config The prompt configuration to insert
	 * @return The inserted GPromptConfig object with generated ID
	 * @throws GeboPersistenceException If there's an error during the database
	 *                                  operation
	 */
	@PostMapping(value = "insertPromptConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public GPromptTemplateConfig insertPromptConfig(@RequestBody GPromptTemplateConfig Config)
			throws GeboPersistenceException {
		keepHidden(Config);
		return promptConfigDao.insert(Config);
	}

	/**
	 * Updates an existing prompt configuration.
	 * 
	 * @param Config The prompt configuration to update
	 * @return The updated GPromptConfig object
	 * @throws GeboPersistenceException If there's an error during the database
	 *                                  operation
	 */
	@PostMapping(value = "updatePromptConfig", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public GPromptTemplateConfig updatePromptConfig(@RequestBody GPromptTemplateConfig Config)
			throws GeboPersistenceException {
		keepHidden(Config);
		return promptConfigDao.update(Config);
	}

	/**
	 * The hidden flag is the system's, never the client's: the template sent takes
	 * the one of the template with its code, the library one when it is an override
	 * being created (none for a new template).
	 */
	private void keepHidden(GPromptTemplateConfig config) {
		if (config == null) {
			return;
		}
		final GPromptTemplateConfig known = config.getCode() != null ? promptConfigDao.findByCode(config.getCode())
				: null;
		if (LOGGER.isDebugEnabled() && !Objects.equals(config.getHidden(), known != null ? known.getHidden() : null)) {
			LOGGER.debug("The hidden flag:" + config.getHidden() + " sent for the prompt template code:"
					+ config.getCode() + " is not the client's to change, kept:"
					+ (known != null ? known.getHidden() : null));
		}
		IGHiddenEntity.keepHidden(config, known);
	}

	/**
	 * Copies the prompt template with the given code under a new prompt use, one
	 * not yet in the system (see
	 * {@link IGPromptTemplatesCopyService#copyPromptTemplate(String, String)}).
	 *
	 * @param code      the code of the prompt template to copy
	 * @param promptUse the prompt use of the copy
	 * @return the stored copy, or a {@code null} result with the error messages
	 */
	@PostMapping(value = "copyPromptConfig", produces = MediaType.APPLICATION_JSON_VALUE)
	public OperationStatus<GPromptTemplateConfig> copyPromptConfig(@RequestParam("code") String code,
			@RequestParam("promptUse") String promptUse) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("REST copyPromptConfig code:" + code + " promptUse:" + promptUse);
		}
		final OperationStatus<GPromptTemplateConfig> status = promptTemplatesCopyService.copyPromptTemplate(code,
				promptUse);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("REST copyPromptConfig code:" + code + " produced a copy:"
					+ (status != null && status.getResult() != null ? status.getResult().getCode() : null)
					+ " message(s):" + (status != null && status.getMessages() != null ? status.getMessages().size() : 0));
		}
		return status;
	}

	/**
	 * Deletes a prompt configuration.
	 * 
	 * @param Config The prompt configuration to delete
	 * @throws GeboPersistenceException If there's an error during the database
	 *                                  operation
	 */
	@PostMapping(value = "deletePromptConfig", consumes = MediaType.APPLICATION_JSON_VALUE)
	public void deletePromptConfig(@RequestBody GPromptTemplateConfig Config) throws GeboPersistenceException {
		promptConfigDao.delete(Config);
	}

	/**
	 * Retrieves all prompt configurations with pagination.
	 * 
	 * @param page The pagination parameters
	 * @return A page of GPromptConfig objects
	 * @throws GeboPersistenceException If there's an error during the database
	 *                                  operation
	 */

	@Data
	public static class PromptFilter {
		private String modelUse = null;
		private String langCode = null;
		private String modelProvider = null;
		private String modelCode = null;

	}

	/**
	 * Retrieves prompt configurations that match the given example with pagination.
	 * 
	 * @param param Contains pagination information and the filter example
	 * @return A page of GPromptConfig objects matching the criteria
	 * @throws GeboPersistenceException If there's an error during the database
	 *                                  operation
	 */
	@PostMapping(value = "getPromptConfigByFilter", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public GPromptTemplateConfig getPromptConfigByFilter(@RequestBody PromptFilter param)
			throws GeboPersistenceException {
		return promptConfigDao.exactFindByPromptUse(param.modelUse, param.langCode, param.modelProvider,
				param.modelCode);
	}

	/**
	 * Retrieves all unique prompt categories from existing configurations.
	 * 
	 * @return A sorted list of all unique prompt categories
	 * @throws GeboPersistenceException If there's an error during the database
	 *                                  operation
	 */
	@GetMapping(value = "getPromptCategories", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<String> getPromptCategories() throws GeboPersistenceException {
		Stream<GPromptTemplateConfig> stream = promptConfigDao.getConfigurations().stream();
		final TreeMap<String, Boolean> cats = new TreeMap<String, Boolean>();
		stream.forEach(x -> {
			if (x.getPromptCategory() != null) {
				cats.put(x.getPromptCategory(), true);
			}
		});
		return new ArrayList<String>(cats.keySet());
	}

	/**
	 * Retrieves the prompt templates declared as agent prompts of the given agent
	 * service.
	 *
	 * @param agentId The agent service id (the {@code agentServiceId} of an agent
	 *                configuration)
	 * @return The agent prompt templates whose {@code agentId} matches, but the hidden
	 *         ones ({@link IGHiddenEntity}), which are found by their use only
	 */
	@GetMapping(value = "findPromptConfigByAgentId", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<GPromptTemplateConfig> findPromptConfigByAgentId(@RequestParam("agentId") String agentId) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin findPromptConfigByAgentId(...) agentId:" + agentId);
		}
		final List<GPromptTemplateConfig> found = promptConfigDao.findByAgentId(agentId);
		// the hidden ones are not offered: the agents declaring them find them by their use
		final List<GPromptTemplateConfig> prompts = IGHiddenEntity.visible(found);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End findPromptConfigByAgentId(...) agentId:" + agentId + " returned " + prompts.size()
					+ " prompt template(s), " + ((found != null ? found.size() : 0) - prompts.size())
					+ " hidden left out");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<AGENT_PROMPT_TEMPLATES agentId=" + agentId + ">");
			LOGGER.trace(String.valueOf(prompts));
			LOGGER.trace("</AGENT_PROMPT_TEMPLATES>");
		}
		return prompts;
	}
}