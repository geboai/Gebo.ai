/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.git.support;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Stream;

import org.eclipse.jgit.api.CloneCommand;
import org.eclipse.jgit.api.FetchCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.ResetCommand.ResetType;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.api.errors.InvalidRemoteException;
import org.eclipse.jgit.api.errors.TransportException;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.lib.Repository;
import org.eclipse.jgit.transport.CredentialsProvider;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Keeps a local copy of one branch of a remote git repository, for reading its
 * files: a shallow copy (the last commit only, no history), brought to the
 * remote branch at every call.
 *
 * <ul>
 * <li>No copy yet (or the folder holds something else): a shallow clone of the
 * branch.</li>
 * <li>A copy of the same remote: a shallow fetch of the branch, then the
 * working tree is reset to it and cleaned. Nothing is ever committed locally, so
 * there is nothing to merge: a force-pushed branch is followed as well.</li>
 * <li>A copy of another remote, or one that cannot be brought up to date: it
 * is deleted and cloned again. When the remote cannot be reached (network,
 * credentials) the copy is kept as it is and the failure is thrown.</li>
 * </ul>
 * The repository is always closed before returning, so the folder is not held
 * open (Windows locks open files).
 */
public final class GitRepositorySync {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitRepositorySync.class);
	/** The user name GitHub (and others) accept with a token as the password. */
	public static final String TOKEN_USER = "x-access-token";
	private static final String ORIGIN = "origin";
	private static final String HEADS = "refs/heads/";
	/** A lock for each local copy, by its absolute path. */
	private static final ConcurrentHashMap<String, ReentrantLock> LOCKS = new ConcurrentHashMap<String, ReentrantLock>();

	private GitRepositorySync() {
	}

	/** Credentials for an HTTPS remote that takes a token as the password. */
	public static CredentialsProvider tokenCredentials(String token) {
		return new UsernamePasswordCredentialsProvider(TOKEN_USER, token == null ? "" : token);
	}

	/**
	 * Brings the folder to the remote branch, cloning it when needed.
	 *
	 * @param remote where the repository is, which branch (null: the remote's
	 *               default branch) and with which credentials (null: none)
	 * @param folder the local copy
	 */
	public static GitSyncResult sync(GitRemote remote, File folder) throws GitAPIException, IOException {
		ReentrantLock lock = lockOf(folder);
		lock.lock();
		try {
			return syncLocked(remote, folder);
		} finally {
			lock.unlock();
		}
	}

	/**
	 * The lock of a local copy: {@link #sync} holds it while it changes the copy, and
	 * whoever else changes the copy (deletes it, commits in it) takes it as well, so
	 * the two never run at once. It is reentrant: a holder can call {@link #sync}.
	 */
	public static ReentrantLock lockOf(File folder) {
		return LOCKS.computeIfAbsent(folder.toPath().toAbsolutePath().normalize().toString(),
				x -> new ReentrantLock());
	}

	private static GitSyncResult syncLocked(GitRemote remote, File folder) throws GitAPIException, IOException {
		if (isGitRepository(folder)) {
			try {
				GitSyncResult updated = update(remote, folder);
				if (updated != null) {
					return updated;
				}
			} catch (TransportException | InvalidRemoteException e) {
				// the remote cannot be reached or is not there: a new clone would fail the
				// same way, the copy is kept
				throw e;
			} catch (GitAPIException | IOException | RuntimeException e) {
				LOGGER.warn("Cannot bring the local copy " + folder + " of " + remote.uri()
						+ " up to date, cloning it again", e);
			}
			deleteRecursively(folder.toPath());
		} else if (folder.exists()) {
			deleteRecursively(folder.toPath());
		}
		return cloneInto(remote, folder);
	}

	/** Whether the folder holds a git repository. */
	public static boolean isGitRepository(File folder) {
		return new File(folder, ".git").exists();
	}

	/** The copy brought to the remote branch, null when it is a copy of another remote. */
	static GitSyncResult update(GitRemote remote, File folder) throws GitAPIException, IOException {
		try (Git git = Git.open(folder)) {
			Repository repository = git.getRepository();
			String origin = repository.getConfig().getString("remote", ORIGIN, "url");
			if (!sameRemote(origin, remote.uri())) {
				LOGGER.info("The local copy " + folder + " is of " + origin + ", not of " + remote.uri()
						+ ": cloned again");
				return null;
			}
			String branch = remote.branch() != null && !remote.branch().isBlank() ? remote.branch()
					: repository.getBranch();
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Fetching the branch " + branch + " of " + remote.uri() + " into " + folder);
			}
			FetchCommand fetch = git.fetch().setRemote(ORIGIN)
					.setRefSpecs(new RefSpec("+" + HEADS + branch + ":refs/remotes/" + ORIGIN + "/" + branch))
					.setDepth(1);
			remote.configure(fetch).call();
			String remoteBranch = ORIGIN + "/" + branch;
			if (!branch.equals(repository.getBranch())) {
				boolean exists = repository.findRef(HEADS + branch) != null;
				git.checkout().setName(branch).setCreateBranch(!exists).setStartPoint(remoteBranch).setForced(true)
						.call();
			}
			git.reset().setMode(ResetType.HARD).setRef(remoteBranch).call();
			git.clean().setCleanDirectories(true).setForce(true).call();
			GitSyncResult result = new GitSyncResult(folder, branch, head(repository), false);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Local copy " + folder + " of " + remote.uri() + " at " + result);
			}
			return result;
		}
	}

	static GitSyncResult cloneInto(GitRemote remote, File folder) throws GitAPIException, IOException {
		Files.createDirectories(folder.toPath());
		CloneCommand clone = Git.cloneRepository().setURI(remote.uri()).setDirectory(folder).setDepth(1)
				.setCloneAllBranches(false);
		if (remote.branch() != null && !remote.branch().isBlank()) {
			clone.setBranch(HEADS + remote.branch()).setBranchesToClone(List.of(HEADS + remote.branch()));
		}
		remote.configure(clone);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Cloning " + remote.uri() + (remote.branch() != null ? " branch " + remote.branch() : "")
					+ " into " + folder);
		}
		try (Git git = clone.call()) {
			Repository repository = git.getRepository();
			GitSyncResult result = new GitSyncResult(folder, repository.getBranch(), head(repository), true);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Cloned " + remote.uri() + " into " + folder + ": " + result);
			}
			return result;
		}
	}

	private static String head(Repository repository) throws IOException {
		ObjectId head = repository.resolve("HEAD");
		return head == null ? null : head.name();
	}

	/** The same remote, whatever the trailing slash or ".git". */
	static boolean sameRemote(String a, String b) {
		return a != null && b != null && normalized(a).equals(normalized(b));
	}

	private static String normalized(String uri) {
		String value = uri.trim();
		while (value.endsWith("/")) {
			value = value.substring(0, value.length() - 1);
		}
		if (value.endsWith(".git")) {
			value = value.substring(0, value.length() - 4);
		}
		return value;
	}

	/** Deletes a folder and everything in it (read-only files included, as git leaves them). */
	public static void deleteRecursively(Path folder) throws IOException {
		if (!Files.exists(folder)) {
			return;
		}
		try (Stream<Path> paths = Files.walk(folder)) {
			for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
				File file = path.toFile();
				if (!file.canWrite()) {
					file.setWritable(true);
				}
				Files.delete(path);
			}
		}
	}
}
