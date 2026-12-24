/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import ai.gebo.architecture.utils.GeboYamlPropertySourceFactory;
import ai.gebo.llms.jinfer.model.JinferModelKind;
import lombok.Data;

/**
 * The models Gebo.ai offers to run itself, by kind ({@code jinfer/catalog.yml}). The editors list
 * them first; any other GGUF in a Hugging Face or ModelScope repository can be typed.
 */
@Configuration
@ConfigurationProperties(prefix = "ai.gebo.llms.jinfer-catalog")
@PropertySource(value = "classpath:/jinfer/catalog.yml", factory = GeboYamlPropertySourceFactory.class)
@Data
public class JinferCatalog {

	/** One model of the catalog. */
	@Data
	public static class JinferCatalogEntry {
		/** the jinfer model reference */
		private String ref = null;
		private List<JinferModelKind> kinds = new ArrayList<>();
		private String description = null;
		private String informativeUrl = null;
		/** the companion files, by capability, each a model reference */
		private Map<String, String> companions = new HashMap<>();
		/** the model the fast setup proposes first for its kind */
		private boolean presetDefault = false;
	}

	private List<JinferCatalogEntry> models = new ArrayList<>();

	/** The catalog's models of one kind, in their catalog order. */
	public List<JinferCatalogEntry> ofKind(JinferModelKind kind) {
		return models.stream().filter(x -> x.getKinds() != null && x.getKinds().contains(kind)).toList();
	}

	/** The catalog's entry for a reference, or null. */
	public JinferCatalogEntry find(String ref) {
		if (ref == null)
			return null;
		return models.stream().filter(x -> ref.equals(x.getRef())).findFirst().orElse(null);
	}
}
