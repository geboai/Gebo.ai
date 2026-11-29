/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

import ai.gebo.crypting.services.IGeboCryptingService;
import ai.gebo.security.config.GeboSecurityConfig;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.AuthProviderType;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2DeliveryData;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import ai.gebo.security.repository.Oauth2DeliveryDataRepository;
import ai.gebo.security.services.BackendOauth2LoginSPASupportException;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGUsersAdminService;
import io.jsonwebtoken.Claims;
import tools.jackson.databind.ObjectMapper;

/**
 * The session token Gebo.ai mints after a browser login through an OAuth2 provider:
 * its subject is the username of the Gebo.ai user the login was resolved to. It used
 * to be the provider's e-mail as the provider wrote it, which is not the username of
 * a user stored lower-cased, matched by login name, or renamed at the provider.
 */
class GBackendOauth2LoginSPASupportServiceImplTest {

	/** jjwt base64-decodes the signing key: a hex string, as real deployments configure. */
	private static final String SECRET = "a3f1c9e7b5d2046f8e1c3a5b7d9f0e2c4a6b8d0f1e3c5a7b9d1f3e5c7a9b0d2fa3f1c9e7b5d2046f8e1c3a5b7d9f0e2c4a6b8d0f1e3c5a7b9d1f3e5c7a9b0d2f";
	private static final String REGISTRATION = "keycloak-company";
	private static final String SUBJECT = "0b0e5b1c-permanent-id";
	private static final String ATTEMPT = "attempt-1";
	private static final String ADDRESS = "203.0.113.7";

	private Oauth2DeliveryDataRepository deliveries;
	private IGUsersAdminService users;
	private Oauth2RuntimeConfiguration configuration;
	private LocalJwtTokenProvider tokens;
	private GBackendOauth2LoginSPASupportServiceImpl service;

	@BeforeEach
	void setUp() throws Exception {
		GeboSecurityConfig securityConfig = new GeboSecurityConfig();
		securityConfig.getAuth().setTokenSecret(SECRET);
		securityConfig.getAuth().setTokenExpirationMsec(120_000L);
		tokens = new LocalJwtTokenProvider(securityConfig);

		// "crypted" in clear, so the test can read what the service delivers
		IGeboCryptingService crypting = mock(IGeboCryptingService.class);
		when(crypting.crypt(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
		when(crypting.decrypt(anyString())).thenAnswer(invocation -> invocation.getArgument(0));

		Oauth2DeliveryData attempt = new Oauth2DeliveryData();
		attempt.setId(ATTEMPT);
		attempt.setRemoteAddress(ADDRESS);
		attempt.setRegistrationId(REGISTRATION);
		attempt.setNextUri("/ui/chat");
		deliveries = mock(Oauth2DeliveryDataRepository.class);
		when(deliveries.findById(ATTEMPT)).thenReturn(Optional.of(attempt));

		configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(REGISTRATION);
		configuration.setProvider(AuthProvider.keycloak);
		configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		IGOauth2RuntimeConfigurationDao configurations = mock(IGOauth2RuntimeConfigurationDao.class);
		when(configurations.findByCode(REGISTRATION)).thenReturn(configuration);

		users = mock(IGUsersAdminService.class);
		service = new GBackendOauth2LoginSPASupportServiceImpl(crypting, deliveries, tokens, configurations, users);
	}

	private static DefaultOidcUser login(Instant expiresAt, Object... namesAndValues) {
		Map<String, Object> claims = new LinkedHashMap<>();
		claims.put("sub", SUBJECT);
		// as a decoded id token carries them
		claims.put("iat", expiresAt.minusSeconds(300));
		claims.put("exp", expiresAt);
		for (int i = 0; i < namesAndValues.length; i += 2) {
			claims.put((String) namesAndValues[i], namesAndValues[i + 1]);
		}
		return new DefaultOidcUser(List.of(), new OidcIdToken("an-id-token", expiresAt.minusSeconds(300), expiresAt, claims));
	}

	private static EditableUser user(String username, String registrationId, String subject) {
		EditableUser user = new EditableUser();
		user.setUsername(username);
		user.setAuthProvider(AuthProvider.keycloak);
		user.setOauth2RegistrationId(registrationId);
		user.setOauth2Subject(subject);
		return user;
	}

	/** The claims of the token the service delivered for the login attempt. */
	private Claims mintedToken() throws Exception {
		ArgumentCaptor<Oauth2DeliveryData> saved = ArgumentCaptor.forClass(Oauth2DeliveryData.class);
		verify(deliveries).save(saved.capture());
		String token = new ObjectMapper().readTree(saved.getValue().getData()).get("token").asString();
		assertThat(tokens.validateToken(token)).isTrue();
		return tokens.parseClaims(token);
	}

	/**
	 * A provider that writes its e-mails in mixed case: the user is stored
	 * lower-cased, and the token names the stored user. Named as the provider wrote
	 * it, the token was the token of nobody.
	 */
	@Test
	void theSubjectIsTheStoredUsernameOfAProviderEmailInMixedCase() throws Exception {
		when(users.findUserByUsername("anna.bianchi@example.com"))
				.thenReturn(user("anna.bianchi@example.com", REGISTRATION, SUBJECT));

		String next = service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "Anna.Bianchi@Example.COM"));

		assertThat(next).isEqualTo("/ui/chat");
		assertThat(mintedToken().getSubject()).isEqualTo("anna.bianchi@example.com");
		verify(users, never()).findUserByUsername("Anna.Bianchi@Example.COM");
	}

	/** Renamed at the provider: the token is still the one of the Gebo.ai user. */
	@Test
	void theSubjectIsTheUserThatCarriesThePermanentIdWhateverTheEmailSaysNow() throws Exception {
		when(users.findUserByOauth2Subject(REGISTRATION, SUBJECT))
				.thenReturn(user("anna.bianchi@example.com", REGISTRATION, SUBJECT));

		service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "anna.rossi@example.com"));

		assertThat(mintedToken().getSubject()).isEqualTo("anna.bianchi@example.com");
	}

	@Test
	void byLoginNameTheSubjectIsTheLoginNameNotTheEmail() throws Exception {
		configuration.setUserMatching(Oauth2UserMatching.LOGIN_NAME);
		when(users.findUserByUsername("abianchi")).thenReturn(user("abianchi", REGISTRATION, null));

		service.oauth2LoginSuccess(ATTEMPT, ADDRESS, login(Instant.now().plusSeconds(600), "email",
				"anna.bianchi@example.com", "preferred_username", "ABianchi"));

		assertThat(mintedToken().getSubject()).isEqualTo("abianchi");
	}

	/** Only the subject changed: the other claims of the token are what they were. */
	@Test
	void theOtherClaimsOfTheTokenAreUnchanged() throws Exception {
		when(users.findUserByUsername("anna.bianchi@example.com"))
				.thenReturn(user("anna.bianchi@example.com", REGISTRATION, SUBJECT));
		Instant idTokenExpiry = Instant.now().plusSeconds(600);

		service.oauth2LoginSuccess(ATTEMPT, ADDRESS, login(idTokenExpiry, "email", "anna.bianchi@example.com"));

		Claims claims = mintedToken();
		assertThat(claims.get(LocalJwtTokenProvider.AUTH_TYPE_CLAIM)).isEqualTo(AuthProviderType.OAUTH2.name());
		assertThat(claims.get(LocalJwtTokenProvider.AUTH_PROVIDER_CLAIM)).isEqualTo(AuthProvider.keycloak.name());
		assertThat(claims.get(LocalJwtTokenProvider.AUTH_PROVIDER_REGISTRATION_ID)).isEqualTo(REGISTRATION);
		assertThat(claims.get(LocalJwtTokenProvider.SESSION_ID_CLAIM)).isNotNull();
		assertThat(claims.get(LocalJwtTokenProvider.INSTALLATION_ID_CLAIM))
				.isEqualTo(LocalJwtTokenProvider.STANDALONE_INSTALLATION_ID);
		assertThat(claims.getId()).isNotBlank();
		// the session ends with the provider's id token, as before
		assertThat(claims.getExpiration().toInstant().getEpochSecond()).isEqualTo(idTokenExpiry.getEpochSecond());
	}

	/** A login that is no user of the configuration its attempt was registered for gets no token. */
	@Test
	void aLoginThatIsNoUserOfItsConfigurationGetsNoToken() throws Exception {
		// nobody of that name
		assertThatThrownBy(() -> service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "nobody@example.com")))
				.isInstanceOf(BackendOauth2LoginSPASupportException.class).hasMessageContaining("unknownIdentity");
		// a user of that name of another configuration
		when(users.findUserByUsername("anna.bianchi@example.com"))
				.thenReturn(user("anna.bianchi@example.com", "keycloak-partners", null));
		assertThatThrownBy(() -> service.oauth2LoginSuccess(ATTEMPT, ADDRESS,
				login(Instant.now().plusSeconds(600), "email", "anna.bianchi@example.com")))
				.isInstanceOf(BackendOauth2LoginSPASupportException.class)
				.hasMessageContaining("otherLoginConfiguration");

		verify(deliveries, never()).save(any());
	}
}
