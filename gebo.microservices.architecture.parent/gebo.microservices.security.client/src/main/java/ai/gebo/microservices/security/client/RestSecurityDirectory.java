/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.security.client;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.cluster.cache.GeboTtlCache;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.UserInfosImpl;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGSecurityDirectory;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * The {@link IGSecurityDirectory} of a service that does <b>not</b> own the user
 * store: it asks heimdall.
 *
 * <p>
 * This is the whole of the security client-proxy. The authorization services
 * ({@code GSecurityServiceImpl}, {@code AclGrantedAccessorServiceImpl}) are
 * <i>not</i> reimplemented here - they ship unchanged and keep running their
 * algorithm locally, over the caller's own objects and a locally replicated
 * {@code IAclAliasesDao}. Only the directory moved. One copy of the rules that
 * decide who may read what, not two.
 * </p>
 *
 * <h2>Two cache layers, and neither is an optimisation</h2>
 * <p>
 * <b>L1, request-scoped.</b> {@code filterCanDoAction(...)} calls
 * {@code getCurrentUser()} once per object in the collection, and
 * {@code isCanAccess(...)} looks the user's groups up every time. Without memoising,
 * filtering a page of 50 documents would issue ~100 lookups. L1 also guarantees a
 * request sees ONE consistent identity - no torn read half-way through a filter.
 * </p>
 *
 * <p>
 * <b>L2, TTL, across requests.</b> L1 alone still means one call to heimdall per
 * request - and once the token-to-principal step goes through the directory too, that
 * is a call on <i>every authenticated request the service serves</i>. L2 makes the
 * same identity cost one lookup per TTL instead of one per request.
 * </p>
 *
 * <p>
 * L2 is keyed on a hash of the <b>presented token</b>, not on the username. That binds
 * the cached roles to the credential that produced them: a different token - reissued,
 * or a different user's - is a different key and forces a fresh lookup. It keys
 * uniformly across LOCAL_JWT, OAuth2 JWT and opaque tokens, because by the time the
 * directory is asked each has already been validated down to a principal.
 * </p>
 *
 * <p>
 * The price: a role or group change made on heimdall is visible here within the TTL,
 * not instantly (default 60s, {@code ai.gebo.security.client.cache-ttl}). Shorten it if
 * a deployment cannot tolerate a stale revocation for that long. {@code checkPassword}
 * is never cached in either layer - it is an authentication decision about a value the
 * caller just supplied, not a fact about the user.
 * </p>
 *
 * <p>
 * <b>The lookups of the OAuth2 user matching are not cached either</b>, in either layer:
 * {@code findUserByOauth2Subject}, {@code findUsersByEmail},
 * {@code countUsersOfOauth2Configuration}. The count is what a guard decides on (may
 * this configuration be deleted, may its matching change): answered from a cache, a
 * configuration that just got its first user could still be deleted. The other two say
 * who carries a permanent id or an e-mail, which every first sign-in changes through
 * {@code IGUsersAdminService.recordOauth2Identity} - a write that does not go through
 * this client, so nothing here could drop the entry it made stale - and what is decided
 * on them is which account a person is: a caller that can live with an older answer
 * keeps it for as long as it knows it can.
 * </p>
 *
 * <h2>Auditing</h2>
 * <p>
 * Only {@code createUserIfNotExists} is audited - the one method here that <b>writes</b>.
 * It is the automatic onboarding hop: on a service that does not own the user
 * store, a caller that admits an unknown identity asks for its user here, and the write
 * itself then happens on heimdall. The event recorded here
 * is this service's own "I asked heimdall to admit this identity", which heimdall cannot
 * produce (from its side the request is indistinguishable from any other cluster
 * caller); the two correlate by {@code correlationId}. Reads are not audited - they run
 * on every authenticated request.
 * </p>
 *
 * Gebo.ai comment agent
 */
public class RestSecurityDirectory implements IGSecurityDirectory {

	private static final Logger LOGGER = LoggerFactory.getLogger(RestSecurityDirectory.class);

	/** Cache key prefix in the request scope; the suffix is the argument. */
	private static final String CACHE_ATTRIBUTE = RestSecurityDirectory.class.getName() + ".cache";

	/** Used when there is no request bound to the thread (background work). */
	private static final ThreadLocal<Map<String, Object>> OFF_REQUEST_CACHE = new ThreadLocal<>();

	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final IGeboCallerTokenPropagator tokenPropagator;
	private final String microserviceId;
	private final String basePath;
	/** L2: survives across requests, keyed by the presented credential. */
	private final GeboTtlCache cache;
	private final IGSecurityAuditLoggerService securityAuditLoggerService;

	/** {@code resourceType} of the events raised here: an external identity. */
	private static final String RESOURCE_TYPE_USER = "user";

	public RestSecurityDirectory(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			IGeboCallerTokenPropagator tokenPropagator, String microserviceId, String basePath,
			GeboTtlCache cache, IGSecurityAuditLoggerService securityAuditLoggerService) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.tokenPropagator = tokenPropagator;
		this.microserviceId = microserviceId;
		this.basePath = trimSlashes(basePath);
		this.cache = cache;
		this.securityAuditLoggerService = securityAuditLoggerService;
	}

	@Override
	public UserInfos findUserByUsername(String username) {
		// L1 (this request) -> L2 (this credential, for the TTL) -> heimdall.
		return cached("user:" + username,
				() -> credentialCached("user:" + username, () -> call("findUserByUsername",
						() -> webClient.get().uri(uri("findUserByUsername", "username", username))
								.headers(this::applyCallerToken).accept(MediaType.APPLICATION_JSON).retrieve()
								.bodyToMono(UserInfosImpl.class).block())));
	}

	@Override
	public List<UsersGroup> findGroupsOfUser(String username) {
		UsersGroup[] groups = cached("groupsOf:" + username,
				() -> credentialCached("groupsOf:" + username, () -> call("findGroupsOfUser",
						() -> webClient.get().uri(uri("findGroupsOfUser", "username", username))
								.headers(this::applyCallerToken).accept(MediaType.APPLICATION_JSON).retrieve()
								.bodyToMono(UsersGroup[].class).block())));
		return groups == null ? List.of() : List.of(groups);
	}

	@Override
	public List<UsersGroup> findAllGroups() {
		UsersGroup[] groups = cached("allGroups",
				() -> credentialCached("allGroups", () -> call("findAllGroups",
						() -> webClient.get().uri(uri("findAllGroups")).headers(this::applyCallerToken)
								.accept(MediaType.APPLICATION_JSON).retrieve().bodyToMono(UsersGroup[].class)
								.block())));
		return groups == null ? List.of() : List.of(groups);
	}

	@Override
	public boolean checkPassword(String username, String rawPassword) {
		// NOT cached, and never will be: a password check is an authentication decision
		// about a value the caller just supplied, not a fact about the user.
		Map<String, String> request = new LinkedHashMap<>();
		request.put("username", username);
		request.put("password", rawPassword);
		Boolean matches = call("checkPassword",
				() -> webClient.post().uri(uri("checkPassword")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
						.bodyValue(request).retrieve().bodyToMono(Boolean.class).block());
		return Boolean.TRUE.equals(matches);
	}

	@Override
	public UserInfos createUserIfNotExists(Oauth2UserIdentity identity) {
		String username = identity.getUsername();
		AuthProvider authProvider = identity.getProvider();
		// A write, so - per GeboTtlCache's own documented convention - clear L2 after it,
		// and drop this user's L1 (request-scope) entry too: the typical caller shape is
		// "findUserByUsername -> null -> createUserIfNotExists -> findUserByUsername
		// again" within ONE request, and without
		// clearing L1 that retry would replay the request-scoped negative result cached
		// by the first call instead of actually asking again.
		clearCachedLookup(username);
		// The whole identity the sign-in resolved: the service that owns the user store
		// creates the user with its login configuration, permanent id and e-mail, and
		// refuses the user of an OAuth2 provider that comes without a login
		// configuration.
		Map<String, Object> request = identityBody(identity);
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.setEventType(SecurityAuditTaxonomy.EventType.USER_ADMINISTRATION);
		event.setCategory(SecurityAuditTaxonomy.Category.USER_ADMINISTRATION);
		event.setAction(SecurityAuditTaxonomy.Action.USER_AUTO_PROVISION);
		event.setResourceType(RESOURCE_TYPE_USER);
		event.setResourceId(username);
		event.getDetails().put("flow", "oauth2ResourceServerJwt");
		event.getDetails().put("remote", true);
		event.getDetails().put("securityMicroserviceId", microserviceId);
		event.getDetails().put("authProvider", String.valueOf(authProvider));
		// The login configuration, never the permanent id: that one is not for the logs.
		event.getDetails().put("oauth2RegistrationId", identity.getOauth2RegistrationId());
		try {
			UserInfos created = call("createUserIfNotExists",
					() -> webClient.post().uri(uri("createUserIfNotExists")).headers(this::applyCallerToken)
							.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
							.bodyValue(request).retrieve().bodyToMono(UserInfosImpl.class).block());
			clearCachedLookup(username);
			// The outcome of the *hop*: heimdall accepted the request. Whether it created a
			// user or found one already there is in heimdall's own event.
			event.setOutcome(SecurityAuditTaxonomy.Outcome.SUCCESS);
			return created;
		} catch (RuntimeException e) {
			event.getDetails().put("error", e.getMessage());
			event.setOutcome(SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		} finally {
			securityAuditLoggerService.log(event);
		}
	}

	/** Drops this user's L1 entry and clears L2 entirely (its only invalidation op). */
	private void clearCachedLookup(String username) {
		RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
		if (requestAttributes != null) {
			@SuppressWarnings("unchecked")
			Map<String, Object> requestCache = (Map<String, Object>) requestAttributes.getAttribute(CACHE_ATTRIBUTE,
					RequestAttributes.SCOPE_REQUEST);
			if (requestCache != null) {
				requestCache.remove("user:" + username);
			}
		}
		cache.clear();
	}

	// --- Internals ----------------------------------------------------------

	/**
	 * Memoises a lookup for the lifetime of the current request (or call chain, off a
	 * request thread). {@code null} results are cached too - "this user does not
	 * exist" is an answer worth not asking twice.
	 */
	@SuppressWarnings("unchecked")
	private <T> T cached(String key, Supplier<T> loader) {
		RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
		if (attributes != null) {
			Map<String, Object> cache = (Map<String, Object>) attributes.getAttribute(CACHE_ATTRIBUTE,
					RequestAttributes.SCOPE_REQUEST);
			if (cache == null) {
				cache = new LinkedHashMap<>();
				attributes.setAttribute(CACHE_ATTRIBUTE, cache, RequestAttributes.SCOPE_REQUEST);
			}
			if (cache.containsKey(key)) {
				return (T) cache.get(key);
			}
			T value = loader.get();
			cache.put(key, value);
			return value;
		}
		Map<String, Object> cache = OFF_REQUEST_CACHE.get();
		if (cache == null) {
			// No request and no chain started: a single lookup, uncached. Correct, just not
			// memoised - see runCached(...) to memoise a background call chain.
			return loader.get();
		}
		if (cache.containsKey(key)) {
			return (T) cache.get(key);
		}
		T value = loader.get();
		cache.put(key, value);
		return value;
	}

	/**
	 * Memoises directory lookups for the duration of {@code work} on a thread that has
	 * no request bound to it - the background paths (startup, model replication, MCP
	 * reconnects, schedulers) that would otherwise re-ask heimdall per object.
	 *
	 * @param work the work to run
	 */
	public static void runCached(Runnable work) {
		boolean owner = OFF_REQUEST_CACHE.get() == null;
		if (owner) {
			OFF_REQUEST_CACHE.set(new LinkedHashMap<>());
		}
		try {
			work.run();
		} finally {
			if (owner) {
				OFF_REQUEST_CACHE.remove();
			}
		}
	}

	/**
	 * L2: the lookup, kept for the TTL under the token the caller presented to this
	 * service.
	 *
	 * <p>
	 * Two callers presenting different tokens never share an entry, even for the same
	 * username - so a cached identity can never outlive the credential that earned it.
	 * The key is never the token this service sends to heimdall: while a request is
	 * being authenticated, and on a thread of no caller, that one is the system
	 * identity's, minted anew for every call, and an entry kept under it was never
	 * found again. With no presented token nothing is kept: the lookup goes to
	 * heimdall.
	 * </p>
	 */
	private <T> T credentialCached(String lookup, Supplier<T> loader) {
		String presented = presentedToken();
		if (presented == null) {
			return loader.get();
		}
		return cache.get(GeboTtlCache.tokenKey(presented) + "|" + lookup, loader);
	}

	/**
	 * The token the caller presented to this service: the one its authentication
	 * holds once the request is authenticated (and on the threads its identity is
	 * carried to), else the bearer token of the request being authenticated, which
	 * nothing has bound to the thread yet. {@code null} for none: a job, a consumer, an
	 * identity made up without a token.
	 */
	private static String presentedToken() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null && authentication.isAuthenticated()) {
			if (authentication instanceof AbstractOAuth2TokenAuthenticationToken<?> tokenAuthentication) {
				String token = tokenAuthentication.getToken().getTokenValue();
				if (StringUtils.hasText(token)) {
					return token;
				}
			} else if (authentication.getCredentials() instanceof String credentials
					&& StringUtils.hasText(credentials)) {
				return credentials;
			}
		}
		if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes request) {
			String authorization = request.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
			if (authorization != null && authorization.startsWith("Bearer ")
					&& StringUtils.hasText(authorization.substring(7))) {
				return authorization.substring(7);
			}
		}
		return null;
	}

	/** Adds the caller's bearer token, read on this - the calling - thread. */
	private void applyCallerToken(HttpHeaders headers) {
		String token = tokenPropagator.currentToken();
		if (StringUtils.hasText(token)) {
			headers.setBearerAuth(token);
		}
	}

	private URI uri(String endpoint) {
		return UriComponentsBuilder.fromUriString(baseUrl() + "/" + basePath + "/" + endpoint).build().encode()
				.toUri();
	}

	// The value is a URI variable: expanded after the template is encoded, it is encoded
	// strictly, so a '+' (of a plus-addressed e-mail, for one) reaches the server as
	// "%2B" and not as a literal '+', which a query string reads as a space.
	private URI uri(String endpoint, String paramName, String paramValue) {
		return UriComponentsBuilder.fromUriString(baseUrl() + "/" + basePath + "/" + endpoint)
				.queryParam(paramName, "{value}").encode().buildAndExpand(paramValue).toUri();
	}

	// The three lookups of the OAuth2 user matching, answered by the service that owns
	// the user store. Their arguments travel in a body, not in the url: the provider's
	// permanent id is kept out of what an access log writes, and the '+' of an e-mail
	// does not survive a query string. None of them is cached: see the class comment.
	@Override
	public UserInfos findUserByOauth2Subject(String oauth2RegistrationId, String oauth2Subject) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("oauth2RegistrationId", oauth2RegistrationId);
		request.put("oauth2Subject", oauth2Subject);
		// More than one user carrying the id is an error on heimdall, and so one here:
		// the IllegalStateException the interface asks for.
		return call("findUserByOauth2Subject",
				() -> webClient.post().uri(uri("findUserByOauth2Subject")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
						.bodyValue(request).retrieve().bodyToMono(UserInfosImpl.class).block());
	}

	@Override
	public List<UserInfos> findUsersByEmail(String email, String oauth2RegistrationId) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("email", email);
		request.put("oauth2RegistrationId", oauth2RegistrationId);
		UserInfosImpl[] users = call("findUsersByEmail",
				() -> webClient.post().uri(uri("findUsersByEmail")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
						.bodyValue(request).retrieve().bodyToMono(UserInfosImpl[].class).block());
		return users == null ? List.of() : List.of(users);
	}

	@Override
	public long countUsersOfOauth2Configuration(String oauth2RegistrationId, AuthProvider provider) {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("oauth2RegistrationId", oauth2RegistrationId);
		request.put("provider", provider);
		Long count = call("countUsersOfOauth2Configuration",
				() -> webClient.post().uri(uri("countUsersOfOauth2Configuration")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
						.bodyValue(request).retrieve().bodyToMono(Long.class).block());
		if (count == null) {
			// No answer is not "no users": the guards that ask let a configuration be
			// deleted on 0.
			throw new IllegalStateException(
					"Security directory call 'countUsersOfOauth2Configuration' failed: no answer");
		}
		return count;
	}

	/** An identity as the cluster endpoints take it: every field the sign-in resolved. */
	private static Map<String, Object> identityBody(Oauth2UserIdentity identity) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("username", identity.getUsername());
		body.put("authProvider", identity.getProvider());
		body.put("oauth2RegistrationId", identity.getOauth2RegistrationId());
		body.put("oauth2Subject", identity.getOauth2Subject());
		body.put("email", identity.getEmail());
		return body;
	}

	private String baseUrl() {
		Optional<String> baseUrl = urlResolver.baseUrlForMicroserviceId(microserviceId);
		return baseUrl.orElseThrow(() -> new IllegalStateException("Cannot resolve the base url of the security "
				+ "microservice '" + microserviceId + "': it is not a member of the topology and has no 'direct' "
				+ "entry (gebo.microservices.topology.url.direct)."));
	}

	/**
	 * The directory methods do not declare checked exceptions, so a transport failure
	 * surfaces as an unchecked one. It must NOT be swallowed into "no such user" /
	 * "no groups": that would silently turn an outage into an authorization decision,
	 * and the safe direction here is to fail the request, not to quietly deny (or
	 * grant) access on stale emptiness.
	 */
	private <T> T call(String operation, Supplier<T> remoteCall) {
		try {
			return remoteCall.get();
		} catch (WebClientResponseException ex) {
			LOGGER.error("Remote {} failed: {} {}", operation, ex.getStatusCode(), ex.getResponseBodyAsString());
			throw new IllegalStateException("Security directory call '" + operation + "' failed: "
					+ ex.getStatusCode(), ex);
		} catch (RuntimeException ex) {
			LOGGER.error("Remote {} failed", operation, ex);
			throw new IllegalStateException("Security directory call '" + operation + "' failed", ex);
		}
	}

	private static String trimSlashes(String path) {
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
