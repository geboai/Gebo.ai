/**
 * AI generated comments
 * 
 * Service implementation for managing OAuth2 authorized clients and their tokens.
 * It interacts with a secrets management service to store, retrieve, and remove token data.
 */
package ai.gebo.security.services.impl;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboOauth2TokenSecretContent;
import ai.gebo.secrets.model.SecretInfo;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import lombok.AllArgsConstructor;

/**
 * Implements the OAuth2AuthorizedClientService to manage storing and retrieving
 * OAuth2 tokens using a secret management service.
 */
@AllArgsConstructor
public class GOauth2AuthorizedClientService implements OAuth2AuthorizedClientService {

	/**
	 * The request attribute under which the tokens of the login being completed are
	 * left for the success handler of the same request.
	 */
	public static final String LOGIN_AUTHORIZED_CLIENT_ATTRIBUTE = GOauth2AuthorizedClientService.class.getName()
			+ ".LOGIN_AUTHORIZED_CLIENT";

	private final ClientRegistrationRepository clientRegistrationRepository;
	private final IGeboSecretsAccessService secrets;

	 
	/**
	 * Builds a unique secret ID for storing OAuth2 tokens based on principal and
	 * registration ID.
	 * 
	 * @param principal      the principal (user) name
	 * @param registrationId the client registration ID
	 * @return a unique secret ID
	 */
	private String buildSecretId(String principal, String registrationId) {
		return "oauth2-client-token-" + registrationId + "-" + principal;
	}

	/**
	 * Saves an OAuth2 client by storing its associated tokens in the secret
	 * management service.
	 * 
	 * @param client    the authorized OAuth2 client containing the tokens
	 * @param principal the authentication object representing the current principal
	 *                  (user)
	 */
	@Override
	public void saveAuthorizedClient(OAuth2AuthorizedClient client, Authentication principal) {
		// The login that is being completed hands these very tokens to its success
		// handler. The record written below is one per user and configuration, so
		// reading it back there could give the tokens of another device of the same
		// person logging in at the same moment.
		RequestAttributes request = RequestContextHolder.getRequestAttributes();
		if (request != null) {
			request.setAttribute(LOGIN_AUTHORIZED_CLIENT_ATTRIBUTE, client, RequestAttributes.SCOPE_REQUEST);
		}
		GeboOauth2TokenSecretContent content = new GeboOauth2TokenSecretContent();
		// Store principal name and client registration details
		content.setPrincipalName(principal.getName());
		content.setRegistrationId(client.getClientRegistration().getRegistrationId());
		content.setAccessToken(client.getAccessToken());
		content.setRefreshToken(client.getRefreshToken());

		String secretId = buildSecretId(principal.getName(), client.getClientRegistration().getRegistrationId());
		try {
			// One record per user and registration. Storing without removing the previous
			// one left a record holding the provider's access and refresh tokens behind at
			// every single login, and nothing ever read them again because the id they were
			// filed under was random while the load below looks them up by this one.
			removeAuthorizedClient(client.getClientRegistration().getRegistrationId(), principal.getName());
			secrets.storeSecret(content, "OAuth2 token", secretId, secretId);
		} catch (GeboCryptSecretException e) {
			throw new RuntimeException("Cannot store secret token", e);
		}
	}

	/**
	 * Loads an authorized OAuth2 client using the stored secret information.
	 * 
	 * @param clientRegistrationId the client registration ID
	 * @param principalName        the principal (user) name
	 * @return the loaded OAuth2AuthorizedClient
	 */
	@Override
	public <T extends OAuth2AuthorizedClient> T loadAuthorizedClient(String clientRegistrationId,
			String principalName) {
		String secretId = buildSecretId(principalName, clientRegistrationId);
		try {
			// Looked up by context code, not by id: records written before the tokens were
			// filed under a stable id carry a random one. No tokens for this user and
			// registration is an ordinary answer, not a failure: Spring asks for them
			// before there is anything to find.
			List<SecretInfo> stored = secrets.getSecretInfoByContextCode(secretId);
			if (stored == null || stored.isEmpty()) {
				return null;
			}
			AbstractGeboSecretContent content = secrets.getSecretContentById(stored.get(0).getCode());
			if (content instanceof GeboOauth2TokenSecretContent tokenContent) {
				// Retrieve client registration and create OAuth2AuthorizedClient from secret
				// content
				ClientRegistration registration = clientRegistrationRepository
						.findByRegistrationId(clientRegistrationId);
				return (T) new OAuth2AuthorizedClient(registration, principalName, tokenContent.getAccessToken(),
						tokenContent.getRefreshToken());
			} else
				throw new RuntimeException(
						"The secret context:" + secretId + " is not a valid GeboOauth2TokenSecretContent");
		} catch (GeboCryptSecretException e) {
			throw new RuntimeException("Token load failure from secrets layer", e);
		}
	}

	/**
	 * Removes an authorized OAuth2 client by deleting its associated tokens from
	 * the secret management service.
	 * 
	 * @param registrationId the client registration ID
	 * @param principalName  the principal (user) name
	 */
	@Override
	public void removeAuthorizedClient(String registrationId, String principalName) {
		String secretId = buildSecretId(principalName, registrationId);
		try {
			List<SecretInfo> secretsList = secrets.getSecretInfoByContextCode(secretId);
			for (SecretInfo secretInfo : secretsList) {
				// Delete each secret associated with this OAuth2 client
				secrets.deleteSecret(secretInfo.getCode());
			}
		} catch (GeboCryptSecretException e) {
			throw new RuntimeException("Token deletion failure from secrets layer", e);
		}
	}
}