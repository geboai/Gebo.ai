package ai.gebo.security.services.impl;

import java.io.IOException;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Service;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.crypting.services.IGeboCryptingService;
import ai.gebo.model.OperationStatus;
import ai.gebo.security.model.SecurityHeaderData;
import ai.gebo.security.model.SecurityHeaderUtil;
import ai.gebo.security.model.SecurityHeaderUtil.XAuthType;
import ai.gebo.security.model.oauth2.Oauth2DeliveryData;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.repository.Oauth2DeliveryDataRepository;
import ai.gebo.security.services.BackendOauth2LoginSPASupportException;
import ai.gebo.security.services.IGBackendOauth2LoginSPASupportService;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGUsersAdminService;
import lombok.AllArgsConstructor;
import lombok.Data;

@Service
@AllArgsConstructor
public class GBackendOauth2LoginSPASupportServiceImpl implements IGBackendOauth2LoginSPASupportService {
	private final IGeboCryptingService cryptingService;
	private final Oauth2DeliveryDataRepository oauth2DeliveryDataRepository;
	private final LocalJwtTokenProvider jwtTokenProvider;
	private final IGOauth2RuntimeConfigurationDao oauth2RuntimeConfigurationDao;
	// Read to find the Gebo.ai user the login was resolved to, whose username is the
	// subject of the token minted here.
	private final IGUsersAdminService usersAdminService;
	private final static ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public String registerOauth2LoginAttempt(String remoteAddress, String nextUri, String tenantId,
			String registrationId) throws BackendOauth2LoginSPASupportException, GeboCryptSecretException {
		Oauth2DeliveryData _data = new Oauth2DeliveryData();
		_data.setId(UUID.randomUUID().toString());
		_data.setRemoteAddress(remoteAddress);
		_data.setRegistrationId(registrationId);
		_data.setTenantId(tenantId);
		_data.setNextUri(nextUri);
		GregorianCalendar gc = new GregorianCalendar();
		gc.add(GregorianCalendar.MINUTE, 10);
		_data.setExpires(gc.getTime());
		oauth2DeliveryDataRepository.insert(_data);
		return cryptingService.crypt(_data.getId());
	}

	@Override
	public String oauth2LoginSuccess(String loginAttemptId, String remoteAddress, DefaultOidcUser user)
			throws BackendOauth2LoginSPASupportException, GeboCryptSecretException {
		String id = cryptingService.decrypt(loginAttemptId);
		Optional<Oauth2DeliveryData> _optionalData = oauth2DeliveryDataRepository.findById(id);
		if (_optionalData.isEmpty())
			throw new BackendOauth2LoginSPASupportException("Invalid loginAttemptId");
		try {
			Oauth2DeliveryData _data = _optionalData.get();
			if (!_data.getRemoteAddress().equalsIgnoreCase(remoteAddress))
				throw new RuntimeException("Client registered from host:" + _data.getRemoteAddress()
						+ " but now presenting as:" + remoteAddress);
			Oauth2RuntimeConfiguration configuration = configurationOf(_data.getRegistrationId());
			String jwt = jwtTokenProvider.createToken(usernameOf(configuration, user), user,
					configuration != null ? configuration.getProvider() : null, _data.getRegistrationId());
			SecurityHeaderData data = SecurityHeaderUtil.createSelfsignedJwtSecurityHeaderOauth2(jwt);
			String json = objectMapper.writeValueAsString(data);
			String crypted = cryptingService.crypt(json);
			_data.setData(crypted);
			oauth2DeliveryDataRepository.save(_data);
			return _data.getNextUri();
		} catch (GeboCryptSecretException | JacksonException e) {

			throw new BackendOauth2LoginSPASupportException("Exception crypting", e);

		}

	}

	/**
	 * The username of the Gebo.ai user this login is, for the subject of the token it
	 * mints.
	 *
	 * <p>
	 * The login was accepted by {@link GOauth2LoginPolicyEnforcer} a moment ago, which
	 * created the user if the policy says so and recorded what the login learned. The
	 * same rule is asked again here, with the configuration the login attempt was
	 * registered for, rather than reading the provider's e-mail as the subject: the
	 * subject is the stored username, also for a user matched by login name or by the
	 * permanent id, and for a provider that writes its e-mails in mixed case.
	 * </p>
	 *
	 * @throws BackendOauth2LoginSPASupportException when the login is no user of that
	 *                                               configuration: no token is minted
	 */
	private String usernameOf(Oauth2RuntimeConfiguration configuration, DefaultOidcUser user)
			throws BackendOauth2LoginSPASupportException {
		Oauth2UserResolution resolution = new Oauth2UserResolver(usersAdminService).resolve(configuration,
				user.getAttributes());
		if (!resolution.isUserFound())
			throw new BackendOauth2LoginSPASupportException(
					"The login is not a user of its oauth2 configuration: " + resolution.getReasonCode());
		return resolution.getUser().getUsername();
	}

	/**
	 * The configuration the login went through, for the token this login mints: its
	 * provider is recorded in the token. It used to be left out, and the token then
	 * recorded its provider as a placeholder which is not a provider at all, so every
	 * renewal of that session failed and the session died with the provider's id
	 * token.
	 *
	 * @param registrationId the configuration the user logged in with
	 * @return the configuration, or null if it is gone by now
	 */
	private Oauth2RuntimeConfiguration configurationOf(String registrationId) {
		if (registrationId == null) {
			return null;
		}
		return oauth2RuntimeConfigurationDao.findByCode(registrationId);
	}

	@Data
	public static class SecurityHeaderDataValue {
		private String token;
		private XAuthType authType;
		private String authProviderId;
		private String authTenantId;
		private boolean empty;
	}

	@Override
	public OperationStatus<SecurityHeaderData> getAuthorizationData(String loginAttemptId, String remoteAddress)
			throws BackendOauth2LoginSPASupportException, GeboCryptSecretException, IOException {
		String id = cryptingService.decrypt(loginAttemptId);
		Optional<Oauth2DeliveryData> deliveredData = this.oauth2DeliveryDataRepository.findById(id);
		if (deliveredData.isEmpty()) {
			return OperationStatus.ofError("Wrong login status", "Wrong login status");
		}
		Oauth2DeliveryData data = deliveredData.get();
		if (!data.getRemoteAddress().equalsIgnoreCase(remoteAddress))
			throw new RuntimeException("Client registered from host:" + data.getRemoteAddress()
					+ " but now presenting as:" + remoteAddress);
		if (data.getExpires().after(new Date())) {
			this.oauth2DeliveryDataRepository.delete(data);
			String json = cryptingService.decrypt(data.getData());
			SecurityHeaderDataValue read;

			read = objectMapper.readValue(json.getBytes(), SecurityHeaderDataValue.class);
			return OperationStatus.of(
					new SecurityHeaderData(read.token, read.authType, read.authProviderId, read.authTenantId, false));

		}

		return OperationStatus.ofError("Wrong login status", "Too slow scripting or network");

	}

}
