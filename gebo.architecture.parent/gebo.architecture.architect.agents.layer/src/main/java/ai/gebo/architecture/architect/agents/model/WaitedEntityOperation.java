/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * The operation on an entity the run waits the user to do: saved with the
 * suspended run, so it holds names, codes and text only, never the class or the
 * entity itself.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WaitedEntityOperation {
	/** The type of the conditions waiting for it: the id of the translator and of the UI's editor. */
	public static final String CONDITION_TYPE = "standard-platform-user-editing-operation";
	/** The name of the Java class of the entity. */
	private String waitedType = null;
	/** The name of the entity in the code: the one the UI has a form registered for. */
	private String entityAlias = null;
	/** The name of the entity for the people, as "knowledge base"; null in what was saved before it existed. */
	private String entityDescription = null;
	/** The code of the entity; null when the user inserts it. */
	private String code = null;
	private UserEntityEventOperation operation = null;
	private EntityDialogSettings entityDialog = null;
	/**
	 * The entity to insert as the model drafted it, as JSON text and with no code; null
	 * when it drafted none, and for the other operations.
	 */
	private String draft = null;

	/** How the entity is called in what people and models read. */
	public String readableEntityName() {
		return entityDescription != null && !entityDescription.isBlank() ? entityDescription : entityAlias;
	}
}
