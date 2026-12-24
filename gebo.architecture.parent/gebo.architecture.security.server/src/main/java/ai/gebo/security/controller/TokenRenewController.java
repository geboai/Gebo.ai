package ai.gebo.security.controller;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.SecurityHeaderUtil;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.SecurityAuditTaxonomy;
import ai.gebo.security.model.SecurityHeaderUtil.XAuthType;
import ai.gebo.security.services.impl.GOauth2TokenSessionService;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;

@RestController
@PreAuthorize("hasAnyRole('USER','ADMIN','APPLICATION')")
@RequestMapping("/api/users/TokenRenewController")
@AllArgsConstructor
public class TokenRenewController {

	private static final Logger LOGGER = LoggerFactory.getLogger(TokenRenewController.class);
	private final LocalJwtTokenProvider tokenProvider;
	private final GOauth2TokenSessionService oauth2TokenSessions;
	private final IGSecurityAuditLoggerService securityAuditLoggerService;

	/**
	 * Gives back a new token when the one presented is about to expire (see
	 * {@link LocalJwtTokenProvider#renew} for a token minted here and
	 * {@link GOauth2TokenSessionService#renew} for a token of an identity provider),
	 * and the very same token otherwise.
	 *
	 * <p>
	 * A security event is written only when a token is minted, or when the renewal
	 * fails. The browser asks every minute: an answer that hands back the token it
	 * came with changes nothing and is not recorded.
	 * </p>
	 */
	@GetMapping(value = "renew", produces = MediaType.APPLICATION_JSON_VALUE)
	public SecurityHeaderData renew(HttpServletRequest request) {
		SecurityHeaderData data = withRecognizedType(SecurityHeaderUtil.getSecurityHeaderData(request));
		SecurityHeaderData renewed;
		try {
			// A token minted here is renewed here. A token of an identity provider, handed
			// out by a single sign-on login, is renewed by its provider; any other token
			// comes back as it is.
			renewed = data.getAuthType() == XAuthType.LOCAL_JWT ? tokenProvider.renew(data)
					: oauth2TokenSessions.renew(data);
		} catch (RuntimeException e) {
			LOGGER.debug("Token renewal failed, recording the failure", e);
			audit(SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		}
		if (Objects.equals(renewed.getToken(), data.getToken())) {
			LOGGER.debug("Token renewal: the presented token is given back, no security event is written");
			return renewed;
		}
		LOGGER.debug("Token renewal: a new token was minted, recording it");
		audit(SecurityAuditTaxonomy.Outcome.SUCCESS);
		return renewed;
	}

	/**
	 * A token sent without its type is a local one when the request was authenticated
	 * as such: the local token is then the credentials of its authentication (see
	 * LocalJwtAuthenticationManager), which a token of a provider never is.
	 */
	private static SecurityHeaderData withRecognizedType(SecurityHeaderData data) {
		if (data.getAuthType() == XAuthType.AUTO
				&& SecurityContextHolder.getContext()
						.getAuthentication() instanceof UsernamePasswordAuthenticationToken authentication
				&& data.getToken() != null && data.getToken().equals(authentication.getCredentials())) {
			return new SecurityHeaderData(data.getToken(), XAuthType.LOCAL_JWT, data.getAuthProviderId(),
					data.getAuthTenantId(), false);
		}
		return data;
	}

	private void audit(String outcome) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.setEventType(SecurityAuditTaxonomy.EventType.SESSION_MANAGEMENT);
		event.setCategory(SecurityAuditTaxonomy.Category.SESSION_MANAGEMENT);
		event.setAction(SecurityAuditTaxonomy.Action.SESSION_TOKEN_RENEW);
		event.setOutcome(outcome);
		securityAuditLoggerService.log(event);
	}
}
