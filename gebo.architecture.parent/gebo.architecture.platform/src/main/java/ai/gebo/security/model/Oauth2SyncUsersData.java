package ai.gebo.security.model;

import org.springframework.security.oauth2.core.user.OAuth2User;

import ai.gebo.security.model.oauth2.Oauth2ClientRegistration;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * What a handler that creates or refreshes the user of a single sign-on is given:
 * the user found, what the provider said, the configuration the sign-in ran
 * through, and who the person is for Gebo.ai.
 */
@AllArgsConstructor
@Getter
public class Oauth2SyncUsersData {
	/** The user the sign-in was matched to; {@code null} when there is none yet. */
	private final EditableUser user;
	private final OAuth2User oauth2User;
	private final Oauth2ClientRegistration config;
	/**
	 * The identity the sign-in resolved (see {@code Oauth2UserResolver}): the
	 * username, the e-mail, the provider's permanent id and the id of the login
	 * configuration. A handler creates and looks up its user by these, and does not
	 * read the username out of {@link #oauth2User} again: that is how the same person
	 * became two users.
	 */
	private final Oauth2UserIdentity identity;
}
