/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.abstraction.layer.model;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

/**
 * Asks which system roles some models of a chat model type may hold: the model chosen
 * in an editor, or the models a provider's catalogue lists in the setup.
 */
@Data
public class GChatModelRolesSupportRequest {
	/** The chat model type the models belong to. */
	private String modelTypeCode = null;
	/** The models asked about, as the requests name them. */
	private List<String> modelCodes = new ArrayList<>();
}
