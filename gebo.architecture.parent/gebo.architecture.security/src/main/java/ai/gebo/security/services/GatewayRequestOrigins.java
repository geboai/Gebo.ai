/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services;

/**
 * Present as a bean in a microservices deployment only: the modules that contribute
 * it ({@code gebo.microservices.security.client} on every service,
 * {@code gebo.microservices.security.controller} on heimdall) are packaged by no
 * monolith. Never a component: the monolith scans this package too.
 *
 * <p>
 * There a request reaches a service either through the gateway, which writes in
 * {@code X-Forwarded-For} the address it was called from (dropping any a client
 * sent), or from another service, carrying the person's token but the service's own
 * address and user agent. With this bean present, the authentication resolvers tell
 * the token observers a request's address and user agent only when it carries
 * {@code X-Forwarded-For}, and neither otherwise: the sessions store then keeps the
 * ones it has. Without it (the monolith) they are told for every request.
 * </p>
 */
public final class GatewayRequestOrigins {

	/** The header the gateway writes the caller's address in. */
	public static final String FORWARDED_FOR = "X-Forwarded-For";

	/**
	 * Whether the token observers are told the address and the user agent of a
	 * request.
	 *
	 * @param gatewayOnly  whether this bean is present
	 * @param forwardedFor the request's {@code X-Forwarded-For}, or {@code null}
	 */
	public static boolean tellsOrigin(boolean gatewayOnly, String forwardedFor) {
		return !gatewayOnly || (forwardedFor != null && !forwardedFor.isBlank());
	}
}
