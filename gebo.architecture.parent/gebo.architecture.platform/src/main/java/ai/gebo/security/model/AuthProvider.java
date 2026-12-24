/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.security.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Gebo.ai comment agent
 *
 * Enum representing different authentication providers supported by the system.
 * These providers are used to identify the source of authentication such as
 * local database or third-party services.
 */
@Getter
public enum AuthProvider {
	// Local database authentication
	local(AuthProviderType.LOCAL_JWT, "Jwt local auth", false, List.of(), List.of(), null),

	// Authentication using Facebook account
	// facebook(AuthProviderType.OAUTH2, "Facebook auth provider",
	// false,Oauth2LoginModel.SPA),

	// Authentication using Google account
	// Google tells no login name apart from the e-mail: its users are matched by e-mail
	// only.
	google(AuthProviderType.OAUTH2, "Google auth provider", false, List.of(), List.of(), "sub"),

	// Authentication using GitHub account
	// github(AuthProviderType.OAUTH2, "GitHub auth provider",
	// false,Oauth2LoginModel.SPA),

	// Authentication using Microsoft accounts on the shared "common" endpoints:
	// personal accounts, for an installation whose users have no organization of
	// their own, and the accounts of the organizations it admits.
	//
	// Those endpoints sign every id token under the issuer of the person's own tenant,
	// so the login checks the tenant instead of one issuer
	// (GMicrosoftAccountsIdTokenValidator), and so does the API with a bearer token
	// (GeboMicrosoftAccountsTenantValidator). allowedTenants lists the tenants admitted:
	// "consumers" for personal accounts, and the tenant id of each organization. A
	// configuration saved before it existed admits personal accounts only.
	microsoft(AuthProviderType.OAUTH2,
			"Microsoft accounts auth provider (personal accounts and the organizations you list)", false,
			List.of(Oauth2CustomAttribute.of("allowedTenants",
					"Who may sign in, comma separated: consumers for personal Microsoft accounts, and the tenant id of each organization to admit")),
			List.of("preferred_username"), "oid"),
	// Authentication using Microsoft account "multitenant" endpoints
	microsoft_multitenant(AuthProviderType.OAUTH2,
			"Microsoft  Entra Id multitenant auth provider (for private organizations)", true,
			List.of(Oauth2CustomAttribute.of("tenantId", "Microsoft entra organization tenantId")),
			List.of("preferred_username"), "oid"),
	// Autentication using aws_cognito on aws services
	aws_cognito(AuthProviderType.OAUTH2, "AWS Cognito Oauth2 provider", true,
			List.of(Oauth2CustomAttribute.of("cognitoDomain", "AWS Cognito domain"),
					Oauth2CustomAttribute.of("userPoolId", "AWS Cognito uer pool"),
					Oauth2CustomAttribute.of("region", "AWS Region")),
			// the id token names the login "cognito:username", the access token "username"
			List.of("cognito:username", "username"), "sub"),
	// Authentication using AWS IAM Identity Center (ex AWS SSO) as an OIDC provider.
	// The OIDC endpoints are per-instance, so the issuer/authorization/token/userInfo
	// URIs are templated on {instanceId} (the ssoins-xxxx id) and {region}. They are
	// instance-specific and must be verified against the instance's
	// <issuer>/.well-known/openid-configuration (see oauth2-library.yml).
	aws_identity_center(AuthProviderType.OAUTH2, "AWS IAM Identity Center (SSO) OIDC provider", true,
			List.of(Oauth2CustomAttribute.of("instanceId", "IAM Identity Center instance id (ssoins-xxxx)"),
					Oauth2CustomAttribute.of("region", "AWS region of the Identity Center instance")),
			// Which claim carries the login name of an Identity Center user is not verified
			// yet: until it is, its users are matched by e-mail only.
			List.of(), "sub"),
	// Authentication using a Keycloak realm (OIDC). Every endpoint of the realm hangs
	// off the server URL, so both attributes template the URIs of the provider library
	// entry ({serverUrl} and {realm}) and both are needed: without them the entry
	// cannot be resolved into a client registration.
	keycloak(AuthProviderType.OAUTH2, "Keycloak OIDC auth provider", false,
			List.of(Oauth2CustomAttribute.of("realm", "Keycloak realm name, as in the realm's own URL"),
					Oauth2CustomAttribute.of("serverUrl",
							"Keycloak base URL, without a trailing slash, for example https://sso.example.com")),
			List.of("preferred_username"), "sub"),
	// Authentication using Linkedin account
	// linkedin(AuthProviderType.OAUTH2, "Linkedin auth provider",
	// false,Oauth2LoginModel.SPA),
	// Authentication using Amazon account
	// amazon(AuthProviderType.OAUTH2, "Amazon auth provider",
	// false,Oauth2LoginModel.SPA),

	// Authentication using Slack account
	// slack(AuthProviderType.OAUTH2, "Slack auth provider",
	// false,Oauth2LoginModel.SPA),
	// Authentication using X account
	// x(AuthProviderType.OAUTH2, "X auth provider", false,Oauth2LoginModel.SPA),
	// Authentication using Apple account
	// apple(AuthProviderType.OAUTH2, "Apple auth provider",
	// false,Oauth2LoginModel.SPA),
	// generic oauth2
	oauth2_generic(AuthProviderType.OAUTH2, "Generic custom OAUTH2 provider", false, List.of(),
			List.of("preferred_username"), "sub"),
	// Authentication using LDAP (Lightweight Directory Access Protocol)
	ldap(AuthProviderType.LDAP, "Wan/Lan LDAP auth provider", false, List.of(), List.of(), null);

	final AuthProviderType type;
	final String description;
	final boolean multitenant;

	final List<Oauth2CustomAttribute> customAttributes;
	/**
	 * The claims that carry the person's login name at this provider, in the order
	 * they are looked for: the first one present is the login name. Empty for a
	 * provider that tells no login name apart from the e-mail, whose users can be
	 * matched by e-mail only, and for the providers that are not OAuth2.
	 */
	final List<String> loginNameClaims;
	/**
	 * The claim that carries the id a person keeps for good at this provider, whatever
	 * is renamed there. It is declared per provider because "sub" is not it
	 * everywhere: Microsoft gives a different "sub" to each client application, and
	 * the same "oid" to all of them. Null for the providers that are not OAuth2.
	 */
	final String permanentIdClaim;
	final AuthProviderDto authProviderDto;

	AuthProvider(AuthProviderType type, String description, boolean multitenant,
			List<Oauth2CustomAttribute> customAttributes, List<String> loginNameClaims, String permanentIdClaim) {
		this.type = type;
		this.description = description;
		this.multitenant = multitenant;

		this.customAttributes = customAttributes;
		this.loginNameClaims = loginNameClaims;
		this.permanentIdClaim = permanentIdClaim;
		this.authProviderDto = new AuthProviderDto(this, type, description, multitenant, customAttributes,
				loginNameClaims, permanentIdClaim, isLoginNameMatchingAvailable());
	}

	/**
	 * Whether the users of this provider can be matched by login name: only where the
	 * provider declares a claim to read it from.
	 */
	public boolean isLoginNameMatchingAvailable() {
		return !loginNameClaims.isEmpty();
	}

	@AllArgsConstructor
	@Getter
	public static class Oauth2CustomAttribute {
		final String attributeName;
		final String attributeDescription;

		public static Oauth2CustomAttribute of(String name, String description) {
			return new Oauth2CustomAttribute(name, description);
		}
	}

	@AllArgsConstructor
	@Getter
	public static class AuthProviderDto {
		@NotNull
		final AuthProvider provider;
		@NotNull
		final AuthProviderType type;
		@NotNull
		final String description;
		@NotNull
		final boolean multitenant;
		@NotNull
		final List<Oauth2CustomAttribute> customAttributes;
		/** See {@link AuthProvider#getLoginNameClaims()}. */
		@NotNull
		final List<String> loginNameClaims;
		/** See {@link AuthProvider#getPermanentIdClaim()}. */
		final String permanentIdClaim;
		/** Whether a configuration of this provider can match its users by login name. */
		@NotNull
		final boolean loginNameMatchingAvailable;
	}

	public static List<AuthProviderDto> getAllProviders() {
		List<AuthProviderDto> providers = new ArrayList<>();
		AuthProvider[] values = values();
		for (AuthProvider authProvider : values) {
			providers.add(authProvider.getAuthProviderDto());
		}
		return providers;
	}

	public static List<AuthProviderDto> getOauth2Providers() {
		List<AuthProviderDto> providers = new ArrayList<>();
		AuthProvider[] values = values();
		for (AuthProvider authProvider : values) {
			switch (authProvider) {
			case local:
			case ldap: {
				continue;
			}
			default: {
				providers.add(authProvider.getAuthProviderDto());
			}

			}
		}
		return providers;
	}
}