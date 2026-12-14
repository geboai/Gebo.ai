package ai.gebo.architecture.ai.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.hibernate.validator.internal.util.ConcurrentReferenceHashMap.ReferenceType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.FileCopyUtils;

import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.architecture.ai.model.GPromptTemplateLibraryReference;
import ai.gebo.architecture.ai.model.GPromptUseInfo;
import lombok.AllArgsConstructor;

public class PromptTemplateProvidersImplementation implements IGStaticPromptsProvider, IGStaticPromptUseInfoProvider {
	private final static Logger LOGGER = LoggerFactory.getLogger(PromptTemplateProvidersImplementation.class);
	final Object objectFromActualClassLoader;
	final List<GPromptTemplateLibraryReference> library;
	final List<GPromptTemplateLibraryReference> override;
	final List<GPromptUseInfo> uses;

	public PromptTemplateProvidersImplementation(Object objectFromActualClassLoader,
			List<GPromptTemplateLibraryReference> library) {
		this.objectFromActualClassLoader = objectFromActualClassLoader;
		this.library = library;
		this.override = List.of();
		this.uses = List.of();
	}

	public PromptTemplateProvidersImplementation(Object objectFromActualClassLoader,
			List<GPromptTemplateLibraryReference> library, List<GPromptTemplateLibraryReference> override) {
		this.objectFromActualClassLoader = objectFromActualClassLoader;
		this.library = library;
		this.override = override;
		this.uses = List.of();
	}

	/**
	 * Full constructor also declaring the {@link GPromptUseInfo} catalog entries
	 * (description/module/placeholders metadata) for the promptUse codes declared
	 * by {@code library}.
	 */
	public PromptTemplateProvidersImplementation(Object objectFromActualClassLoader,
			List<GPromptTemplateLibraryReference> library, List<GPromptTemplateLibraryReference> override,
			List<GPromptUseInfo> uses) {
		this.objectFromActualClassLoader = objectFromActualClassLoader;
		this.library = library;
		this.override = override;
		this.uses = uses != null ? uses : List.of();
	}

	@Override
	public List<GPromptTemplateConfig> promptsList() throws IOException {

		List<GPromptTemplateConfig> out = new ArrayList<GPromptTemplateConfig>();
		Map<String, GPromptTemplateLibraryReference> uniqueEntries = new HashMap<>();
		if (library != null) {
			for (GPromptTemplateLibraryReference reference : library) {
				uniqueEntries.put(reference.getPromptUse().toLowerCase() + "-" + reference.getLangCode().toLowerCase(),
						reference);
			}
		}
		if (override != null) {
			for (GPromptTemplateLibraryReference reference : override) {
				uniqueEntries.put(reference.getPromptUse().toLowerCase() + "-" + reference.getLangCode().toLowerCase(),
						reference);
			}
		}
		List<GPromptTemplateLibraryReference> overriddenList = new ArrayList<>(uniqueEntries.values());

		for (GPromptTemplateLibraryReference reference : overriddenList) {
			LOGGER.info("Loading prompt:" + reference);

			GPromptTemplateConfig prompt = this.loadReference(reference, objectFromActualClassLoader);

			out.add(prompt);

		}

		return out;
	}

	private GPromptTemplateConfig loadReference(GPromptTemplateLibraryReference reference,
			Object objectFromActualClassLoader) throws IOException {
		if (reference.getSystemReference() == null || reference.getSystemReference().trim().length() == 0)
			throw new RuntimeException("One entry of the prompts library has empty systemReference field");
		if (reference.getUserReference() == null || reference.getUserReference().trim().length() == 0)
			throw new RuntimeException("One entry of the prompts library has empty userReference field");
		GPromptTemplateConfig prompt = new GPromptTemplateConfig();
		prompt.setPromptUse(reference.getPromptUse());
		prompt.setLangCode(reference.getLangCode());
		prompt.setModelProvider(reference.getModelProvider());
		prompt.setModelCode(reference.getModelCode());
		prompt.setSystemPromptTemplate(tryLoadString(reference.getSystemReference(), objectFromActualClassLoader));
		prompt.setUserPromptTemplate(tryLoadString(reference.getUserReference(), objectFromActualClassLoader));
		// optional, unlike the system and user templates
		if (reference.getToolsResultsReference() != null && !reference.getToolsResultsReference().isBlank()) {
			prompt.setToolsResultsPromptTemplate(
					tryLoadString(reference.getToolsResultsReference(), objectFromActualClassLoader));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Prompt:" + reference.getPromptUse() + " closes its tools' results with:"
						+ reference.getToolsResultsReference());
			}
		}
		prompt.setChatHistory(reference.getChatHistory());
		prompt.setContextDocuments(reference.getContextDocuments());
		prompt.setAgentId(reference.getAgentId());
		prompt.setAgentPrompt(reference.getAgentPrompt());
		prompt.setDescription(reference.getDescription());
		prompt.setHidden(reference.getHidden());
		if (LOGGER.isDebugEnabled() && Boolean.TRUE.equals(reference.getHidden())) {
			LOGGER.debug("Prompt:" + reference.getPromptUse() + " lang:" + reference.getLangCode()
					+ " is declared hidden: left out of the UI lists, not copied");
		}
		return prompt;
	}

	private String tryLoadString(String reference, Object objectFromActualClassLoader) throws IOException {
		InputStream is = null;
		try {
			is = objectFromActualClassLoader.getClass().getResourceAsStream(reference);
			if (is == null) {
				Path path = Path.of(reference);
				if (Files.exists(path)) {
					is = Files.newInputStream(path);
				}
			}
			if (is == null) {
				throw new IOException("Cannot find resource:" + reference);
			}
			ByteArrayOutputStream bos = new ByteArrayOutputStream();
			FileCopyUtils.copy(is, bos);
			bos.flush();
			return bos.toString();
		} finally {
			try {
				if (is != null)
					is.close();
			} catch (Throwable th) {
			}
		}
	}

	@Override
	public List<GPromptUseInfo> uses() {
		if (uses == null || uses.isEmpty())
			return List.of();
		Map<String, GPromptUseInfo> uniqueByCode = new HashMap<>();
		for (GPromptUseInfo info : uses) {
			uniqueByCode.put(info.getCode(), info);
		}
		return new ArrayList<>(uniqueByCode.values());
	}

	/**
	 * A prompts configuration registers this class twice, once as
	 * {@link IGStaticPromptsProvider} and once as
	 * {@link IGStaticPromptUseInfoProvider}, and Spring injects each instance
	 * wherever its class fits: both twins reach both lists. Two instances built by
	 * the same configuration object from the same lists are one provider, so the
	 * collectors can skip the second.
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || obj.getClass() != getClass())
			return false;
		PromptTemplateProvidersImplementation other = (PromptTemplateProvidersImplementation) obj;
		return objectFromActualClassLoader == other.objectFromActualClassLoader
				&& Objects.equals(library, other.library) && Objects.equals(override, other.override)
				&& Objects.equals(uses, other.uses);
	}

	@Override
	public int hashCode() {
		return System.identityHashCode(objectFromActualClassLoader);
	}
}