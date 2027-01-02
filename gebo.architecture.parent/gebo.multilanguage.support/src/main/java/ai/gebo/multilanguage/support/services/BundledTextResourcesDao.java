/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.multilanguage.support.services;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tools.jackson.databind.ObjectMapper;

/**
 * The English texts an application ships, read from the file of each UI library it is made of and
 * merged in the order given, as the UI merges them. An application extends it with its own files.
 */
public abstract class BundledTextResourcesDao implements IExistingBundledTextResourcesDao {
	protected final Logger LOGGER = LoggerFactory.getLogger(getClass());
	private final static ObjectMapper MAPPER = new ObjectMapper();
	private final String mainFile;
	private final List<String> otherFiles;

	/**
	 * @param mainFile   classpath resource that has to be there
	 * @param otherFiles classpath resources merged over it; one that is missing is logged
	 */
	protected BundledTextResourcesDao(String mainFile, String... otherFiles) {
		this.mainFile = mainFile;
		this.otherFiles = List.of(otherFiles);
	}

	@Override
	public LinkedHashMap getAllEnglishResources() {
		LOGGER.info("Calling getAllEnglishResources()");
		LOGGER.debug("Reading the English texts of {} and {}", mainFile, otherFiles);
		LinkedHashMap<String, Object> texts = read(mainFile);
		if (texts == null)
			throw new RuntimeException("Cannot load " + mainFile);
		for (String file : otherFiles) {
			LinkedHashMap<String, Object> others = read(file);
			if (others == null)
				LOGGER.warn("No {} in the application, its texts are not in the catalogue", file);
			else
				merge(texts, others);
		}
		return texts;
	}

	@SuppressWarnings("unchecked")
	private LinkedHashMap<String, Object> read(String file) {
		try (InputStream is = getClass().getResourceAsStream(file)) {
			return is == null ? null : MAPPER.readValue(is, LinkedHashMap.class);
		} catch (IOException e) {
			throw new RuntimeException("Cannot read " + file, e);
		}
	}

	/** Deep merge, the overlay wins on the same text. */
	@SuppressWarnings("unchecked")
	private static void merge(Map<String, Object> base, Map<String, Object> overlay) {
		overlay.forEach((key, value) -> {
			if (base.get(key) instanceof Map existing && value instanceof Map added)
				merge(existing, added);
			else
				base.put(key, value);
		});
	}

}
