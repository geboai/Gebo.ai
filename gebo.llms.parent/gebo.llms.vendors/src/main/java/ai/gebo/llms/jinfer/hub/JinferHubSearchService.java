/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub;

import java.io.IOException;
import java.net.ProxySelector;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.qxotic.format.json.Json;
import com.qxotic.jinfer.hub.ModelRef;

import ai.gebo.llms.jinfer.config.JinferCatalog;
import ai.gebo.llms.jinfer.config.JinferProperties;
import ai.gebo.llms.jinfer.hub.model.JinferHubModel;
import ai.gebo.llms.jinfer.hub.model.JinferHubSearchPage;
import ai.gebo.llms.jinfer.model.JinferModelKind;

/**
 * Searches Hugging Face for the repositories of GGUF files jinfer can run as a kind, for the model
 * editors to offer them instead of a repository name typed by heart.
 * <p>
 * Hugging Face has no search by GGUF architecture, so every kind is several searches of the GGUF
 * repositories, each sorted by downloads: one per task tag of the kind (a tag finds the
 * repositories naming the task as their pipeline and those naming it among their tags only), and
 * one per architecture a jinfer port loads as the kind, for the repositories naming no task at all.
 * A repository is kept when the architecture of its GGUF header is one of the kind's, and it
 * declares a task of the kind (or none: it is then marked as not declaring the kind); one
 * declaring another task is left out. The searches are merged by downloads, the most downloaded
 * first, and served by pages of {@value #PAGE_SIZE}. Hugging Face has no decision task: the
 * decision kind is not searched.
 * <p>
 * A search (kind, filter text, token) is kept for an hour with its position in every Hugging Face
 * search, so the next page reads only what it needs and reopening an editor asks Hugging Face
 * nothing. The token, the editor's or else the node's ({@code HF_TOKEN}), goes to Hugging Face
 * only: it shows the private repositories of its owner too.
 */
@Service
public class JinferHubSearchService {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferHubSearchService.class);
	/** the repositories of one page (a user decision, 2026-12-03) */
	public static final int PAGE_SIZE = 30;
	/** how long a search is kept (a user decision, 2026-12-03) */
	static final Duration CACHE_TIME = Duration.ofHours(1);
	/** the repositories read from Hugging Face in one call of one search */
	static final int FETCH_SIZE = 50;
	private static final String EXPAND = "&expand%5B%5D=gguf&expand%5B%5D=downloads&expand%5B%5D=likes"
			+ "&expand%5B%5D=lastModified&expand%5B%5D=gated&expand%5B%5D=private&expand%5B%5D=pipeline_tag"
			+ "&expand%5B%5D=tags";
	private static final Pattern NEXT = Pattern.compile("<([^>]+)>\\s*;\\s*rel=\"?next\"?");

	/** The Hugging Face tasks of each kind; the decision kind has none. */
	static final Map<JinferModelKind, List<String>> TASKS = new EnumMap<>(Map.of(
			JinferModelKind.CHAT, List.of("text-generation", "image-text-to-text"),
			JinferModelKind.EMBEDDING, List.of("feature-extraction", "sentence-similarity"),
			JinferModelKind.RANKER, List.of("text-ranking"),
			JinferModelKind.DECISION, List.of(),
			JinferModelKind.TEXT_TO_SPEECH, List.of("text-to-speech"),
			JinferModelKind.TRANSCRIPT, List.of("automatic-speech-recognition")));
	private static final Set<String> ALL_TASKS = TASKS.values().stream().flatMap(Collection::stream)
			.collect(Collectors.toUnmodifiableSet());

	/** One answer of Hugging Face: its status, its body and the link of the next page. */
	record Answer(int status, String body, String next) {
	}

	/** Asks Hugging Face a URL, with the token when there is one. */
	@FunctionalInterface
	interface Hub {
		Answer get(String url, String token) throws IOException;
	}

	/** A failure a user can read, shown in place of the results. */
	static class SearchFailure extends IOException {
		private static final long serialVersionUID = 1L;

		SearchFailure(String message) {
			super(message);
		}
	}

	/** One Hugging Face search: where it continues, and what it read and was not merged yet. */
	private static final class Cursor {
		final String query;
		String next;
		final Deque<JinferHubModel> buffer = new ArrayDeque<>();

		Cursor(String query, String first) {
			this.query = query;
			this.next = first;
		}

		boolean exhausted() {
			return buffer.isEmpty() && next == null;
		}
	}

	/** A search of a kind, kept between its pages. */
	private static final class Search {
		final JinferModelKind kind;
		final String token;
		final Instant created;
		final List<Cursor> cursors = new ArrayList<>();
		final List<JinferHubModel> merged = new ArrayList<>();
		final Set<String> seen = new HashSet<>();

		Search(JinferModelKind kind, String token, Instant created) {
			this.kind = kind;
			this.token = token;
			this.created = created;
		}
	}

	private final JinferModelClassifier classifier;
	private final JinferProperties properties;
	private final JinferCatalog catalog;
	private final Hub hub;
	private final String base;
	private final Clock clock;
	/** the node-wide token ({@code HF_TOKEN}), used when the editor chose none, as jinfer's own downloads do */
	private final Supplier<String> nodeToken;
	private final Map<String, Search> searches = new ConcurrentHashMap<>();

	@Autowired
	public JinferHubSearchService(JinferModelClassifier classifier, JinferProperties properties, JinferCatalog catalog) {
		this(classifier, properties, catalog, httpHub(), endpoint(), Clock.systemUTC(), () -> System.getenv("HF_TOKEN"));
	}

	JinferHubSearchService(JinferModelClassifier classifier, JinferProperties properties, JinferCatalog catalog, Hub hub,
			String base, Clock clock, Supplier<String> nodeToken) {
		this.classifier = classifier;
		this.properties = properties;
		this.catalog = catalog;
		this.hub = hub;
		this.base = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
		this.clock = clock;
		this.nodeToken = nodeToken;
	}

	private static String endpoint() {
		final String env = System.getenv("HF_ENDPOINT");
		return env != null && !env.isBlank() ? env.strip() : "https://huggingface.co";
	}

	private String nodeToken() {
		final String token = nodeToken.get();
		return token != null && !token.isBlank() ? token.strip() : null;
	}

	/** Whether Hugging Face has a task for the kind, so that it is searched. */
	public static boolean searchable(JinferModelKind kind) {
		return kind != null && !TASKS.getOrDefault(kind, List.of()).isEmpty();
	}

	/**
	 * One page of the repositories jinfer can run as {@code kind} whose name holds {@code filter}
	 * (every one without a filter), the most downloaded first. Never fails: a node that cannot ask
	 * Hugging Face answers an empty page saying why.
	 */
	public JinferHubSearchPage search(JinferModelKind kind, String filter, int page, String editorToken) {
		final String token = editorToken != null && !editorToken.isBlank() ? editorToken.strip() : nodeToken();
		final String text = filter != null && !filter.isBlank() ? filter.strip() : null;
		final int index = Math.max(0, page);
		final JinferHubSearchPage answer = new JinferHubSearchPage();
		answer.setKind(kind);
		answer.setFilter(text);
		answer.setPage(index);
		answer.setPageSize(PAGE_SIZE);
		if (!searchable(kind)) {
			answer.setSearchable(false);
			answer.setNote("Hugging Face has no task for " + kind + " models: choose a model of the catalog, or type an exact repository");
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer " + kind + " models are not searched on Hugging Face");
			}
			return answer;
		}
		if (properties.isOffline()) {
			answer.setReachable(false);
			answer.setNote("This node runs jinfer offline: Hugging Face is not searched");
			return answer;
		}
		purge();
		final String key = kind + "\n" + (text != null ? text.toLowerCase(Locale.ROOT) : "") + "\n" + digest(token);
		final Search search = searches.computeIfAbsent(key, k -> start(kind, text, token));
		synchronized (search) {
			final int wanted = (index + 1) * PAGE_SIZE;
			try {
				fill(search, wanted + 1);
			} catch (IOException e) {
				searches.remove(key, search);
				LOGGER.warn("Cannot search Hugging Face for jinfer " + kind + " models"
						+ (text != null ? " named '" + text + "'" : "") + ": " + e.getMessage());
				answer.setReachable(false);
				answer.setNote(e instanceof SearchFailure ? e.getMessage()
						: "Hugging Face cannot be reached from this node (" + e.getMessage() + ")");
				return answer;
			}
			final int from = Math.min(index * PAGE_SIZE, search.merged.size());
			final int to = Math.min(wanted, search.merged.size());
			answer.setModels(new ArrayList<>(search.merged.subList(from, to)));
			answer.setMore(search.merged.size() > wanted);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + kind + " Hugging Face search" + (text != null ? " '" + text + "'" : "") + " page "
					+ index + ": " + answer.getModels().size() + " repositories" + (answer.isMore() ? ", more follow" : ""));
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("jinfer " + kind + " page " + index + ": " + answer.getModels());
		}
		return answer;
	}

	/** A new search: one Hugging Face search per task tag of the kind, and one per architecture. */
	private Search start(JinferModelKind kind, String text, String token) {
		final Search search = new Search(kind, token, clock.instant());
		final Set<String> tags = new LinkedHashSet<>(TASKS.get(kind));
		tags.addAll(classifier.architecturesOf(kind));
		for (String tag : tags) {
			final String url = base + "/api/models?filter=gguf&filter=" + encode(tag) + "&sort=downloads&direction=-1&limit="
					+ FETCH_SIZE + EXPAND + (text != null ? "&search=" + encode(text) : "");
			search.cursors.add(new Cursor(tag, url));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("New jinfer " + kind + " Hugging Face search" + (text != null ? " '" + text + "'" : "")
					+ (token != null ? " with a token" : "") + " over the tags " + tags);
		}
		return search;
	}

	/**
	 * Merges the searches until {@code count} repositories are merged or every search is read: the
	 * repository merged next is the most downloaded of the heads, so every search not read to its
	 * end must have one, and those that have none are read further, together.
	 */
	private void fill(Search search, int count) throws IOException {
		while (search.merged.size() < count) {
			final List<Cursor> empty = search.cursors.stream().filter(c -> c.buffer.isEmpty() && c.next != null).toList();
			if (!empty.isEmpty()) {
				read(search, empty);
				continue;
			}
			Cursor best = null;
			for (Cursor cursor : search.cursors) {
				if (!cursor.buffer.isEmpty() && (best == null
						|| downloads(cursor.buffer.peekFirst()) > downloads(best.buffer.peekFirst()))) {
					best = cursor;
				}
			}
			if (best == null) {
				return;
			}
			final JinferHubModel model = best.buffer.pollFirst();
			if (search.seen.add(model.getRepository())) {
				search.merged.add(model);
			}
		}
	}

	/** Whether a URL is on the hub's own host: the only one the token is sent to. */
	private boolean sameHost(String url) {
		final String host = URI.create(url).getHost();
		return host != null && host.equalsIgnoreCase(URI.create(base).getHost());
	}

	private static long downloads(JinferHubModel model) {
		return model.getDownloads() != null ? model.getDownloads() : 0;
	}

	/** Reads the next Hugging Face page of each search, all at once. */
	private void read(Search search, List<Cursor> cursors) throws IOException {
		final Set<String> catalogRepositories = catalogRepositories();
		final Set<String> architectures = classifier.architecturesOf(search.kind);
		try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
			final List<Future<Answer>> answers = new ArrayList<>();
			for (Cursor cursor : cursors) {
				final String url = cursor.next;
				answers.add(executor.submit(() -> hub.get(url, sameHost(url) ? search.token : null)));
			}
			for (int i = 0; i < cursors.size(); i++) {
				final Cursor cursor = cursors.get(i);
				final Answer answer;
				try {
					answer = answers.get(i).get();
				} catch (ExecutionException e) {
					throw e.getCause() instanceof IOException io ? io : new IOException(e.getCause());
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IOException("Interrupted while searching Hugging Face", e);
				}
				check(answer, search.token);
				int kept = 0, read = 0;
				for (Object entry : Json.parseList(answer.body())) {
					read++;
					if (entry instanceof Map<?, ?> map) {
						final JinferHubModel model = model(map, search.kind, architectures, catalogRepositories);
						if (model != null) {
							cursor.buffer.addLast(model);
							kept++;
						}
					}
				}
				cursor.next = answer.next() != null ? URI.create(base + "/").resolve(answer.next()).toString() : null;
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("Hugging Face tag " + cursor.query + ": " + read + " repositories read, " + kept
							+ " jinfer runs as " + search.kind + (cursor.next == null ? ", the last page" : ""));
				}
			}
		}
	}

	/** Translates the answers a user can act on. */
	private static void check(Answer answer, String token) throws IOException {
		final int status = answer.status();
		if (status / 100 == 2) {
			return;
		}
		if ((status == 401 || status == 403) && token != null) {
			throw new SearchFailure("Hugging Face refused the token chosen in the model editor");
		}
		if (status == 429) {
			throw new SearchFailure("Hugging Face is limiting the requests of this node: try again later"
					+ (token == null ? ", or choose a Hugging Face token in the model editor" : ""));
		}
		throw new SearchFailure("Hugging Face answered the search with the status " + status);
	}

	/**
	 * A repository of the answer, when jinfer runs it as the kind: its GGUF architecture is one of
	 * the kind's, and it declares a task of the kind, or none at all.
	 */
	static JinferHubModel model(Map<?, ?> map, JinferModelKind kind, Set<String> architectures,
			Set<String> catalogRepositories) {
		final Map<?, ?> gguf = map.get("gguf") instanceof Map<?, ?> g ? g : Map.of();
		final String architecture = gguf.get("architecture") instanceof String a ? a : null;
		final String repository = map.get("id") instanceof String id ? id : null;
		if (repository == null || architecture == null || !architectures.contains(architecture)) {
			return null;
		}
		final List<String> tasks = TASKS.get(kind);
		final String pipeline = map.get("pipeline_tag") instanceof String p ? p : null;
		final List<String> tags = map.get("tags") instanceof List<?> list
				? list.stream().filter(String.class::isInstance).map(String.class::cast).toList()
				: List.of();
		String task = null;
		if (pipeline != null && tasks.contains(pipeline)) {
			task = pipeline;
		} else if (pipeline == null) {
			task = tags.stream().filter(tasks::contains).findFirst().orElse(null);
		}
		if (task == null && (pipeline != null || tags.stream().anyMatch(ALL_TASKS::contains))) {
			// it declares a task of another kind
			return null;
		}
		final JinferHubModel model = new JinferHubModel();
		model.setRepository(repository);
		model.setArchitecture(architecture);
		model.setTask(task);
		model.setKindDeclared(task != null);
		model.setParameters(number(gguf.get("total")));
		model.setContextLength(number(gguf.get("context_length")));
		model.setDownloads(number(map.get("downloads")));
		model.setLikes(number(map.get("likes")));
		model.setLastModified(map.get("lastModified") instanceof String s ? s : null);
		model.setGated(map.get("gated") instanceof String || Boolean.TRUE.equals(map.get("gated")));
		model.setPrivateRepository(Boolean.TRUE.equals(map.get("private")));
		model.setLicense(tags.stream().filter(t -> t.startsWith("license:")).map(t -> t.substring(8)).findFirst()
				.orElse(null));
		model.setInCatalog(catalogRepositories.contains(repository.toLowerCase(Locale.ROOT)));
		return model;
	}

	private static Long number(Object value) {
		return value instanceof Number n ? n.longValue() : null;
	}

	/** The Hugging Face repositories of the catalog's models, in lower case. */
	private Set<String> catalogRepositories() {
		final Set<String> repositories = new HashSet<>();
		for (JinferCatalog.JinferCatalogEntry entry : catalog.getModels()) {
			try {
				final ModelRef ref = ModelRef.parse(entry.getRef());
				if (JinferHuggingFaceSource.HOST.equals(ref.host())) {
					repositories.add(ref.repoId().toLowerCase(Locale.ROOT));
				}
			} catch (RuntimeException e) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("The catalog reference " + entry.getRef() + " names no repository: " + e.getMessage());
				}
			}
		}
		return repositories;
	}

	/** Forgets the searches older than {@link #CACHE_TIME}. */
	private void purge() {
		final Instant oldest = clock.instant().minus(CACHE_TIME);
		searches.entrySet().removeIf(e -> {
			final boolean old = e.getValue().created.isBefore(oldest);
			if (old && LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer " + e.getValue().kind + " Hugging Face search expired");
			}
			return old;
		});
	}

	private static String encode(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8);
	}

	/** The cache key part of a token: its digest, never the token itself. */
	private static String digest(String token) {
		if (token == null || token.isBlank()) {
			return "";
		}
		try {
			return HexFormat.of()
					.formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	/** Hugging Face over HTTP: no redirect is followed, so the token reaches the hub's host only. */
	private static Hub httpHub() {
		final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20))
				.followRedirects(HttpClient.Redirect.NEVER).proxy(ProxySelector.getDefault()).build();
		return (url, token) -> {
			final HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url)).GET()
					.timeout(Duration.ofSeconds(60)).header("User-Agent", "gebo.ai-jinfer")
					.header("Accept", "application/json");
			if (token != null && !token.isBlank()) {
				request.header("Authorization", "Bearer " + token.strip());
			}
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Searching " + url + (token != null ? " with a Hugging Face token" : ""));
			}
			final HttpResponse<String> response;
			try {
				response = client.send(request.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new IOException("Interrupted while searching Hugging Face", e);
			}
			String next = null;
			for (String link : response.headers().allValues("Link")) {
				final Matcher matcher = NEXT.matcher(link);
				if (matcher.find()) {
					next = matcher.group(1);
				}
			}
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("Hugging Face answered " + response.statusCode() + ": " + response.body());
			}
			return new Answer(response.statusCode(), response.body(), next);
		};
	}
}
