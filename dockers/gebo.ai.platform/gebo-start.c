/*
 * gebo-start: the first program of the Gebo.ai images built on geboai/platform.
 *
 *   gebo-start <program> [arguments...]
 *
 * Images up to geboai/platform:2.5 ran as root, so the home, work and logs
 * volumes they created are root-owned, and the Java 25 images run the JVM as
 * uid 10001, which cannot write to them. An upgrade with a compose file that has
 * no gebo-volumes-owner service, or with plain `docker run`, then crash-loops
 * (gc.log: Permission denied). This program makes the image fix that by itself:
 *
 *  - Started as root (the default of the images that use it): each of
 *    /opt/gebo.ai/home, /opt/gebo.ai/work and /opt/gebo.ai/logs whose top
 *    directory is not owned by uid 10001 is handed over to 10001:10001, with
 *    its whole tree. Symbolic links are not followed and other filesystems
 *    mounted inside are not entered. Only the top directory is checked, so the
 *    tree is walked once, on the first start after the upgrade. Then it drops
 *    to 10001:10001 and runs the program: nothing after it runs as root.
 *  - Started as another user (Kubernetes runAsUser, `--user 10001:10001`): it
 *    only runs the program.
 *
 * If root cannot become uid 10001 (all capabilities dropped), it stops rather
 * than run the program as root. Built static, because the image has no
 * compiler and its C library may differ from the build stage's.
 */
#define _GNU_SOURCE
#include <errno.h>
#include <ftw.h>
#include <grp.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>
#include <unistd.h>

#define GEBO_UID 10001
#define GEBO_GID 10001

static const char *const OWNED_DIRS[] = {
	"/opt/gebo.ai/home",
	"/opt/gebo.ai/work",
	"/opt/gebo.ai/logs",
};

static unsigned long failures = 0;

static int reown(const char *path, const struct stat *st, int flag, struct FTW *ftw) {
	(void) flag;
	(void) ftw;
	if ((st->st_uid != GEBO_UID || st->st_gid != GEBO_GID) && lchown(path, GEBO_UID, GEBO_GID) != 0) {
		if (failures++ < 5) {
			fprintf(stderr, "gebo-start: cannot re-own %s: %s\n", path, strerror(errno));
		}
	}
	return 0;
}

int main(int argc, char **argv) {
	if (argc < 2) {
		fprintf(stderr, "usage: gebo-start <program> [arguments...]\n");
		return 2;
	}
	if (geteuid() == 0) {
		for (size_t i = 0; i < sizeof(OWNED_DIRS) / sizeof(OWNED_DIRS[0]); i++) {
			const char *dir = OWNED_DIRS[i];
			struct stat st;
			if (lstat(dir, &st) != 0 || !S_ISDIR(st.st_mode) || st.st_uid == GEBO_UID) {
				continue;
			}
			fprintf(stderr, "gebo-start: re-owning %s for uid %d\n", dir, GEBO_UID);
			failures = 0;
			if (nftw(dir, reown, 32, FTW_PHYS | FTW_MOUNT) != 0) {
				fprintf(stderr, "gebo-start: cannot walk %s: %s\n", dir, strerror(errno));
			}
			if (failures) {
				fprintf(stderr, "gebo-start: %lu entries of %s were not re-owned\n", failures, dir);
			}
		}
		const gid_t groups[] = { GEBO_GID };
		if (setgroups(1, groups) != 0 || setgid(GEBO_GID) != 0 || setuid(GEBO_UID) != 0
				|| getuid() == 0 || geteuid() == 0) {
			fprintf(stderr, "gebo-start: cannot switch to uid %d (%s); refusing to run as root."
					" Keep the SETUID and SETGID capabilities, or start the container as 10001:10001.\n",
					GEBO_UID, strerror(errno));
			return 1;
		}
		/* Docker set HOME for root: "/", since the image's /etc/passwd has no root entry
		 * ("/root" elsewhere). The program gets the home of uid 10001, as when the image
		 * started as 10001. */
		const char *home = getenv("HOME");
		if (home == NULL || strcmp(home, "/") == 0 || strcmp(home, "/root") == 0) {
			setenv("HOME", "/home/gebo", 1);
		}
	}
	execvp(argv[1], argv + 1);
	fprintf(stderr, "gebo-start: cannot run %s: %s\n", argv[1], strerror(errno));
	return 127;
}
