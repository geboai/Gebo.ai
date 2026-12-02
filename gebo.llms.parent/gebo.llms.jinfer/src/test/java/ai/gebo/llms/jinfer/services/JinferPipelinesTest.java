/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.foreign.Arena;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.jinfer.config.JinferProperties;

class JinferPipelinesTest {

	/** A pipeline that records being closed. */
	static final class FakePipeline implements AutoCloseable {
		final int id;
		volatile boolean closed = false;

		FakePipeline(int id) {
			this.id = id;
		}

		@Override
		public void close() {
			closed = true;
		}
	}

	/** Weights that remember their arena, to tell whether it was freed. */
	record FakeWeights(Arena arena) {
	}

	private final AtomicInteger loads = new AtomicInteger();
	private final AtomicInteger built = new AtomicInteger();
	private final List<FakePipeline> pipelines = Collections.synchronizedList(new ArrayList<>());
	private final List<FakeWeights> weights = Collections.synchronizedList(new ArrayList<>());

	private JinferPipelines registry(int parallelism) {
		final JinferProperties properties = new JinferProperties();
		properties.setParallelism(parallelism);
		return new JinferPipelines(properties);
	}

	private JinferPipelines.Lease<FakePipeline> acquire(JinferPipelines registry, Object settings, boolean concurrent)
			throws LLMConfigException {
		final JinferPipelines.Spec spec = new JinferPipelines.Spec("chat", Path.of("model.gguf"), Map.of(), settings);
		return registry.acquire("test", spec, (model, arena, companions) -> {
			loads.incrementAndGet();
			final FakeWeights loaded = new FakeWeights(arena);
			weights.add(loaded);
			return loaded;
		}, loaded -> {
			final FakePipeline pipeline = new FakePipeline(built.incrementAndGet());
			pipelines.add(pipeline);
			return pipeline;
		}, concurrent);
	}

	@Test
	void sameSpecSharesWeightsAndPool() throws Exception {
		final JinferPipelines registry = registry(5);
		final var first = acquire(registry, "a", false);
		final var second = acquire(registry, "a", false);
		assertEquals(1, loads.get());
		assertEquals(1, built.get(), "the first pipeline is built eagerly, once");
		assertEquals(1, registry.runningPools());
		first.close();
		second.close();
	}

	@Test
	void otherSettingsShareTheWeightsNotThePool() throws Exception {
		final JinferPipelines registry = registry(5);
		final var first = acquire(registry, "a", false);
		final var second = acquire(registry, "b", false);
		assertEquals(1, loads.get(), "one load of the weights");
		assertEquals(2, registry.runningPools());
		first.close();
		second.close();
	}

	@Test
	void growsOnlyWhenBusyAndUpToParallelism() throws Exception {
		final JinferPipelines registry = registry(2);
		final var lease = acquire(registry, "a", false);
		// sequential calls reuse the one pipeline
		for (int i = 0; i < 3; i++) {
			assertEquals(1, (int) lease.<Integer>call(p -> p.id));
		}
		assertEquals(1, built.get());

		final CountDownLatch inside = new CountDownLatch(2);
		final CountDownLatch release = new CountDownLatch(1);
		final AtomicInteger concurrent = new AtomicInteger();
		final AtomicInteger maxConcurrent = new AtomicInteger();
		final List<Thread> threads = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			threads.add(Thread.ofVirtual().start(() -> lease.call(p -> {
				maxConcurrent.accumulateAndGet(concurrent.incrementAndGet(), Math::max);
				inside.countDown();
				try {
					release.await(5, TimeUnit.SECONDS);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				concurrent.decrementAndGet();
				return p.id;
			})));
		}
		assertTrue(inside.await(5, TimeUnit.SECONDS), "two requests run at once");
		Thread.sleep(200);
		assertEquals(2, maxConcurrent.get(), "never more than parallelism at once");
		assertEquals(2, built.get(), "a second pipeline only because the first was busy");
		release.countDown();
		for (Thread thread : threads) {
			thread.join(5000);
		}
		assertEquals(2, built.get());
		lease.close();
	}

	@Test
	void concurrentPoolSharesOneInstanceCappedByParallelism() throws Exception {
		final JinferPipelines registry = registry(3);
		final var lease = acquire(registry, "speech", true);
		final CountDownLatch release = new CountDownLatch(1);
		final AtomicInteger concurrent = new AtomicInteger();
		final AtomicInteger maxConcurrent = new AtomicInteger();
		final List<Thread> threads = new ArrayList<>();
		for (int i = 0; i < 6; i++) {
			threads.add(Thread.ofVirtual().start(() -> lease.call(p -> {
				maxConcurrent.accumulateAndGet(concurrent.incrementAndGet(), Math::max);
				try {
					release.await(5, TimeUnit.SECONDS);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				concurrent.decrementAndGet();
				return p.id;
			})));
		}
		Thread.sleep(300);
		assertEquals(3, maxConcurrent.get());
		release.countDown();
		for (Thread thread : threads) {
			thread.join(5000);
		}
		assertEquals(1, built.get(), "one instance serves every request");
		lease.close();
	}

	@Test
	void lastReleaseClosesPipelinesThenFreesWeights() throws Exception {
		final JinferPipelines registry = registry(5);
		final var first = acquire(registry, "a", false);
		final var second = acquire(registry, "a", false);
		first.close();
		first.close(); // released once
		Thread.sleep(100);
		assertFalse(pipelines.get(0).closed, "a lease is still held");
		assertTrue(weights.get(0).arena().scope().isAlive());
		second.close();
		waitUntil(() -> pipelines.get(0).closed && !weights.get(0).arena().scope().isAlive());
		assertEquals(0, registry.runningPools());
		assertThrows(IllegalStateException.class, () -> second.call(p -> p.id));
	}

	@Test
	void closingWaitsForTheRequestInFlight() throws Exception {
		final JinferPipelines registry = registry(5);
		final var lease = acquire(registry, "a", false);
		final CountDownLatch inside = new CountDownLatch(1);
		final CountDownLatch release = new CountDownLatch(1);
		final Thread request = Thread.ofVirtual().start(() -> lease.call(p -> {
			inside.countDown();
			try {
				release.await(5, TimeUnit.SECONDS);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
			return p.id;
		}));
		assertTrue(inside.await(5, TimeUnit.SECONDS));
		lease.close();
		Thread.sleep(200);
		assertFalse(pipelines.get(0).closed, "not closed under a running request");
		assertTrue(weights.get(0).arena().scope().isAlive(), "weights not freed under a running request");
		release.countDown();
		request.join(5000);
		waitUntil(() -> pipelines.get(0).closed && !weights.get(0).arena().scope().isAlive());
	}

	@Test
	void reacquiringBeforeReleaseKeepsThePool() throws Exception {
		final JinferPipelines registry = registry(5);
		final var old = acquire(registry, "a", false);
		final var renewed = acquire(registry, "a", false);
		old.close();
		Thread.sleep(100);
		assertEquals(1, built.get());
		assertFalse(pipelines.get(0).closed, "a reconfiguration on the same settings keeps its pipelines");
		renewed.close();
	}

	@Test
	void failingFirstPipelineFreesTheWeights() {
		final JinferPipelines registry = registry(5);
		final JinferPipelines.Spec spec = new JinferPipelines.Spec("chat", Path.of("model.gguf"), Map.of(), "x");
		assertThrows(LLMConfigException.class, () -> registry.acquire("test", spec, (model, arena, companions) -> {
			final FakeWeights loaded = new FakeWeights(arena);
			weights.add(loaded);
			return loaded;
		}, loaded -> {
			throw new IllegalArgumentException("context capacity past the model's");
		}, false));
		assertFalse(weights.get(0).arena().scope().isAlive());
		assertEquals(0, registry.runningPools());
	}

	private static void waitUntil(java.util.function.BooleanSupplier condition) throws InterruptedException {
		final long deadline = System.currentTimeMillis() + 5000;
		while (!condition.getAsBoolean()) {
			if (System.currentTimeMillis() > deadline) {
				throw new AssertionError("condition not reached in 5s");
			}
			Thread.sleep(20);
		}
	}
}
