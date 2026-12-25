package ai.gebo.security.services.impl;

import java.io.IOException;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.security.services.BackendOauth2LoginSPASupportException;
import ai.gebo.security.services.IGBackendOauth2LoginSPASupportService;
import ai.gebo.security.services.IGBackendOauth2LoginSPASupportService.Oauth2LoginOutcome;
import ai.gebo.security.services.IGOAuth2AuthenticationSuccessHandler;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import ai.gebo.security.util.CookieUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class GOAuth2AuthenticationSuccessHandler implements IGOAuth2AuthenticationSuccessHandler {
	private final static Logger LOGGER = LoggerFactory.getLogger(GOAuth2AuthenticationSuccessHandler.class);
	private final IGBackendOauth2LoginSPASupportService backendOauth2LoginSpaSupportService;
	private final IGSecurityAuditLoggerService securityAuditLoggerService;
	// Where the tokens of a login are read when the request does not carry them.
	private final OAuth2AuthorizedClientService authorizedClientService;

	/**
	 * The tokens the provider issued for the login being completed. They are left in
	 * the request by the service that stores them, a moment before this handler
	 * runs; the stored copy, one per user and configuration, is read only when they
	 * are not there.
	 */
	private OAuth2AuthorizedClient authorizedClientOf(HttpServletRequest request, Authentication authentication) {
		Object left = request.getAttribute(GOauth2AuthorizedClientService.LOGIN_AUTHORIZED_CLIENT_ATTRIBUTE);
		if (left instanceof OAuth2AuthorizedClient client) {
			return client;
		}
		if (authentication instanceof OAuth2AuthenticationToken login && authorizedClientService != null) {
			try {
				LOGGER.debug("The tokens of the login are not in the request, reading the stored ones");
				return authorizedClientService.loadAuthorizedClient(login.getAuthorizedClientRegistrationId(),
						login.getName());
			} catch (RuntimeException e) {
				LOGGER.warn("Cannot read the tokens the provider issued for the login of {}: {}", login.getName(),
						e.getMessage());
			}
		}
		return null;
	}

	/**
	 * From here on the tokens of the login are kept with its session, one per login,
	 * and given up when that session ends. The copy filed while the login was being
	 * completed, one per user and configuration, is removed: nothing reads it again,
	 * and it would keep a refresh token no logout reaches.
	 */
	private void forgetStoredTokens(Authentication authentication) {
		if (authentication instanceof OAuth2AuthenticationToken login && authorizedClientService != null) {
			try {
				authorizedClientService.removeAuthorizedClient(login.getAuthorizedClientRegistrationId(),
						login.getName());
				LOGGER.debug("The copy of the tokens filed for the login of {} is removed", login.getName());
			} catch (RuntimeException e) {
				LOGGER.warn("Cannot remove the copy of the tokens filed for the login of {}: {}", login.getName(),
						e.getMessage());
			}
		}
	}

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin onAuthenticationSuccess(..)");
		}
		// Request is unauthenticated as far as MDC is concerned when this fires, so
		// record the authenticated principal explicitly instead of relying on the
		// MDC-sourced userId.
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.setEventType(SecurityAuditTaxonomy.EventType.AUTHENTICATION);
		event.setCategory(SecurityAuditTaxonomy.Category.AUTHENTICATION);
		event.setAction(SecurityAuditTaxonomy.Action.AUTH_LOGIN_OAUTH2);
		event.setResourceId(authentication != null ? authentication.getName() : null);
		try {
			Optional<Cookie> cookieValue = CookieUtils.getCookie(request,
					IGBackendOauth2LoginSPASupportService.BACKEND_OAUTH2_COOKIE_NAME);
			if (cookieValue.isPresent()) {
				DefaultOidcUser principal = (DefaultOidcUser) authentication.getPrincipal();
				String loginAttemptCryptedId = cookieValue.get().getValue();
				String remoteAddress = request.getRemoteAddr();
				try {
					Oauth2LoginOutcome outcome = backendOauth2LoginSpaSupportService.oauth2LoginSuccess(
							loginAttemptCryptedId, remoteAddress, principal,
							authorizedClientOf(request, authentication));
					forgetStoredTokens(authentication);
					if (outcome.isRefused()) {
						// the provider accepted the person, this installation hands out no
						// token: recorded as the failed login it is, and the browser still
						// goes on to be told why
						LOGGER.warn("OAuth2 login of {} refused: {}", authentication.getName(), outcome.refusal());
						event.setOutcome(SecurityAuditTaxonomy.Outcome.FAILURE);
						event.getDetails().put("message", outcome.refusal());
						securityAuditLoggerService.log(event);
						response.sendRedirect(SafeRedirectUri.resolve(outcome.nextUri(), request, "/ui/chat"));
						return;
					}
					// the address was a parameter of whatever started this login, so it is
					// only followed when it leads back here
					response.sendRedirect(SafeRedirectUri.resolve(outcome.nextUri(), request, "/ui/chat"));
				} catch (BackendOauth2LoginSPASupportException | GeboCryptSecretException e) {
					throw new RuntimeException("Exception in IGBackendOauth2LoginSPASupportService", e);
				}
			}
			event.setOutcome(SecurityAuditTaxonomy.Outcome.SUCCESS);
			securityAuditLoggerService.log(event);
		} catch (RuntimeException e) {
			event.setOutcome(SecurityAuditTaxonomy.Outcome.FAILURE);
			securityAuditLoggerService.log(event);
			throw e;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End onAuthenticationSuccess(..)");
		}
	}

}