/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.ai.service;

import ai.gebo.architecture.ai.model.GPromptTemplateConfig;
import ai.gebo.model.OperationStatus;

/**
 * Copies prompt templates. A prompt template's code is made of its use, language,
 * model provider and model, so a copy is stored under a prompt use of its own:
 * one that is not yet in the system.
 */
public interface IGPromptTemplatesCopyService {

	/**
	 * Copies the prompt template with the given code under the given prompt use. The
	 * copy has the texts, language, model provider and model of the original, is
	 * stored, editable and never hidden, and is described as a copy of the original
	 * ({@code "<description> (copy)"}). Nothing is copied when the prompt templates
	 * editing is disabled, when the template does not exist or is hidden
	 * ({@link ai.gebo.model.base.IGHiddenEntity}), or when the prompt use is already
	 * in the system: used by a prompt template or described by a prompt use info,
	 * whatever its case.
	 *
	 * @param code      the code of the prompt template to copy
	 * @param promptUse the prompt use of the copy
	 * @return the stored copy, or a {@code null} result with the error messages
	 */
	OperationStatus<GPromptTemplateConfig> copyPromptTemplate(String code, String promptUse);
}
