/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.github.search.api;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Structured GitHub code search filter, filled by a model from the user's
 * question and translated server side into GitHub code search queries over the
 * default branch of the repositories of the system's owners.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@JsonClassDescription("GitHub source code search filter")
public class GitHubCodeSearchFilter extends GitHubSearchScope {
	@JsonPropertyDescription("Programming language of the files, as GitHub names it (for example Java, TypeScript, Python), only when the user states it")
	private String language = null;
	@JsonPropertyDescription("Folder of the repository the files are in (for example src/main), only when the user states it")
	private String path = null;
	@JsonPropertyDescription("File name to find (for example pom.xml), only when the user names a file")
	private String fileName = null;
	@JsonPropertyDescription("File extension without the dot (for example yml), only when the user states it")
	private String extension = null;
}
