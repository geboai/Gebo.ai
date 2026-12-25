/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.security.model.oauth2;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.HashIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.AuthProvider;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * AI generated comments Represents an OAuth2 Runtime Configuration.
 */
@Document
@Data

public class Oauth2RuntimeConfiguration {
	public Oauth2RuntimeConfiguration() {
	}

	public Oauth2RuntimeConfiguration(Oauth2RuntimeConfiguration copyFrom) {
		this.authGrantType = copyFrom.authGrantType;
		this.client = copyFrom.client;
		this.provider = copyFrom.provider;
		this.clientAuthMethod = copyFrom.clientAuthMethod;
		this.clientSecretId = copyFrom.clientSecretId;
		this.description = copyFrom.description;
		this.readOnly = copyFrom.readOnly;
		this.registrationId = copyFrom.registrationId;
		this.configurationType = copyFrom.configurationType;
		this.providerConfig = copyFrom.providerConfig;
		this.resourceServerAudiences = copyFrom.resourceServerAudiences;
		this.userMatching = copyFrom.userMatching;
	}

	@Id
	@NotNull
	/**
	 * The unique identifier of the configuration.
	 */
	private String registrationId = null;

	/**
	 * The description of the configuration.
	 */
	@NotNull
	private String description = null;

	/**
	 * The authentication provider.
	 */
	@NotNull
	@HashIndexed
	private AuthProvider provider = null;

	/**
	 * The provider configuration. Used only if provider is OAUTH2_GENERIC.
	 */
	private Oauth2ProviderConfig providerConfig = null;

	/**
	 * The client secret ID.
	 */

	private String clientSecretId = null;

	/***
	 * Client secret plain text for YML configurations
	 * 
	 */
	private GeboOauth2SecretContent client = null;
	/**
	 * The list of configuration types.
	 */
	@NotNull
	
	@HashIndexed
	private Oauth2ConfigurationType configurationType = null;

	/**
	 * The OAuth2 client authentication method.
	 */
	private Oauth2ClientAuthMethod clientAuthMethod = null;

	/**
	 * The OAuth2 authorization grant type. (default for oauth2 client login)
	 */
	private Oauth2AuthorizationGrantType authGrantType = Oauth2AuthorizationGrantType.AUTHORIZATION_CODE;

	private Boolean readOnly = null;

	/**
	 * Audiences (or client ids) a bearer JWT presented on the resource-server path
	 * must be addressed to, for this registration to accept it. Matched against the
	 * token's {@code aud} values and its {@code client_id} claim (the latter is
	 * where AWS Cognito access tokens carry the recipient).
	 *
	 * <p>
	 * Optional: {@code null}/empty means the configuration's own client id, so only
	 * tokens issued to this deployment's client are accepted and those of the other
	 * clients of the same issuer are kept out. It used to mean no audience check at
	 * all. List here the client ids of the other applications that present tokens of
	 * their own to the API (an office plugin, a proxy in front of one), or an
	 * audience of their own given to the tokens at the provider.
	 * Applies only to JWT resource-server validation; the interactive oauth2Login
	 * flow already binds the audience to the client during the code exchange, and
	 * opaque-token introspection is scoped by the introspecting client's own
	 * credentials.
	 * </p>
	 */
	private java.util.List<String> resourceServerAudiences = null;

	/**
	 * How a person who signs in through this configuration is matched to a Gebo.ai
	 * user: by the provider's e-mail or by the provider's login name. It has a meaning
	 * only for a login configuration ({@link Oauth2ConfigurationType#AUTHENTICATION}).
	 *
	 * <p>
	 * {@code null} means {@link Oauth2UserMatching#EMAIL}: a configuration saved before
	 * the choice existed keeps matching as it always did. Code that decides by it reads
	 * {@link #effectiveUserMatching()}, never this field.
	 * </p>
	 */
	private Oauth2UserMatching userMatching = null;

	/**
	 * The matching in force, with the default applied.
	 *
	 * <p>
	 * Deliberately not named as a getter: it is a reading of {@link #userMatching},
	 * not a second property to store, to serialise or to bind from the application
	 * configuration.
	 * </p>
	 */
	public Oauth2UserMatching effectiveUserMatching() {
		return userMatching != null ? userMatching : Oauth2UserMatching.EMAIL;
	}

}