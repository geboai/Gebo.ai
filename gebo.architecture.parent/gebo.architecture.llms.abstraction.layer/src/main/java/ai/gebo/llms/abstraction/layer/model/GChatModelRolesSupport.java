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
 * The system roles the models of a chat model type may hold besides the ones every chat
 * model may (system default chat model, system default service model): the chat model
 * editors and the setup offer a role by it, and a configuration asking for a role its
 * model may not hold is refused when saved.
 */
@Data
public class GChatModelRolesSupport {
	/** The chat model type the models belong to. */
	private String modelTypeCode = null;
	/**
	 * The models, of the ones asked, that may be the system architect model
	 * ({@link ChatModelsUses#ARCHITECT}), as the models library tells; in the order asked.
	 */
	private List<String> architectModels = new ArrayList<>();

	public GChatModelRolesSupport() {
	}

	public GChatModelRolesSupport(String modelTypeCode, List<String> architectModels) {
		this.modelTypeCode = modelTypeCode;
		this.architectModels = architectModels != null ? new ArrayList<>(architectModels) : new ArrayList<>();
	}
}
