package ai.gebo.security.services;

import java.io.IOException;

import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.model.OperationStatus;
import ai.gebo.security.model.SecurityHeaderData;

public interface IGBackendOauth2LoginSPASupportService {
	public static final String BACKEND_OAUTH2_COOKIE_NAME = "BackendOauth2Cookie";

	public String registerOauth2LoginAttempt(String remoteAddress, String nextUri, String tenantId,
			String registrationId) throws BackendOauth2LoginSPASupportException, GeboCryptSecretException;

	/**
	 * How a login the provider accepted ended here.
	 *
	 * @param nextUri where the browser goes next, to collect what the login left
	 *                for it
	 * @param refusal null when a token waits for the browser; otherwise why none
	 *                does, which is what the browser is told
	 */
	public record Oauth2LoginOutcome(String nextUri, String refusal) {
		public boolean isRefused() {
			return refusal != null;
		}
	}

	/**
	 * Ends a login the provider accepted: the browser is left the provider's own
	 * token to present from now on, the access token when the API accepts it for the
	 * user and the ID token otherwise. When the API accepts neither, the login is
	 * refused and the browser is left the reason.
	 *
	 * @param authorizedClient the tokens the provider issued for this login; null
	 *                         when only the ID token is known
	 */
	public Oauth2LoginOutcome oauth2LoginSuccess(String loginAttemptId, String remoteAddress, DefaultOidcUser user,
			OAuth2AuthorizedClient authorizedClient)
			throws BackendOauth2LoginSPASupportException, GeboCryptSecretException;

	public OperationStatus<SecurityHeaderData> getAuthorizationData(String loginAttemptId, String remoteAddress)
			throws BackendOauth2LoginSPASupportException, GeboCryptSecretException, IOException;

}
