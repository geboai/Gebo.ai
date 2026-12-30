/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services;

import java.util.concurrent.Callable;

/**
 * Marks, on the thread that makes it, the call of a tool that a person allowed: a
 * call put to a person and answered Allow, or an action request a person allowed.
 * Who allows may answer when the person the call is for is not connected (the human
 * in the loop panel): the call then runs in that person's name with no token
 * presented, and what needs their single sign-on takes it from their open session
 * ({@link IGIdentityAssertionCredentialService}). Only the two places where a
 * person's Allow is read set it, and only around the call that was allowed.
 *
 * @param allowedBy who allowed the call, when it is known
 */
public record PersonAllowedCall(String allowedBy) {
	private static final ThreadLocal<PersonAllowedCall> CURRENT = new ThreadLocal<>();

	/** The allowed call this thread is making; null when it is making none. */
	public static PersonAllowedCall current() {
		return CURRENT.get();
	}

	/** Runs the call a person allowed. */
	public static <T> T during(String allowedBy, Callable<T> call) throws Exception {
		final PersonAllowedCall before = CURRENT.get();
		CURRENT.set(new PersonAllowedCall(allowedBy));
		try {
			return call.call();
		} finally {
			if (before != null) {
				CURRENT.set(before);
			} else {
				CURRENT.remove();
			}
		}
	}
}
