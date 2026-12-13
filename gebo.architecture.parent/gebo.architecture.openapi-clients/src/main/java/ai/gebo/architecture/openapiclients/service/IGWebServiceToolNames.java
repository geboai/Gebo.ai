/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service;

import java.util.Map;

/**
 * The names of the tools of the registered web services of a kind. Agents and
 * processes know a tool by its name: a web service cannot give a name that one of
 * any kind gives already.
 */
public interface IGWebServiceToolNames {
	/**
	 * The names of the tools of the registered services, each with the description of
	 * its service.
	 *
	 * @param exceptCode the code of a service left out: the one being saved
	 */
	Map<String, String> toolNames(String exceptCode);
}
