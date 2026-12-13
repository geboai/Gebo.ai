/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.github.client.graphql;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClientException;

import ai.gebo.github.client.invoker.ApiClient;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

/**
 * The parts of GitHub that its REST API (and so the generated client) does not
 * reach, read and written through its GraphQL API: the Discussions of a
 * repository, their comments and the replies to them.
 *
 * <p>
 * It runs on an {@link ApiClient} of the generated client whose base path is
 * the GraphQL endpoint ({@link #graphQlUrl(String)}) and which carries the same
 * credentials as the REST one, so it shares its HTTP stack and its
 * authentication.
 * </p>
 */
public class GitHubGraphQlClient {
	private static final Logger LOGGER = LoggerFactory.getLogger(GitHubGraphQlClient.class);
	/** The authentication the generated client registers: the Authorization header. */
	public static final String AUTHENTICATION_NAME = "key-in-header";
	/** The largest page GitHub's GraphQL connections give. */
	public static final int MAX_PAGE_SIZE = 100;
	private static final String GHES_REST_SUFFIX = "/api/v3";
	private static final ParameterizedTypeReference<Map<String, Object>> RESPONSE_TYPE = new ParameterizedTypeReference<Map<String, Object>>() {
	};

	static final String DISCUSSION_FIELDS = "id number title body url createdAt updatedAt locked closed isAnswered "
			+ "author { login } category { id name slug } answer { id }";
	static final String COMMENT_FIELDS = "id databaseId body url createdAt updatedAt isAnswer author { login }";
	static final String PAGE_INFO = "pageInfo { hasNextPage endCursor }";

	static final String DISCUSSIONS_QUERY = "query($owner: String!, $name: String!, $first: Int!, $after: String) {"
			+ " repository(owner: $owner, name: $name) {"
			+ " discussions(first: $first, after: $after, orderBy: {field: UPDATED_AT, direction: DESC}) {"
			+ " " + PAGE_INFO + " nodes { " + DISCUSSION_FIELDS + " } } } }";
	static final String DISCUSSION_QUERY = "query($owner: String!, $name: String!, $number: Int!) {"
			+ " repository(owner: $owner, name: $name) { discussion(number: $number) { " + DISCUSSION_FIELDS + " } } }";
	static final String COMMENTS_QUERY = "query($owner: String!, $name: String!, $number: Int!, $first: Int!, $after: String) {"
			+ " repository(owner: $owner, name: $name) { discussion(number: $number) {"
			+ " comments(first: $first, after: $after) { " + PAGE_INFO + " nodes { " + COMMENT_FIELDS
			+ " replies(first: " + MAX_PAGE_SIZE + ") { " + PAGE_INFO + " nodes { " + COMMENT_FIELDS + " } } } } } } }";
	static final String REPLIES_QUERY = "query($id: ID!, $first: Int!, $after: String) {"
			+ " node(id: $id) { ... on DiscussionComment {"
			+ " replies(first: $first, after: $after) { " + PAGE_INFO + " nodes { " + COMMENT_FIELDS + " } } } } }";
	static final String SEARCH_DISCUSSIONS_QUERY = "query($query: String!, $first: Int!, $after: String) {"
			+ " search(query: $query, type: DISCUSSION, first: $first, after: $after) {"
			+ " " + PAGE_INFO + " nodes { ... on Discussion { " + DISCUSSION_FIELDS
			+ " repository { name owner { login } } } } } }";
	static final String CATEGORIES_QUERY = "query($owner: String!, $name: String!) {"
			+ " repository(owner: $owner, name: $name) { id hasDiscussionsEnabled"
			+ " discussionCategories(first: " + MAX_PAGE_SIZE + ") { nodes { id name slug } } } }";
	static final String CREATE_DISCUSSION_MUTATION = "mutation($repositoryId: ID!, $categoryId: ID!, $title: String!, $body: String!) {"
			+ " createDiscussion(input: {repositoryId: $repositoryId, categoryId: $categoryId, title: $title, body: $body}) {"
			+ " discussion { " + DISCUSSION_FIELDS + " } } }";
	static final String UPDATE_DISCUSSION_MUTATION = "mutation($discussionId: ID!, $title: String, $body: String) {"
			+ " updateDiscussion(input: {discussionId: $discussionId, title: $title, body: $body}) {"
			+ " discussion { " + DISCUSSION_FIELDS + " } } }";
	static final String ADD_COMMENT_MUTATION = "mutation($discussionId: ID!, $body: String!, $replyToId: ID) {"
			+ " addDiscussionComment(input: {discussionId: $discussionId, body: $body, replyToId: $replyToId}) {"
			+ " comment { " + COMMENT_FIELDS + " } } }";

	private final ApiClient apiClient;
	private final JsonMapper mapper;

	/**
	 * @param apiClient a generated client whose base path is the GraphQL endpoint
	 *                  ({@link #graphQlUrl(String)}) and which has the credentials
	 */
	public GitHubGraphQlClient(ApiClient apiClient) {
		this(apiClient, JsonMapper.builder().build());
	}

	public GitHubGraphQlClient(ApiClient apiClient, JsonMapper mapper) {
		this.apiClient = apiClient;
		this.mapper = mapper;
	}

	/**
	 * The GraphQL endpoint of the server whose REST base path is given:
	 * {@code https://api.github.com/graphql} for github.com,
	 * {@code https://<host>/api/graphql} for GitHub Enterprise Server (REST under
	 * {@code https://<host>/api/v3}).
	 */
	public static String graphQlUrl(String restBasePath) {
		String base = restBasePath == null ? "" : restBasePath.trim();
		while (base.endsWith("/")) {
			base = base.substring(0, base.length() - 1);
		}
		if (base.endsWith(GHES_REST_SUFFIX)) {
			return base.substring(0, base.length() - GHES_REST_SUFFIX.length()) + "/api/graphql";
		}
		return base + "/graphql";
	}

	/** One page of the discussions of a repository, the last updated first. */
	public GitHubGraphQlPage<GitHubDiscussion> listDiscussions(String owner, String repository, int first,
			String after) throws RestClientException {
		Map<String, Object> variables = variables("owner", owner, "name", repository, "first", pageSize(first),
				"after", after);
		Map<String, Object> connection = path(execute(DISCUSSIONS_QUERY, variables), "repository", "discussions");
		return page(connection, GitHubDiscussion.class);
	}

	/** Every discussion of a repository, read page after page. */
	public List<GitHubDiscussion> listAllDiscussions(String owner, String repository) throws RestClientException {
		List<GitHubDiscussion> all = new ArrayList<>();
		String after = null;
		do {
			GitHubGraphQlPage<GitHubDiscussion> page = listDiscussions(owner, repository, MAX_PAGE_SIZE, after);
			all.addAll(page.nodes());
			after = page.hasNextPage() ? page.endCursor() : null;
		} while (after != null);
		return all;
	}

	/** A discussion by its number, null when the repository has none with it. */
	public GitHubDiscussion getDiscussion(String owner, String repository, int number) throws RestClientException {
		Map<String, Object> variables = variables("owner", owner, "name", repository, "number", number);
		Map<String, Object> discussion = path(execute(DISCUSSION_QUERY, variables), "repository", "discussion");
		return discussion == null ? null : mapper.convertValue(discussion, GitHubDiscussion.class);
	}

	/**
	 * One page of the comments of a discussion, each with the first
	 * {@value #MAX_PAGE_SIZE} replies to it (read the others with
	 * {@link #listReplies(String, int, String)}).
	 */
	public GitHubGraphQlPage<GitHubDiscussionComment> listComments(String owner, String repository, int number,
			int first, String after) throws RestClientException {
		Map<String, Object> variables = variables("owner", owner, "name", repository, "number", number, "first",
				pageSize(first), "after", after);
		Map<String, Object> connection = path(execute(COMMENTS_QUERY, variables), "repository", "discussion",
				"comments");
		return page(connection, GitHubDiscussionComment.class);
	}

	/** Every comment of a discussion, each with every reply to it. */
	public List<GitHubDiscussionComment> listAllComments(String owner, String repository, int number)
			throws RestClientException {
		List<GitHubDiscussionComment> all = new ArrayList<>();
		String after = null;
		do {
			GitHubGraphQlPage<GitHubDiscussionComment> page = listComments(owner, repository, number, MAX_PAGE_SIZE,
					after);
			for (GitHubDiscussionComment comment : page.nodes()) {
				all.add(withAllReplies(comment));
			}
			after = page.hasNextPage() ? page.endCursor() : null;
		} while (after != null);
		return all;
	}

	/** One page of the replies to a discussion comment, by the comment's node id. */
	public GitHubGraphQlPage<GitHubDiscussionComment> listReplies(String commentId, int first, String after)
			throws RestClientException {
		Map<String, Object> variables = variables("id", commentId, "first", pageSize(first), "after", after);
		Map<String, Object> connection = path(execute(REPLIES_QUERY, variables), "node", "replies");
		return page(connection, GitHubDiscussionComment.class);
	}

	/**
	 * One page of the discussions a GitHub search query finds (the query syntax of
	 * the discussions search: terms and qualifiers such as repo:, org:, user:,
	 * is:answered, category:), each naming its repository.
	 */
	public GitHubGraphQlPage<GitHubDiscussion> searchDiscussions(String query, int first, String after)
			throws RestClientException {
		Map<String, Object> variables = variables("query", query, "first", pageSize(first), "after", after);
		Map<String, Object> connection = path(execute(SEARCH_DISCUSSIONS_QUERY, variables), "search");
		GitHubGraphQlPage<GitHubDiscussion> page = page(connection, GitHubDiscussion.class);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub discussions search \"" + query + "\": " + page.nodes().size()
					+ " discussions in this page, more: " + page.hasNextPage());
		}
		return page;
	}

	/** The node id of a repository, whether it has discussions, and its discussion categories. */
	public GitHubDiscussionCategories getDiscussionCategories(String owner, String repository)
			throws RestClientException {
		Map<String, Object> variables = variables("owner", owner, "name", repository);
		Map<String, Object> found = path(execute(CATEGORIES_QUERY, variables), "repository");
		if (found == null) {
			return null;
		}
		Map<String, Object> categories = path(found, "discussionCategories");
		return new GitHubDiscussionCategories((String) found.get("id"),
				Boolean.TRUE.equals(found.get("hasDiscussionsEnabled")),
				categories == null ? List.of() : convertList(categories.get("nodes"), GitHubDiscussionCategory.class));
	}

	/** Opens a discussion in a category of a repository (both by node id). */
	public GitHubDiscussion createDiscussion(String repositoryId, String categoryId, String title, String body)
			throws RestClientException {
		Map<String, Object> variables = variables("repositoryId", repositoryId, "categoryId", categoryId, "title",
				title, "body", body);
		Map<String, Object> discussion = path(execute(CREATE_DISCUSSION_MUTATION, variables), "createDiscussion",
				"discussion");
		return mapper.convertValue(discussion, GitHubDiscussion.class);
	}

	/** Changes the title and/or the body of a discussion (null leaves it as it is). */
	public GitHubDiscussion updateDiscussion(String discussionId, String title, String body)
			throws RestClientException {
		Map<String, Object> variables = variables("discussionId", discussionId, "title", title, "body", body);
		Map<String, Object> discussion = path(execute(UPDATE_DISCUSSION_MUTATION, variables), "updateDiscussion",
				"discussion");
		return mapper.convertValue(discussion, GitHubDiscussion.class);
	}

	/** Comments a discussion, or replies to one of its comments when replyToId is given. */
	public GitHubDiscussionComment addComment(String discussionId, String body, String replyToId)
			throws RestClientException {
		Map<String, Object> variables = variables("discussionId", discussionId, "body", body, "replyToId",
				replyToId);
		Map<String, Object> comment = path(execute(ADD_COMMENT_MUTATION, variables), "addDiscussionComment",
				"comment");
		return mapper.convertValue(comment, GitHubDiscussionComment.class);
	}

	/**
	 * Runs a query or a mutation and gives its data; GitHub answers 200 with an
	 * "errors" list when it refuses one: that is a
	 * {@link GitHubGraphQlException}.
	 */
	public Map<String, Object> execute(String document, Map<String, Object> variables) throws RestClientException {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("query", document);
		request.put("variables", variables == null ? Map.of() : variables);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub GraphQL call to " + apiClient.getBasePath() + " with variables " + variables);
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("GitHub GraphQL document: " + document);
		}
		ResponseEntity<Map<String, Object>> response = apiClient.invokeAPI("", HttpMethod.POST,
				new LinkedMultiValueMap<>(), request, new HttpHeaders(), new LinkedMultiValueMap<>(),
				List.of(MediaType.APPLICATION_JSON), MediaType.APPLICATION_JSON, new String[] { AUTHENTICATION_NAME },
				RESPONSE_TYPE);
		Map<String, Object> body = response.getBody();
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("GitHub GraphQL response: " + body);
		}
		if (body == null) {
			throw new GitHubGraphQlException("GitHub GraphQL gave an empty answer", List.of());
		}
		Object errors = body.get("errors");
		if (errors instanceof List<?> list && !list.isEmpty()) {
			List<String> messages = new ArrayList<>();
			for (Object error : list) {
				messages.add(error instanceof Map<?, ?> m && m.get("message") != null ? m.get("message").toString()
						: String.valueOf(error));
			}
			LOGGER.error("GitHub GraphQL refused the call: " + messages);
			throw new GitHubGraphQlException("GitHub GraphQL refused the call: " + String.join("; ", messages),
					messages);
		}
		@SuppressWarnings("unchecked")
		Map<String, Object> data = (Map<String, Object>) body.get("data");
		return data == null ? Map.of() : data;
	}

	private GitHubDiscussionComment withAllReplies(GitHubDiscussionComment comment) {
		GitHubDiscussionReplies replies = comment.replies();
		if (replies == null || !replies.hasNextPage()) {
			return comment;
		}
		List<GitHubDiscussionComment> all = new ArrayList<>(replies.nodes());
		String after = replies.endCursor();
		while (after != null) {
			GitHubGraphQlPage<GitHubDiscussionComment> next = listReplies(comment.id(), MAX_PAGE_SIZE, after);
			all.addAll(next.nodes());
			after = next.hasNextPage() ? next.endCursor() : null;
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("GitHub discussion comment " + comment.id() + ": " + all.size() + " replies read");
		}
		return comment.withReplies(GitHubDiscussionReplies.complete(all));
	}

	private <T> GitHubGraphQlPage<T> page(Map<String, Object> connection, Class<T> type) {
		if (connection == null) {
			return new GitHubGraphQlPage<>(List.of(), false, null);
		}
		Map<String, Object> pageInfo = path(connection, "pageInfo");
		boolean hasNextPage = pageInfo != null && Boolean.TRUE.equals(pageInfo.get("hasNextPage"));
		String endCursor = pageInfo != null ? (String) pageInfo.get("endCursor") : null;
		return new GitHubGraphQlPage<>(convertList(connection.get("nodes"), type), hasNextPage, endCursor);
	}

	private <T> List<T> convertList(Object nodes, Class<T> type) {
		if (!(nodes instanceof List<?>)) {
			return List.of();
		}
		JavaType listType = mapper.getTypeFactory().constructCollectionType(List.class, type);
		return mapper.convertValue(nodes, listType);
	}

	@SuppressWarnings("unchecked")
	static Map<String, Object> path(Map<String, Object> data, String... names) {
		Object current = data;
		for (String name : names) {
			if (!(current instanceof Map<?, ?> map)) {
				return null;
			}
			current = map.get(name);
		}
		return current instanceof Map<?, ?> ? (Map<String, Object>) current : null;
	}

	private static Map<String, Object> variables(Object... namesAndValues) {
		Map<String, Object> variables = new LinkedHashMap<>();
		for (int i = 0; i + 1 < namesAndValues.length; i += 2) {
			variables.put((String) namesAndValues[i], namesAndValues[i + 1]);
		}
		return variables;
	}

	private static int pageSize(int first) {
		return Math.max(1, Math.min(first, MAX_PAGE_SIZE));
	}
}
