package ai.gebo.security.repository;

import ai.gebo.security.model.UserInfos;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.User;

public interface UserRepositoryCustom {
	Page<UserInfos> findByQbe(EditableUser example, Pageable pageable);

	/**
	 * How many users an OAuth2 configuration has: the users that carry its id, plus,
	 * when a provider is given, the users of that provider that carry no configuration
	 * id yet. The second ones were created before users were bound to a configuration
	 * and may belong to any login configuration of their provider, so each of those
	 * configurations has to count them until their next sign-in binds them.
	 *
	 * @param oauth2RegistrationId the id of the configuration
	 * @param provider             the provider whose unbound users are counted too;
	 *                             {@code null} to count only the users that carry the
	 *                             id
	 * @return the number of users
	 */
	long countUsersOfOauth2Configuration(String oauth2RegistrationId, AuthProvider provider);
}
