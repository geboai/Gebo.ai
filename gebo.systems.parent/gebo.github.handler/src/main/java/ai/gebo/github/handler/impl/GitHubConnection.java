/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.eclipse.jgit.transport.CredentialsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import ai.gebo.git.support.GitRepositorySync;
import ai.gebo.github.client.api.ActionsApi;
import ai.gebo.github.client.api.AppsApi;
import ai.gebo.github.client.api.IssuesApi;
import ai.gebo.github.client.api.OrgsApi;
import ai.gebo.github.client.api.ProjectsApi;
import ai.gebo.github.client.api.PullsApi;
import ai.gebo.github.client.api.ReposApi;
import ai.gebo.github.client.api.UsersApi;
import ai.gebo.github.client.graphql.GitHubGraphQlClient;
import ai.gebo.github.client.invoker.ApiClient;
import ai.gebo.github.client.model.ContentTree;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * An authenticated access to one GitHub server (github.com or an Enterprise
 * Server): the generated REST client, the GraphQL client, the downloads (raw
 * files, release assets, job logs) and the credentials of the git transport.
 * The token never leaves the configured server: a download GitHub redirects
 * to another host (its storage) follows the redirect without it.
 */
public class GitHubConnection {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitHubConnection.class);
	/** The REST API base of github.com. */
	public static final String GITHUB_COM_API = "https://api.github.com";
	static final MediaType OBJECT = MediaType.parseMediaType("application/vnd.github.object");
	static final String RAW = "application/vnd.github.raw";
	static final String OCTET_STREAM = "application/octet-stream";
	private static final JsonMapper MAPPER = JsonMapper.builder()
			.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
	private final ApiClient apiClient;
	private final GitHubGraphQlClient graphQl;
	private final RestClient downloads;
	private final String baseUri;
	private final String accessToken;
	private final boolean installation;

	/** A connection with a user's token. */
	public GitHubConnection(ApiClient apiClient, GitHubGraphQlClient graphQl, RestClient downloads, String baseUri,
			String accessToken) {
		this(apiClient, graphQl, downloads, baseUri, accessToken, false);
	}

	/**
	 * @param installation whether the token is a GitHub App installation token,
	 *                     which reads no authenticated user
	 */
	public GitHubConnection(ApiClient apiClient, GitHubGraphQlClient graphQl, RestClient downloads, String baseUri,
			String accessToken, boolean installation) {
		this.apiClient = apiClient;
		this.graphQl = graphQl;
		this.downloads = downloads;
		this.baseUri = baseUri;
		this.accessToken = accessToken;
		this.installation = installation;
	}

	/** Whether there is no token: public access, the public contents only. */
	public boolean isAnonymous() {
		return accessToken == null;
	}

	/** Whether the token is a GitHub App installation token rather than a user's. */
	public boolean isInstallation() {
		return installation;
	}

	/** The REST API base: https://api.github.com, or https://&lt;host&gt;/api/v3. */
	public String getBaseUri() {
		return baseUri;
	}

	/** The web site the API serves: https://github.com, or https://&lt;host&gt;. */
	public String getWebBaseUri() {
		return webBaseUri(baseUri);
	}

	static String webBaseUri(String apiBaseUri) {
		if (apiBaseUri.equalsIgnoreCase(GITHUB_COM_API)) {
			return "https://github.com";
		}
		if (apiBaseUri.endsWith("/api/v3")) {
			return apiBaseUri.substring(0, apiBaseUri.length() - "/api/v3".length());
		}
		return apiBaseUri;
	}

	public ReposApi repos() {
		return new ReposApi(apiClient);
	}

	public IssuesApi issues() {
		return new IssuesApi(apiClient);
	}

	public PullsApi pulls() {
		return new PullsApi(apiClient);
	}

	public ActionsApi actions() {
		return new ActionsApi(apiClient);
	}

	public ProjectsApi projects() {
		return new ProjectsApi(apiClient);
	}

	public UsersApi users() {
		return new UsersApi(apiClient);
	}

	public OrgsApi orgs() {
		return new OrgsApi(apiClient);
	}

	public AppsApi apps() {
		return new AppsApi(apiClient);
	}

	public GitHubGraphQlClient graphQl() {
		return graphQl;
	}

	/** The credentials of the git transport (HTTPS clone and fetch). */
	public CredentialsProvider gitCredentials() {
		return accessToken != null ? GitRepositorySync.tokenCredentials(accessToken) : null;
	}

	/**
	 * A path of the REST API with its segments encoded: {@code ("repos", owner,
	 * repo)}, for the downloads, whose URI is made from it as it is.
	 */
	static String path(String... segments) {
		StringBuilder path = new StringBuilder();
		for (String segment : segments) {
			path.append('/').append(URLEncoder.encode(segment, StandardCharsets.UTF_8).replace("+", "%20"));
		}
		return path.toString();
	}

	/** A file path of a repository, its slashes kept. */
	static String filePath(String path) {
		StringBuilder encoded = new StringBuilder();
		for (String segment : path.split("/")) {
			if (!segment.isEmpty()) {
				encoded.append('/').append(URLEncoder.encode(segment, StandardCharsets.UTF_8).replace("+", "%20"));
			}
		}
		return encoded.toString();
	}

	/**
	 * A path of the REST API given to the generated client, which encodes it
	 * once when it builds the request: its segments are left as they are (an
	 * encoded one would be encoded twice, a space becoming %2520), its slashes
	 * kept.
	 */
	static String clientPath(String... segments) {
		StringBuilder path = new StringBuilder();
		for (String segment : segments) {
			for (String part : segment.split("/")) {
				if (!part.isEmpty()) {
					path.append('/').append(part);
				}
			}
		}
		return path.toString();
	}

	/**
	 * A directory or a file of a repository as an object (a directory with its
	 * entries): the generated call asks for application/json, where GitHub
	 * answers a directory with an array.
	 */
	public ContentTree contentObject(String owner, String repository, String path, String ref) {
		String localPath = clientPath("repos", owner, repository, "contents", path != null ? path : "");
		LinkedMultiValueMap<String, String> query = new LinkedMultiValueMap<String, String>();
		if (ref != null) {
			query.add("ref", ref);
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Reading the GitHub contents {} at {}", localPath, ref);
		}
		String json = apiClient.invokeAPI(localPath, HttpMethod.GET, query, null, new HttpHeaders(),
				new LinkedMultiValueMap<String, Object>(), List.of(OBJECT), null, new String[] { "key-in-header" },
				new ParameterizedTypeReference<String>() {
				}).getBody();
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("GitHub contents {}: {}", localPath, json);
		}
		return MAPPER.readValue(json, ContentTree.class);
	}

	/** The raw bytes of a file of a repository at a branch, tag or commit. */
	public InputStream rawFile(String owner, String repository, String path, String ref) throws IOException {
		String localPath = path("repos", owner, repository, "contents") + filePath(path)
				+ (ref != null ? "?ref=" + URLEncoder.encode(ref, StandardCharsets.UTF_8) : "");
		return download(localPath, RAW);
	}

	/** A release asset's bytes. */
	public InputStream releaseAsset(String owner, String repository, Long assetId) throws IOException {
		return download(path("repos", owner, repository, "releases", "assets", String.valueOf(assetId)), OCTET_STREAM);
	}

	/** A job's log, plain text. */
	public InputStream jobLog(String owner, String repository, Long jobId) throws IOException {
		if (isAnonymous()) {
			throw new GitHubDownloadException(401,
					"Job logs cannot be read with public access: GitHub gives them only with a token");
		}
		return download(path("repos", owner, repository, "actions", "jobs", String.valueOf(jobId), "logs"),
				"text/plain, */*");
	}

	/**
	 * Downloads a path of the REST API, following one redirect: to the same
	 * host with the token, to another host (GitHub's storage, which signs the
	 * URL itself) without it. The response stays open until the stream is
	 * closed.
	 */
	InputStream download(String localPath, String accept) throws IOException {
		URI uri = URI.create(baseUri + localPath);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Downloading {} from GitHub", uri);
		}
		try {
			return exchange(uri, accept);
		} catch (ResourceAccessException e) {
			// the client wraps what the exchange throws: GitHub's refusal is the cause
			if (e.getCause() instanceof GitHubDownloadException refused) {
				throw refused;
			}
			throw e;
		}
	}

	private InputStream exchange(URI uri, String accept) {
		RestClient.RequestHeadersSpec<?> first = downloads.get().uri(uri).header(HttpHeaders.ACCEPT, accept);
		if (accessToken != null) {
			first = first.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);
		}
		return first.exchange((request, response) -> {
					if (response.getStatusCode().is3xxRedirection()) {
						URI location = response.getHeaders().getLocation();
						response.close();
						if (location == null) {
							throw new GitHubDownloadException(502, "GitHub redirected " + uri + " nowhere");
						}
						URI target = uri.resolve(location);
						boolean sameHost = target.getHost() != null && target.getHost().equalsIgnoreCase(uri.getHost());
						if (LOGGER.isDebugEnabled()) {
							LOGGER.debug("GitHub redirected the download to {}{}", target.getHost(),
									sameHost ? "" : ", followed without the token");
						}
						RestClient.RequestHeadersSpec<?> redirected = downloads.get().uri(target)
								.header(HttpHeaders.ACCEPT, accept);
						if (sameHost && accessToken != null) {
							redirected = redirected.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken);
						}
						return redirected.exchange((r2, response2) -> body(target, response2), false);
					}
					return body(uri, response);
				}, false);
	}

	private static InputStream body(URI uri, ClientHttpResponse response) throws IOException {
		if (response.getStatusCode().isError() || response.getStatusCode().is3xxRedirection()) {
			int status = response.getStatusCode().value();
			response.close();
			throw new GitHubDownloadException(status, "GitHub answered " + status + " downloading " + uri.getPath());
		}
		InputStream body = response.getBody();
		return new FilterInputStream(body) {
			@Override
			public void close() throws IOException {
				try {
					super.close();
				} finally {
					response.close();
				}
			}
		};
	}
}
