package ai.gebo.architecture.a2aclients.service.impl;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.a2aclients.model.A2AAuthMode;
import ai.gebo.architecture.a2aclients.model.A2ARemoteAgentConfig;
import ai.gebo.architecture.a2aclients.model.A2ATransportType;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboCustomSecretContent;
import ai.gebo.secrets.model.GeboOauth2TokenSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.secrets.services.IGOauth2AccessTokenService;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;
import ai.gebo.security.services.IGOauth2RuntimeConfigurationDao;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.services.impl.LocalJwtTokenProvider;
import ai.gebo.security.config.GeboSecurityConfig;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;
import ai.gebo.security.model.UserInfos;
import lombok.AllArgsConstructor;
import org.a2aproject.sdk.jsonrpc.common.json.JsonUtil;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageRequest;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendMessageResponse;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendStreamingMessageRequest;
import org.a2aproject.sdk.jsonrpc.common.wrappers.SendStreamingMessageResponse;
import org.a2aproject.sdk.spec.APIKeySecurityScheme;
import org.a2aproject.sdk.spec.AgentCard;
import org.a2aproject.sdk.spec.EventKind;
import org.a2aproject.sdk.spec.HTTPAuthSecurityScheme;
import org.a2aproject.sdk.spec.Message;
import org.a2aproject.sdk.spec.MessageSendParams;
import org.a2aproject.sdk.spec.MutualTLSSecurityScheme;
import org.a2aproject.sdk.spec.OAuth2SecurityScheme;
import org.a2aproject.sdk.spec.OpenIdConnectSecurityScheme;
import org.a2aproject.sdk.spec.SecurityRequirement;
import org.a2aproject.sdk.spec.SecurityScheme;
import org.a2aproject.sdk.spec.StreamingEventKind;
import org.a2aproject.sdk.spec.TextPart;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

/**
 * Transport + authentication for calling a remote A2A agent. Mirrors the role of
 * {@code McpClientConnector}: the A2A protocol (JSON-RPC 2.0 over HTTP, SSE for
 * {@code message/stream}) is spoken over the JDK {@link HttpClient} using the
 * official A2A SDK wire types and {@link JsonUtil} (Gson) for spec-correct
 * serialization. The JDK client is used deliberately — it avoids pulling the SDK's
 * Vert.x/gRPC client transports and Reactor-Netty into the platform.
 * <p>
 * The {@code Authorization} header is resolved per call for the configured
 * {@link A2AAuthMode}, reusing the platform credential services exactly as the MCP
 * client connector does. An API key or static token goes where the agent's card
 * declares it (see {@link #keyPlacement(AgentCard)}): a header, query parameter or
 * cookie it names, or {@code Authorization: Bearer}.
 */
@Service
@AllArgsConstructor
public class A2AClientConnector {

	private static final Logger LOGGER = LoggerFactory.getLogger(A2AClientConnector.class);

	private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(60);
	private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(20);
	private static final Duration ENDPOINT_CACHE_TTL = Duration.ofMinutes(10);
	private static final String JSONRPC_TRANSPORT = "JSONRPC";

	/** TTL of the short-lived token minted when relaying the caller's own identity. */
	private static final Duration USER_TOKEN_EXCHANGE_TTL = Duration.ofMinutes(5);

	private final IGeboSecretsAccessService secretsAccessService;
	private final IGOauth2AccessTokenService oauth2AccessTokenService;
	private final IGOauth2RuntimeConfigurationDao oauth2ConfigDao;
	private final IGSecurityService securityService;
	private final LocalJwtTokenProvider jwtTokenProvider;
	private final GeboSecurityConfig securityConfig;
	private final java.util.Map<String, CachedEndpoint> endpointCache = new java.util.concurrent.ConcurrentHashMap<>();

	private HttpClient newHttpClient() {
		// Pin HTTP/1.1: A2A servers are plain HTTP(S)/SSE endpoints, and forcing 1.1
		// avoids the JDK client's h2c-upgrade handshake against servers that only speak
		// HTTP/1.1 (which surfaces as "header parser received no bytes").
		return HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).connectTimeout(CONNECT_TIMEOUT).build();
	}

	// ---------------------------------------------------------------------
	// Agent Card
	// ---------------------------------------------------------------------

	/**
	 * Fetches and parses the remote Agent Card (a plain HTTP GET of the well-known
	 * card document — not a JSON-RPC call). Blocking: used during discovery. An API key
	 * or static token goes on this request as {@code Authorization: Bearer}: where else
	 * it goes is what the card itself tells.
	 *
	 * @throws Exception if the card cannot be fetched or parsed
	 */
	public AgentCard fetchAgentCard(A2ARemoteAgentConfig config) throws Exception {
		requireJsonRpcTransport(config);
		requireAgentCardUrl(config);
		String authorization = resolveAuthorizationHeader(config);
		HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(config.getAgentCardUrl()))
				.timeout(REQUEST_TIMEOUT).header("Accept", "application/json").GET();
		applyAuth(builder, authorization);
		HttpResponse<String> response = newHttpClient().send(builder.build(), BodyHandlers.ofString());
		if (response.statusCode() / 100 != 2) {
			throw new IllegalStateException("Agent Card fetch failed with HTTP " + response.statusCode());
		}
		return JsonUtil.fromJson(response.body(), AgentCard.class);
	}

	// ---------------------------------------------------------------------
	// message/send (blocking) and message/stream (SSE)
	// ---------------------------------------------------------------------

	/**
	 * Sends a single text message via {@code message/send} and returns the result
	 * event (a {@code Message} or a terminal {@code Task}). Blocking.
	 *
	 * @throws Exception on transport failure or a JSON-RPC error response
	 */
	public EventKind sendMessage(A2ARemoteAgentConfig config, String text, String contextId) throws Exception {
		return sendMessage(config, text, contextId, null);
	}

	/** A file sent to a remote agent with a message, bytes included. */
	public record OutboundFile(String name, String mimeType, byte[] bytes) {
	}

	/**
	 * The media types the remote agent says it takes as input: its card's default
	 * input modes and those of its skills, lower case. Read with the card and held as
	 * long as the endpoint is; empty when the card cannot be read or tells none.
	 */
	public java.util.Set<String> acceptedInputModes(A2ARemoteAgentConfig config) {
		if (config == null || isBlank(config.getAgentCardUrl())) {
			return java.util.Set.of();
		}
		final long now = System.currentTimeMillis();
		final CachedModes cached = inputModesCache.get(config.getAgentCardUrl());
		if (cached != null && cached.expiresAt > now) {
			return cached.modes;
		}
		final java.util.Set<String> modes;
		try {
			modes = inputModesOf(fetchAgentCard(config));
		} catch (Exception e) {
			LOGGER.warn("The card of remote A2A agent " + config.getExportingPrefix()
					+ " cannot be read to know the files it takes: " + e.getMessage());
			return java.util.Set.of();
		}
		inputModesCache.put(config.getAgentCardUrl(), new CachedModes(modes, now + ENDPOINT_CACHE_TTL.toMillis()));
		return modes;
	}

	/** The card's default input modes and those of its skills, lower case. */
	private static java.util.Set<String> inputModesOf(AgentCard card) {
		final java.util.Set<String> modes = new java.util.LinkedHashSet<>();
		if (card.defaultInputModes() != null) {
			card.defaultInputModes().forEach(mode -> addMode(modes, mode));
		}
		if (card.skills() != null) {
			card.skills().forEach(skill -> {
				if (skill != null && skill.inputModes() != null) {
					skill.inputModes().forEach(mode -> addMode(modes, mode));
				}
			});
		}
		return java.util.Collections.unmodifiableSet(modes);
	}

	private static void addMode(java.util.Set<String> modes, String mode) {
		if (mode != null && !mode.isBlank()) {
			modes.add(mode.trim().toLowerCase(java.util.Locale.ROOT));
		}
	}

	/** Whether a file of this type is among the input modes: the type itself, its family (image/*) or anything. */
	public static boolean takes(java.util.Set<String> inputModes, String mimeType) {
		if (inputModes == null || mimeType == null || !mimeType.contains("/")) {
			return false;
		}
		String type = mimeType.trim().toLowerCase(java.util.Locale.ROOT);
		if (type.contains(";")) {
			type = type.substring(0, type.indexOf(';')).trim();
		}
		return inputModes.contains(type) || inputModes.contains(type.substring(0, type.indexOf('/')) + "/*")
				|| inputModes.contains("*/*");
	}

	private final java.util.Map<String, CachedModes> inputModesCache = new java.util.concurrent.ConcurrentHashMap<>();

	private record CachedModes(java.util.Set<String> modes, long expiresAt) {
	}

	/** The same, with files the remote agent's card says it takes, sent as file parts with their bytes. */
	public EventKind sendMessage(A2ARemoteAgentConfig config, String text, String contextId,
			List<OutboundFile> files) throws Exception {
		requireJsonRpcTransport(config);
		requireAgentCardUrl(config);
		String endpoint = resolveRpcEndpointUrl(config);
		CallCredentials credentials = resolveCallCredentials(config);
		MessageSendParams params = buildParams(text, contextId, files);
		SendMessageRequest request = new SendMessageRequest(UUID.randomUUID().toString(), params);
		String requestBody = JsonUtil.toJson(request);
		HttpRequest.Builder builder = HttpRequest.newBuilder().timeout(REQUEST_TIMEOUT)
				.header("Content-Type", "application/json").header("Accept", "application/json")
				.POST(BodyPublishers.ofString(requestBody));
		applyCredentials(builder, endpoint, credentials);
		HttpResponse<String> response = newHttpClient().send(builder.build(), BodyHandlers.ofString());
		if (response.statusCode() / 100 != 2) {
			throw new IllegalStateException("message/send failed with HTTP " + response.statusCode());
		}
		SendMessageResponse parsed = JsonUtil.fromJson(response.body(), SendMessageResponse.class);
		if (parsed.getError() != null) {
			throw new IllegalStateException("Remote A2A agent returned an error: code=" + parsed.getError().getCode()
					+ " message=" + parsed.getError().getMessage());
		}
		return parsed.getResult();
	}

	/**
	 * Opens a {@code message/stream} SSE subscription for a text message and emits
	 * each streaming event as it arrives. The blocking JDK stream is consumed on a
	 * bounded-elastic scheduler so callers get a non-blocking {@link Flux}.
	 */
	public Flux<StreamingEventKind> streamMessage(A2ARemoteAgentConfig config, String text, String contextId) {
		requireJsonRpcTransport(config);
		final HttpRequest request;
		try {
			requireAgentCardUrl(config);
			String endpoint = resolveRpcEndpointUrl(config);
			CallCredentials credentials = resolveCallCredentials(config);
			MessageSendParams params = buildParams(text, contextId);
			SendStreamingMessageRequest streamRequest = new SendStreamingMessageRequest(UUID.randomUUID().toString(),
					params);
			HttpRequest.Builder builder = HttpRequest.newBuilder().timeout(REQUEST_TIMEOUT)
					.header("Content-Type", "application/json").header("Accept", "text/event-stream")
					.POST(BodyPublishers.ofString(JsonUtil.toJson(streamRequest)));
			applyCredentials(builder, endpoint, credentials);
			request = builder.build();
		} catch (Exception e) {
			return Flux.error(e);
		}
		return Flux.defer(() -> {
			try {
				HttpResponse<Stream<String>> response = newHttpClient().send(request, BodyHandlers.ofLines());
				return Flux.fromStream(response.body()).handle((line, sink) -> {
					String data = extractSseData(line);
					if (data == null || data.isBlank()) {
						return;
					}
					try {
						SendStreamingMessageResponse parsed = JsonUtil.fromJson(data,
								SendStreamingMessageResponse.class);
						if (parsed.getError() != null) {
							sink.error(new IllegalStateException("A2A stream error: code="
									+ parsed.getError().getCode() + " message=" + parsed.getError().getMessage()));
							return;
						}
						if (parsed.getResult() != null) {
							sink.next(parsed.getResult());
						}
					} catch (Exception ex) {
						sink.error(ex);
					}
				});
			} catch (Exception e) {
				return Flux.<StreamingEventKind>error(e);
			}
		}).subscribeOn(Schedulers.boundedElastic());
	}

	// ---------------------------------------------------------------------
	// files an answer names by address
	// ---------------------------------------------------------------------

	/** The size in bytes a file named by address may have to be fetched. */
	static final long MAX_LINKED_FILE_BYTES = 20L * 1024 * 1024;

	/** A file fetched from the remote agent: its bytes and the type its server told. */
	public record LinkedFile(byte[] bytes, String contentType) {
	}

	/**
	 * Whether an address a remote agent's answer names is the agent's own: same
	 * scheme, host and port as its Agent Card or as the endpoint its calls go to.
	 * Only such an address is fetched, with the credentials the agent is called
	 * with: an address elsewhere would have this installation call, and hand its
	 * credentials to, whatever host an answer names.
	 */
	public boolean isOwnAddress(A2ARemoteAgentConfig config, String uri) {
		if (config == null || isBlank(uri) || isBlank(config.getAgentCardUrl())) {
			return false;
		}
		final String origin = originOf(uri);
		if (origin == null || !(origin.startsWith("http://") || origin.startsWith("https://"))) {
			return false;
		}
		if (origin.equalsIgnoreCase(originOf(config.getAgentCardUrl()))) {
			return true;
		}
		try {
			return origin.equalsIgnoreCase(originOf(resolveRpcEndpointUrl(config)));
		} catch (Exception e) {
			LOGGER.warn("The endpoint of remote A2A agent " + config.getExportingPrefix()
					+ " cannot be resolved to compare an address with: " + e.getMessage());
			return false;
		}
	}

	/**
	 * Fetches a file the remote agent's answer names by an address of its own (see
	 * {@link #isOwnAddress}); null when the address is not the agent's. Redirects are
	 * not followed, and a file larger than {@link #MAX_LINKED_FILE_BYTES} is refused.
	 */
	public LinkedFile fetchLinkedFile(A2ARemoteAgentConfig config, String uri) throws Exception {
		if (!isOwnAddress(config, uri)) {
			return null;
		}
		HttpRequest.Builder builder = HttpRequest.newBuilder().timeout(REQUEST_TIMEOUT).GET();
		applyCredentials(builder, uri, resolveCallCredentials(config));
		HttpResponse<java.io.InputStream> response = newHttpClient().send(builder.build(),
				BodyHandlers.ofInputStream());
		try (java.io.InputStream body = response.body()) {
			if (response.statusCode() / 100 != 2) {
				throw new IllegalStateException("The file fetch failed with HTTP " + response.statusCode());
			}
			final long declared = response.headers().firstValueAsLong("Content-Length").orElse(-1);
			if (declared > MAX_LINKED_FILE_BYTES) {
				throw new IllegalStateException("The file is of " + declared + " bytes, more than "
						+ MAX_LINKED_FILE_BYTES + " that are fetched");
			}
			final byte[] bytes = body.readNBytes((int) MAX_LINKED_FILE_BYTES + 1);
			if (bytes.length > MAX_LINKED_FILE_BYTES) {
				throw new IllegalStateException(
						"The file is of more than " + MAX_LINKED_FILE_BYTES + " bytes that are fetched");
			}
			String type = response.headers().firstValue("Content-Type").orElse(null);
			if (type != null && type.contains(";")) {
				type = type.substring(0, type.indexOf(';')).trim();
			}
			return new LinkedFile(bytes, type);
		}
	}

	// ---------------------------------------------------------------------
	// helpers
	// ---------------------------------------------------------------------

	/** Extracts the JSON payload from an SSE {@code data:} line (or returns null). */
	private String extractSseData(String line) {
		if (line == null) {
			return null;
		}
		String trimmed = line.stripLeading();
		if (trimmed.startsWith("data:")) {
			return trimmed.substring("data:".length()).trim();
		}
		return null;
	}

	private MessageSendParams buildParams(String text, String contextId) {
		return buildParams(text, contextId, null);
	}

	private MessageSendParams buildParams(String text, String contextId, List<OutboundFile> files) {
		final List<org.a2aproject.sdk.spec.Part<?>> parts = new java.util.ArrayList<>();
		parts.add(new TextPart(text != null ? text : ""));
		if (files != null) {
			for (OutboundFile file : files) {
				if (file != null && file.bytes() != null && file.bytes().length > 0) {
					parts.add(new org.a2aproject.sdk.spec.FilePart(new org.a2aproject.sdk.spec.FileWithBytes(
							file.mimeType() != null ? file.mimeType() : "application/octet-stream", file.name(),
							file.bytes())));
				}
			}
		}
		Message.Builder messageBuilder = Message.builder().role(Message.Role.ROLE_USER)
				.messageId(UUID.randomUUID().toString()).parts(parts);
		if (contextId != null && !contextId.isBlank()) {
			messageBuilder.contextId(contextId);
		}
		return MessageSendParams.builder().message(messageBuilder.build()).build();
	}

	private void applyAuth(HttpRequest.Builder builder, String authorization) {
		if (authorization != null) {
			builder.header("Authorization", authorization);
		}
	}

	/**
	 * Resolves the absolute JSON-RPC endpoint URL for a remote agent. Per the A2A
	 * standard the endpoint comes from the discovered Agent Card ({@code url} for the
	 * preferred transport, or a JSON-RPC entry in its interfaces); a non-blank
	 * {@code rpcEndpoint} on the config overrides this. The card-derived value is
	 * cached per remote (keyed by base URL) with a short TTL to avoid re-fetching the
	 * card on every message.
	 */
	private String resolveRpcEndpointUrl(A2ARemoteAgentConfig config) throws Exception {
		String override = config.getRpcEndpoint();
		if (!isBlank(override)) {
			return override.startsWith("http") ? override : originOf(config.getAgentCardUrl()) + override;
		}
		return cardFacts(config).url;
	}

	/**
	 * What the calls take from the remote Agent Card, its endpoint and where an API key
	 * goes, read with one fetch of the card and held for {@link #ENDPOINT_CACHE_TTL}.
	 */
	private CachedEndpoint cardFacts(A2ARemoteAgentConfig config) throws Exception {
		String key = config.getAgentCardUrl();
		long now = System.currentTimeMillis();
		CachedEndpoint cached = endpointCache.get(key);
		if (cached != null && cached.expiresAt > now) {
			return cached;
		}
		CachedEndpoint fresh = factsOf(config, fetchAgentCard(config), now + ENDPOINT_CACHE_TTL.toMillis());
		endpointCache.put(key, fresh);
		return fresh;
	}

	/** The endpoint and the key placement a card gives, held until {@code expiresAt}. */
	private CachedEndpoint factsOf(A2ARemoteAgentConfig config, AgentCard card, long expiresAt) {
		String resolved = jsonRpcEndpointFromCard(card, originOf(config.getAgentCardUrl()));
		KeyPlacement placement = keyPlacement(card);
		if (placement.unsatisfiable()) {
			LOGGER.warn("Remote A2A agent " + config.getExportingPrefix() + ": " + placement.explanation());
		}
		return new CachedEndpoint(resolved, placement, expiresAt);
	}

	/** What the calls take from a remote Agent Card, as read again by {@link #refreshAgentCard}. */
	public record RefreshedCard(AgentCard card, String endpoint, KeyPlacement placement,
			java.util.Set<String> inputModes) {
	}

	/**
	 * Reads the remote Agent Card again and makes the calls use it at once, instead of
	 * the card held for up to {@link #ENDPOINT_CACHE_TTL}: what was held for its card URL
	 * is dropped, and the endpoint, the key placement and the accepted input modes are
	 * taken from this one fetch. The endpoint answered is the one the calls use, the
	 * configured JSON-RPC endpoint when set. Only this instance's calls are affected.
	 *
	 * @throws Exception if the card cannot be fetched or parsed: nothing is then held,
	 *                   and the next call reads the card itself
	 */
	public RefreshedCard refreshAgentCard(A2ARemoteAgentConfig config) throws Exception {
		invalidateEndpointCache(config);
		AgentCard card = fetchAgentCard(config);
		long expiresAt = System.currentTimeMillis() + ENDPOINT_CACHE_TTL.toMillis();
		CachedEndpoint facts = factsOf(config, card, expiresAt);
		java.util.Set<String> modes = inputModesOf(card);
		endpointCache.put(config.getAgentCardUrl(), facts);
		inputModesCache.put(config.getAgentCardUrl(), new CachedModes(modes, expiresAt));
		return new RefreshedCard(card, resolveRpcEndpointUrl(config), facts.placement, modes);
	}

	/**
	 * Picks the JSON-RPC service endpoint from an Agent Card: the card {@code url} when
	 * the preferred transport is JSON-RPC (or unspecified), otherwise a JSON-RPC entry
	 * in the card's supported/additional interfaces, falling back to the card {@code url}
	 * and finally the base URL.
	 */
	String jsonRpcEndpointFromCard(AgentCard card, String fallback) {
		if (card != null) {
			String preferred = card.preferredTransport();
			if (!isBlank(card.url()) && (isBlank(preferred) || JSONRPC_TRANSPORT.equalsIgnoreCase(preferred))) {
				return card.url();
			}
			if (card.supportedInterfaces() != null) {
				for (var iface : card.supportedInterfaces()) {
					if (iface != null && JSONRPC_TRANSPORT.equalsIgnoreCase(iface.protocolBinding())
							&& !isBlank(iface.url())) {
						return iface.url();
					}
				}
			}
			if (card.additionalInterfaces() != null) {
				for (var iface : card.additionalInterfaces()) {
					if (iface != null && JSONRPC_TRANSPORT.equalsIgnoreCase(iface.transport()) && !isBlank(iface.url())) {
						return iface.url();
					}
				}
			}
			if (!isBlank(card.url())) {
				return card.url();
			}
		}
		return fallback;
	}

	/** Drops any cached endpoint for a remote, so the next call re-resolves from the card. */
	public void invalidateEndpointCache(A2ARemoteAgentConfig config) {
		if (config != null && config.getAgentCardUrl() != null) {
			inputModesCache.remove(config.getAgentCardUrl());
			endpointCache.remove(config.getAgentCardUrl());
		}
	}

	private static final class CachedEndpoint {
		private final String url;
		private final KeyPlacement placement;
		private final long expiresAt;

		private CachedEndpoint(String url, KeyPlacement placement, long expiresAt) {
			this.url = url;
			this.placement = placement;
			this.expiresAt = expiresAt;
		}
	}

	// ---------------------------------------------------------------------
	// where an API key goes
	// ---------------------------------------------------------------------

	/** Where an API key or static token goes on a call. */
	public enum KeyLocation {
		/** {@code Authorization: Bearer <key>}. */
		BEARER,
		/** The bare key in a header the card names. */
		HEADER,
		/** The key in a query parameter the card names. */
		QUERY,
		/** The key in a cookie the card names. */
		COOKIE
	}

	/** One place the key goes: its location and the name the card gives it (none for the bearer token). */
	public record KeyPlace(KeyLocation location, String name) {
		@Override
		public String toString() {
			return switch (location) {
			case BEARER -> "Authorization: Bearer";
			case HEADER -> "header " + name;
			case QUERY -> "query parameter " + name;
			case COOKIE -> "cookie " + name;
			};
		}
	}

	/**
	 * Where the key goes on the calls to an agent, decided from its card: the places,
	 * whether the card asks only for credentials a key cannot give (then the key goes as
	 * a bearer token, as when the card declares nothing) and the reason, in words.
	 */
	public record KeyPlacement(List<KeyPlace> places, boolean unsatisfiable, String explanation) {
	}

	private static final KeyPlace BEARER_PLACE = new KeyPlace(KeyLocation.BEARER, null);

	/** Whether the configured mode sends a stored API key or static token, the ones placed from the card. */
	public static boolean usesStaticKey(A2ARemoteAgentConfig config) {
		A2AAuthMode mode = config != null ? config.getAuthMode() : null;
		return mode == A2AAuthMode.API_KEY || mode == A2AAuthMode.STATIC_BEARER_TOKEN;
	}

	/**
	 * Decides where an API key goes from the card's security schemes and requirements.
	 * The requirements are alternatives, each naming schemes that must all be met: the
	 * one chosen is made only of schemes a key meets (an {@code apiKey} scheme, its key
	 * in the header, query parameter or cookie it names, or an HTTP {@code bearer}
	 * scheme), the one with fewest schemes, the first listed among equals; the key goes
	 * in each place it names. A card with schemes and no requirement offers each scheme
	 * as an alternative, the least exposed first (header, bearer, cookie, query). A card
	 * declaring no scheme gets {@code Authorization: Bearer}, and so does a card asking
	 * only for what a key cannot give (OAuth2, OpenID Connect, mutual TLS, HTTP basic),
	 * marked {@link KeyPlacement#unsatisfiable()}.
	 */
	public static KeyPlacement keyPlacement(AgentCard card) {
		Map<String, SecurityScheme> schemes = card != null ? card.securitySchemes() : null;
		if (schemes == null || schemes.isEmpty()) {
			return new KeyPlacement(List.of(BEARER_PLACE), false,
					"The key is sent as Authorization: Bearer: the agent card declares no security scheme.");
		}
		List<Map<String, List<String>>> alternatives = new ArrayList<>();
		if (card.securityRequirements() != null && !card.securityRequirements().isEmpty()) {
			for (SecurityRequirement requirement : card.securityRequirements()) {
				alternatives.add(requirement != null ? requirement.schemes() : null);
			}
		} else {
			schemes.keySet().stream()
					.sorted(Comparator.comparingInt((String name) -> exposure(placeOf(schemes.get(name))))
							.thenComparing(Comparator.naturalOrder()))
					.forEach(name -> alternatives.add(Map.of(name, List.of())));
		}
		List<KeyPlace> chosen = null;
		List<String> chosenNames = null;
		boolean anonymous = false;
		for (Map<String, List<String>> requirement : alternatives) {
			if (requirement == null || requirement.isEmpty()) {
				anonymous = true;
				continue;
			}
			List<KeyPlace> places = new ArrayList<>();
			for (String name : requirement.keySet()) {
				KeyPlace place = placeOf(schemes.get(name));
				if (place == null) {
					places = null;
					break;
				}
				places.add(place);
			}
			if (places != null && (chosen == null || places.size() < chosen.size())) {
				chosen = places;
				chosenNames = new ArrayList<>(requirement.keySet());
			}
		}
		if (chosen != null) {
			return new KeyPlacement(List.copyOf(chosen), false, "The key is sent in "
					+ String.join(" and in ", chosen.stream().map(KeyPlace::toString).toList())
					+ ", as the agent card declares (security scheme" + (chosenNames.size() > 1 ? "s " : " ")
					+ quoted(chosenNames) + ").");
		}
		if (anonymous) {
			return new KeyPlacement(List.of(BEARER_PLACE), false,
					"The key is sent as Authorization: Bearer: the agent card lets callers in without credentials"
							+ " and names no place an API key goes.");
		}
		List<String> declared = new ArrayList<>();
		schemes.entrySet().stream().sorted(Map.Entry.comparingByKey())
				.forEach(e -> declared.add(kindOf(e.getValue()) + " '" + e.getKey() + "'"));
		return new KeyPlacement(List.of(BEARER_PLACE), true,
				"The agent card asks for credentials an API key cannot give (" + String.join(", ", declared)
						+ "): the key is sent as Authorization: Bearer, and the agent may refuse it.");
	}

	/** Where a scheme wants the key, or null when a key cannot meet it. */
	private static KeyPlace placeOf(SecurityScheme scheme) {
		if (scheme instanceof APIKeySecurityScheme apiKey && apiKey.location() != null && !isBlank(apiKey.name())) {
			return switch (apiKey.location()) {
			case HEADER -> new KeyPlace(KeyLocation.HEADER, apiKey.name().trim());
			case QUERY -> new KeyPlace(KeyLocation.QUERY, apiKey.name().trim());
			case COOKIE -> new KeyPlace(KeyLocation.COOKIE, apiKey.name().trim());
			};
		}
		if (scheme instanceof HTTPAuthSecurityScheme http && http.scheme() != null
				&& "bearer".equalsIgnoreCase(http.scheme().trim())) {
			return BEARER_PLACE;
		}
		return null;
	}

	/** How exposed a key is in a place, lower is less: a URL is logged more often than a header. */
	private static int exposure(KeyPlace place) {
		if (place == null) {
			return Integer.MAX_VALUE;
		}
		return switch (place.location()) {
		case HEADER -> 0;
		case BEARER -> 1;
		case COOKIE -> 2;
		case QUERY -> 3;
		};
	}

	private static String kindOf(SecurityScheme scheme) {
		if (scheme instanceof APIKeySecurityScheme) {
			return "apiKey";
		}
		if (scheme instanceof HTTPAuthSecurityScheme http) {
			return "http " + http.scheme();
		}
		if (scheme instanceof OAuth2SecurityScheme) {
			return "oauth2";
		}
		if (scheme instanceof OpenIdConnectSecurityScheme) {
			return "openIdConnect";
		}
		if (scheme instanceof MutualTLSSecurityScheme) {
			return "mutualTLS";
		}
		return "undeclared";
	}

	private static String quoted(List<String> names) {
		return String.join(", ", names.stream().map(name -> "'" + name + "'").toList());
	}

	/**
	 * Where the key goes on the calls to this agent: from the card, read with its
	 * endpoint. A card that cannot be read while an endpoint override spares the read
	 * leaves the key as a bearer token, as before the card was consulted.
	 */
	private KeyPlacement resolveKeyPlacement(A2ARemoteAgentConfig config) {
		try {
			return cardFacts(config).placement;
		} catch (Exception e) {
			LOGGER.warn("The card of remote A2A agent " + config.getExportingPrefix()
					+ " cannot be read to know where its key goes, sent as Authorization: Bearer: " + e.getMessage());
			return new KeyPlacement(List.of(BEARER_PLACE), false, "The agent card cannot be read.");
		}
	}

	/**
	 * The credentials of one call to the agent: the {@code Authorization} header of the
	 * configured mode or, for an API key or static token, the key and where it goes.
	 */
	private record CallCredentials(String authorization, String key, KeyPlacement placement) {
	}

	private CallCredentials resolveCallCredentials(A2ARemoteAgentConfig config) throws Exception {
		if (usesStaticKey(config)) {
			String key = resolveStaticSecretToken(config, config.getAuthMode());
			return new CallCredentials(null, key, resolveKeyPlacement(config));
		}
		return new CallCredentials(resolveAuthorizationHeader(config), null, null);
	}

	/**
	 * Sets the address of a call and its credentials: the {@code Authorization} header,
	 * or the key in each place the card wants it, a query parameter added to the address
	 * and the cookies in one {@code Cookie} header.
	 */
	private void applyCredentials(HttpRequest.Builder builder, String url, CallCredentials credentials) {
		if (credentials.key() == null) {
			builder.uri(URI.create(url));
			applyAuth(builder, credentials.authorization());
			return;
		}
		String target = url;
		List<String> cookies = new ArrayList<>();
		for (KeyPlace place : credentials.placement().places()) {
			switch (place.location()) {
			case BEARER -> builder.header("Authorization", "Bearer " + credentials.key());
			case HEADER -> builder.header(place.name(), credentials.key());
			case QUERY -> target = withQueryParameter(target, place.name(), credentials.key());
			case COOKIE -> cookies.add(place.name() + "=" + credentials.key());
			}
		}
		if (!cookies.isEmpty()) {
			builder.header("Cookie", String.join("; ", cookies));
		}
		builder.uri(URI.create(target));
	}

	/** The address with one more query parameter, before its fragment if it has one. */
	static String withQueryParameter(String url, String name, String value) {
		String base = url;
		String fragment = "";
		int hash = base.indexOf('#');
		if (hash >= 0) {
			fragment = base.substring(hash);
			base = base.substring(0, hash);
		}
		String separator = base.indexOf('?') < 0 ? "?" : (base.endsWith("?") || base.endsWith("&") ? "" : "&");
		return base + separator + encodeQueryPart(name) + "=" + encodeQueryPart(value) + fragment;
	}

	private static String encodeQueryPart(String value) {
		return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
	}

	/**
	 * Resolves the {@code Authorization} header value for the configured auth mode,
	 * or {@code null} when no authorization is required. Ported from
	 * {@code McpClientConnector} so both protocols resolve credentials identically.
	 */
	private String resolveAuthorizationHeader(A2ARemoteAgentConfig config) throws Exception {
		A2AAuthMode authMode = config.getAuthMode();
		if (authMode == null || authMode == A2AAuthMode.NONE) {
			return null;
		}
		switch (authMode) {
		case API_KEY:
		case STATIC_BEARER_TOKEN:
			return "Bearer " + resolveStaticSecretToken(config, authMode);
		case OAUTH2_CLIENT_CREDENTIALS:
			return "Bearer " + resolveClientCredentialsToken(config);
		case OAUTH2_AUTHORIZATION_CODE_PER_USER:
		case USER_TOKEN_RELAY:
		case TOKEN_EXCHANGE:
			// Per-user modes: always the caller's own identity, never a stored token,
			// which would make every caller act as the person it belongs to.
			return "Bearer " + exchangeCurrentUserToken();
		default:
			throw new UnsupportedOperationException("Unsupported A2A auth mode: " + authMode);
		}
	}

	private String resolveStaticSecretToken(A2ARemoteAgentConfig config, A2AAuthMode authMode) throws Exception {
		if (isBlank(config.getSecretCode())) {
			throw new IllegalStateException("authMode " + authMode + " requires a secretCode pointing to a GeboSecret");
		}
		AbstractGeboSecretContent content = secretsAccessService.getSecretContentById(config.getSecretCode());
		if (content == null) {
			throw new IllegalStateException("Secret '" + config.getSecretCode() + "' could not be resolved");
		}
		if (content instanceof GeboTokenContent tokenContent) {
			return tokenContent.getToken();
		}
		if (content instanceof GeboCustomSecretContent customContent) {
			return customContent.getContent();
		}
		if (content instanceof GeboOauth2TokenSecretContent oauthToken && oauthToken.getAccessToken() != null) {
			return oauthToken.getAccessToken().getTokenValue();
		}
		throw new IllegalStateException("Secret '" + config.getSecretCode() + "' of type " + content.type()
				+ " cannot be used as an API key / bearer token");
	}


	private String resolveClientCredentialsToken(A2ARemoteAgentConfig config) throws Exception {
		if (isBlank(config.getOauth2AuthenticatorCode())) {
			throw new IllegalStateException("authMode OAUTH2_CLIENT_CREDENTIALS requires an oauth2AuthenticatorCode");
		}
		Oauth2RuntimeConfiguration oauthConfig = oauth2ConfigDao.findByCode(config.getOauth2AuthenticatorCode());
		if (oauthConfig == null) {
			throw new IllegalStateException(
					"OAuth2 configuration '" + config.getOauth2AuthenticatorCode() + "' does not exist");
		}
		String tokenUri = oauthConfig.getProviderConfig() != null ? oauthConfig.getProviderConfig().getTokenUri() : null;
		if (isBlank(tokenUri)) {
			throw new IllegalStateException("OAuth2 configuration '" + config.getOauth2AuthenticatorCode()
					+ "' has no token URI (providerConfig.tokenUri)");
		}
		if (isBlank(oauthConfig.getClientSecretId())) {
			throw new IllegalStateException(
					"OAuth2 configuration '" + config.getOauth2AuthenticatorCode() + "' has no clientSecretId");
		}
		return oauth2AccessTokenService.getAccessToken(tokenUri, null, oauthConfig.getClientSecretId());
	}

	/**
	 * Token exchange: relays the caller's own identity to the remote A2A agent instead
	 * of a service credential. The mechanism follows the platform's active auth mode:
	 * <ul>
	 * <li><b>OAuth2 resource-server mode</b> ({@code ai.gebo.security.oauth2ResourceServerEnabled}):
	 * the platform is not the token issuer, so the actual inbound OAuth2 bearer token
	 * (the one the user authenticated with) is relayed as-is.</li>
	 * <li><b>Self-issued JWT / API-key mode</b>: the platform is the issuer, so a fresh
	 * short-lived JWT is minted for the current user via {@link LocalJwtTokenProvider}
	 * (the same primitive the API-key mechanism uses).</li>
	 * </ul>
	 * The network runs under the invoking user's {@code runAs}, so the current security
	 * context here is that user; a Gebo A2A server validates the token through the same
	 * chain and runs the exported network impersonating that same user.
	 */
	private String exchangeCurrentUserToken() {
		// a caller that came with a token of an external identity provider: that token
		// is relayed; a caller that logged in here (a local JWT, an API key) gets a
		// short-lived local token minted, whatever the resource-server setting says
		String relayed = currentResourceServerToken();
		if (!isBlank(relayed)) {
			return relayed;
		}
		UserInfos user = securityService.getCurrentUser();
		if (user == null || isBlank(user.getUsername())) {
			throw new IllegalStateException(
					"Cannot relay user authentication: no authenticated user in the current context");
		}
		Date expiration = new Date(System.currentTimeMillis() + USER_TOKEN_EXCHANGE_TTL.toMillis());
		return jwtTokenProvider.createToken(user.getUsername(), expiration);
	}


	/**
	 * Extracts the raw inbound OAuth2 token value from the current authentication.
	 * Covers both JWT and opaque-token resource-server authentications (both extend
	 * {@code AbstractOAuth2TokenAuthenticationToken}).
	 */
	private String currentResourceServerToken() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth instanceof AbstractOAuth2TokenAuthenticationToken<?> tokenAuth && tokenAuth.getToken() != null) {
			return tokenAuth.getToken().getTokenValue();
		}
		return null;
	}

	private void requireAgentCardUrl(A2ARemoteAgentConfig config) {
		if (isBlank(config.getAgentCardUrl())) {
			throw new IllegalArgumentException("agentCardUrl is required to reach an A2A agent");
		}
	}

	/**
	 * Derives the origin ({@code scheme://host[:port]}) of a URL, used to resolve a
	 * relative {@link A2ARemoteAgentConfig#getRpcEndpoint() endpoint override} and as
	 * the fallback endpoint when the Agent Card advertises none.
	 */
	private static String originOf(String url) {
		try {
			URI u = URI.create(url);
			if (u.getScheme() != null && u.getHost() != null) {
				StringBuilder sb = new StringBuilder(u.getScheme()).append("://").append(u.getHost());
				if (u.getPort() > -1) {
					sb.append(':').append(u.getPort());
				}
				return sb.toString();
			}
		} catch (Exception ignored) {
			// fall through
		}
		return url;
	}

	private static boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}

	/**
	 * Only the JSON-RPC transport is wired (the one the SDK's jsonrpc module
	 * implements): a configuration asking for REST or gRPC is refused here, with the
	 * reason, instead of being served over JSON-RPC as if the choice were honoured.
	 */
	private static void requireJsonRpcTransport(A2ARemoteAgentConfig config) {
		A2ATransportType transport = config != null ? config.getTransportType() : null;
		if (transport != null && transport != A2ATransportType.JSONRPC) {
			throw new UnsupportedOperationException("A2A transport " + transport
					+ " is not supported yet by this client: configure the remote agent with the JSON-RPC transport");
		}
	}
}
