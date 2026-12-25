package ai.gebo.security.services.impl;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;

import jakarta.servlet.http.HttpServletRequest;

public class GOauth2CustomAuthorizationRequestResolver implements OAuth2AuthorizationRequestResolver {

	private static final Logger LOGGER = LoggerFactory.getLogger(GOauth2CustomAuthorizationRequestResolver.class);
	/**
	 * Google's parameter for a refresh token: without it Google issues none, and the
	 * session of the login ends with its first token.
	 */
	static final String GOOGLE_ACCESS_TYPE = "access_type";
	static final String GOOGLE_ACCESS_TYPE_OFFLINE = "offline";

	private final OAuth2AuthorizationRequestResolver defaultResolver;
	private final ClientRegistrationRepository registrations;

	public GOauth2CustomAuthorizationRequestResolver(ClientRegistrationRepository repo) {
		this.defaultResolver = new DefaultOAuth2AuthorizationRequestResolver(repo, "/oauth2/authorization");
		this.registrations = repo;
	}

	/** Whether the authorization request goes to Google, by the configuration it was built for. */
	private boolean isForGoogle(OAuth2AuthorizationRequest req) {
		try {
			Object registrationId = req.getAttributes().get(OAuth2ParameterNames.REGISTRATION_ID);
			ClientRegistration registration = registrationId != null
					? registrations.findByRegistrationId(registrationId.toString())
					: null;
			return registration != null && AuthProvider.google.name().equals(registration.getProviderDetails()
					.getConfigurationMetadata().get(Oauth2ClientRegistration.AUTH_PROVIDER_METADATA));
		} catch (RuntimeException e) {
			LOGGER.debug("Cannot tell the provider of an authorization request: {}", e.getMessage());
			return false;
		}
	}

	@Override
	public OAuth2AuthorizationRequest resolve(HttpServletRequest request) {
		OAuth2AuthorizationRequest req = defaultResolver.resolve(request);
		return customizeAuthorizationRequest(request, req);
	}

	@Override
	public OAuth2AuthorizationRequest resolve(HttpServletRequest request, String clientRegistrationId) {
		OAuth2AuthorizationRequest req = defaultResolver.resolve(request, clientRegistrationId);
		return customizeAuthorizationRequest(request, req);
	}

	private OAuth2AuthorizationRequest customizeAuthorizationRequest(HttpServletRequest request,
			OAuth2AuthorizationRequest req) {
		if (req == null)
			return null;
		String loginId = request.getParameter("login_id");

		Map<String, Object> extra = new HashMap(req.getAdditionalParameters());
		if (loginId != null) {
			extra.put("login_id", loginId);
		}
		if (!extra.containsKey(GOOGLE_ACCESS_TYPE) && isForGoogle(req)) {
			LOGGER.debug("Authorization request to Google: asking for offline access, for a refresh token");
			extra.put(GOOGLE_ACCESS_TYPE, GOOGLE_ACCESS_TYPE_OFFLINE);
		}
		return OAuth2AuthorizationRequest.from(req).additionalParameters(extra).build();
	}
}