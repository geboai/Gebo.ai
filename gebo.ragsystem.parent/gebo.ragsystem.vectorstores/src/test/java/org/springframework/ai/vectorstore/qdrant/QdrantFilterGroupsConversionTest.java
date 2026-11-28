/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

// In Spring AI's package: its Qdrant filter converter is package-private.
package org.springframework.ai.vectorstore.qdrant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.ai.vectorstore.filter.Filter.Expression;
import org.springframework.ai.vectorstore.filter.FilterExpressionTextParser;

import ai.gebo.ragsystem.vectorstores.qdrant.QdrantFilterGroups;
import io.qdrant.client.grpc.Common.Filter;

/**
 * Pins that the filters reaching Qdrant keep the conditions written in
 * parentheses: Spring AI's converter turns a group into an empty filter (every
 * point matches), the same filter without its groups gives Qdrant every
 * condition, with the precedence the parentheses gave.
 */
class QdrantFilterGroupsConversionTest {
	private final FilterExpressionTextParser parser = new FilterExpressionTextParser();
	private final QdrantFilterExpressionConverter converter = new QdrantFilterExpressionConverter();

	private Filter toQdrant(String text) {
		return converter.convertExpression(QdrantFilterGroups.withoutGroups(parser.parse(text)));
	}

	@Test
	void theConverterDropsAGroupAsGiven() {
		// the Spring AI behaviour this class works around: when it is fixed, this
		// test fails and QdrantFilterGroups can go
		final Expression grouped = parser.parse("(KNOWLEDGEBASE_CODE IN ['kb']) && EMBED_TYPE != 'TITLE'");
		assertFalse(converter.convertExpression(grouped).toString().contains("KNOWLEDGEBASE_CODE"));
	}

	@Test
	void theKnowledgeBaseConditionInParenthesesReachesQdrant() {
		final Filter filter = toQdrant(
				"(KNOWLEDGEBASE_CODE IN ['kb']) && EMBED_TYPE != 'FILE_NAME' && EMBED_TYPE != 'TITLE'");
		assertTrue(filter.toString().contains("KNOWLEDGEBASE_CODE"));
		assertEquals(toQdrant("KNOWLEDGEBASE_CODE IN ['kb'] && EMBED_TYPE != 'FILE_NAME' && EMBED_TYPE != 'TITLE'"),
				filter);
	}

	@Test
	void anOrInParenthesesKeepsItsPrecedence() {
		final Filter grouped = toQdrant("(A == 'x' || B == 'y') && C == 'z'");
		assertTrue(grouped.toString().contains("\"A\""));
		assertTrue(grouped.toString().contains("\"B\""));
		assertTrue(grouped.toString().contains("\"C\""));
		// not the same as without the parentheses: A || (B && C)
		assertNotEquals(toQdrant("A == 'x' || B == 'y' && C == 'z'"), grouped);
		// the C condition is a must of the whole filter, A and B are its shoulds
		assertEquals(2, grouped.getMustCount());
	}

	@Test
	void nestedGroupsAreRemoved() {
		final Filter filter = toQdrant("((A == 'x' || (B == 'y')) && C == 'z') && D == 'w'");
		for (String key : new String[] { "A", "B", "C", "D" })
			assertTrue(filter.toString().contains("\"" + key + "\""), key);
	}

	@Test
	void theGroupOfANotStaysWithoutTheGroupsInside() {
		final Expression negated = QdrantFilterGroups
				.withoutGroups(parser.parse("NOT ((A == 'x' || (B == 'y')) && C == 'z')"));
		assertFalse(QdrantFilterGroups.hasGroups(negated));
		final String filter = converter.convertExpression(negated).toString();
		assertTrue(filter.startsWith("must_not"), filter);
		for (String key : new String[] { "A", "B", "C" })
			assertTrue(filter.contains("\"" + key + "\""), key);
		final Expression plainNot = parser.parse("NOT (A == 'x')");
		assertSame(plainNot, QdrantFilterGroups.withoutGroups(plainNot));
	}

	@Test
	void anExpressionWithoutGroupsIsLeftAsItIs() {
		final Expression plain = parser.parse("A == 'x' && B IN ['y', 'z']");
		assertFalse(QdrantFilterGroups.hasGroups(plain));
		assertSame(plain, QdrantFilterGroups.withoutGroups(plain));
		assertNull(QdrantFilterGroups.withoutGroups(null));
	}
}
