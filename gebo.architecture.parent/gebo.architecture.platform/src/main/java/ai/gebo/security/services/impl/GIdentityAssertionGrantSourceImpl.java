/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services.impl;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import ai.gebo.security.model.oauth2.Oauth2ClientAuthMethod;
import ai.gebo.security.services.IGIdentityAssertionGrantSource;
import ai.gebo.security.services.IGOauth2AuthorizationServerMetadataService;
import ai.gebo.security.services.IdentityAssertionGrantException;
import ai.gebo.security.services.IdentityAssertionGrantException.Reason;
import ai.gebo.security.services.IdentityAssertionGrantException.Step;
import ai.gebo.security.services.impl.GOauth2TokenSessionService.SessionIdToken;

/**
 * Request 1 of the identity assertion authorization grant flow: the ID token of
 * the person's single sign-on session is exchanged at the provider of the login,
 * by the client of the login, for a grant addressed to another authorization
 * server. The grant is used once and not kept.
 */
@Service
public class GIdentityAssertionGrantSourceImpl implements IGIdentityAssertionGrantSource {
	private static final Logger LOGGER = LoggerFactory.getLogger(GIdentityAssertionGrantSourceImpl.class);
	static final String TOKEN_EXCHANGE_GRANT = "urn:ietf:params:oauth:grant-type:token-exchange";
	static final String ID_TOKEN_TYPE = "urn:ietf:params:oauth:token-type:id_token";

	/** Which session the ID token comes from. */
	private interface Session {
		SessionIdToken idToken(boolean newOne);
	}

	private final GOauth2TokenSessionService sessions;
	// Asked for when a grant is asked, not when this is built: the repository is a
	// bean of the security configuration, which is itself built on the services
	// that lead here.
	private final ObjectProvider<ClientRegistrationRepository> clientRegistrations;
	private final GOauth2TokenEndpointClient tokenEndpoint;

	public GIdentityAssertionGrantSourceImpl(GOauth2TokenSessionService sessions,
			ObjectProvider<ClientRegistrationRepository> clientRegistrations, GOauth2TokenEndpointClient tokenEndpoint) {
		this.sessions = sessions;
		this.clientRegistrations = clientRegistrations;
		this.tokenEndpoint = tokenEndpoint;
	}

	@Override
	public Grant grantForPresentedToken(String presentedToken, GrantRequest request)
			throws IdentityAssertionGrantException {
		SessionIdToken first = sessions.idTokenOfPresentedToken(presentedToken, false);
		if (first == null) {
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.NOT_A_SINGLE_SIGN_ON_SESSION,
					"The request presents no token of an open single sign-on session");
		}
		return grant(first, newOne -> sessions.idTokenOfPresentedToken(presentedToken, newOne), request);
	}

	@Override
	public Grant grantForOwner(String username, GrantRequest request) throws IdentityAssertionGrantException {
		SessionIdToken first = sessions.idTokenOfOwner(username, request.loginRegistrationId(), false);
		if (first == null) {
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.NO_OPEN_SESSION, "User " + username
					+ " has no open single sign-on session on the login configuration " + request.loginRegistrationId());
		}
		return grant(first, newOne -> sessions.idTokenOfOwner(username, request.loginRegistrationId(), newOne),
				request);
	}

	private Grant grant(SessionIdToken first, Session session, GrantRequest request)
			throws IdentityAssertionGrantException {
		if (request.loginRegistrationId() == null || !request.loginRegistrationId().equals(first.registrationId())) {
			throw new IdentityAssertionGrantException(Step.SESSION, Reason.OTHER_LOGIN_CONFIGURATION,
					"The single sign-on session of user " + first.username() + " is of the login configuration "
							+ first.registrationId() + ", not of " + request.loginRegistrationId());
		}
		ClientRegistrationRepository repository = clientRegistrations.getIfAvailable();
		ClientRegistration registration = repository != null
				? repository.findByRegistrationId(request.loginRegistrationId())
				: null;
		if (registration == null) {
			throw new IdentityAssertionGrantException(Step.GRANT, Reason.CONFIGURATION,
					"No oauth2 client registration " + request.loginRegistrationId());
		}
		SessionIdToken held = first;
		for (int attempt = 0;; attempt++) {
			if (held == null || held.idToken() == null) {
				throw new IdentityAssertionGrantException(Step.SESSION, Reason.NO_ID_TOKEN,
						"The single sign-on session " + first.sessionId() + " of user " + first.username()
								+ " holds no valid ID token, and the provider of " + first.registrationId()
								+ " gave no new one: a new login gives one");
			}
			GOauth2TokenEndpointClient.Answer answer = ask(registration, held.idToken(), request);
			if (answer.ok()) {
				return grantOf(answer, held, request);
			}
			// the provider does not take the ID token: a new one is asked of it, once
			if (attempt == 0 && "invalid_request".equals(answer.error())) {
				LOGGER.debug("Identity assertion grant: the provider of {} answered invalid_request ({}) for the "
						+ "session {} of user {}, asking it a new ID token", first.registrationId(),
						answer.errorDescription(), first.sessionId(), first.username());
				held = session.idToken(true);
				continue;
			}
			LOGGER.debug("Identity assertion grant: the provider of {} refused the session {} of user {} for the "
					+ "audience {}: {} {} ({})", first.registrationId(), first.sessionId(), first.username(),
					request.audience(), answer.status(), answer.error(), answer.errorDescription());
			throw new IdentityAssertionGrantException(Step.GRANT,
					answer.error() != null ? Reason.REFUSED : Reason.UNEXPECTED_ANSWER, answer.error(),
					answer.errorDescription(),
					"The identity provider of " + first.registrationId() + " gave no grant for " + request.audience()
							+ ": " + (answer.error() != null ? answer.error() : "HTTP " + answer.status())
							+ (answer.errorDescription() != null ? " (" + answer.errorDescription() + ")" : ""),
					null);
		}
	}

	private GOauth2TokenEndpointClient.Answer ask(ClientRegistration registration, String idToken, GrantRequest request)
			throws IdentityAssertionGrantException {
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("grant_type", TOKEN_EXCHANGE_GRANT);
		form.add("requested_token_type", IGOauth2AuthorizationServerMetadataService.ID_JAG_TOKEN_TYPE);
		form.add("subject_token", idToken);
		form.add("subject_token_type", ID_TOKEN_TYPE);
		form.add("audience", request.audience());
		if (request.resource() != null && !request.resource().isBlank()) {
			form.add("resource", request.resource());
		}
		if (request.scope() != null && !request.scope().isBlank()) {
			form.add("scope", request.scope());
		}
		String address = registration.getProviderDetails().getTokenUri();
		try {
			return tokenEndpoint.post(address, registration.getClientId(), registration.getClientSecret(),
					methodOf(registration), form);
		} catch (IOException e) {
			throw new IdentityAssertionGrantException(Step.GRANT, Reason.UNREACHABLE, null, null,
					"The identity provider of " + registration.getRegistrationId() + " did not answer: "
							+ e.getMessage(),
					e);
		} catch (IllegalArgumentException e) {
			throw new IdentityAssertionGrantException(Step.GRANT, Reason.CONFIGURATION, null, null, e.getMessage(), e);
		}
	}

	private static Grant grantOf(GOauth2TokenEndpointClient.Answer answer, SessionIdToken held, GrantRequest request)
			throws IdentityAssertionGrantException {
		String assertion = answer.string("access_token");
		String type = answer.string("issued_token_type");
		if (assertion == null || !IGOauth2AuthorizationServerMetadataService.ID_JAG_TOKEN_TYPE.equals(type)) {
			throw new IdentityAssertionGrantException(Step.GRANT, Reason.UNEXPECTED_ANSWER,
					"The identity provider of " + held.registrationId() + " answered a token of type " + type
							+ ", not an identity assertion grant, for " + request.audience());
		}
		LOGGER.debug("Identity assertion grant issued by the provider of {} for user {} (session {}), audience {}, "
				+ "resource {}, scope {}", held.registrationId(), held.username(), held.sessionId(),
				request.audience(), request.resource(), request.scope());
		return new Grant(assertion, held.sessionId(), held.username(),
				GOauth2TokenSessionService.expiryClaimOf(assertion));
	}

	/** How the client of the login authenticates at the provider's token endpoint. */
	private static Oauth2ClientAuthMethod methodOf(ClientRegistration registration) {
		ClientAuthenticationMethod method = registration.getClientAuthenticationMethod();
		if (method == null || ClientAuthenticationMethod.CLIENT_SECRET_BASIC.equals(method)) {
			return Oauth2ClientAuthMethod.CLIENT_SECRET_BASIC;
		}
		if (ClientAuthenticationMethod.CLIENT_SECRET_POST.equals(method)) {
			return Oauth2ClientAuthMethod.CLIENT_SECRET_POST;
		}
		if (ClientAuthenticationMethod.CLIENT_SECRET_JWT.equals(method)) {
			return Oauth2ClientAuthMethod.CLIENT_SECRET_JWT;
		}
		if (ClientAuthenticationMethod.PRIVATE_KEY_JWT.equals(method)) {
			return Oauth2ClientAuthMethod.PRIVATE_KEY_JWT;
		}
		return Oauth2ClientAuthMethod.NONE;
	}
}
