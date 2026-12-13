/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.git.support;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.MergeCommand;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.transport.PushResult;
import org.eclipse.jgit.transport.RefSpec;
import org.eclipse.jgit.transport.RemoteRefUpdate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The local copy follows the remote branch: cloned the first time, then
 * fetched and reset (a force push included), cloned again when it is a copy of
 * another remote.
 */
class GitRepositorySyncTest {
	@TempDir
	Path temp;

	private static RevCommit commit(Git git, String file, String content, String message) throws Exception {
		Path path = git.getRepository().getWorkTree().toPath().resolve(file);
		Files.createDirectories(path.getParent());
		Files.writeString(path, content);
		git.add().addFilepattern(file).call();
		return git.commit().setMessage(message).setSign(false).setAuthor("test", "test@example.org")
				.setCommitter("test", "test@example.org").call();
	}

	private static String uri(Path repository) {
		return repository.toUri().toString();
	}

	@Test
	void clonesThenFollowsTheBranchAndAForcePush() throws Exception {
		Path origin = temp.resolve("origin");
		File copy = temp.resolve("copy").toFile();
		try (Git remote = Git.init().setDirectory(origin.toFile()).setInitialBranch("main").call()) {
			RevCommit first = commit(remote, "a.txt", "one", "first");
			GitRemote target = new GitRemote(uri(origin), null, null);

			GitSyncResult cloned = GitRepositorySync.sync(target, copy);
			assertTrue(cloned.cloned());
			assertEquals("main", cloned.branch());
			assertEquals(first.name(), cloned.headCommit());
			assertEquals("one", Files.readString(copy.toPath().resolve("a.txt")));

			RevCommit second = commit(remote, "dir/b.txt", "two", "second");
			Files.writeString(copy.toPath().resolve("stray.txt"), "left behind");
			GitSyncResult updated = GitRepositorySync.sync(target, copy);
			assertFalse(updated.cloned());
			assertEquals(second.name(), updated.headCommit());
			assertEquals("two", Files.readString(copy.toPath().resolve("dir/b.txt")));
			assertFalse(Files.exists(copy.toPath().resolve("stray.txt")), "untracked files are cleaned");

			// history rewritten on the remote: followed without a merge
			remote.reset().setMode(org.eclipse.jgit.api.ResetCommand.ResetType.HARD).setRef(first.name()).call();
			RevCommit rewritten = commit(remote, "a.txt", "rewritten", "rewritten");
			GitSyncResult forced = GitRepositorySync.sync(target, copy);
			assertEquals(rewritten.name(), forced.headCommit());
			assertEquals("rewritten", Files.readString(copy.toPath().resolve("a.txt")));
			assertFalse(Files.exists(copy.toPath().resolve("dir/b.txt")));
		}
	}

	@Test
	void switchesToTheRequestedBranch() throws Exception {
		Path origin = temp.resolve("origin");
		File copy = temp.resolve("copy").toFile();
		try (Git remote = Git.init().setDirectory(origin.toFile()).setInitialBranch("main").call()) {
			commit(remote, "a.txt", "main", "on main");
			remote.branchCreate().setName("dev").call();
			remote.checkout().setName("dev").call();
			RevCommit dev = commit(remote, "a.txt", "dev", "on dev");
			remote.checkout().setName("main").call();

			GitRepositorySync.sync(new GitRemote(uri(origin), null, null), copy);
			assertEquals("main", Files.readString(copy.toPath().resolve("a.txt")));
			GitSyncResult switched = GitRepositorySync.sync(new GitRemote(uri(origin), "dev", null), copy);
			assertEquals("dev", switched.branch());
			assertEquals(dev.name(), switched.headCommit());
			assertEquals("dev", Files.readString(copy.toPath().resolve("a.txt")));
		}
	}

	@Test
	void clonesAgainACopyOfAnotherRemote() throws Exception {
		Path first = temp.resolve("first");
		Path second = temp.resolve("second");
		File copy = temp.resolve("copy").toFile();
		try (Git a = Git.init().setDirectory(first.toFile()).setInitialBranch("main").call();
				Git b = Git.init().setDirectory(second.toFile()).setInitialBranch("main").call()) {
			commit(a, "a.txt", "first", "first");
			RevCommit other = commit(b, "b.txt", "second", "second");
			GitRepositorySync.sync(new GitRemote(uri(first), null, null), copy);
			GitSyncResult result = GitRepositorySync.sync(new GitRemote(uri(second), null, null), copy);
			assertTrue(result.cloned());
			assertEquals(other.name(), result.headCommit());
			assertFalse(Files.exists(copy.toPath().resolve("a.txt")));
		}
	}

	@Test
	void sameRemoteIgnoresTrailingSlashAndDotGit() {
		assertTrue(GitRepositorySync.sameRemote("https://github.com/o/r.git", "https://github.com/o/r/"));
		assertFalse(GitRepositorySync.sameRemote("https://github.com/o/r", "https://github.com/o/s"));
	}

	@Test
	void aShallowCopyCanCommitPushAndPullFastForward() throws Exception {
		Path origin = temp.resolve("origin.git");
		Path seed = temp.resolve("seed");
		File copy = temp.resolve("copy").toFile();
		Git.init().setBare(true).setDirectory(origin.toFile()).setInitialBranch("main").call().close();
		try (Git writer = Git.cloneRepository().setURI(uri(origin)).setDirectory(seed.toFile()).call()) {
			commit(writer, "a.txt", "one", "first");
			commit(writer, "a.txt", "two", "second");
			writer.push().setRefSpecs(new RefSpec("HEAD:refs/heads/main")).call();

			GitRepositorySync.sync(new GitRemote(uri(origin), "main", null), copy);
			try (Git shallow = Git.open(copy)) {
				assertTrue(shallow.getRepository().getObjectDatabase().getShallowCommits().size() > 0,
						"the copy is shallow");
				RevCommit published = commit(shallow, "published.txt", "from the copy", "publish");
				Iterable<PushResult> pushed = shallow.push().setRemote("origin")
						.setRefSpecs(new RefSpec("HEAD:refs/heads/main")).call();
				for (PushResult result : pushed) {
					for (RemoteRefUpdate update : result.getRemoteUpdates()) {
						assertEquals(RemoteRefUpdate.Status.OK, update.getStatus());
					}
				}
				writer.pull().setRemote("origin").setRemoteBranchName("main").call();
				assertEquals(published.name(), writer.getRepository().resolve("HEAD").name());
				RevCommit upstream = commit(writer, "b.txt", "upstream", "upstream");
				writer.push().setRefSpecs(new RefSpec("HEAD:refs/heads/main")).call();
				shallow.pull().setRemote("origin").setRemoteBranchName("main")
						.setFastForward(MergeCommand.FastForwardMode.FF_ONLY).call();
				assertEquals(upstream.name(), shallow.getRepository().resolve("HEAD").name());
			}
			assertFalse(GitRepositorySync.sync(new GitRemote(uri(origin), "main", null), copy).cloned());
		}
	}

	@Test
	void aRemoteThatIsNotThereKeepsTheCopy() throws Exception {
		Path origin = temp.resolve("origin");
		File copy = temp.resolve("copy").toFile();
		try (Git remote = Git.init().setDirectory(origin.toFile()).setInitialBranch("main").call()) {
			commit(remote, "a.txt", "one", "first");
		}
		GitRemote target = new GitRemote(uri(origin), null, null);
		GitRepositorySync.sync(target, copy);
		GitRepositorySync.deleteRecursively(origin);
		assertThrows(GitAPIException.class, () -> GitRepositorySync.sync(target, copy));
		assertEquals("one", Files.readString(copy.toPath().resolve("a.txt")), "the copy is kept");
	}

	@Test
	void aSyncWaitsForWhoeverHoldsTheCopy() throws Exception {
		Path origin = temp.resolve("origin");
		File copy = temp.resolve("copy").toFile();
		try (Git remote = Git.init().setDirectory(origin.toFile()).setInitialBranch("main").call()) {
			commit(remote, "a.txt", "one", "first");
		}
		GitRemote target = new GitRemote(uri(origin), null, null);
		java.util.concurrent.locks.ReentrantLock lock = GitRepositorySync.lockOf(copy);
		assertTrue(lock == GitRepositorySync.lockOf(new File(copy.getPath() + File.separator + ".")),
				"one lock for one folder");
		lock.lock();
		java.util.concurrent.CompletableFuture<GitSyncResult> waiting;
		try {
			waiting = java.util.concurrent.CompletableFuture.supplyAsync(() -> {
				try {
					return GitRepositorySync.sync(target, copy);
				} catch (Exception e) {
					throw new IllegalStateException(e);
				}
			});
			Thread.sleep(300);
			assertFalse(waiting.isDone(), "the sync waits for the holder");
			assertTrue(GitRepositorySync.sync(target, copy).cloned(), "the holder can sync (reentrant)");
		} finally {
			lock.unlock();
		}
		assertFalse(waiting.get(30, java.util.concurrent.TimeUnit.SECONDS).cloned());
	}
}
