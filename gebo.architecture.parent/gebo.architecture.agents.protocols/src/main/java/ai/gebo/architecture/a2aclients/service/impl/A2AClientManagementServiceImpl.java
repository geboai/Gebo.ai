package ai.gebo.architecture.a2aclients.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.architecture.a2aclients.model.A2ARemoteSkill;
import ai.gebo.architecture.a2aclients.repository.A2ARemoteAgentConfigRepository;
import ai.gebo.architecture.a2aclients.service.A2AClientManagementService;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.GUserMessage.MsgServerity;
import ai.gebo.model.OperationStatus;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.IdentityAssertionGrantException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.AgentSkill;

/**
 * Default {@link A2AClientManagementService}. Discovery is delegated to
 * {@link A2AClientConnector} (transport + auth); persistence and ownership/
 * security stamping reuse the {@link A2ARemoteAgentConfigRepository} and
 * {@link IGSecurityService}, mirroring {@code McpClientManagementServiceImpl}.
 */
@Service
@AllArgsConstructor
public class A2AClientManagementServiceImpl implements A2AClientManagementService {

	private static final Logger LOGGER = LoggerFactory.getLogger(A2AClientManagementServiceImpl.class);

	private final A2ARemoteAgentConfigRepository repository;
	private final IGSecurityService securityService;
	private final A2AClientConnector connector;
	private final A2AIdentityAssertionDiscovery identityAssertionDiscovery;

	@Override
	public OperationStatus<A2ARemoteAgentConfig> testAndDiscovery(@NotNull @Valid A2ARemoteAgentConfig config) {
		List<GUserMessage> messages = new ArrayList<>();
		validateConnectionConfig(config, messages);
		if (hasErrors(messages)) {
			return reject(messages);
		}
		boolean firstDiscovery = isBlank(config.getCode()) || repository.findById(config.getCode()).isEmpty();
		if (A2AClientConnector.usesPersonSingleSignOn(config)) {
			return checkWithPersonSingleSignOn(config, messages, firstDiscovery);
		}
		try {
			AgentCard card = connector.fetchAgentCard(config);
			List<AgentSkill> remoteSkills = card.skills() != null ? card.skills() : List.of();
			config.setSkills(diffSkills(config.getSkills(), remoteSkills, firstDiscovery));
			messages.add(GUserMessage.successMessage("A2A agent reachable",
					"Discovery completed for '" + card.name() + "': " + size(config.getSkills()) + " skill(s)"
							+ (firstDiscovery ? " (first discovery)" : "")));
			// where the calls will put the key, as decided from this same card
			addKeyPlacementMessage(config, A2AClientConnector.keyPlacement(card), messages);
			return OperationStatus.of(config, messages);
		} catch (Throwable t) {
			LOGGER.error("Error during A2A testAndDiscovery for code:" + config.getCode(), t);
			messages.add(GUserMessage.errorMessage("Cannot reach the A2A agent", t));
			return reject(messages);
		}
	}

	/**
	 * The check of an agent reached with the single sign-on of the person, step by
	 * step as the calls go: what the agent and its authorization server declare,
	 * with no credential; the two token requests, made now in the name of who
	 * presses the check; the agent called with the token obtained. What the first
	 * steps find, the resource and the authorization server, is set on the
	 * configuration: saved with it, it is what the calls ask the tokens for.
	 */
	private OperationStatus<A2ARemoteAgentConfig> checkWithPersonSingleSignOn(A2ARemoteAgentConfig config,
			List<GUserMessage> messages, boolean firstDiscovery) {
		// what the agent and its authorization server declare, before any token is asked
		A2AIdentityAssertionDiscovery.Found found = identityAssertionDiscovery.discover(config);
		messages.addAll(found.messages());
		// the form shows the field of the client at the agent's own authorization server when the check finds
		// that there is one: it then needs what was found, also when a later step fails
		boolean clientToChoose = found.clientToChoose();
		if (!found.complete()) {
			if (!clientToChoose) {
				return reject(messages);
			}
			config.setOauth2SeparateAuthorizationServer(found.separateServer());
			messages.add(GUserMessage.errorMessage("5. The two token requests", "They are made once the client"
					+ " Gebo.ai has at the authorization server of the agent is chosen in '"
					+ A2AIdentityAssertionDiscovery.CLIENT_FIELD + "'"));
			return OperationStatus.of(config, messages);
		}
		config.setOauth2Resource(found.resource());
		config.setOauth2AuthorizationServer(found.authorizationServer());
		config.setOauth2SeparateAuthorizationServer(found.separateServer());
		if (isBlank(config.getOauth2Scopes())) {
			config.setOauth2Scopes(found.scopes());
		}
		try {
			// a token for who presses the check is asked now, and the agent called with it
			A2AClientConnector.PersonCheck check = connector.checkAsPerson(config);
			messages.add(GUserMessage.infoMessage("5. The two token requests", "The identity provider gave the grant"
					+ " and the authorization server of the agent gave the access token, in your name"));
			if (check.refusal() != null) {
				messages.add(GUserMessage.errorMessage(A2APersonCredentialAnswers.STEP_AGENT, "The address the calls"
						+ " go to, " + check.endpoint() + ", refused the access token. " + check.refusal()));
				return clientToChoose ? OperationStatus.of(config, messages) : reject(messages);
			}
			messages.add(check.status() / 100 == 2
					? GUserMessage.infoMessage(A2APersonCredentialAnswers.STEP_AGENT, "The address the calls go to, "
							+ check.endpoint() + ", answered HTTP " + check.status() + " to a request made with the"
							+ " access token: the agent took it")
					: GUserMessage.warnMessage(A2APersonCredentialAnswers.STEP_AGENT, "The address the calls go to, "
							+ check.endpoint() + ", answered HTTP " + check.status() + " to a request made with the"
							+ " access token: it did not refuse the token"));
			discovered(config, check.card(), firstDiscovery, messages);
			return OperationStatus.of(config, messages);
		} catch (Throwable t) {
			IdentityAssertionGrantException noToken = A2AClientConnector.personCredentialFailure(t);
			if (noToken == null) {
				LOGGER.error("Error during A2A testAndDiscovery for code:" + config.getCode(), t);
				messages.add(GUserMessage.errorMessage("Cannot reach the A2A agent", t));
				return clientToChoose ? OperationStatus.of(config, messages) : reject(messages);
			}
			LOGGER.info("A2A testAndDiscovery for code:" + config.getCode() + ": no access token for the person: "
					+ noToken.getMessage());
			if (noToken.getReason() == IdentityAssertionGrantException.Reason.NOT_A_SINGLE_SIGN_ON_SESSION
					|| noToken.getReason() == IdentityAssertionGrantException.Reason.OTHER_LOGIN_CONFIGURATION) {
				// who checks is not signed in through the login configuration: what needs no person was done
				messages.add(GUserMessage.warnMessage("5. The two token requests, and 6. the agent called as the person",
						"These two steps are made in the name of who presses the check, from their single sign-on"
								+ " session: they are made when you are signed in to Gebo.ai through the login"
								+ " configuration '" + config.getOauth2LoginConfigurationCode()
								+ "'. The steps above were made and their answers are kept."));
				if (found.card() != null) {
					// the card the agent serves without a credential tells its skills all the same
					AgentCard card = found.card();
					config.setSkills(diffSkills(config.getSkills(), card.skills() != null ? card.skills() : List.of(),
							firstDiscovery));
					messages.add(GUserMessage.infoMessage("The skills of the agent", "Read from the card the agent serves without a"
							+ " credential ('" + card.name() + "'): " + size(config.getSkills()) + " skill(s)"));
				}
				return OperationStatus.of(config, messages);
			}
			messages.add(GUserMessage.errorMessage(A2APersonCredentialAnswers.step(noToken),
					A2APersonCredentialAnswers.capitalized(A2APersonCredentialAnswers.describe(noToken, config))));
			return clientToChoose ? OperationStatus.of(config, messages) : reject(messages);
		}
	}

	/** The skills of a card just read, set on the configuration against the stored ones. */
	private void discovered(A2ARemoteAgentConfig config, AgentCard card, boolean firstDiscovery,
			List<GUserMessage> messages) {
		List<AgentSkill> remoteSkills = card.skills() != null ? card.skills() : List.of();
		config.setSkills(diffSkills(config.getSkills(), remoteSkills, firstDiscovery));
		messages.add(GUserMessage.successMessage("A2A agent reachable", "Discovery completed for '" + card.name()
				+ "': " + size(config.getSkills()) + " skill(s)" + (firstDiscovery ? " (first discovery)" : "")));
	}

	@Override
	public OperationStatus<A2ARemoteAgentConfig> refreshAgentCard(@NotNull @Valid A2ARemoteAgentConfig config) {
		List<GUserMessage> messages = new ArrayList<>();
		validateConnectionConfig(config, messages);
		if (hasErrors(messages)) {
			return reject(messages);
		}
		boolean firstDiscovery = isBlank(config.getCode()) || repository.findById(config.getCode()).isEmpty();
		if (A2AClientConnector.usesPersonSingleSignOn(config)) {
			// the card the calls hold is dropped, and the agent checked as it is now: what the check finds of
			// its authorization server and of the address the calls go to is what the tokens are asked for
			connector.invalidateEndpointCache(config);
			return checkWithPersonSingleSignOn(config, messages, firstDiscovery);
		}
		try {
			A2AClientConnector.RefreshedCard refreshed = connector.refreshAgentCard(config);
			AgentCard card = refreshed.card();
			List<AgentSkill> remoteSkills = card.skills() != null ? card.skills() : List.of();
			config.setSkills(diffSkills(config.getSkills(), remoteSkills, firstDiscovery));
			messages.add(GUserMessage.successMessage("Agent card refreshed",
					"The calls now use the card of '" + card.name() + "' as just read: " + size(config.getSkills())
							+ " skill(s)" + (firstDiscovery ? " (first discovery)" : "")));
			messages.add(GUserMessage.infoMessage("Where the calls go", refreshed.endpoint()));
			addKeyPlacementMessage(config, refreshed.placement(), messages);
			messages.add(GUserMessage.infoMessage("Input types the agent declares",
					refreshed.inputModes().isEmpty() ? "None: no file is sent to this agent"
							: String.join(", ", refreshed.inputModes())));
			return OperationStatus.of(config, messages);
		} catch (Throwable t) {
			LOGGER.error("Error refreshing the A2A agent card for code:" + config.getCode(), t);
			messages.add(GUserMessage.errorMessage("Cannot read the agent card", t));
			return reject(messages);
		}
	}

	/** Where the calls put the key, for the modes that send a stored one. */
	private static void addKeyPlacementMessage(A2ARemoteAgentConfig config, A2AClientConnector.KeyPlacement placement,
			List<GUserMessage> messages) {
		if (A2AClientConnector.usesStaticKey(config)) {
			messages.add(placement.unsatisfiable()
					? GUserMessage.warnMessage("API key not accepted by the agent card", placement.explanation())
					: GUserMessage.infoMessage("Where the API key is sent", placement.explanation()));
		}
	}

	@Override
	public OperationStatus<A2ARemoteAgentConfig> insert(@NotNull @Valid A2ARemoteAgentConfig config) {
		List<GUserMessage> messages = new ArrayList<>();
		validateConnectionConfig(config, messages);
		if (!isBlank(config.getCode()) && repository.findById(config.getCode()).isPresent()) {
			messages.add(GUserMessage.errorMessage("A2A agent already exists",
					"A remote A2A agent with code '" + config.getCode() + "' already exists; use update instead"));
		}
		if (hasErrors(messages)) {
			return reject(messages);
		}
		try {
			String username = currentUsername();
			Date now = new Date();
			if (isBlank(config.getCode())) {
				config.setCode(UUID.randomUUID().toString());
			}
			config.setUserCreated(username);
			config.setUserModified(username);
			config.setDateCreated(now);
			config.setDateModified(now);
			A2ARemoteAgentConfig saved = repository.insert(config);
			messages.add(GUserMessage.successMessage("A2A agent registered",
					"Remote A2A agent '" + saved.getCode() + "' has been registered"));
			return OperationStatus.of(saved, messages);
		} catch (Throwable t) {
			LOGGER.error("Error inserting A2A agent", t);
			messages.add(GUserMessage.errorMessage("Error registering A2A agent", t));
			return reject(messages);
		}
	}

	@Override
	public OperationStatus<A2ARemoteAgentConfig> update(@NotNull @Valid A2ARemoteAgentConfig config) {
		List<GUserMessage> messages = new ArrayList<>();
		validateConnectionConfig(config, messages);
		if (isBlank(config.getCode())) {
			messages.add(GUserMessage.errorMessage("Missing code", "The A2A agent to update must have a code"));
			return reject(messages);
		}
		Optional<A2ARemoteAgentConfig> existingOpt = repository.findById(config.getCode());
		if (existingOpt.isEmpty()) {
			messages.add(GUserMessage.errorMessage("A2A agent does not exist",
					"No remote A2A agent with code '" + config.getCode() + "' exists; use insert to create it"));
		}
		if (hasErrors(messages)) {
			return reject(messages);
		}
		try {
			A2ARemoteAgentConfig existing = existingOpt.get();
			securityService.checkBeingCreator(existing);
			config.setUserCreated(existing.getUserCreated());
			config.setDateCreated(existing.getDateCreated());
			config.setUserModified(currentUsername());
			config.setDateModified(new Date());
			A2ARemoteAgentConfig saved = repository.save(config);
			messages.add(GUserMessage.successMessage("A2A agent updated",
					"Remote A2A agent '" + saved.getCode() + "' has been updated"));
			return OperationStatus.of(saved, messages);
		} catch (SecurityException se) {
			messages.add(GUserMessage.errorMessage("Not allowed",
					"You are not allowed to update A2A agent '" + config.getCode() + "'"));
			return reject(messages);
		} catch (Throwable t) {
			LOGGER.error("Error updating A2A agent", t);
			messages.add(GUserMessage.errorMessage("Error updating A2A agent", t));
			return reject(messages);
		}
	}

	@Override
	public OperationStatus<Boolean> delete(@NotNull @Valid A2ARemoteAgentConfig config) {
		List<GUserMessage> messages = new ArrayList<>();
		if (config == null || isBlank(config.getCode())) {
			messages.add(GUserMessage.errorMessage("Missing A2A agent", "No A2A agent (or code) was provided"));
			return rejectBoolean(messages);
		}
		Optional<A2ARemoteAgentConfig> existingOpt = repository.findById(config.getCode());
		if (existingOpt.isEmpty()) {
			messages.add(GUserMessage.errorMessage("A2A agent does not exist",
					"No remote A2A agent with code '" + config.getCode() + "' exists"));
			return rejectBoolean(messages);
		}
		try {
			A2ARemoteAgentConfig existing = existingOpt.get();
			securityService.checkBeingCreator(existing);
			repository.delete(existing);
			messages.add(GUserMessage.successMessage("A2A agent deleted",
					"Remote A2A agent '" + existing.getCode() + "' has been deleted"));
			return OperationStatus.of(Boolean.TRUE, messages);
		} catch (SecurityException se) {
			messages.add(GUserMessage.errorMessage("Not allowed",
					"You are not allowed to delete A2A agent '" + config.getCode() + "'"));
			return rejectBoolean(messages);
		} catch (Throwable t) {
			LOGGER.error("Error deleting A2A agent", t);
			messages.add(GUserMessage.errorMessage("Error deleting A2A agent", t));
			return rejectBoolean(messages);
		}
	}

	@Override
	public OperationStatus<A2ARemoteAgentConfig> findByCode(String code) {
		if (isBlank(code)) {
			return OperationStatus.ofError("Missing code", "No A2A agent code was provided");
		}
		Optional<A2ARemoteAgentConfig> found = repository.findById(code);
		if (found.isEmpty()) {
			return OperationStatus.ofError("A2A agent not found", "No remote A2A agent with code '" + code + "' exists");
		}
		return OperationStatus.of(found.get());
	}

	@Override
	public Page<A2ARemoteAgentConfig> list(Pageable pageable) {
		return repository.findAll(pageable != null ? pageable : Pageable.unpaged());
	}

	// ---------------------------------------------------------------------
	// helpers
	// ---------------------------------------------------------------------

	/**
	 * Diffs stored skills against the ones discovered on the remote Agent Card,
	 * setting the {@code addedOnRemote}/{@code deletedOnRemote} flags. Matches by
	 * skill id.
	 */
	private List<A2ARemoteSkill> diffSkills(List<A2ARemoteSkill> stored, List<AgentSkill> remote,
			boolean firstDiscovery) {
		List<A2ARemoteSkill> out = new ArrayList<>();
		Map<String, A2ARemoteSkill> storedById = new LinkedHashMap<>();
		if (stored != null) {
			for (A2ARemoteSkill s : stored) {
				storedById.put(s.getId(), s);
			}
		}
		Map<String, Boolean> seen = new LinkedHashMap<>();
		for (AgentSkill remoteSkill : remote) {
			String id = remoteSkill.id();
			seen.put(id, Boolean.TRUE);
			A2ARemoteSkill existing = firstDiscovery ? null : storedById.get(id);
			if (existing == null) {
				A2ARemoteSkill created = mapSkill(remoteSkill);
				created.setAddedOnRemote(Boolean.TRUE);
				created.setDeletedOnRemote(Boolean.FALSE);
				out.add(created);
			} else {
				existing.setAddedOnRemote(Boolean.FALSE);
				existing.setDeletedOnRemote(Boolean.FALSE);
				out.add(existing);
			}
		}
		if (!firstDiscovery && stored != null) {
			for (A2ARemoteSkill s : stored) {
				if (!seen.containsKey(s.getId())) {
					s.setAddedOnRemote(Boolean.FALSE);
					s.setDeletedOnRemote(Boolean.TRUE);
					out.add(s);
				}
			}
		}
		return out;
	}

	private A2ARemoteSkill mapSkill(AgentSkill skill) {
		A2ARemoteSkill model = new A2ARemoteSkill();
		model.setId(skill.id());
		model.setName(skill.name());
		model.setDescription(skill.description());
		model.setTags(skill.tags());
		model.setInputModes(skill.inputModes());
		model.setOutputModes(skill.outputModes());
		return model;
	}

	private void validateConnectionConfig(A2ARemoteAgentConfig config, List<GUserMessage> messages) {
		if (config == null) {
			messages.add(GUserMessage.errorMessage("Missing config", "No A2A agent configuration was provided"));
			return;
		}
		if (isBlank(config.getAgentCardUrl())) {
			messages.add(GUserMessage.errorMessage("Missing agentCardUrl", "agentCardUrl is required to reach an A2A agent"));
		}
		if (isBlank(config.getExportingPrefix())) {
			messages.add(GUserMessage.errorMessage("Missing exportingPrefix",
					"exportingPrefix is required to namespace the remote agent's local id"));
		}
		if (A2AClientConnector.usesPersonSingleSignOn(config) && isBlank(config.getOauth2LoginConfigurationCode())) {
			messages.add(GUserMessage.errorMessage("Missing login configuration",
					"The single sign-on of the person requires the login configuration whose people reach the agent"));
		}
	}

	private String currentUsername() {
		UserInfos user = securityService.getCurrentUser();
		return user != null ? user.getUsername() : "system";
	}

	private static int size(List<?> list) {
		return list != null ? list.size() : 0;
	}

	private static boolean hasErrors(List<GUserMessage> messages) {
		return messages.stream().anyMatch(m -> m.getSeverity() == MsgServerity.error);
	}

	private static OperationStatus<A2ARemoteAgentConfig> reject(List<GUserMessage> messages) {
		return OperationStatus.of((A2ARemoteAgentConfig) null, messages);
	}

	private static OperationStatus<Boolean> rejectBoolean(List<GUserMessage> messages) {
		return OperationStatus.of((Boolean) null, messages);
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}
