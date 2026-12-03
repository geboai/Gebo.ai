/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub.model;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.llms.jinfer.model.JinferModelKind;
import lombok.Data;

/**
 * One page of the Hugging Face repositories jinfer can run as a kind, the most downloaded first.
 * Hugging Face gives no total, so a page tells only whether another follows. A kind Hugging Face
 * has no task for is not searched ({@code searchable} false), and a node that cannot reach
 * Hugging Face answers an empty page with {@code reachable} false and the reason in {@code note}.
 */
@Data
public class JinferHubSearchPage {
	private JinferModelKind kind = null;
	private String filter = null;
	/** the page, from 0 */
	private int page = 0;
	private int pageSize = 0;
	private List<JinferHubModel> models = new ArrayList<>();
	/** whether another page follows */
	private boolean more = false;
	private boolean searchable = true;
	private boolean reachable = true;
	private String note = null;
}
