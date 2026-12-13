/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.headerDoesNotExist;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.ExpectedCount;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import ai.gebo.github.client.graphql.GitHubGraphQlClient;
import ai.gebo.github.client.invoker.ApiClient;
import ai.gebo.github.handler.GGitHubSystem;
import ai.gebo.github.handler.impl.GitHubAddressService.Mode;
import ai.gebo.github.handler.model.GitHubAddressCheck;
import ai.gebo.model.GUserMessage;
import ai.gebo.model.GUserMessage.MsgServerity;

/** The address checks against a simulated GitHub. */
class GitHubAddressServiceTest {
	private static final String API = "https://api.github.com";
	private final RestTemplate restTemplate = new RestTemplate();
	private final MockRestServiceServer github = MockRestServiceServer.bindTo(restTemplate).ignoreExpectOrder(true)
			.build();
	private final GitHubSystemsConfigurationDao systems = mock(GitHubSystemsConfigurationDao.class);
	private final GitHubAddressService service = new GitHubAddressService(null, systems);
	private final List<GUserMessage> messages = new ArrayList<GUserMessage>();

	private GitHubConnection connection(String token) {
		ApiClient api = new ApiClient(restTemplate);
		api.setBasePath(API);
		if (token != null) {
			api.setApiKey(token);
		}
		return new GitHubConnection(api, new GitHubGraphQlClient(api), null, API, token);
	}

	private void acmeIsAnOrganization(int publicRepositories) {
		github.expect(ExpectedCount.manyTimes(), requestTo(API + "/users/acme")).andRespond(withSuccess(
				"{\"login\":\"acme\",\"name\":\"Acme Inc\",\"type\":\"Organization\",\"public_repos\":"
						+ publicRepositories + "}",
				MediaType.APPLICATION_JSON));
	}

	private List<String> details(MsgServerity severity) {
		return messages.stream().filter(m -> m.getSeverity() == severity).map(GUserMessage::getDetail).toList();
	}

	@Test
	void aPublicRepositoryAddressIsRecognizedWithoutCredentials() {
		acmeIsAnOrganization(3);
		github.expect(requestTo(API + "/repos/acme/app")).andExpect(headerDoesNotExist("Authorization"))
				.andRespond(withSuccess(
						"{\"name\":\"app\",\"visibility\":\"public\",\"private\":false,\"html_url\":\"https://github.com/acme/app\"}",
						MediaType.APPLICATION_JSON));
		when(systems.getConfigurations()).thenReturn(List.of());

		GitHubAddressCheck check = service.inspect(GitHubAddress.parse("https://github.com/acme/app/tree/main"),
				connection(null), Mode.PUBLIC, null, messages);

		assertThat(details(MsgServerity.error)).isEmpty();
		assertThat(check.ownerType).isEqualTo("Organization");
		assertThat(check.publicRepositories).isEqualTo(3);
		assertThat(check.repositoryVisibility).isEqualTo("public");
		assertThat(check.repositoryReference.root.getCode()).isEqualTo("OWNER:acme");
		assertThat(check.repositoryReference.path.absolutePath).isEqualTo("REPOSITORY:app");
		assertThat(details(MsgServerity.success)).singleElement().asString()
				.contains("Organization acme (Acme Inc) on https://github.com").contains("3 public repositories")
				.contains("repository app (public)");
		github.verify();
	}

	@Test
	void aClassicTokenWithoutScopesAndAnUnauthorizedSingleSignOnAreExplained() {
		github.expect(requestTo(API + "/user")).andExpect(header("Authorization", "Bearer a-token"))
				.andRespond(withSuccess("{\"login\":\"jdoe\"}", MediaType.APPLICATION_JSON)
						.headers(headers("X-OAuth-Scopes", "read:org, public_repo")));
		acmeIsAnOrganization(2);
		github.expect(requestTo(API + "/orgs/acme/repos?type=private&per_page=1&page=1"))
				.andRespond(withSuccess("[]", MediaType.APPLICATION_JSON)
						.headers(headers("X-GitHub-SSO", "partial-results; organizations=21955855")));
		when(systems.getConfigurations()).thenReturn(List.of());

		GitHubAddressCheck check = service.inspect(GitHubAddress.parse("https://github.com/acme"),
				connection("a-token"), Mode.CREDENTIALS, null, messages);

		assertThat(check.accountLogin).isEqualTo("jdoe");
		assertThat(check.privateRepositoriesVisible).isFalse();
		assertThat(details(MsgServerity.warn)).anyMatch(d -> d.contains("no repo scope"))
				.anyMatch(d -> d.contains("read:project")).anyMatch(d -> d.contains("single sign-on"));
		assertThat(details(MsgServerity.error)).isEmpty();
		github.verify();
	}

	@Test
	void aMembersTokenReadingPrivateRepositoriesIsConfirmedAndADuplicateWarned() {
		github.expect(requestTo(API + "/user")).andRespond(withSuccess("{\"login\":\"jdoe\"}", MediaType.APPLICATION_JSON));
		acmeIsAnOrganization(2);
		github.expect(requestTo(API + "/orgs/acme/repos?type=private&per_page=1&page=1"))
				.andRespond(withSuccess("[{\"name\":\"secret\"}]", MediaType.APPLICATION_JSON));
		GGitHubSystem other = new GGitHubSystem();
		other.setCode("acme-public");
		other.setDescription("Acme public");
		other.setOwners(List.of("ACME"));
		when(systems.getConfigurations()).thenReturn(List.of(other));

		GitHubAddressCheck check = service.inspect(GitHubAddress.parse("github.com/acme"), connection("a-token"),
				Mode.CREDENTIALS, "this-system", messages);

		assertThat(check.privateRepositoriesVisible).isTrue();
		assertThat(check.duplicateOf).isEqualTo("acme-public");
		assertThat(details(MsgServerity.info)).anyMatch(d -> d.contains("reads private repositories of acme"));
		assertThat(details(MsgServerity.warn)).anyMatch(d -> d.contains("Acme public already reads acme"));
		github.verify();
	}

	@Test
	void aServerAskingToSignInIsANoteBeforeTheCredentialsAndAnUnknownOwnerAnError() {
		github.expect(requestTo(API + "/users/platform")).andRespond(withStatus(HttpStatus.UNAUTHORIZED));
		github.expect(requestTo(API + "/users/nobody")).andRespond(withStatus(HttpStatus.NOT_FOUND));
		service.inspect(GitHubAddress.parse("https://github.com/platform"), connection(null), Mode.PREVIEW, null,
				messages);
		assertThat(details(MsgServerity.error)).isEmpty();
		assertThat(details(MsgServerity.info)).singleElement().asString().contains("private mode");

		messages.clear();
		service.inspect(GitHubAddress.parse("https://github.com/nobody"), connection(null), Mode.PUBLIC, null,
				messages);
		assertThat(details(MsgServerity.error)).singleElement().asString().contains("No GitHub user or organization nobody");
	}

	@Test
	void aSystemWithAnAddressGetsItsServerAndOneOwner() {
		GGitHubSystem system = new GGitHubSystem();
		system.setAddress("https://git.acme.local/platform/app/issues");
		system.setOwners(new ArrayList<String>(List.of("old", "owners")));

		GitHubAddressService.applyAddress(system);

		assertThat(system.getAddress()).isEqualTo("https://git.acme.local/platform");
		assertThat(system.getBaseUri()).isEqualTo("https://git.acme.local/api/v3");
		assertThat(system.getOwners()).containsExactly("platform");
	}

	@Test
	void aSystemWithAnAddressHasItsOwnerAloneAsRoot() {
		github.expect(ExpectedCount.manyTimes(), requestTo(API + "/user"))
				.andRespond(withSuccess("{\"login\":\"jdoe\"}", MediaType.APPLICATION_JSON));
		acmeIsAnOrganization(2);
		// no /user/orgs call: the token's other organizations are not roots

		GitHubRemoteTree tree = new GitHubRemoteTree(connection("a-token"), List.of("acme")).listedOwnersOnly(true);

		assertThat(tree.owners()).extracting(o -> o.getCode()).containsExactly("owner-acme");
		github.verify();
	}

	private static HttpHeaders headers(String name, String value) {
		HttpHeaders headers = new HttpHeaders();
		headers.add(name, value);
		return headers;
	}
}
