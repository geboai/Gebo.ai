/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub.model;

import lombok.Data;

/**
 * A Hugging Face repository of GGUF files that jinfer can run as the kind searched: the
 * architecture its GGUF header names is one a jinfer port loads as that kind. A repository whose
 * card names no task at all is listed too, with {@code kindDeclared} false: its architecture fits,
 * but nothing says the weights are of the kind (a chat model often shares the architecture of an
 * embedding model); the kind check after the download moves it to its own folder when it is not.
 */
@Data
public class JinferHubModel {
	/** owner/name */
	private String repository = null;
	/** the GGUF general.architecture */
	private String architecture = null;
	/** the task the repository declares for the kind searched, null when it declares none */
	private String task = null;
	/** whether the repository declares a task of the kind searched */
	private boolean kindDeclared = false;
	/** the parameters of the model its GGUF header counts */
	private Long parameters = null;
	/** the context length its GGUF header states */
	private Long contextLength = null;
	/** the downloads of the last 30 days, as Hugging Face counts them */
	private Long downloads = null;
	private Long likes = null;
	/** ISO-8601 time of the last change of the repository */
	private String lastModified = null;
	/** a gated repository asks to accept its terms on Hugging Face, then a token to download */
	private boolean gated = false;
	/** a private repository, visible with the token chosen */
	private boolean privateRepository = false;
	/** the licence its card declares */
	private String license = null;
	/** whether the bundled catalog has a model of this repository */
	private boolean inCatalog = false;
}
