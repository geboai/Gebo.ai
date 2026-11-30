package ai.gebo.security.model;

import java.util.List;

import ai.gebo.secrets.model.GeboOauth2SecretContent;
import ai.gebo.security.model.oauth2.Oauth2AuthorizationGrantType;
import ai.gebo.security.model.oauth2.Oauth2ClientAuthMethod;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2ProviderConfig;
import ai.gebo.security.model.oauth2.Oauth2UserMatching;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class Oauth2ProviderModifiableData {

	private String code = null;
	private @NotNull AuthProvider authProvider;
	private Oauth2ProviderConfig providerConfiguration;
	private @NotNull @Valid GeboOauth2SecretContent oauth2ClientContent;
	private Oauth2ClientAuthMethod authClientMethod;
	private Oauth2AuthorizationGrantType authGrantType;
	private @NotNull Oauth2ConfigurationType configurationType;
	private @NotNull String description;

	/**
	 * Which audiences a token presented to the api may carry to be accepted for this
	 * configuration, usually the client id of this registration. Empty accepts any
	 * token the provider signed, including one issued to a different client of the
	 * same provider, which is the behaviour of an installation that never set this.
	 */
	private List<String> resourceServerAudiences = null;

	@NotNull
	private Boolean readOnly = false;

	/**
	 * How the people who sign in through a login configuration are matched to the
	 * Gebo.ai users: by the provider's e-mail, which is also what an empty value means,
	 * or by the provider's login name. It has a meaning for a login configuration only,
	 * and it cannot change while the configuration has users, see {@link #userCount}.
	 */
	private Oauth2UserMatching userMatching = null;

	/**
	 * How many users the configuration has. Answered only: it is here so that the form
	 * can show why the matching is locked and the configuration cannot be deleted, and
	 * whatever a caller sends in it is not read.
	 */
	private Long userCount = null;

	/**
	 * What uses the configuration (see
	 * {@code ai.gebo.security.services.IGOauth2ConfigurationUsage} and, for a login
	 * configuration, {@code ai.gebo.security.services.IGOauth2LoginConfigurationUsage}).
	 * Answered only: it is here so that the form can show why the configuration cannot
	 * be deleted, and a login configuration cannot change purpose, and whatever a
	 * caller sends in it is not read.
	 */
	private List<String> usedBy = null;
}