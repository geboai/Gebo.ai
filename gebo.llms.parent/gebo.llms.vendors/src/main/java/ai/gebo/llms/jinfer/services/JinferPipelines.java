/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.services;

import java.io.IOException;
import java.lang.foreign.Arena;
import java.lang.ref.Cleaner;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.jinfer.config.JinferProperties;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

/**
 * The jinfer models this node runs, shared by every Gebo model that uses them.
 *
 * <p>Weights are loaded once per model file, companions and loader into a shared arena. Over them
 * a pool of pipelines is kept per pipeline settings. A chat, embedding, ranking or decision
 * pipeline serves one request at a time, so a pool grows - only when every pipeline it has is
 * busy - up to {@code ai.gebo.jinfer.parallelism} pipelines, and further requests wait, in
 * order, for a free one. A speech or transcription model serves concurrent requests in one
 * instance: its pool holds that one instance and admits up to {@code parallelism} requests at
 * once. One request already uses every core through jinfer's worker pool.
 *
 * <p>Every Gebo model - a configured one, and each clone an agent or a chat request makes of it -
 * holds a {@link Lease} on its pool, so a clone costs no memory of its own. The last lease released
 * closes the pool once its requests in flight are done and, when no other pool uses them, frees
 * the weights. A holder nobody deletes releases its lease when it becomes unreachable
 * ({@link #releaseWhenUnreachable}).
 */
@Service
public class JinferPipelines {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferPipelines.class);
	private static final Cleaner CLEANER = Cleaner.create();

	/** Loads the weights of a model file and its companions into an arena. */
	@FunctionalInterface
	public interface WeightsLoader<W> {
		W load(Path model, Arena arena, Map<String, Path> companions) throws IOException;
	}

	/** Builds one pipeline over loaded weights. */
	@FunctionalInterface
	public interface PipelineFactory<W, P extends AutoCloseable> {
		P build(W weights);
	}

	/**
	 * What a pool is for: the model and companion files, the loader (a chat model and a decision
	 * model may load the same file differently) and the pipeline settings, a value compared by
	 * equality (a record).
	 */
	public record Spec(String loader, Path model, Map<String, Path> companions, Object settings) {
		public Spec {
			model = model.toAbsolutePath().normalize();
			companions = companions != null ? new TreeMap<>(companions) : Map.of();
		}

		WeightsKey weightsKey() {
			return new WeightsKey(loader, model, companions);
		}
	}

	record WeightsKey(String loader, Path model, Map<String, Path> companions) {
	}

	private static final class Weights {
		final Arena arena;
		final Object loaded;
		int pools = 0;

		Weights(Arena arena, Object loaded) {
			this.arena = arena;
			this.loaded = loaded;
		}
	}

	private final class Pool<W, P extends AutoCloseable> {
		final Spec spec;
		final String name;
		final Weights weights;
		final PipelineFactory<W, P> factory;
		final boolean concurrent;
		final int width;
		final Semaphore permits;
		final Deque<P> idle = new ArrayDeque<>();
		final List<P> all = new ArrayList<>();
		int leases = 0;
		boolean closed = false;

		Pool(Spec spec, String name, Weights weights, PipelineFactory<W, P> factory, boolean concurrent, int width) {
			this.spec = spec;
			this.name = name;
			this.weights = weights;
			this.factory = factory;
			this.concurrent = concurrent;
			this.width = width;
			this.permits = new Semaphore(width, true);
		}

		@SuppressWarnings("unchecked")
		P build() {
			final long begin = System.currentTimeMillis();
			final P pipeline = factory.build((W) weights.loaded);
			synchronized (this) {
				all.add(pipeline);
			}
			LOGGER.info("jinfer " + name + ": pipeline " + all.size() + (concurrent ? " (concurrent)" : " of " + width)
					+ " built in " + (System.currentTimeMillis() - begin) + "ms");
			return pipeline;
		}

		P borrow() {
			synchronized (this) {
				if (closed) {
					throw new IllegalStateException("The jinfer model " + name + " was closed");
				}
			}
			try {
				if (LOGGER.isDebugEnabled() && permits.availablePermits() == 0) {
					LOGGER.debug("jinfer " + name + ": all " + width + " pipelines busy, " + permits.getQueueLength()
							+ " request(s) already waiting");
				}
				permits.acquire();
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new IllegalStateException("Interrupted waiting for the jinfer model " + name, e);
			}
			synchronized (this) {
				if (closed) {
					permits.release();
					throw new IllegalStateException("The jinfer model " + name + " was closed");
				}
				if (concurrent) {
					return all.get(0);
				}
				final P free = idle.pollFirst();
				if (free != null) {
					return free;
				}
			}
			try {
				// a permit and no idle pipeline: fewer than width are built
				return build();
			} catch (RuntimeException | Error e) {
				permits.release();
				LOGGER.error("jinfer " + name + ": cannot build one more pipeline", e);
				throw e;
			}
		}

		void giveBack(P pipeline) {
			if (!concurrent) {
				synchronized (this) {
					idle.addFirst(pipeline);
				}
			}
			permits.release();
		}

		/** Waits out the requests in flight, then closes every pipeline. */
		void drainAndClose() {
			permits.acquireUninterruptibly(width);
			final List<P> pipelines;
			synchronized (this) {
				pipelines = new ArrayList<>(all);
				all.clear();
				idle.clear();
			}
			for (P pipeline : pipelines) {
				try {
					pipeline.close();
				} catch (Exception e) {
					LOGGER.error("jinfer " + name + ": cannot close a pipeline", e);
				}
			}
			LOGGER.info("jinfer " + name + ": " + pipelines.size() + " pipeline(s) closed");
			// the permits go back so that whoever still waits for one wakes up and is told the
			// model was closed, instead of waiting for ever
			permits.release(width);
		}
	}

	/** One holder's use of a pool; closing it more than once releases it once. */
	public static final class Lease<P extends AutoCloseable> implements AutoCloseable {
		private final JinferPipelines owner;
		private final Pool<?, P> pool;
		private final AtomicBoolean released = new AtomicBoolean(false);

		private Lease(JinferPipelines owner, Pool<?, P> pool) {
			this.owner = owner;
			this.pool = pool;
		}

		/** Runs {@code work} on a free pipeline, waiting for one when all are busy. */
		public <T> T call(Function<P, T> work) {
			final P pipeline = pool.borrow();
			try {
				return work.apply(pipeline);
			} finally {
				pool.giveBack(pipeline);
			}
		}

		/**
		 * Streams {@code work} on a free pipeline, held until the stream completes, fails or is
		 * cancelled; the wait for a free pipeline does not block the subscribing thread.
		 */
		public <T> Flux<T> stream(Function<P, Flux<T>> work) {
			return Flux.usingWhen(Mono.fromCallable(pool::borrow).subscribeOn(Schedulers.boundedElastic()), work,
					pipeline -> Mono.fromRunnable(() -> pool.giveBack(pipeline)));
		}

		/** The loaded weights the pool's pipelines are built over (what the loader returned). */
		public Object weights() {
			return pool.weights.loaded;
		}

		/** How many requests the pool serves at once. */
		public int parallelism() {
			return pool.width;
		}

		@Override
		public void close() {
			if (released.compareAndSet(false, true)) {
				owner.release(pool);
			}
		}
	}

	private final Map<WeightsKey, Weights> weights = new HashMap<>();
	private final Map<Spec, Pool<?, ?>> pools = new HashMap<>();
	private final JinferProperties properties;

	public JinferPipelines(JinferProperties properties) {
		this.properties = properties;
	}

	/** The pipelines one model serves requests with at once, as configured (at least 1). */
	public int parallelism() {
		return Math.max(1, properties.getParallelism());
	}

	/**
	 * Leases the pool for {@code spec}, loading the weights and building the first pipeline when
	 * this node runs none yet, so a model that cannot start fails here and not at its first
	 * request.
	 *
	 * @param name       what the logs call the model
	 * @param concurrent whether one pipeline serves concurrent requests (speech, transcription)
	 */
	@SuppressWarnings("unchecked")
	public synchronized <W, P extends AutoCloseable> Lease<P> acquire(String name, Spec spec, WeightsLoader<W> loader,
			PipelineFactory<W, P> factory, boolean concurrent) throws LLMConfigException {
		Pool<W, P> pool = (Pool<W, P>) pools.get(spec);
		if (pool == null) {
			final Weights loaded = loadWeights(spec.weightsKey(), loader);
			pool = new Pool<>(spec, name, loaded, factory, concurrent, parallelism());
			try {
				pool.idle.add(pool.build());
			} catch (RuntimeException | Error e) {
				if (loaded.pools == 0) {
					freeWeights(spec.weightsKey(), loaded);
				}
				throw new LLMConfigException("jinfer cannot start " + name + ": " + e.getMessage(), e);
			}
			loaded.pools++;
			pools.put(spec, pool);
		}
		pool.leases++;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + name + " leased, " + pool.leases + " lease(s), up to " + pool.width
					+ " requests at once");
		}
		return new Lease<>(this, pool);
	}

	private <W> Weights loadWeights(WeightsKey key, WeightsLoader<W> loader) throws LLMConfigException {
		Weights loaded = weights.get(key);
		if (loaded != null) {
			return loaded;
		}
		final long begin = System.currentTimeMillis();
		final Arena arena = Arena.ofShared();
		try {
			loaded = new Weights(arena, loader.load(key.model(), arena, key.companions()));
		} catch (IOException | RuntimeException | Error e) {
			try {
				arena.close();
			} catch (RuntimeException closing) {
				e.addSuppressed(closing);
			}
			throw new LLMConfigException("jinfer cannot load the model file " + key.model() + ": " + e.getMessage(),
					e);
		}
		weights.put(key, loaded);
		LOGGER.info("jinfer loaded " + key.model() + " as " + key.loader() + " (companions " + key.companions().keySet()
				+ ") in " + (System.currentTimeMillis() - begin) + "ms");
		return loaded;
	}

	private void freeWeights(WeightsKey key, Weights loaded) {
		weights.remove(key);
		try {
			loaded.arena.close();
			LOGGER.info("jinfer freed the weights of " + key.model());
		} catch (RuntimeException e) {
			LOGGER.error("jinfer cannot free the weights of " + key.model(), e);
		}
	}

	private synchronized void release(Pool<?, ?> pool) {
		if (pools.get(pool.spec) != pool) {
			return;
		}
		pool.leases--;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + pool.name + " released, " + pool.leases + " lease(s) left");
		}
		if (pool.leases > 0) {
			return;
		}
		pools.remove(pool.spec);
		synchronized (pool) {
			pool.closed = true;
		}
		// closing waits out the requests in flight: never on the releasing thread; the weights are
		// freed only after, freeing them under a running request could crash the VM
		Thread.ofVirtual().name("jinfer-close").start(() -> {
			pool.drainAndClose();
			synchronized (JinferPipelines.this) {
				pool.weights.pools--;
				if (pool.weights.pools == 0 && weights.get(pool.spec.weightsKey()) == pool.weights) {
					freeWeights(pool.spec.weightsKey(), pool.weights);
				}
			}
		});
	}

	/**
	 * Releases {@code lease} when {@code holder} becomes unreachable, for the holders nobody deletes
	 * (the per-request clones of a chat model). Cleaning the returned handle releases it at once.
	 */
	public Cleaner.Cleanable releaseWhenUnreachable(Object holder, Lease<?> lease) {
		return CLEANER.register(holder, lease::close);
	}

	/** The pools this node runs, for diagnostics. */
	public synchronized int runningPools() {
		return pools.size();
	}
}
