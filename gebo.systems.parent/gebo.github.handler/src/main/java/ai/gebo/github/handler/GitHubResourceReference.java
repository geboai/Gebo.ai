/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler;

import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.systems.abstraction.layer.IGRemoteVirtualFilesystemResourceReference;

/**
 * The minimal handle to read one GitHub item again, rebuilt from the
 * document's custom meta infos: its type, owner and repository, and the
 * number, numeric id or source path naming it.
 */
public class GitHubResourceReference implements IGRemoteVirtualFilesystemResourceReference {
	public GitHubPathNodeType type = null;
	public String owner = null;
	public String repository = null;
	/** Issue, pull request, discussion or project number. */
	public Integer number = null;
	/** Release, release asset, workflow, workflow run or job id. */
	public Long id = null;
	/** Source file path, relative to the repository root. */
	public String path = null;
	public String branch = null;
	public String contentType = null;

	@Override
	public String toString() {
		return "{type=" + type + ", owner=" + owner + ", repository=" + repository + ", number=" + number + ", id="
				+ id + ", path=" + path + ", branch=" + branch + ", contentType=" + contentType + "}";
	}
}
