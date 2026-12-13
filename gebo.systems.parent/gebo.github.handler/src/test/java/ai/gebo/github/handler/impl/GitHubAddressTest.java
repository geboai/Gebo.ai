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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import ai.gebo.github.handler.impl.GitHubAddress.GitHubServerKind;

class GitHubAddressTest {

	private static void assertAddress(String pasted, GitHubServerKind server, String web, String api, String owner,
			String repository) {
		GitHubAddress address = GitHubAddress.parse(pasted);
		assertThat(address.server()).as(pasted).isEqualTo(server);
		assertThat(address.webBaseUri()).as(pasted).isEqualTo(web);
		assertThat(address.apiBaseUri()).as(pasted).isEqualTo(api);
		assertThat(address.owner()).as(pasted).isEqualTo(owner);
		assertThat(address.repository()).as(pasted).isEqualTo(repository);
	}

	@Test
	void githubComOwnersAndRepositories() {
		String web = "https://github.com", api = "https://api.github.com";
		assertAddress("https://github.com/acme", GitHubServerKind.GITHUB_COM, web, api, "acme", null);
		assertAddress("github.com/acme/", GitHubServerKind.GITHUB_COM, web, api, "acme", null);
		assertAddress("https://github.com/orgs/acme/teams/dev", GitHubServerKind.GITHUB_COM, web, api, "acme", null);
		assertAddress("https://www.github.com/acme/app", GitHubServerKind.GITHUB_COM, web, api, "acme", "app");
		assertAddress("https://github.com/acme/app.git", GitHubServerKind.GITHUB_COM, web, api, "acme", "app");
		assertAddress("https://github.com/acme/app/tree/develop/docs?x=1#top", GitHubServerKind.GITHUB_COM, web, api,
				"acme", "app");
		assertAddress("https://api.github.com/repos/acme/app/issues", GitHubServerKind.GITHUB_COM, web, api, "acme",
				"app");
		assertAddress("https://api.github.com/orgs/acme", GitHubServerKind.GITHUB_COM, web, api, "acme", null);
		assertThat(GitHubAddress.parse("https://github.com/acme/app").ownerWebUri()).isEqualTo("https://github.com/acme");
		assertThat(GitHubAddress.parse("https://github.com/acme/app").repositoryWebUri())
				.isEqualTo("https://github.com/acme/app");
	}

	@Test
	void enterpriseServersAndDataResidency() {
		assertAddress("https://git.acme.local/platform/app", GitHubServerKind.ENTERPRISE_SERVER,
				"https://git.acme.local", "https://git.acme.local/api/v3", "platform", "app");
		assertAddress("http://git.acme.local:8080/platform", GitHubServerKind.ENTERPRISE_SERVER,
				"http://git.acme.local:8080", "http://git.acme.local:8080/api/v3", "platform", null);
		assertAddress("https://git.acme.local/api/v3/repos/platform/app", GitHubServerKind.ENTERPRISE_SERVER,
				"https://git.acme.local", "https://git.acme.local/api/v3", "platform", "app");
		assertAddress("https://acme.ghe.com/team/app", GitHubServerKind.GHE_COM, "https://acme.ghe.com",
				"https://api.acme.ghe.com", "team", "app");
		assertAddress("https://api.acme.ghe.com/users/team", GitHubServerKind.GHE_COM, "https://acme.ghe.com",
				"https://api.acme.ghe.com", "team", null);
		assertAddress("https://git.acme.local/jdoe_acme", GitHubServerKind.ENTERPRISE_SERVER, "https://git.acme.local",
				"https://git.acme.local/api/v3", "jdoe_acme", null);
	}

	@Test
	void serverAddressesOfStoredSystems() {
		assertThat(GitHubAddress.apiBaseUriOf("https://acme.ghe.com")).isEqualTo("https://api.acme.ghe.com");
		assertThat(GitHubAddress.apiBaseUriOf("https://api.acme.ghe.com/")).isEqualTo("https://api.acme.ghe.com");
		assertThat(GitHubAddress.webBaseUriOf("https://api.acme.ghe.com")).isEqualTo("https://acme.ghe.com");
		assertThat(GitHubAddress.apiBaseUriOf("https://www.github.com")).isEqualTo("https://api.github.com");
		assertThat(GitHubAddress.apiBaseUriOf("https://git.acme.local")).isEqualTo("https://git.acme.local/api/v3");
	}

	@Test
	void whatIsNotAnOwnerIsRefusedWithTheReason() {
		assertThatThrownBy(() -> GitHubAddress.parse("https://github.com")).hasMessageContaining("names no user");
		assertThatThrownBy(() -> GitHubAddress.parse("https://github.com/settings/tokens"))
				.hasMessageContaining("is a GitHub page");
		assertThatThrownBy(() -> GitHubAddress.parse("https://api.github.com/rate_limit"))
				.hasMessageContaining("names no user");
		assertThatThrownBy(() -> GitHubAddress.parse("ftp://github.com/acme")).hasMessageContaining("http or https");
		assertThatThrownBy(() -> GitHubAddress.parse(" ")).hasMessageContaining("Give the address");
		assertThatThrownBy(() -> GitHubAddress.parse("https://github.com/-acme")).hasMessageContaining("not a GitHub user");
	}
}
