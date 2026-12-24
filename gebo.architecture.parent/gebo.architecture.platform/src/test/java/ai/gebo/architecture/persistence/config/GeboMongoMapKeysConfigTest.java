/*
 * Copyright (c) 2025+ Gebo.ai
 * Licensed under the Mozilla Public License 2.0 (MPL 2.0) with Data Protection Clauses.
 * See LICENSE file in the project root for full license information.
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 */
package ai.gebo.architecture.persistence.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.LinkedHashMap;
import java.util.Map;

import org.bson.Document;
import org.junit.jupiter.api.Test;
import org.springframework.data.mapping.MappingException;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.data.mongodb.core.convert.NoOpDbRefResolver;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

/**
 * Pins that a map keyed by a path with dots is stored and read back as it is, the
 * keys without dots unchanged.
 */
class GeboMongoMapKeysConfigTest {

	/** A record with a map keyed by share paths. */
	static class Scoped {
		Map<String, String> byShare = new LinkedHashMap<>();
	}

	private static MappingMongoConverter converter() {
		final MongoMappingContext context = new MongoMappingContext();
		context.afterPropertiesSet();
		final MappingMongoConverter converter = new MappingMongoConverter(NoOpDbRefResolver.INSTANCE, context);
		converter.afterPropertiesSet();
		return converter;
	}

	private static Scoped scoped() {
		final Scoped scoped = new Scoped();
		scoped.byShare.put("/opt/gebo.ai/shares", "dotted");
		scoped.byShare.put("share-a", "plain");
		return scoped;
	}

	@Test
	void withoutItAMapKeyWithDotsIsRefused() {
		assertThrows(MappingException.class, () -> converter().write(scoped(), new Document()));
	}

	@Test
	void aMapKeyWithDotsIsStoredAndReadBackAsItIs() {
		final MappingMongoConverter converter = converter();
		final Object processed = new GeboMongoMapKeysConfig.MapKeysPreserver()
				.postProcessAfterInitialization(converter, "mappingMongoConverter");
		assertSame(converter, processed);

		final Document stored = new Document();
		converter.write(scoped(), stored);

		final Document byShare = stored.get("byShare", Document.class);
		assertEquals("dotted", byShare.get("/opt/gebo.ai/shares"), "the key as it is, no replacement");
		assertEquals("plain", byShare.get("share-a"));
		assertEquals(scoped().byShare, converter.read(Scoped.class, stored).byShare);
	}

	@Test
	void anyOtherBeanIsLeftAlone() {
		final Object other = new Object();
		assertSame(other, new GeboMongoMapKeysConfig.MapKeysPreserver().postProcessAfterInitialization(other, "x"));
	}
}
