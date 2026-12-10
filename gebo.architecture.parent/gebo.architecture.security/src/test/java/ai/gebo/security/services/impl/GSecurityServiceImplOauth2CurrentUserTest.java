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
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.UserInfosImpl;
import ai.gebo.security.model.oauth2.Oauth2ConfigurationType;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityDirectory;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.IGeboSystemUserService;

/**
 * The current user of an authentication that is a browser login through an OAuth2
 * provider is the Gebo.ai user the login resolves to, by the rule of the
 * configuration it came through. It used to be whoever carried the provider's
 * {@code email} attribute as a username.
 */
class GSecurityServiceImplOauth2CurrentUserTest {

	private static final String REGISTRATION = "keycloak-company";
	private static final String SUBJECT = "0b0e5b1c-permanent-id";
	private static final String USERNAME = "anna.bianchi@example.com";

	private IGSecurityDirectory directory;
	private IGUsersAdminService users;
	private GSecurityServiceImpl service;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		directory = mock(IGSecurityDirectory.class);
		users = mock(IGUsersAdminService.class);
		Oauth2RuntimeConfiguration configuration = new Oauth2RuntimeConfiguration();
		configuration.setRegistrationId(REGISTRATION);
		configuration.setProvider(AuthProvider.keycloak);
		configuration.setConfigurationType(Oauth2ConfigurationType.AUTHENTICATION);
		IGOauth2RuntimeConfigurationDao configurations = mock(IGOauth2RuntimeConfigurationDao.class);
		when(configurations.findByCode(REGISTRATION)).thenReturn(configuration);
		ObjectProvider<IGUsersAdminService> usersProvider = mock(ObjectProvider.class);
		when(usersProvider.getIfAvailable()).thenReturn(users);
		ObjectProvider<IGOauth2RuntimeConfigurationDao> configurationsProvider = mock(ObjectProvider.class);
		when(configurationsProvider.getIfAvailable()).thenReturn(configurations);
		service = new GSecurityServiceImpl(directory, null, null, null, null, null, null, null,
				mock(IGeboSystemUserService.class), null, usersProvider, configurationsProvider,
				null);

		UserInfosImpl stored = new UserInfosImpl();
		stored.setUsername(USERNAME);
		when(directory.findUserByUsername(USERNAME)).thenReturn(stored);
	}

	@AfterEach
	void clearTheAuthentication() {
		SecurityContextHolder.clearContext();
	}

	private static void loggedInThroughTheProvider(Object... namesAndValues) {
		Map<String, Object> attributes = new LinkedHashMap<>();
		attributes.put("sub", SUBJECT);
		for (int i = 0; i < namesAndValues.length; i += 2) {
			attributes.put((String) namesAndValues[i], namesAndValues[i + 1]);
		}
		List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("USER"));
		SecurityContextHolder.getContext().setAuthentication(new OAuth2AuthenticationToken(
				new DefaultOAuth2User(authorities, attributes, "sub"), authorities, REGISTRATION));
	}

	private static EditableUser user(String registrationId) {
		EditableUser user = new EditableUser();
		user.setUsername(USERNAME);
		user.setAuthProvider(AuthProvider.keycloak);
		user.setOauth2RegistrationId(registrationId);
		user.setOauth2Subject(SUBJECT);
		return user;
	}

	/** Renamed at the provider and written in mixed case: the current user is still the stored one. */
	@Test
	void theCurrentUserOfAnOauth2LoginIsTheUserTheLoginResolvesTo() {
		when(users.findUserByOauth2Subject(REGISTRATION, SUBJECT)).thenReturn(user(REGISTRATION));
		loggedInThroughTheProvider("email", "Anna.Rossi@Example.com");

		assertThat(service.getCurrentUser().getUsername()).isEqualTo(USERNAME);
		verify(directory, never()).findUserByUsername("Anna.Rossi@Example.com");
	}

	/** An e-mail that names a user of another configuration is not the current user. */
	@Test
	void anOauth2LoginThatIsNoUserOfItsConfigurationHasNoCurrentUser() {
		when(users.findUserByUsername(USERNAME)).thenReturn(user("keycloak-partners"));
		loggedInThroughTheProvider("sub", "another-person", "email", USERNAME);

		assertThatThrownBy(() -> service.getCurrentUser()).isInstanceOf(RuntimeException.class);
		verify(directory, never()).findUserByUsername(USERNAME);
	}

	/** Every other authentication names its user itself, as before. */
	@Test
	void anyOtherAuthenticationNamesItsUserItself() {
		SecurityContextHolder.getContext()
				.setAuthentication(new UsernamePasswordAuthenticationToken(USERNAME, null, List.of()));

		assertThat(service.getCurrentUser().getUsername()).isEqualTo(USERNAME);
		verify(users, never()).findUserByUsername(USERNAME);
	}
}
