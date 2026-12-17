/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.services;

import ai.gebo.model.base.GBaseObject;

/**
 * Says whether an entity the model names may be put to the current user for a
 * change, before the form is shown to them.
 */
public interface IEntityOperationAccessService {

	/**
	 * Whether the entity exists and the current user may change or delete it. One
	 * answer for an entity that is not there and one the user may not change, so
	 * that the model does not learn which codes exist.
	 */
	public boolean isCanChange(Class<? extends GBaseObject> type, String code);
}
