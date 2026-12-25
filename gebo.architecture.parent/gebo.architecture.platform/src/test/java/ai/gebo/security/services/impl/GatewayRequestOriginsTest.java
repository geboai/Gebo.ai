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
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.InetSocketAddress;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.BearerTokenAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGAuthenticatedTokenObserver;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.impl.authmanagers.SessionAwareAuthenticationManager;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

/**
 * In microservices ({@code GatewayRequestOrigins} present) the token observers are
 * told the address and the user agent of the requests the gateway forwarded, which
 * carry {@code X-Forwarded-For}, and neither for a call from another service; in the
 * monolith they are told for every request, as before.
 */
class GatewayRequestOriginsTest {

	private static final String TOKEN = "local-token";
	private static final String SERVICE_ADDRESS = "10.0.0.5";

	private LocalJwtTokenProvider tokens;
	private UserDetailsService users;
	private IGOauth2RuntimeConfigurationDao configurations;
	private IGAuthenticatedTokenObserver observer;
	private ObjectProvider<IGAuthenticatedTokenObserver> observers;

	@BeforeEach
	void setUp() {
		tokens = mock(LocalJwtTokenProvider.class);
		when(tokens.validateToken(TOKEN)).thenReturn(true);
		when(tokens.getUserIdFromToken(TOKEN)).thenReturn("mario.rossi");
		Claims claims = Jwts.claims();
		claims.setId("jti-1");
		claims.put(LocalJwtTokenProvider.SESSION_ID_CLAIM, "session-1");
		when(tokens.parseClaims(TOKEN)).thenReturn(claims);
		users = mock(UserDetailsService.class);
		when(users.loadUserByUsername("mario.rossi"))
				.thenReturn(User.withUsername("mario.rossi").password("").roles("USER").build());
		configurations = mock(IGOauth2RuntimeConfigurationDao.class);
		observer = mock(IGAuthenticatedTokenObserver.class);
		observers = new StaticListableBeanFactory(Map.of("observer", observer))
				.getBeanProvider(IGAuthenticatedTokenObserver.class);
	}

	private GHttpRequestAuthenticationManagerResolverImpl servlet(boolean gatewayOnly) {
		return new GHttpRequestAuthenticationManagerResolverImpl(users, mock(PasswordEncoder.class), configurations,
				tokens, users, mock(IGUsersAdminService.class), null, observers, gatewayOnly);
	}

	private GReactiveHttpRequestAuthenticationManagerResolverImpl reactive(boolean gatewayOnly) {
		return new GReactiveHttpRequestAuthenticationManagerResolverImpl(users, configurations, tokens,
				mock(IGUsersAdminService.class), null, observers, gatewayOnly);
	}

	/** A request of a local token, from {@link #SERVICE_ADDRESS}, maybe forwarded by the gateway. */
	private static MockHttpServletRequest request(String forwardedFor, String userAgent) {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/anything");
		request.addHeader("Authorization", "Bearer " + TOKEN);
		request.addHeader("X-AuthType", "LOCAL_JWT");
		request.addHeader("User-Agent", userAgent);
		request.setRemoteAddr(SERVICE_ADDRESS);
		if (forwardedFor != null) {
			request.addHeader("X-Forwarded-For", forwardedFor);
		}
		return request;
	}

	private void authenticate(GHttpRequestAuthenticationManagerResolverImpl resolver, MockHttpServletRequest request) {
		resolver.resolve(request).authenticate(new BearerTokenAuthenticationToken(TOKEN));
	}

	@Test
	void aRequestTheGatewayForwardedTellsItsAddressAndUserAgent() {
		authenticate(servlet(true), request("203.0.113.9", "Firefox"));

		verify(observer).onAuthenticated(eq("jti-1"), anyMap(), eq("203.0.113.9"), eq("Firefox"));
	}

	@Test
	void aCallFromAnotherServiceTellsNeither() {
		authenticate(servlet(true), request(null, "ReactorNetty/1.2"));

		// still told: the session's last activity is refreshed
		verify(observer).onAuthenticated(eq("jti-1"), anyMap(), isNull(), isNull());
	}

	@Test
	void theMonolithTellsTheAddressOfEveryRequest() {
		authenticate(servlet(false), request(null, "Firefox"));

		verify(observer).onAuthenticated(eq("jti-1"), anyMap(), eq(SERVICE_ADDRESS), eq("Firefox"));
	}

	@Test
	void aProviderTokenFollowsTheSameRule() {
		when(configurations.findByCode("keycloak")).thenReturn(mock(Oauth2RuntimeConfiguration.class));
		MockHttpServletRequest direct = new MockHttpServletRequest("GET", "/api/users/anything");
		direct.addHeader("Authorization", "Bearer opaque-provider-token");
		direct.addHeader("X-AuthType", "OAUTH2");
		direct.addHeader("X-Authprovider-id", "keycloak");
		direct.addHeader("User-Agent", "ReactorNetty/1.2");
		direct.setRemoteAddr(SERVICE_ADDRESS);

		AuthenticationManager directManager = servlet(true).resolve(direct);
		assertThat(directManager).isInstanceOf(SessionAwareAuthenticationManager.class);
		assertThat(ReflectionTestUtils.getField(directManager, "clientIp")).isNull();
		assertThat(ReflectionTestUtils.getField(directManager, "userAgent")).isNull();

		direct.addHeader("X-Forwarded-For", "203.0.113.9");
		AuthenticationManager forwardedManager = servlet(true).resolve(direct);
		assertThat(ReflectionTestUtils.getField(forwardedManager, "clientIp")).isEqualTo("203.0.113.9");
		assertThat(ReflectionTestUtils.getField(forwardedManager, "userAgent")).isEqualTo("ReactorNetty/1.2");
	}

	private void authenticateReactive(boolean gatewayOnly, String forwardedFor, String userAgent) {
		MockServerHttpRequest.BaseBuilder<?> request = MockServerHttpRequest.get("/api/users/anything")
				.header("Authorization", "Bearer " + TOKEN).header("X-AuthType", "LOCAL_JWT")
				.header("User-Agent", userAgent).remoteAddress(new InetSocketAddress(SERVICE_ADDRESS, 40000));
		if (forwardedFor != null) {
			request.header("X-Forwarded-For", forwardedFor);
		}
		reactive(gatewayOnly).resolve(MockServerWebExchange.from(request))
				.flatMap(manager -> manager.authenticate(new BearerTokenAuthenticationToken(TOKEN))).block();
	}

	@Test
	void theReactiveResolverFollowsTheSameRule() {
		authenticateReactive(true, "203.0.113.9", "Firefox");
		verify(observer).onAuthenticated(eq("jti-1"), anyMap(), eq("203.0.113.9"), eq("Firefox"));

		authenticateReactive(true, null, "ReactorNetty/1.2");
		verify(observer).onAuthenticated(eq("jti-1"), anyMap(), isNull(), isNull());

		authenticateReactive(false, null, "Chrome");
		verify(observer).onAuthenticated(eq("jti-1"), anyMap(), eq(SERVICE_ADDRESS), eq("Chrome"));
	}
}
