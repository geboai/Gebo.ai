/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.model.base;

import java.util.regex.Pattern;

/**
 * How the copy of an entity is described, the same for every kind of copy:
 * {@code "X (copy)"}, {@code "X (copy 2)"}... where {@code X} is the description
 * of the root original, so the copy of a copy is never {@code "X (copy) (copy)"}.
 */
public final class GCopyDescriptions {

	/** The copy marks ending the description of a copy: {@code " (copy)"}, {@code " (copy 2)"}... */
	private static final Pattern COPY_MARKS_PATTERN = Pattern.compile("(?:\\s*\\(copy(?:\\s+\\d+)?\\))+$",
			Pattern.CASE_INSENSITIVE);

	private GCopyDescriptions() {
	}

	/**
	 * @return the description of the given copy number of an entity described by
	 *         base: {@code "base (copy)"} for 1, {@code "base (copy n)"} after
	 */
	public static String copyDescription(String base, int number) {
		return base + (number == 1 ? " (copy)" : " (copy " + number + ")");
	}

	/**
	 * The description the copies of an entity are named after: its description
	 * without the copy marks ending it, or {@code fallback} when it has none. A
	 * description made of copy marks only is kept as it is.
	 *
	 * @param description the description of the entity copied
	 * @param fallback    what names the entity when it has no description (its
	 *                    code, typically)
	 */
	public static String baseDescription(String description, String fallback) {
		if (description == null || description.isBlank()) {
			return fallback;
		}
		final String trimmed = description.trim();
		final String root = COPY_MARKS_PATTERN.matcher(trimmed).replaceFirst("");
		return root.isBlank() ? trimmed : root;
	}
}
