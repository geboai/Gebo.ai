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
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.qxotic.format.json.Json;
import com.qxotic.jinfer.hub.ModelRef;
import com.qxotic.jinfer.hub.ModelSource;
import com.qxotic.jinfer.hub.RemoteFile;

/**
 * Hugging Face as a jinfer {@link ModelSource} that authenticates with an access token Gebo.ai
 * holds as a secret. jinfer's own source reads its token only from the {@code HF_TOKEN} variable
 * of the process, so a token chosen in a model editor reaches the hub through this one: it lists a
 * repository ({@code /api/models/owner/repo/tree/<revision>/<folder>}) and downloads a file
 * ({@code /owner/repo/resolve/<revision>/<file>}) as jinfer's does. The token goes to the hub only:
 * the redirect of a download to the hub's storage is followed without it. A file is written next
 * to its destination and moved in place once its size and its sha256 (when the hub gives one) match.
 */
public class JinferHuggingFaceSource implements ModelSource {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferHuggingFaceSource.class);
	static final String HOST = "hf.co";
	private static final String DEFAULT_REVISION = "main";
	private static final int MAX_REDIRECTS = 10;

	private final String token;
	private final String base;
	private final HttpClient client;

	/** A source sending {@code token}; the endpoint is {@code HF_ENDPOINT} when set, as every Hugging Face client. */
	public JinferHuggingFaceSource(String token) {
		this(token, endpoint());
	}

	JinferHuggingFaceSource(String token, String base) {
		this.token = token != null && !token.isBlank() ? token.strip() : null;
		this.base = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
		this.client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(30))
				.followRedirects(HttpClient.Redirect.NEVER).proxy(ProxySelector.getDefault()).build();
	}

	private static String endpoint() {
		final String env = System.getenv("HF_ENDPOINT");
		return env != null && !env.isBlank() ? env.strip() : "https://huggingface.co";
	}

	@Override
	public boolean supports(ModelRef ref) {
		return HOST.equals(ref.host());
	}

	@Override
	public List<RemoteFile> list(ModelRef ref, String dir) throws IOException {
		final String url = base + "/api/models/" + ref.repoId() + "/tree/" + revision(ref)
				+ (dir == null || dir.isEmpty() ? "" : "/" + encoded(dir));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Listing " + url + (token != null ? " with a Hugging Face token" : ""));
		}
		final HttpResponse<String> response = send(url, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
		check(ref, response.statusCode(), url);
		final List<RemoteFile> files = new ArrayList<>();
		for (Object entry : Json.parseList(response.body())) {
			if (!(entry instanceof Map<?, ?> map) || !"file".equals(map.get("type"))) {
				continue;
			}
			final String sha256 = map.get("lfs") instanceof Map<?, ?> lfs && lfs.get("oid") instanceof String oid ? oid
					: null;
			final long size = map.get("size") instanceof Number n ? n.longValue() : -1;
			files.add(new RemoteFile(String.valueOf(map.get("path")), size, sha256));
		}
		return files;
	}

	/**
	 * Every file of a repository, its sub-folders included ({@code ?recursive=true}), page after page
	 * as the hub links them: the companion files of a model may sit in a folder of their own (the
	 * voices of a speech model).
	 */
	public List<RemoteFile> listTree(ModelRef ref) throws IOException {
		String url = base + "/api/models/" + ref.repoId() + "/tree/" + revision(ref) + "?recursive=true";
		final List<RemoteFile> files = new ArrayList<>();
		while (url != null) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Listing " + url + (token != null ? " with a Hugging Face token" : ""));
			}
			final HttpResponse<String> response = send(url, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
			check(ref, response.statusCode(), url);
			for (Object entry : Json.parseList(response.body())) {
				if (!(entry instanceof Map<?, ?> map) || !"file".equals(map.get("type"))) {
					continue;
				}
				final String sha256 = map.get("lfs") instanceof Map<?, ?> lfs && lfs.get("oid") instanceof String oid
						? oid
						: null;
				final long size = map.get("size") instanceof Number n ? n.longValue() : -1;
				files.add(new RemoteFile(String.valueOf(map.get("path")), size, sha256));
			}
			url = next(response.headers().firstValue("Link").orElse(null));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("The repository " + ref.repoId() + " holds " + files.size() + " files");
		}
		return files;
	}

	/** The {@code rel="next"} target of a Link header, or null. */
	static String next(String link) {
		if (link == null) {
			return null;
		}
		for (String part : link.split(",")) {
			final int open = part.indexOf('<');
			final int close = part.indexOf('>');
			if (open >= 0 && close > open && part.substring(close).replace(" ", "").contains("rel=\"next\"")) {
				return part.substring(open + 1, close).trim();
			}
		}
		return null;
	}

	@Override
	public void fetch(ModelRef ref, RemoteFile file, Path into) throws IOException {
		final String url = base + "/" + ref.repoId() + "/resolve/" + revision(ref) + "/" + encoded(file.path());
		LOGGER.info("Downloading " + url + " to " + into + (token != null ? " with a Hugging Face token" : ""));
		final HttpResponse<InputStream> response = send(url, HttpResponse.BodyHandlers.ofInputStream());
		if (response.statusCode() / 100 != 2) {
			response.body().close();
			check(ref, response.statusCode(), url);
		}
		Files.createDirectories(into.toAbsolutePath().getParent());
		final Path part = into.resolveSibling(into.getFileName() + ".gebo-part");
		final MessageDigest digest = sha256();
		long written = 0;
		try (InputStream in = response.body(); OutputStream out = Files.newOutputStream(part)) {
			final byte[] buffer = new byte[1 << 20];
			int read;
			while ((read = in.read(buffer)) >= 0) {
				out.write(buffer, 0, read);
				digest.update(buffer, 0, read);
				written += read;
			}
		} catch (IOException e) {
			Files.deleteIfExists(part);
			throw e;
		}
		if (file.sizeBytes() > 0 && written != file.sizeBytes()) {
			Files.deleteIfExists(part);
			throw new IOException(file.path() + ": " + written + " bytes downloaded, the hub lists " + file.sizeBytes());
		}
		if (file.sha256() != null && !file.sha256().isBlank()) {
			final String sha = HexFormat.of().formatHex(digest.digest());
			if (!sha.equalsIgnoreCase(file.sha256())) {
				Files.deleteIfExists(part);
				throw new IOException(file.path() + ": sha256 " + sha + " differs from the hub's " + file.sha256());
			}
		}
		try {
			Files.move(part, into, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			Files.move(part, into, StandardCopyOption.REPLACE_EXISTING);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Downloaded " + written + " bytes to " + into);
		}
	}

	/** A GET following the redirects itself: the token is sent to the hub's own host only. */
	private <T> HttpResponse<T> send(String url, HttpResponse.BodyHandler<T> handler) throws IOException {
		URI uri = URI.create(url);
		final String hubHost = uri.getHost();
		for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
			final HttpRequest.Builder request = HttpRequest.newBuilder(uri).GET().header("User-Agent", "gebo.ai-jinfer");
			if (token != null && hubHost.equalsIgnoreCase(uri.getHost())) {
				request.header("Authorization", "Bearer " + token);
			}
			final HttpResponse<T> response;
			try {
				response = client.send(request.build(), handler);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new IOException("Interrupted while asking " + uri, e);
			}
			final int status = response.statusCode();
			if (status / 100 != 3) {
				return response;
			}
			final String location = response.headers().firstValue("Location").orElse(null);
			if (response.body() instanceof InputStream stream) {
				stream.close();
			}
			if (location == null) {
				throw new IOException(uri + " answered " + status + " without a location");
			}
			uri = uri.resolve(location);
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("Redirected to " + uri);
			}
		}
		throw new IOException("Too many redirects from " + url);
	}

	/** Translates the answers a user can fix: a gated or private repository, one that is not there. */
	private void check(ModelRef ref, int status, String url) throws IOException {
		if (status / 100 == 2) {
			return;
		}
		if (status == 401 || status == 403) {
			throw new IllegalArgumentException(ref.repoId()
					+ " does not exist, or is gated or private: check the name, accept its licence at https://huggingface.co/"
					+ ref.repoId() + (token != null ? " and check the Hugging Face token chosen"
							: " and choose a Hugging Face token in the model editor"));
		}
		if (status == 404) {
			throw new IllegalArgumentException("Hugging Face has no " + ref.repoId() + " at revision " + revision(ref)
					+ " (" + url + ")");
		}
		if (status == 429) {
			throw new IOException("Hugging Face is limiting the requests of this node: try again later"
					+ (token == null ? ", or choose a Hugging Face token in the model editor" : ""));
		}
		throw new IOException(url + " answered " + status);
	}

	private static String revision(ModelRef ref) {
		return ref.revision() != null && !ref.revision().isBlank() ? ref.revision() : DEFAULT_REVISION;
	}

	/** A file path as a URL path: every byte but a letter, a digit, {@code -._~} and the slashes percent-encoded. */
	static String encoded(String path) {
		final StringBuilder out = new StringBuilder();
		for (byte b : path.getBytes(StandardCharsets.UTF_8)) {
			final int c = b & 0xff;
			if (c < 0x80 && (Character.isLetterOrDigit(c) || "-._~/".indexOf(c) >= 0)) {
				out.append((char) c);
			} else {
				out.append('%').append(Character.toUpperCase(Character.forDigit(c >> 4, 16)))
						.append(Character.toUpperCase(Character.forDigit(c & 15, 16)));
			}
		}
		return out.toString();
	}

	private static MessageDigest sha256() {
		try {
			return MessageDigest.getInstance("SHA-256");
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	@Override
	public String toString() {
		return "Hugging Face (" + base + (token != null ? ", with a token" : "") + ")";
	}
}
