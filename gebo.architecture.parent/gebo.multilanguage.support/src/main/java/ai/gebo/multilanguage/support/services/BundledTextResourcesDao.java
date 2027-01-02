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
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tools.jackson.databind.ObjectMapper;

/**
 * The English texts an application ships, read from the file of each UI library it is made of and
 * merged in the order given, as the UI merges them. An application extends it with its own files.
 */
public abstract class BundledTextResourcesDao implements IExistingBundledTextResourcesDao {
	private final static ObjectMapper MAPPER = new ObjectMapper();
	protected final Logger LOGGER = LoggerFactory.getLogger(getClass());
	private final List<TextsFile> files;

	/**
	 * The texts of a UI library.
	 * 
	 * @param resource where they are in the classpath
	 * @param source   the file of the sources they come from, as the download of the texts names it
	 */
	public record TextsFile(String resource, String source) {
	}

	/**
	 * @param mainFile   the file that has to be there
	 * @param otherFiles the files merged over it; one that is missing is logged
	 */
	protected BundledTextResourcesDao(TextsFile mainFile, TextsFile... otherFiles) {
		this.files = Stream.concat(Stream.of(mainFile), Stream.of(otherFiles)).toList();
	}

	@Override
	public LinkedHashMap getAllEnglishResources() {
		LOGGER.info("Calling getAllEnglishResources()");
		LinkedHashMap<String, Object> texts = new LinkedHashMap<>();
		getEnglishResourcesBySource().values().forEach(others -> merge(texts, others));
		return texts;
	}

	@Override
	public LinkedHashMap<String, LinkedHashMap<String, Object>> getEnglishResourcesBySource() {
		LOGGER.debug("Reading the English texts of {}", files);
		LinkedHashMap<String, LinkedHashMap<String, Object>> bySource = new LinkedHashMap<>();
		for (TextsFile file : files) {
			LinkedHashMap<String, Object> texts = read(file.resource());
			if (texts != null)
				bySource.put(file.source(), texts);
			else if (bySource.isEmpty())
				throw new RuntimeException("Cannot load " + file.resource());
			else
				LOGGER.warn("No {} in the application, its texts are not in the catalogue", file.resource());
		}
		return bySource;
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
