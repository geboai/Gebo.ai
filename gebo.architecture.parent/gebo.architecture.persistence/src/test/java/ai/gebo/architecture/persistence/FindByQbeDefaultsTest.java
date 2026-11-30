/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Example;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.MongoExampleMapper;
import org.springframework.data.mongodb.core.convert.NoOpDbRefResolver;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

import ai.gebo.model.base.GBaseObject;

/**
 * A query by example and the defaults of its type: an empty example (a client's
 * {@code {}}) carries the defaults of a new instance, and must still find the
 * records stored without those properties, as an admin screen saves them.
 */
class FindByQbeDefaultsTest {

	/** Shaped like a content system: a default flag and a default list. */
	public static class Account extends GBaseObject {
		private static final long serialVersionUID = 1L;
		private Boolean readonly = false;
		private List<String> usedCapabilities = new ArrayList<String>();
		private String server = null;
	}

	interface AccountRepository extends IGBaseMongoDBRepository<Account> {
	}

	private final MappingMongoConverter converter = new MappingMongoConverter(NoOpDbRefResolver.INSTANCE,
			new MongoMappingContext());

	private AccountRepository repository;

	/**
	 * The collection as MongoDB holds it, answered with MongoDB's equality on each
	 * property of the query the example maps to: a property the record lacks does
	 * not match.
	 */
	@BeforeEach
	void storedAccounts() {
		converter.afterPropertiesSet();
		final List<Document> stored = List.of(new Document(Map.of("_id", "fromScreen", "server", "a")),
				new Document(Map.of("_id", "fastSetup", "readonly", false, "usedCapabilities",
						List.of("DOCUMENTS_MANAGEMENT"))),
				new Document(Map.of("_id", "plain", "readonly", false, "usedCapabilities", List.of())),
				new Document(Map.of("_id", "locked", "readonly", true, "usedCapabilities", List.of())));
		repository = mock(AccountRepository.class, CALLS_REAL_METHODS);
		doAnswer(call -> {
			final Document query = new MongoExampleMapper(converter).getMappedExample(call.getArgument(0));
			return stored.stream()
					.filter(record -> query.entrySet().stream().filter(criterion -> !criterion.getKey().equals("_class"))
							.allMatch(criterion -> record.containsKey(criterion.getKey())
									&& Objects.equals(record.get(criterion.getKey()), criterion.getValue())))
					.map(record -> converter.read(Account.class, record)).collect(Collectors.toList());
		}).when(repository).findAll(any(Example.class));
	}

	private Set<String> found(Account example) {
		return repository.findByQbe(example).stream().map(Account::getCode).collect(Collectors.toSet());
	}

	@Test
	void anEmptyExampleFindsTheRecordsStoredWithoutTheDefaultedProperties() {
		assertEquals(Set.of("fromScreen", "fastSetup", "plain"), found(new Account()),
				"an untouched list is no criterion and an untouched flag matches the records reading it back:"
						+ " the read-only record still holds another value and stays out");
	}

	@Test
	void anExplicitFlagStillFilters() {
		final Account readonly = new Account();
		readonly.readonly = true;
		assertEquals(Set.of("locked"), found(readonly));

		final Account writable = new Account();
		writable.readonly = false;
		assertEquals(Set.of("fromScreen", "fastSetup", "plain"), found(writable),
				"false is what a record stored without the flag reads back");
	}

	@Test
	void aPropertyAwayFromItsDefaultStillFilters() {
		final Account onServer = new Account();
		onServer.server = "a";
		assertEquals(Set.of("fromScreen"), found(onServer));
	}
}
