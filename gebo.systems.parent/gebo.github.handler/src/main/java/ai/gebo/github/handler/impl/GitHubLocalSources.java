/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.CredentialsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.git.support.GitRemote;
import ai.gebo.git.support.GitRepositorySync;
import ai.gebo.git.support.GitSyncResult;

/**
 * The local copies of the repositories a data source reads the sources of,
 * one folder per repository under the data source's own folder
 * ({@code <owner>/<repository>}). A copy is brought to the repository's default
 * branch the first time a job reaches it, then read from disk for the rest of
 * the job.
 */
public class GitHubLocalSources {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitHubLocalSources.class);
	private final File baseFolder;
	private final Map<String, GitSyncResult> synced = new HashMap<String, GitSyncResult>();

	public GitHubLocalSources(File baseFolder) {
		this.baseFolder = baseFolder;
	}

	public File getBaseFolder() {
		return baseFolder;
	}

	/** Where the copy of a repository is, synced or not. */
	public File folder(String owner, String repository) {
		return new File(new File(baseFolder, owner), repository);
	}

	/** The copy of a repository, brought to its default branch once per job. */
	public synchronized GitSyncResult sync(String owner, GitHubRepositoryInfo repository,
			CredentialsProvider credentials) throws GitAPIException, IOException {
		String key = owner + "/" + repository.name();
		GitSyncResult result = synced.get(key);
		if (result == null) {
			File folder = folder(owner, repository.name());
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Bringing the local copy of {} ({}) to {} in {}", key, repository.cloneUrl(),
						repository.defaultBranch(), folder);
			}
			result = GitRepositorySync.sync(new GitRemote(repository.cloneUrl(), repository.defaultBranch(),
					credentials), folder);
			synced.put(key, result);
			LOGGER.info("Local copy of the GitHub repository {} at {} ({})", key, result.headCommit(),
					result.cloned() ? "cloned" : "updated");
		}
		return result;
	}

	/** The copy of a repository if this job brought it up to date, else null. */
	public synchronized GitSyncResult synced(String owner, String repository) {
		return synced.get(owner + "/" + repository);
	}
}
