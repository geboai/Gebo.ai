/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.net.ConnectException;
import java.net.NoRouteToHostException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import java.net.http.HttpTimeoutException;

import javax.net.ssl.SSLException;

import org.springframework.web.client.RestClientResponseException;

/**
 * Words a failure to reach GitHub as something the administrator can act on.
 */
public final class GitHubErrors {
	private GitHubErrors() {
	}

	/** What the administrator can do about a failed GitHub call. */
	public static String of(Throwable e, String baseUri) {
		return of(e, baseUri, false);
	}

	/**
	 * What the administrator can do about a failed GitHub call, worded for a
	 * system reading with public access (no token) when {@code publicAccess}.
	 */
	public static String of(Throwable e, String baseUri, boolean publicAccess) {
		if (e instanceof RestClientResponseException re) {
			return refused(re, publicAccess);
		}
		if (e instanceof GitHubDownloadException de) {
			return refused(de.getStatus(), null, null, publicAccess);
		}
		return unreachable(e, baseUri);
	}

	/** A GitHub answer that is not a success, by its status. */
	public static String refused(RestClientResponseException e) {
		return refused(e, false);
	}

	/** A GitHub answer that is not a success, worded for public access when asked. */
	public static String refused(RestClientResponseException e, boolean publicAccess) {
		String remaining = e.getResponseHeaders() != null ? e.getResponseHeaders().getFirst("x-ratelimit-remaining")
				: null;
		String reset = e.getResponseHeaders() != null ? e.getResponseHeaders().getFirst("x-ratelimit-reset") : null;
		String sso = e.getResponseHeaders() != null ? e.getResponseHeaders().getFirst(SSO_HEADER) : null;
		String ssoRequired = ssoRequired(sso);
		if (e.getStatusCode().value() == 403 && ssoRequired != null) {
			return ssoRequired;
		}
		return refused(e.getStatusCode().value(), remaining, reset, publicAccess);
	}

	/** The header GitHub answers with when an organization's single sign-on has not authorized the token. */
	static final String SSO_HEADER = "X-GitHub-SSO";

	/**
	 * What to do when GitHub asks for the single sign-on authorization of the token
	 * ({@code required; url=...}), null otherwise.
	 */
	static String ssoRequired(String ssoHeader) {
		if (ssoHeader == null || !ssoHeader.trim().toLowerCase().startsWith("required")) {
			return null;
		}
		int url = ssoHeader.indexOf("url=");
		return "The organization uses single sign-on and the token is not authorized for it (403): authorize the token for the organization's single sign-on"
				+ (url >= 0 ? " at " + ssoHeader.substring(url + "url=".length()).trim() : " in the token's settings on GitHub");
	}

	static String refused(int status, String rateLimitRemaining, String rateLimitReset) {
		return refused(status, rateLimitRemaining, rateLimitReset, false);
	}

	static String refused(int status, String rateLimitRemaining, String rateLimitReset, boolean publicAccess) {
		if ((status == 403 || status == 429) && "0".equals(rateLimitRemaining)) {
			return "GitHub API rate limit exceeded (" + status + ")"
					+ (rateLimitReset != null ? ": it resets at " + java.time.Instant
							.ofEpochSecond(Long.parseLong(rateLimitReset)) : "")
					+ (publicAccess ? ". Without a token GitHub.com allows 60 requests an hour: a token raises the limit" : "");
		}
		if (publicAccess) {
			switch (status) {
			case 401:
				return "This GitHub server asks every caller to sign in (401), as a GitHub Enterprise Server in private mode does: public access cannot read it. Use a personal access token instead: the token of any account, even a read-only one, reads the public and internal repositories of the server";
			case 403:
				return "GitHub gives this content only to a signed-in caller (403): public access cannot read it, a token can";
			case 404:
				return "Not found on GitHub (404): it may have been deleted, or it is not public";
			default:
				break;
			}
		}
		switch (status) {
		case 401:
			return "GitHub refused the token (401): check the personal access token of the GitHub system, it may be expired or revoked";
		case 403:
			return "The GitHub token cannot read this content (403): check its scopes or permissions, or the organization's token policy";
		case 404:
			return "Not found on GitHub (404): it may have been deleted, or the token cannot see it";
		case 410:
			return "Gone from GitHub (410): a job log past its retention, or a disabled feature";
		case 429:
			return "GitHub secondary rate limit (429): too many requests in a short time";
		default:
			return "GitHub answered " + status;
		}
	}

	/** What went wrong reaching GitHub at all (no HTTP answer). */
	public static String unreachable(Throwable e, String baseUri) {
		String where = baseUri != null ? baseUri : "the GitHub server";
		for (Throwable t = e; t != null; t = t.getCause() == t ? null : t.getCause()) {
			if (t instanceof UnknownHostException) {
				return "Unknown host " + t.getMessage() + ": check the base URI of the GitHub system";
			}
			if (t instanceof ConnectException || t instanceof NoRouteToHostException) {
				return "Cannot connect to " + where + ": check the base URI (" + t.getMessage() + ")";
			}
			if (t instanceof SocketTimeoutException || t instanceof HttpTimeoutException) {
				return "No answer from " + where + " in time: check the base URI and the network";
			}
			if (t instanceof SSLException) {
				return "TLS error talking to " + where + ": " + t.getMessage();
			}
		}
		return e.getMessage();
	}
}
