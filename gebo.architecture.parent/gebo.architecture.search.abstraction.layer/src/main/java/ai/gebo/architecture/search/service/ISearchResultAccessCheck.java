/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.architecture.search.service;

import ai.gebo.architecture.search.model.SearchResult;

/**
 * Whether the current user may read the content of a result of an external
 * search: the rule that lets them search the source the result comes from.
 * Asked by the readers that open a result's content outside a search.
 */
public interface ISearchResultAccessCheck {

	/**
	 * @param result a result of an external search
	 * @return true when the current user may search the source it comes from
	 */
	public boolean isReadableByCurrentUser(SearchResult result);
}
