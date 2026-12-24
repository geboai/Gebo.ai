/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.model.base;

import java.util.Collection;
import java.util.List;

/**
 * An entity the system can keep out of sight. A hidden entity works as any other
 * one and is still found by its code, but it is not listed in the admin UI and it
 * cannot be copied. The flag belongs to the system (configuration beans, declared
 * libraries, internal code) and is never edited from the UI: the editing
 * endpoints keep the stored value whatever the client sends
 * ({@link #keepHidden(IGHiddenEntity, IGHiddenEntity)}).
 */
public interface IGHiddenEntity {

	/**
	 * @return true when the entity is kept out of the admin lists and cannot be
	 *         copied; null or false otherwise
	 */
	Boolean getHidden();

	void setHidden(Boolean hidden);

	/**
	 * @return whether the given entity is hidden; a null entity is not
	 */
	static boolean isHidden(IGHiddenEntity entity) {
		return entity != null && Boolean.TRUE.equals(entity.getHidden());
	}

	/**
	 * @return the entities that are not hidden, in their order; an empty list for
	 *         null
	 */
	static <T extends IGHiddenEntity> List<T> visible(Collection<T> entities) {
		if (entities == null) {
			return List.of();
		}
		return entities.stream().filter(x -> x != null && !isHidden(x)).toList();
	}

	/**
	 * Gives the entity received from a client the hidden flag of the stored one, so
	 * a client can neither hide an entity nor show a hidden one.
	 *
	 * @param received the entity a client sent
	 * @param stored   the entity as the system knows it, null when there is none
	 *                 (a new entity is never hidden)
	 * @return the received entity
	 */
	static <T extends IGHiddenEntity> T keepHidden(T received, IGHiddenEntity stored) {
		if (received != null) {
			received.setHidden(stored != null ? stored.getHidden() : null);
		}
		return received;
	}
}
