/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.controller;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import ai.gebo.security.services.GatewayRequestOrigins;

/**
 * Heimdall sits behind the gateway: the observers of the tokens it authenticates
 * (the sessions store) are told a request's address and user agent only when the
 * gateway forwarded it, never those of a call from another service carrying the
 * person's token. Discovered by heimdall's component scan, like the cluster
 * controllers of this module, which no monolith packages.
 */
@Configuration
public class GatewayRequestOriginsConfiguration {

	@Bean
	public GatewayRequestOrigins gatewayRequestOrigins() {
		return new GatewayRequestOrigins();
	}
}
