/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.io.IOException;

/**
 * GitHub refused a download (a raw file, a release asset, a job log) with an
 * HTTP status: 404 when the item is gone or not visible to the token, 410
 * when a job log has passed its retention.
 */
public class GitHubDownloadException extends IOException {
	private static final long serialVersionUID = 1L;
	private final int status;

	public GitHubDownloadException(int status, String message) {
		super(message);
		this.status = status;
	}

	public int getStatus() {
		return status;
	}
}
