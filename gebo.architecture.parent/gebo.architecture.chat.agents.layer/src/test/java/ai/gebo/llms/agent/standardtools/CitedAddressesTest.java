/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.agent.standardtools;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import reactor.core.publisher.Flux;

/**
 * Pins the check of the addresses a text cites: an address no one gave is removed,
 * a link keeping its text, whatever the way the text arrives.
 */
class CitedAddressesTest {
	private static final Set<String> KNOWN = CitedAddresses
			.addressesIn("{\"source\":\"https://www.postgresql.org/docs/release/\",\"x\":\"http://Example.ORG/a%20b?q=1\"}");

	private static boolean known(String address) {
		return CitedAddresses.isKnown(address, KNOWN);
	}

	@Test
	void addressesAreComparedNormalized() {
		assertTrue(known("https://WWW.PostgreSQL.org/docs/release"));
		assertTrue(known("https://www.postgresql.org/docs/release/#v18"));
		assertTrue(known("http://example.org/a b"), "decoded, without the query");
		assertFalse(known("https://www.postgresql.org/download/"));
		assertFalse(known("https://www.postgresql.org/docs/release/18"));
	}

	@Test
	void aMadeUpAddressIsRemovedALinkKeepingItsText() {
		List<String> removed = new ArrayList<>();

		String checked = CitedAddresses.withoutUnknown("Source: PostgreSQL Download, web page, "
				+ "https://www.postgresql.org/download/. See [the release notes](https://www.postgresql.org/docs/release/) "
				+ "and [the download page](https://www.postgresql.org/download/), or <https://made.up/page>.",
				CitedAddressesTest::known, removed::add);

		assertEquals("Source: PostgreSQL Download, web page, . See [the release notes](https://www.postgresql.org/docs/release/) "
				+ "and the download page, or .", checked);
		assertEquals(List.of("https://www.postgresql.org/download/", "https://made.up/page",
				"https://www.postgresql.org/download/"), removed);
	}

	@Test
	void aTextWithoutAddressesIsLeftAsItIs() {
		String text = "No address [here] (none) http is just a word.";
		assertEquals(text, CitedAddresses.withoutUnknown(text, address -> false, address -> {
		}));
	}

	@Test
	void theDocumentsNotReadOfAToolResultAreNotKnown() {
		String result = "{\"sources\":[{\"source\":\"https://a.example/read\"}],\"documentsNotRead\":["
				+ "{\"title\":\"x\",\"source\":\"https://b.example/failed\",\"reason\":\"not loaded within 60 s\"}],"
				+ "\"fragments\":[]}";

		Set<String> known = CitedAddresses.addressesIn(CitedAddresses.withoutDocumentsNotRead(result));

		assertTrue(CitedAddresses.isKnown("https://a.example/read", known));
		assertFalse(CitedAddresses.isKnown("https://b.example/failed", known));
	}

	@Test
	void theStreamedAnswerIsCheckedWhereverItsPiecesCutTheAddresses() {
		List<String> removed = new ArrayList<>();
		List<String> pieces = List.of("La versione è la 18. Fonte: [PostgreSQL ", "Download](htt", "ps://www.postgre",
				"sql.org/download/) e le note: https://www.postgresql.org/do", "cs/release/ . Altro: https://made.up",
				"/x", "");

		List<String> out = CitedAddresses.guarded(Flux.fromIterable(pieces), CitedAddressesTest::known, removed::add)
				.collectList().block();

		assertEquals("La versione è la 18. Fonte: PostgreSQL Download e le note: https://www.postgresql.org/docs/release/ "
				+ ". Altro: ", String.join("", out));
		assertEquals(List.of("https://www.postgresql.org/download/", "https://made.up/x"), removed);
		assertEquals("La versione è la 18. Fonte: ", out.get(0), "the text before a link goes through at once");
	}

	@Test
	void aBracketThatIsNoLinkIsNotHeldBack() {
		assertEquals("A [1] note".length(), CitedAddresses.safeEnd("A [1] note"));
		assertEquals(2, CitedAddresses.safeEnd("A [partial link text"));
		assertEquals(4, CitedAddresses.safeEnd("See https"));
		assertEquals(4, CitedAddresses.safeEnd("See <https://a.example/x"));
		assertEquals("See https://a.example/x done".length(), CitedAddresses.safeEnd("See https://a.example/x done"));
	}

	@Test
	void anAddressEndsAtTheFullWidthPunctuationClosingACitation() {
		List<String> removed = new ArrayList<>();
		String text = "Released on GitHub【" + "3: Releases, https://github.com/apache/maven/releases】.";

		String kept = CitedAddresses.withoutUnknown(text,
				address -> CitedAddresses.isKnown(address, Set.of(CitedAddresses.normalized("https://github.com/apache/maven/releases"))),
				removed::add);

		assertEquals(text, kept);
		assertTrue(removed.isEmpty(), "removed: " + removed);
		assertEquals(Set.of("https://github.com/apache/maven/releases"), CitedAddresses.addressesIn(text));
	}

	@Test
	void anAddressAToolWroteWithPlaceholdersIsKnownOnAHostThatWasGiven() {
		String guide = "| OAuth clients | `https://<your-glpi>/front/oauthclient.php` | Setup > OAuth clients |\n"
				+ "| Realm | https://<keycloak>/admin/master/console/#/<realm>/clients |<br>"
				+ "Sites: **https://<tenant>.sharepoint.com/sites/<site name>**. Token: "
				+ "https://login.microsoftonline.com/<tenant-id>/oauth2/v2.0/token and https://plain.example/page";
		java.util.Collection<CitedAddresses.PlaceholderAddress> written = CitedAddresses
				.placeholderAddressesIn(guide, new java.util.LinkedHashMap<>()).values();
		assertEquals(4, written.size(), "the address without placeholders is not one of them");
		String request = "Our helpdesk is glpi.packline.test. The tenant is Contoso, the login at https://sso.packline.test.";
		java.util.function.Predicate<String> given = host -> CitedAddresses.writes(request, host);

		assertTrue(CitedAddresses.isKnown("https://glpi.packline.test/front/oauthclient.php", written, given));
		assertTrue(CitedAddresses.isKnown("https://GLPI.packline.test/front/oauthclient.php?id=3.", written, given),
				"compared normalized");
		assertFalse(CitedAddresses.isKnown("https://glpi.packline.test/front/madeup.php", written, given),
				"the path is the one the tool wrote");
		assertFalse(CitedAddresses.isKnown("https://glpi.other.test/front/oauthclient.php", written, given),
				"on a host no one gave");
		assertFalse(CitedAddresses.isKnown("https://line.test/front/oauthclient.php", written, given),
				"a piece of a given host is not a given host");
		assertTrue(CitedAddresses.isKnown("https://sso.packline.test/admin/master/console/#/company/clients", written,
				given), "the fragment is not compared");
		assertTrue(CitedAddresses.isKnown("https://contoso.sharepoint.com/sites/Quality", written, given),
				"a placeholder that is a part of the host, one of the path");
		assertFalse(CitedAddresses.isKnown("https://fabrikam.sharepoint.com/sites/Quality", written, given));
		assertTrue(CitedAddresses.isKnown("https://login.microsoftonline.com/1234-abcd/oauth2/v2.0/token", written,
				given), "the host written by the tool needs no one to give it");
		assertFalse(CitedAddresses.isKnown("https://login.microsoftonline.com/1234/abcd/oauth2/v2.0/token", written,
				given), "a placeholder of the path stands for one piece of it");
	}

	/** An address of the guide to connect OpenProject: its path is made of placeholders only. */
	@Test
	void aPlaceholderThatListsItsWordsStandsForOneOfThem() {
		String guide = "| A document, meeting or news item | `https://<your-openproject>/<documents\\|meetings\\|news>/<id>`<br>"
				+ "address built by Gebo.ai | and https://<wiki>/<pages|spaces>/<id> |";
		java.util.Collection<CitedAddresses.PlaceholderAddress> written = CitedAddresses
				.placeholderAddressesIn(guide, new java.util.LinkedHashMap<>()).values();
		assertEquals(2, written.size(), written.toString());
		String request = "Our projects are on openproject.packline.test, the helpdesk on glpi.packline.test.";
		java.util.function.Predicate<String> given = host -> CitedAddresses.writes(request, host);

		assertTrue(CitedAddresses.isKnown("https://openproject.packline.test/meetings/12", written, given));
		assertTrue(CitedAddresses.isKnown("https://openproject.packline.test/news/7", written, given));
		assertTrue(CitedAddresses.isKnown("https://glpi.packline.test/spaces/3", written, given),
				"the bars as a text outside a table writes them");
		assertFalse(CitedAddresses.isKnown("https://glpi.packline.test/front/madeup.php", written, given),
				"front is not one of the words the placeholder lists");
		assertFalse(CitedAddresses.isKnown("https://openproject.packline.test/projects/12", written, given),
				"nor is projects");
	}

	/** The addresses of the guide to connect Confluence, and the ones a model wrote after it. */
	@Test
	void anExampleHostOfAGuideMayBeNamedAnotherWay() {
		String guide = "curl \"https://your-company.atlassian.net/wiki/rest/api/space?limit=10\"\n"
				+ "| Base internet address | `https://your-company.atlassian.net` | https://confluence.your-company.com |\n"
				+ "| Pages | `https://<your-site>.atlassian.net/wiki/spaces/<KEY>/pages/<page-id>` | https://id.atlassian.com/manage |\n"
				+ "| OAuth clients | `https://<your-glpi>/front/oauthclient.php` |";
		java.util.Set<String> known = CitedAddresses.addressesIn(guide);
		java.util.Collection<CitedAddresses.PlaceholderAddress> written = CitedAddresses
				.placeholderAddressesIn(guide, new java.util.LinkedHashMap<>()).values();
		java.util.function.Predicate<String> example = address -> CitedAddresses.isKnownExample(address, known, written);

		assertTrue(example.test("https://your-site.atlassian.net/wiki/rest/api/space?limit=10"));
		assertTrue(example.test("https://your-site.atlassian.net"));
		assertTrue(example.test("https://yourcompany.atlassian.net/"));
		assertTrue(example.test("https://confluence.example.com"), "a name reserved for the examples");
		assertTrue(example.test("https://your-site.atlassian.net/wiki/spaces/DOCS/pages/123"), "of a placeholder");
		assertTrue(example.test("https://glpi.your-company.com/front/oauthclient.php"));

		assertFalse(example.test("https://your-site.atlassian.net/wiki/rest/api/madeup"), "a path no tool wrote");
		assertFalse(example.test("https://your-site.madeup.net/wiki/rest/api/space"),
				"the rest of the host is the one written");
		assertFalse(example.test("https://acme.atlassian.net"), "a real name no one gave is not an example");
		assertFalse(example.test("https://your-id.atlassian.com/manage"),
				"an address the guide writes without an example has none");
		assertFalse(example.test("https://example.madeup.com"), "not the reserved name");
		assertFalse(CitedAddresses.isKnownExample("https://your-site.atlassian.net/wiki", java.util.Set.of(),
				java.util.List.of()), "no tool wrote it");

		java.util.List<String> removed = new java.util.ArrayList<>();
		String answer = "curl -u 'reader@example.com' 'https://your-site.atlassian.net/wiki/rest/api/space?limit=10' "
				+ "| `https://your-site.atlassian.net` | see https://acme.atlassian.net.";
		assertEquals("curl -u 'reader@example.com' 'https://your-site.atlassian.net/wiki/rest/api/space?limit=10' "
				+ "| `https://your-site.atlassian.net` | see .",
				CitedAddresses.withoutUnknown(answer, example, removed::add));
		assertEquals(java.util.List.of("https://acme.atlassian.net"), removed);
	}

	@Test
	void theSiteAloneOfAnExampleAddressIsAlwaysKnown() {
		// it stands for the reader's own site: they know its real address, no tool has to give it
		java.util.function.Predicate<String> example = address -> CitedAddresses.isKnownExample(address,
				java.util.Set.of(), java.util.List.of());

		assertTrue(example.test("https://your-company.atlassian.net"));
		assertTrue(example.test("https://your-site.atlassian.net/"));
		assertFalse(example.test("https://your-company.atlassian.net/wiki"), "a page no tool wrote");
		assertTrue(example.test("http://glpi.your-company.local"));
		assertTrue(example.test("https://wiki.example.com"));
		assertFalse(example.test("https://acme.example-host.net"), "a real name is not an example");
		assertFalse(example.test("https://acme.atlassian.net"), "a real name no one gave");
	}
}
