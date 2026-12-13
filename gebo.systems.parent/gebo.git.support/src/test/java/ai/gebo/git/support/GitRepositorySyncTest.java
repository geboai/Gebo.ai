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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.revwalk.RevCommit;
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
}
