/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.vectorstores.redis;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.ai.vectorstore.redis.RedisVectorStore;

import ai.gebo.llms.abstraction.layer.vectorstores.GExtendedVectorStoreWrapper;
import ai.gebo.llms.abstraction.layer.vectorstores.model.VectorizedFragmentMetadata;
import redis.clients.jedis.UnifiedJedis;
import redis.clients.jedis.json.Path2;

/**
 * The vectors of a Redis store, read and changed by their ids: its metadata are
 * indexed as text, whose filters do not match a document code exactly.
 */
class RedisExtendedVectorStore extends GExtendedVectorStoreWrapper<RedisVectorStore> {
	private final UnifiedJedis jedis;
	private final String prefix;
	/** What a stored vector holds beside its metadata. */
	private final List<String> notMetadata;

	RedisExtendedVectorStore(RedisVectorStore vectorStore, UnifiedJedis jedis, String prefix,
			List<String> notMetadata) {
		super(vectorStore);
		this.jedis = jedis;
		this.prefix = prefix;
		this.notMetadata = notMetadata;
	}

	@Override
	public List<VectorizedFragmentMetadata> readMetadataByIds(List<String> ids) {
		final List<VectorizedFragmentMetadata> read = new ArrayList<>();
		if (ids == null) {
			return read;
		}
		for (String id : ids) {
			if (id != null && jedis.jsonGet(prefix + id) instanceof Map<?, ?> stored) {
				final Map<String, Object> metadata = new LinkedHashMap<>();
				stored.forEach((key, value) -> metadata.put(String.valueOf(key), value));
				metadata.keySet().removeAll(notMetadata);
				read.add(new VectorizedFragmentMetadata(id, metadata));
			}
		}
		return read;
	}

	@Override
	public void patchMetadataByIds(List<VectorizedFragmentMetadata> entries) {
		if (entries == null) {
			return;
		}
		for (VectorizedFragmentMetadata entry : entries) {
			if (entry == null || entry.getId() == null || entry.getMetadata() == null) {
				continue;
			}
			final String key = prefix + entry.getId();
			// a path of a key that does not exist is an error for Redis: nothing to patch
			if (!jedis.exists(key)) {
				continue;
			}
			entry.getMetadata().forEach((name, value) -> {
				if (Objects.nonNull(name) && Objects.nonNull(value) && !notMetadata.contains(name)) {
					jedis.jsonSetWithEscape(key, Path2.of("$." + name), value);
				}
			});
		}
	}
}
