/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.searchservices.client;

import java.io.IOException;
import java.net.URI;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.architecture.documents.access.DocumentContentStreamerException;
import ai.gebo.architecture.documents.access.IGDocumentContentStreamer;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.architecture.search.controller.AggregateRequestBody;
import ai.gebo.architecture.search.model.BaseSearchResultsExtractionDataType;
import ai.gebo.architecture.search.model.CatalogueSample;
import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchResultAnalisysOutcome;
import ai.gebo.architecture.search.model.SearchServiceException;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.search.service.ISearchService;
import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.searchservices.client.config.GeboSearchServicesClientsProperties.Endpoint;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.model.base.TypedInputStream;
import reactor.core.publisher.Mono;

/**
 * Topology-aware REST client base for a per-connector {@link ISearchService}
 * hosted on its own content microservice (jira/confluence/sharepoint/googledrive/redmine/github...).
 * Mirrors the secrets/ACL cluster-client pattern: the target base url is resolved
 * per call from {@link GeboMicroserviceUrlResolver} (so it follows the
 * deployment's load-balancer/gateway/direct strategy), the caller's bearer token
 * is forwarded on the calling thread, and every method presents the same
 * synchronous {@code ISearchService} contract consumers already depend on.
 *
 * <p>
 * Static identity/metadata (id, description, productId, messagingModuleId, prompt
 * codes) is served <b>locally</b> from configuration — never remoted — so the
 * repository indexing that runs at startup ({@code getCodeValue -> getId}) works
 * even while the connector microservice is down. Two other methods are also local:
 * {@link #getCustomResultsAggregationDataType()} returns the connector's shared
 * extraction {@code Class}, and {@link #loadSearchResult(SearchResult)} streams
 * through the chunker's cache ({@link IGDocumentContentStreamer}) rather than a
 * dedicated search endpoint. Everything else is a remote call.
 * </p>
 *
 * <p>
 * A search given its call parameters sends them to the connector microservice, which
 * applies them in the connector's own client software (the retries only when this
 * client says the connector applies them, otherwise the caller tries the whole call
 * again), and waits for the answer at most the connect and the read timeouts for each
 * attempt the microservice makes.
 * </p>
 *
 * @param <C> the connector's extraction data type
 */
public abstract class AbstractSearchServiceRestClient<C extends BaseSearchResultsExtractionDataType>
		implements ISearchService<C> {

	private static final Logger LOGGER = LoggerFactory.getLogger(AbstractSearchServiceRestClient.class);

	protected static final ParameterizedTypeReference<List<SearchResult>> SEARCH_RESULT_LIST = new ParameterizedTypeReference<List<SearchResult>>() {
	};
	protected static final ParameterizedTypeReference<List<SearchableSystemMetaData>> SYSTEM_LIST = new ParameterizedTypeReference<List<SearchableSystemMetaData>>() {
	};
	protected static final ParameterizedTypeReference<List<CatalogueSample>> CATALOGUE_LIST = new ParameterizedTypeReference<List<CatalogueSample>>() {
	};

	protected final WebClient webClient;
	protected final GeboMicroserviceUrlResolver urlResolver;
	protected final IGeboCallerTokenPropagator tokenPropagator;
	protected final IGDocumentContentStreamer documentContentStreamer;
	protected final Endpoint endpoint;
	protected final String microserviceId;
	protected final String basePath;
	protected final Class<C> extractionType;

	protected AbstractSearchServiceRestClient(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			IGeboCallerTokenPropagator tokenPropagator, IGDocumentContentStreamer documentContentStreamer,
			Endpoint endpoint, Class<C> extractionType) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.tokenPropagator = tokenPropagator;
		this.documentContentStreamer = documentContentStreamer;
		this.endpoint = endpoint;
		this.microserviceId = endpoint.getMicroserviceId();
		this.basePath = trimSlashes(endpoint.getBasePath());
		this.extractionType = extractionType;
	}

	// ---- locally answered ---------------------------------------------------

	@Override
	public Class<C> getCustomResultsAggregationDataType() throws SearchServiceException {
		return extractionType;
	}

	@Override
	public TypedInputStream loadSearchResult(SearchResult result) throws IOException, SearchServiceException {
		try {
			return documentContentStreamer.streamContent(StreamingPurpose.INGESTING, result);
		} catch (DocumentContentStreamerException e) {
			throw new SearchServiceException("Failed to stream search result via the documents cache", e);
		}
	}

	// ---- static metadata (local, from config) -------------------------------

	@Override
	public String getId() {
		return endpoint.getId();
	}

	@Override
	public String getDescription() {
		return endpoint.getDescription();
	}

	@Override
	public String getProductId() {
		return endpoint.getProductId();
	}

	@Override
	public String getMessagingModuleId() {
		return endpoint.getMessagingModuleId();
	}

	@Override
	public String getQueriesGenerationPromptUseCode() {
		return endpoint.getQueriesGenerationPromptUseCode();
	}

	// ---- isEnabled: false when the connector microservice is absent ---------

	/**
	 * {@inheritDoc}
	 *
	 * <p>
	 * Returns {@code false} when the connector's controller microservice is not part
	 * of, or not running in, this installation — its id resolves to no topology
	 * member and no {@code direct} entry, or the remote is unreachable. Otherwise it
	 * calls the controller's real {@code isEnabled}. This lets brain's deep-search
	 * discovery skip an absent search service instead of failing the enumeration.
	 * </p>
	 */
	@Override
	public boolean isEnabled() {
		if (urlResolver.baseUrlForMicroserviceId(microserviceId).isEmpty()) {
			LOGGER.debug("Search microservice '{}' is not in the topology; treating its search service as disabled",
					microserviceId);
			return false;
		}
		try {
			Boolean enabled = webClient.get().uri(uri("isEnabled")).headers(this::applyCallerToken).retrieve()
					.bodyToMono(Boolean.class).block();
			return Boolean.TRUE.equals(enabled);
		} catch (RuntimeException ex) {
			LOGGER.debug("Search microservice '{}' not reachable; treating its search service as disabled: {}",
					microserviceId, ex.toString());
			return false;
		}
	}

	// ---- remoted ------------------------------------------------------------

	@Override
	public SearchableSystemMetaData findSystemById(String systemId) throws SearchServiceException {
		return call("findSystemById",
				() -> webClient.get().uri(uri("findSystemById", "systemId", systemId)).headers(this::applyCallerToken)
						.accept(MediaType.APPLICATION_JSON).retrieve().bodyToMono(SearchableSystemMetaData.class)
						.block());
	}

	@Override
	public List<SearchableSystemMetaData> getSearchableSystems() throws SearchServiceException {
		return call("getSearchableSystems",
				() -> webClient.get().uri(uri("getSearchableSystems")).headers(this::applyCallerToken)
						.accept(MediaType.APPLICATION_JSON).retrieve().bodyToMono(SYSTEM_LIST).block());
	}

	@Override
	public List<SearchResult> search(SearchQuery query, SearchableSystemMetaData system, int nEntryLimit)
			throws IOException, SearchServiceException {
		return search(query, system, nEntryLimit, null);
	}

	@Override
	public List<SearchResult> search(SearchQuery query, SearchableSystemMetaData system, int nEntryLimit,
			SearchCallParameters parameters) throws IOException, SearchServiceException {
		String systemId = system != null ? system.getCode() : null;
		return call("search",
				() -> withinTimeouts(webClient.post()
						.uri(uri("search", searchParams(systemId, nEntryLimit, parameters)))
						.headers(this::applyCallerToken).contentType(MediaType.APPLICATION_JSON)
						.accept(MediaType.APPLICATION_JSON).bodyValue(query).retrieve().bodyToMono(SEARCH_RESULT_LIST),
						parameters).block());
	}

	/**
	 * {@inheritDoc}
	 *
	 * <p>
	 * By default not: the connector microservice is sent no retries, and its caller
	 * tries the whole call again. The client of a connector whose search service
	 * retries itself says so.
	 * </p>
	 */
	@Override
	public boolean appliesRetries() {
		return false;
	}

	/**
	 * Downloads the content through the documents cache like
	 * {@link #loadSearchResult(SearchResult)}: the content integration's clients keep
	 * their own settings, so the call parameters do not apply.
	 */
	@Override
	public TypedInputStream loadSearchResult(SearchResult result, SearchCallParameters parameters)
			throws IOException, SearchServiceException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("loadSearchResult(...) for search microservice '{}' through the documents cache, "
					+ "the call parameters {} do not apply", microserviceId, parameters);
		}
		return loadSearchResult(result);
	}

	@Override
	public C aggregate(C oldConsolidated, C consolidated) {
		AggregateRequestBody<C> body = new AggregateRequestBody<>();
		body.setOldConsolidated(oldConsolidated);
		body.setConsolidated(consolidated);
		return callUnchecked("aggregate",
				() -> webClient.post().uri(uri("aggregate")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(body)
						.retrieve().bodyToMono(extractionType).block());
	}

	@Override
	public SearchResultAnalisysOutcome extractRelatedAnalisysReferences(String systemId, C extractedData)
			throws IOException, SearchServiceException {
		return call("extractRelatedAnalisysReferences",
				() -> webClient.post().uri(uri("extractRelatedAnalisysReferences", "systemId", systemId))
						.headers(this::applyCallerToken).contentType(MediaType.APPLICATION_JSON)
						.accept(MediaType.APPLICATION_JSON).bodyValue(extractedData).retrieve()
						.bodyToMono(SearchResultAnalisysOutcome.class).block());
	}

	@Override
	public List<CatalogueSample> getCataloguesListSample(String configurationCode) throws SearchServiceException {
		return call("getCataloguesListSample",
				() -> webClient.get().uri(uri("getCataloguesListSample", "configurationCode", configurationCode))
						.headers(this::applyCallerToken).accept(MediaType.APPLICATION_JSON).retrieve()
						.bodyToMono(CATALOGUE_LIST).block());
	}

	@Override
	public List<CatalogueSample> getCachedCatalogues(String systemConfigurationCode) throws SearchServiceException {
		return call("getCachedCatalogues",
				() -> webClient.get()
						.uri(uri("getCachedCatalogues", "systemConfigurationCode", systemConfigurationCode))
						.headers(this::applyCallerToken).accept(MediaType.APPLICATION_JSON).retrieve()
						.bodyToMono(CATALOGUE_LIST).block());
	}

	@Override
	public List<CatalogueSample> getCachedCatalogues() throws SearchServiceException {
		return call("getCachedCatalogues",
				() -> webClient.get().uri(uri("getCachedCatalogues")).headers(this::applyCallerToken)
						.accept(MediaType.APPLICATION_JSON).retrieve().bodyToMono(CATALOGUE_LIST).block());
	}

	// ---- plumbing -----------------------------------------------------------

	protected void applyCallerToken(HttpHeaders headers) {
		String token = tokenPropagator.currentToken();
		if (StringUtils.hasText(token)) {
			headers.setBearerAuth(token);
		} else {
			LOGGER.debug("No caller token to forward to search microservice '{}'; call goes out unauthenticated",
					microserviceId);
		}
	}

	protected URI uri(String endpointPath) {
		return UriComponentsBuilder.fromUriString(baseUrl() + "/" + basePath + "/" + endpointPath).build().encode()
				.toUri();
	}

	// The value is a URI variable: expanded after the template is encoded, it is encoded
	// strictly, so a '+' (of a plus-addressed e-mail, for one) reaches the server as
	// "%2B" and not as a literal '+', which a query string reads as a space.
	protected URI uri(String endpointPath, String paramName, String paramValue) {
		return UriComponentsBuilder.fromUriString(baseUrl() + "/" + basePath + "/" + endpointPath)
				.queryParam(paramName, "{value}").encode().buildAndExpand(paramValue).toUri();
	}

	protected URI uri(String endpointPath, Map<String, String> params) {
		UriComponentsBuilder b = UriComponentsBuilder.fromUriString(baseUrl() + "/" + basePath + "/" + endpointPath);
		params.forEach(b::queryParam);
		return b.build().encode().toUri();
	}

	protected String baseUrl() {
		Optional<String> baseUrl = urlResolver.baseUrlForMicroserviceId(microserviceId);
		return baseUrl.orElseThrow(() -> new IllegalStateException("Cannot resolve the base url of the search "
				+ "microservice '" + microserviceId + "': it is not a member of the topology and has no 'direct' "
				+ "entry (gebo.microservices.topology.url.direct)."));
	}

	/**
	 * The request parameters of a search: the system, the entries, and the call
	 * parameters when given (the retries only when the connector applies them).
	 */
	protected Map<String, String> searchParams(String systemId, int nEntryLimit, SearchCallParameters parameters) {
		final Map<String, String> params = new LinkedHashMap<>();
		params.put("systemId", String.valueOf(systemId));
		params.put("nEntryLimit", String.valueOf(nEntryLimit));
		if (parameters != null) {
			params.put(SearchCallParameters.CONNECT_TIMEOUT_MILLIS_PARAM,
					String.valueOf(parameters.connectTimeoutMillis()));
			params.put(SearchCallParameters.READ_TIMEOUT_MILLIS_PARAM, String.valueOf(parameters.readTimeoutMillis()));
			params.put(SearchCallParameters.RETRIES_PARAM, String.valueOf(appliesRetries() ? parameters.retries() : 0));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Search on microservice '{}' with params {}", microserviceId, params);
		}
		return params;
	}

	/**
	 * The answer waited at most the connect and the read timeouts of the call
	 * parameters, when given, for each attempt the connector microservice makes (a
	 * timeout per call: the connector of the shared web client is not changed); with
	 * no answer by then the call fails with a {@link TimeoutException}.
	 */
	protected <T> Mono<T> withinTimeouts(Mono<T> answer, SearchCallParameters parameters) {
		if (parameters == null) {
			return answer;
		}
		final int remoteAttempts = 1 + (appliesRetries() ? parameters.retries() : 0);
		final Duration wait = parameters.connectTimeout().plus(parameters.readTimeout()).multipliedBy(remoteAttempts);
		return answer.timeout(wait).doOnError(TimeoutException.class, e -> LOGGER
				.warn("Search microservice '{}' gave no answer within {} s", microserviceId, wait.toSeconds()));
	}

	protected <T> T call(String operation, Supplier<T> remoteCall) throws SearchServiceException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("REST {} on search microservice '{}'", operation, microserviceId);
		}
		try {
			return remoteCall.get();
		} catch (WebClientResponseException ex) {
			throw new SearchServiceException(
					"Remote " + operation + " failed: " + ex.getStatusCode() + " " + ex.getResponseBodyAsString(), ex);
		} catch (RuntimeException ex) {
			throw new SearchServiceException("Remote " + operation + " failed", ex);
		}
	}

	protected <T> T callUnchecked(String operation, Supplier<T> remoteCall) {
		try {
			return remoteCall.get();
		} catch (WebClientResponseException ex) {
			throw new IllegalStateException(
					"Remote " + operation + " failed: " + ex.getStatusCode() + " " + ex.getResponseBodyAsString(), ex);
		}
	}

	protected static String trimSlashes(String path) {
		String trimmed = path == null ? "" : path.trim();
		while (trimmed.startsWith("/")) {
			trimmed = trimmed.substring(1);
		}
		while (trimmed.endsWith("/")) {
			trimmed = trimmed.substring(0, trimmed.length() - 1);
		}
		return trimmed;
	}
}
