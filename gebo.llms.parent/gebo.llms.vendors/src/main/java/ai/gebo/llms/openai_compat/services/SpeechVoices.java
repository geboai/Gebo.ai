/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */


package ai.gebo.llms.openai_compat.services;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.security.services.IGSecurityService;

/**
 * The voice to speak with, among the ones a provider publishes for a speech model.
 * The providers publish names only; the ones telling their language tell it as
 * (openrouter.ai/docs/guides/overview/multimodal/tts, 2027-01-01):
 * <ul>
 * <li>a locale ahead: {@code it-IT-Rosa:MAI-Voice-2.1}, {@code fr_marie_neutral};</li>
 * <li>a locale at the end: {@code aura-2-cesare-it}, {@code ...-aurora_pt_br};</li>
 * <li>the letters of the language and of the gender: {@code if_sara} (Kokoro).</li>
 * </ul>
 */
final class SpeechVoices {
	private static final Logger LOGGER = LoggerFactory.getLogger(SpeechVoices.class);
	private static final String ENGLISH = "en";
	/** The first letters of the voices named by the letters of language and gender. */
	private static final Map<String, String> LANGUAGE_LETTERS = Map.of(ENGLISH, "ab", "es", "e", "fr", "f", "hi", "h",
			"it", "i", "ja", "j", "pt", "p", "zh", "z");

	private SpeechVoices() {
	}

	/**
	 * The first voice named for the language (for its region, when it tells one), else
	 * the first English one, else the first; null when no voice is published.
	 *
	 * @param language a language code as "it" or "pt-BR", null when unknown
	 */
	static String choose(List<String> voices, String language) {
		if (voices == null || voices.isEmpty()) {
			return null;
		}
		if (language != null && !language.isBlank()) {
			final String told = language.trim().toLowerCase(Locale.ROOT).replace('_', '-');
			// the platform says Norwegian, the voices name the written form they read
			final String code = "no".equals(told) ? "nb" : told;
			final String regional = first(voices, code);
			final String found = regional != null ? regional : first(voices, code.split("-")[0]);
			if (found != null) {
				return found;
			}
		}
		final String english = first(voices, ENGLISH);
		return english != null ? english : voices.get(0);
	}

	private static String first(List<String> voices, String code) {
		final String quoted = Pattern.quote(code);
		final String letters = LANGUAGE_LETTERS.get(code);
		final Pattern named = Pattern.compile("^" + quoted + "(-[a-z]{2,4})?-|-" + quoted + "(-[a-z]{2,4})?$"
				+ (letters != null ? "|^[" + letters + "][fm]-" : ""));
		return voices.stream().filter(
				voice -> voice != null && named.matcher(voice.toLowerCase(Locale.ROOT).replace('_', '-')).find())
				.findFirst().orElse(null);
	}

	/**
	 * The language the person asking for the speech uses the platform in; null when they
	 * chose none, or when nobody is asking.
	 */
	static String languageOfTheListener(IGSecurityService securityService) {
		try {
			return securityService.getCurrentUser().getLangCode();
		} catch (RuntimeException e) {
			LOGGER.debug("No person to take the language of the voice from: {}", e.getMessage());
			return null;
		}
	}
}
