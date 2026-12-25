/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;

import ai.gebo.security.config.GeboSecurityConfig;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.AuthProviderType;
import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.SecurityHeaderUtil;
import ai.gebo.security.model.SecurityHeaderUtil.XAuthType;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import ai.gebo.security.services.impl.GOauth2TokenSessionService;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;

/**
 * The browser asks for a renewal every minute. It gets a new token only when the
 * one it holds is about to expire, and only then a security event is written: an
 * answer that hands back the same token is not a renewal and is not recorded.
 */
class TokenRenewControllerTest {

	private static final String SECRET = "c4d6e8f0a2b4c6d8e0f2a4b6c8d0e2f4a6b8c0d2e4f6a8b0c2d4e6f8a0b2c4d6"
			+ "c4d6e8f0a2b4c6d8e0f2a4b6c8d0e2f4a6b8c0d2e4f6a8b0c2d4e6f8a0b2c4d6";
	private static final String USER = "someone@demo-company.example";

	private LocalJwtTokenProvider tokens;
	private IGSecurityAuditLoggerService audit;
	private GOauth2TokenSessionService oauth2TokenSessions;
	private TokenRenewController controller;

	@BeforeEach
	void setUp() {
		GeboSecurityConfig securityConfig = new GeboSecurityConfig();
		securityConfig.getAuth().setTokenSecret(SECRET);
		securityConfig.getAuth().setTokenExpirationMsec(1_800_000L);
		tokens = new LocalJwtTokenProvider(securityConfig);
		audit = mock(IGSecurityAuditLoggerService.class);
		// a real event, so that what the controller sets on it can be read back
		when(audit.newSecurityEvent())
				.thenAnswer(call -> new SecurityEvent(null, USER, null, null, null, null, null, null, null));
		// by default a token of a provider is of no session here: it comes back as it is
		oauth2TokenSessions = mock(GOauth2TokenSessionService.class);
		when(oauth2TokenSessions.renew(any())).thenAnswer(call -> call.getArgument(0));
		controller = new TokenRenewController(tokens, oauth2TokenSessions, audit);
	}

	@AfterEach
	void noIdentityLeft() {
		SecurityContextHolder.clearContext();
	}

	/** The request a browser sends to renew the provider's token a single sign-on login gave it. */
	private MockHttpServletRequest renewalOfProviderToken(String token) {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/TokenRenewController/renew");
		request.addHeader(SecurityHeaderUtil.AUTHORIZATION, "Bearer " + token);
		request.addHeader(SecurityHeaderUtil.AUTHORIZATION_TYPE, XAuthType.OAUTH2.name());
		request.addHeader(SecurityHeaderUtil.AUTHORIZATION_PROVIDER_ID, "keycloak-company");
		return request;
	}

	/** A session token of the user, expiring after the given time. */
	private String sessionTokenExpiringIn(long msec) {
		return tokens.createToken(USER, AuthProviderType.LOCAL_JWT, AuthProvider.local, null,
				System.currentTimeMillis() + msec);
	}

	/** The request a client sends to renew the given local token. */
	private MockHttpServletRequest renewalOf(String token) {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/TokenRenewController/renew");
		request.addHeader(SecurityHeaderUtil.AUTHORIZATION, "Bearer " + token);
		request.addHeader(SecurityHeaderUtil.AUTHORIZATION_TYPE, XAuthType.LOCAL_JWT.name());
		return request;
	}

	@Test
	void aTokenFarFromItsExpiryComesBackAsItIsAndNothingIsRecorded() {
		String token = sessionTokenExpiringIn(LocalJwtTokenProvider.RENEWAL_WINDOW.toMillis() + 60_000L);

		SecurityHeaderData answer = controller.renew(renewalOf(token));

		assertEquals(token, answer.getToken(), "the very same token comes back");
		verify(audit, never()).newSecurityEvent();
		verify(audit, never()).log(any());
	}

	@Test
	void aTokenAboutToExpireIsRenewedAndTheRenewalIsRecorded() {
		String token = sessionTokenExpiringIn(LocalJwtTokenProvider.RENEWAL_WINDOW.toMillis() - 60_000L);

		SecurityHeaderData answer = controller.renew(renewalOf(token));

		assertNotEquals(token, answer.getToken(), "a new token");
		ArgumentCaptor<SecurityEvent> recorded = ArgumentCaptor.forClass(SecurityEvent.class);
		verify(audit, times(1)).log(recorded.capture());
		assertEquals(SecurityAuditTaxonomy.Action.SESSION_TOKEN_RENEW, recorded.getValue().getAction());
		assertEquals(SecurityAuditTaxonomy.EventType.SESSION_MANAGEMENT, recorded.getValue().getEventType());
		assertEquals(SecurityAuditTaxonomy.Category.SESSION_MANAGEMENT, recorded.getValue().getCategory());
		assertEquals(SecurityAuditTaxonomy.Outcome.SUCCESS, recorded.getValue().getOutcome());
	}

	/** A client that does not send the type of its token: the request is authenticated all the same. */
	private MockHttpServletRequest renewalWithoutTypeOf(String token) {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/TokenRenewController/renew");
		request.addHeader(SecurityHeaderUtil.AUTHORIZATION, "Bearer " + token);
		return request;
	}

	@Test
	void aLocalTokenSentWithoutItsTypeIsRenewedToo() {
		String token = sessionTokenExpiringIn(60_000L);
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(USER, token, List.of()));

		SecurityHeaderData answer = controller.renew(renewalWithoutTypeOf(token));

		assertNotEquals(token, answer.getToken(), "a new token");
		assertEquals(XAuthType.LOCAL_JWT, answer.getAuthType());
		verify(oauth2TokenSessions, never()).renew(any());
	}

	@Test
	void anApiKeySentWithoutItsTypeIsNeverRenewed() {
		String key = tokens.createApiKeyToken(USER, new Date(System.currentTimeMillis() + 60_000L), "a-key-record",
				LocalJwtTokenProvider.API_KEY_KIND_USER);
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(USER, key, List.of()));

		assertEquals(key, controller.renew(renewalWithoutTypeOf(key)).getToken());
		verify(audit, never()).log(any());
	}

	@Test
	void aProviderTokenSentWithoutItsTypeStaysWithItsProvider() {
		SecurityContextHolder.getContext()
				.setAuthentication(new BearerTokenAuthenticationToken("the-providers-token"));

		assertEquals("the-providers-token", controller.renew(renewalWithoutTypeOf("the-providers-token")).getToken());
		verify(oauth2TokenSessions, times(1)).renew(any());
	}

	@Test
	void anApiKeyComesBackAsItIsAndNothingIsRecorded() {
		// about to expire, and still never renewed: an API key lives as long as its record
		String key = tokens.createApiKeyToken(USER, new Date(System.currentTimeMillis() + 60_000L), "a-key-record",
				LocalJwtTokenProvider.API_KEY_KIND_USER);

		SecurityHeaderData answer = controller.renew(renewalOf(key));

		assertEquals(key, answer.getToken());
		verify(audit, never()).log(any());
	}

	/** A token of an identity provider is renewed by its provider, and that renewal is recorded too. */
	@Test
	void aProviderTokenIsRenewedByTheSingleSignOnSessionAndTheRenewalIsRecorded() {
		when(oauth2TokenSessions.renew(any())).thenAnswer(call -> {
			SecurityHeaderData presented = call.getArgument(0);
			return new SecurityHeaderData("the-providers-new-token", presented.getAuthType(),
					presented.getAuthProviderId(), presented.getAuthTenantId(), false);
		});

		SecurityHeaderData answer = controller.renew(renewalOfProviderToken("the-providers-token"));

		assertEquals("the-providers-new-token", answer.getToken());
		assertEquals(XAuthType.OAUTH2, answer.getAuthType());
		assertEquals("keycloak-company", answer.getAuthProviderId());
		ArgumentCaptor<SecurityEvent> recorded = ArgumentCaptor.forClass(SecurityEvent.class);
		verify(audit, times(1)).log(recorded.capture());
		assertEquals(SecurityAuditTaxonomy.Action.SESSION_TOKEN_RENEW, recorded.getValue().getAction());
		assertEquals(SecurityAuditTaxonomy.Outcome.SUCCESS, recorded.getValue().getOutcome());
	}

	@Test
	void aProviderTokenThatIsNotRenewedComesBackAsItIsAndNothingIsRecorded() {
		SecurityHeaderData answer = controller.renew(renewalOfProviderToken("the-providers-token"));

		assertEquals("the-providers-token", answer.getToken());
		verify(audit, never()).log(any());
	}

	@Test
	void aRenewalThatFailsIsRecordedAsAFailure() {
		LocalJwtTokenProvider failing = mock(LocalJwtTokenProvider.class);
		when(failing.renew(any())).thenThrow(new IllegalStateException("the renewal broke"));
		TokenRenewController failingController = new TokenRenewController(failing, oauth2TokenSessions, audit);

		assertThrows(IllegalStateException.class,
				() -> failingController.renew(renewalOf(sessionTokenExpiringIn(60_000L))));

		ArgumentCaptor<SecurityEvent> recorded = ArgumentCaptor.forClass(SecurityEvent.class);
		verify(audit, times(1)).log(recorded.capture());
		assertEquals(SecurityAuditTaxonomy.Action.SESSION_TOKEN_RENEW, recorded.getValue().getAction());
		assertEquals(SecurityAuditTaxonomy.Outcome.FAILURE, recorded.getValue().getOutcome());
	}
}
