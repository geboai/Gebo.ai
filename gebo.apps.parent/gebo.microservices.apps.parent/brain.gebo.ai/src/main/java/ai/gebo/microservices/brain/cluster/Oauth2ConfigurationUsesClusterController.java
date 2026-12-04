/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.cluster;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.microservices.cluster.ClusterParticipantsGuard;
import ai.gebo.microservices.cluster.GeboClusterParticipants;
import ai.gebo.security.services.IGOauth2ConfigurationUsage;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Tells heimdall what of this service uses an OAuth2 configuration.
 *
 * <p>
 * The OAuth2 configurations are administered on heimdall, which refuses to delete
 * one that something uses and lists those uses in the administration form. The
 * remote A2A agents and the MCP servers that get their tokens through one are
 * registered here, and so are the {@link IGOauth2ConfigurationUsage} beans that
 * report them ({@code A2ARemoteAgentOauth2ConfigurationUsage},
 * {@code McpClientOauth2ConfigurationUsage}): heimdall asks this endpoint
 * ({@code BrainOauth2ConfigurationUsage} of {@code heimdall.gebo.ai}) and gets
 * every use they report.
 * </p>
 *
 * <p>
 * Only brain packages this class. Guarded as the cluster controllers of heimdall
 * are: the caller must be a microservice registered in discovery, and like every
 * cluster endpoint it is left out of the OpenAPI specs.
 * </p>
 */
@RestController
@RequestMapping("${ai.gebo.oauth2.uses.cluster.base-path:api/cluster/Oauth2ConfigurationUsesController}")
public class Oauth2ConfigurationUsesClusterController {

	private final ObjectProvider<IGOauth2ConfigurationUsage> usages;
	private final GeboClusterParticipants participants;

	public Oauth2ConfigurationUsesClusterController(ObjectProvider<IGOauth2ConfigurationUsage> usages,
			GeboClusterParticipants participants) {
		this.usages = usages;
		this.participants = participants;
	}

	/**
	 * What of this service uses the configuration, as each use describes itself;
	 * empty when nothing does.
	 *
	 * @param registrationId the registration id of the configuration
	 */
	@GetMapping(value = "oauth2ConfigurationUses", produces = MediaType.APPLICATION_JSON_VALUE)
	public List<String> infrastructureOauth2ConfigurationUses(@RequestParam("registrationId") String registrationId,
			HttpServletRequest request) {
		ClusterParticipantsGuard.check(participants, request);
		List<String> uses = new ArrayList<>();
		for (IGOauth2ConfigurationUsage usage : usages.stream().toList()) {
			List<String> found = usage.usesOf(registrationId);
			if (found != null) {
				uses.addAll(found);
			}
		}
		return uses;
	}
}
