package ai.gebo.architecture.a2aclients.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.model.OperationStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Administrative CRUD + connectivity/discovery for registered remote A2A agents,
 * mirroring {@code McpClientManagementService}.
 */
public interface A2AClientManagementService {

	/**
	 * Fetches the remote Agent Card and reconciles its skills against the ones
	 * stored on the config: on first discovery (config not yet persisted) every
	 * skill is flagged {@code addedOnRemote}; otherwise skills newly present are
	 * flagged added, skills gone from the remote are flagged deleted, and unchanged
	 * skills keep their stored state.
	 *
	 * @param config the connection config to probe
	 * @return the diffed config, or the diagnostic errors if the agent is unreachable
	 */
	OperationStatus<A2ARemoteAgentConfig> testAndDiscovery(@NotNull @Valid A2ARemoteAgentConfig config);

	/**
	 * Reads the remote Agent Card again and makes this instance's calls use it at
	 * once, instead of the card they hold for up to ten minutes; then reconciles its
	 * skills as {@link #testAndDiscovery} does. The messages tell what the calls now
	 * take from the card: the endpoint, where an API key goes and the input types.
	 *
	 * @param config the connection config whose card is read again
	 * @return the diffed config, or the diagnostic errors if the card cannot be read
	 */
	OperationStatus<A2ARemoteAgentConfig> refreshAgentCard(@NotNull @Valid A2ARemoteAgentConfig config);

	OperationStatus<A2ARemoteAgentConfig> insert(@NotNull @Valid A2ARemoteAgentConfig config);

	OperationStatus<A2ARemoteAgentConfig> update(@NotNull @Valid A2ARemoteAgentConfig config);

	OperationStatus<Boolean> delete(@NotNull @Valid A2ARemoteAgentConfig config);

	OperationStatus<A2ARemoteAgentConfig> findByCode(String code);

	Page<A2ARemoteAgentConfig> list(Pageable pageable);
}
