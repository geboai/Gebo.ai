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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.microservices.cluster.auth.IGeboCallerTokenPropagator;
import ai.gebo.microservices.topology.GeboMicroserviceUrlResolver;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.User;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.model.oauth2.Oauth2UserIdentity;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import ai.gebo.security.services.IGUsersAdminService;
import ai.gebo.security.services.SecurityAuditTaxonomy;

/**
 * The {@link IGUsersAdminService} of a service that does <b>not</b> own the user
 * store: it asks heimdall's {@code UsersAdminClusterController}.
 *
 * <p>
 * Mirrors {@link RestSecurityDirectory}'s mechanism and reasoning exactly - same
 * module (so every non-heimdall microservice that already gets the remote
 * {@code IGSecurityDirectory} gets this too, with no new dependency to add), same
 * {@code @ConditionalOnMissingBean(IGUsersAdminService.class)} back-off so a service
 * that packages {@code gebo.security.directory.mongo} instead keeps its local,
 * Mongo-backed implementation. Unlike {@code RestSecurityDirectory}, this is admin CRUD
 * (cold path - an admin UI, or the OAuth2 auto-provisioning/sync entrypoint), so there
 * is no per-request/TTL caching here.
 * </p>
 *
 * <p>
 * <b>One lookup here is not on a cold path</b>, and is left uncached all the same:
 * {@code findUserByOauth2Subject} (or, for a token without a permanent id,
 * {@code findUserByUsername}) is asked by {@code Oauth2UserResolver} for every request
 * that presents a provider's token to this service. A key made as
 * {@code RestSecurityDirectory} makes its own (the token the request presents) would be
 * found again, and so would one made of the configuration and the permanent id, but
 * either would hold what the resolver
 * decides on - the provider, the login configuration and the permanent id a user
 * carries - past the moment an administrator changes them, and nothing written through
 * another service could drop it. So the answer is always heimdall's own, at the price
 * of one call per such request.
 * </p>
 *
 * <p>
 * <b>Auditing</b>: every mutating call is audited here, on <i>this</i> service's own
 * security-log, as the caller's "I asked heimdall to do this" event - the network hop
 * that heimdall's own events (cluster controller, and the local
 * {@code GUsersAdminServiceImpl} that performs the write) cannot record, because from
 * heimdall's side the request is indistinguishable from any other cluster caller. The
 * two sides correlate by {@code correlationId}, which the caller token propagation
 * carries across the hop, so a user/group change can be followed from the microservice
 * that wanted it to the store that applied it.
 * </p>
 *
 * <p>
 * The outcome recorded here is the outcome <i>of the remote call</i>: a FAILURE means
 * this service could not get heimdall to apply the change (transport, authorization,
 * rejection), not necessarily that nothing happened at the other end. Reads are not
 * audited - only writes, matching {@code GUsersAdminServiceImpl}.
 * </p>
 *
 * Gebo.ai comment agent
 */
public class RestUsersAdminService implements IGUsersAdminService {

	private static final Logger LOGGER = LoggerFactory.getLogger(RestUsersAdminService.class);

	private final WebClient webClient;
	private final GeboMicroserviceUrlResolver urlResolver;
	private final IGeboCallerTokenPropagator tokenPropagator;
	private final String microserviceId;
	private final String basePath;
	private final IGSecurityAuditLoggerService securityAuditLoggerService;

	public RestUsersAdminService(WebClient webClient, GeboMicroserviceUrlResolver urlResolver,
			IGeboCallerTokenPropagator tokenPropagator, String microserviceId, String basePath,
			IGSecurityAuditLoggerService securityAuditLoggerService) {
		this.webClient = webClient;
		this.urlResolver = urlResolver;
		this.tokenPropagator = tokenPropagator;
		this.microserviceId = microserviceId;
		this.basePath = trimSlashes(basePath) + "/UsersAdmin";
		this.securityAuditLoggerService = securityAuditLoggerService;
	}

	/** {@code resourceType} of the events raised for a user identity. */
	private static final String RESOURCE_TYPE_USER = "user";

	/** {@code resourceType} of the events raised for a users group. */
	private static final String RESOURCE_TYPE_GROUP = "usersGroup";

	/**
	 * Runs a remote write and audits it, whichever way it goes.
	 *
	 * <p>
	 * The event is created by the caller (never here), so that the caller-stack
	 * {@code newSecurityEvent()} captures points at the real service method rather than
	 * at this shared helper.
	 * </p>
	 */
	private <T> T auditedCall(SecurityEvent event, String action, String resourceType, String resourceId,
			Supplier<T> remoteCall) {
		event.setEventType(SecurityAuditTaxonomy.EventType.USER_ADMINISTRATION);
		event.setCategory(SecurityAuditTaxonomy.Category.USER_ADMINISTRATION);
		event.setAction(action);
		event.setResourceType(resourceType);
		event.setResourceId(resourceId);
		event.getDetails().put("remote", true);
		event.getDetails().put("securityMicroserviceId", microserviceId);
		try {
			T out = remoteCall.get();
			event.setOutcome(SecurityAuditTaxonomy.Outcome.SUCCESS);
			return out;
		} catch (RuntimeException e) {
			event.getDetails().put("error", e.getMessage());
			event.setOutcome(SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		} finally {
			securityAuditLoggerService.log(event);
		}
	}

	/**
	 * The security-relevant shape of a user, for an event's {@code details}. Never the
	 * password - which this class does send over the wire, and must never log.
	 */
	private static void describeUser(SecurityEvent event, String prefix, EditableUser user) {
		event.getDetails().put(prefix + "Roles",
				user == null || user.getRoles() == null ? List.of() : new ArrayList<>(user.getRoles()));
		event.getDetails().put(prefix + "Disabled", user == null ? null : user.getDisabled());
		event.getDetails().put(prefix + "AuthProvider",
				user == null || user.getAuthProvider() == null ? null : user.getAuthProvider().toString());
	}

	/** The security-relevant shape of a group: its membership. */
	private static void describeGroup(SecurityEvent event, String prefix, UsersGroup group) {
		List<String> members = group == null || group.getUserIds() == null ? List.of() : group.getUserIds();
		event.getDetails().put(prefix + "MembersCount", members.size());
		event.getDetails().put(prefix + "Members", new ArrayList<>(members));
	}

	@Override
	public EditableUser insertUser(EditableUser user, String password) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("user", user);
		body.put("password", password);
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		describeUser(event, "new", user);
		return auditedCall(event, SecurityAuditTaxonomy.Action.USER_INSERT, RESOURCE_TYPE_USER,
				user != null ? user.getUsername() : null,
				() -> call("insertUser", () -> webClient.post().uri(uri("insertUser")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(body)
						.retrieve().bodyToMono(EditableUser.class).block()));
	}

	@Override
	public EditableUser updateUser(EditableUser user) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		// Only the requested state: this side never held the previous one, so the
		// before/after diff lives in heimdall's own userUpdate event.
		describeUser(event, "requested", user);
		return auditedCall(event, SecurityAuditTaxonomy.Action.USER_UPDATE, RESOURCE_TYPE_USER,
				user != null ? user.getUsername() : null,
				() -> call("updateUser", () -> webClient.post().uri(uri("updateUser")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(user)
						.retrieve().bodyToMono(EditableUser.class).block()));
	}

	@Override
	public EditableUser findUserByUsername(String email) {
		return call("findUserByUsername", () -> webClient.get().uri(uri("findUserByUsername", "email", email))
				.headers(this::applyCallerToken).accept(MediaType.APPLICATION_JSON).retrieve()
				.bodyToMono(EditableUser.class).block());
	}

	@Override
	public void deleteUser(EditableUser user) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		describeUser(event, "deleted", user);
		auditedCall(event, SecurityAuditTaxonomy.Action.USER_DELETE, RESOURCE_TYPE_USER,
				user != null ? user.getUsername() : null,
				() -> call("deleteUser", () -> webClient.post().uri(uri("deleteUser")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).bodyValue(user).retrieve().toBodilessEntity()
						.block()));
	}

	@Override
	public Page<UserInfos> findUserByQbe(User qbe, Pageable pageable) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("qbe", qbe);
		body.put("page", pageable.getPageNumber());
		body.put("size", pageable.getPageSize());
		// Read into the concrete class, as getAllUsers does: UserInfos is an interface.
		PageResult<ai.gebo.security.model.UserInfosImpl> result = call("findUserByQbe",
				() -> webClient.post().uri(uri("findUserByQbe")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(body)
						.retrieve().bodyToMono(new org.springframework.core.ParameterizedTypeReference<PageResult<ai.gebo.security.model.UserInfosImpl>>() {
						}).block());
		return toPage(result, pageable).map(UserInfos.class::cast);
	}

	@Override
	public Page<UserInfos> findUserByQbe(EditableUser qbe, Pageable pageable) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("qbe", qbe);
		body.put("page", pageable.getPageNumber());
		body.put("size", pageable.getPageSize());
		// Read into the concrete class, as getAllUsers does: UserInfos is an interface.
		PageResult<ai.gebo.security.model.UserInfosImpl> result = call("findEditableUserByQbe",
				() -> webClient.post().uri(uri("findEditableUserByQbe")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(body)
						.retrieve().bodyToMono(new org.springframework.core.ParameterizedTypeReference<PageResult<ai.gebo.security.model.UserInfosImpl>>() {
						}).block());
		return toPage(result, pageable).map(UserInfos.class::cast);
	}

	@Override
	public UsersGroup insertGroup(UsersGroup group) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		describeGroup(event, "new", group);
		return auditedCall(event, SecurityAuditTaxonomy.Action.GROUP_INSERT, RESOURCE_TYPE_GROUP,
				group != null ? group.getCode() : null, () -> {
					UsersGroup saved = call("insertGroup", () -> webClient.post().uri(uri("insertGroup"))
							.headers(this::applyCallerToken).contentType(MediaType.APPLICATION_JSON)
							.accept(MediaType.APPLICATION_JSON).bodyValue(group).retrieve()
							.bodyToMono(UsersGroup.class).block());
					// a group inserted without a code is given one by the service called
					if (saved != null)
						event.setResourceId(saved.getCode());
					return saved;
				});
	}

	@Override
	public UsersGroup findGroupByCode(String code) {
		return call("findGroupByCode", () -> webClient.get().uri(uri("findGroupByCode", "code", code))
				.headers(this::applyCallerToken).accept(MediaType.APPLICATION_JSON).retrieve()
				.bodyToMono(UsersGroup.class).block());
	}

	@Override
	public UsersGroup updateGroup(UsersGroup group) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		describeGroup(event, "requested", group);
		return auditedCall(event, SecurityAuditTaxonomy.Action.GROUP_UPDATE, RESOURCE_TYPE_GROUP,
				group != null ? group.getCode() : null,
				() -> call("updateGroup", () -> webClient.post().uri(uri("updateGroup")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(group)
						.retrieve().bodyToMono(UsersGroup.class).block()));
	}

	@Override
	public void deleteGroup(UsersGroup group) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		describeGroup(event, "deleted", group);
		auditedCall(event, SecurityAuditTaxonomy.Action.GROUP_DELETE, RESOURCE_TYPE_GROUP,
				group != null ? group.getCode() : null,
				() -> call("deleteGroup", () -> webClient.post().uri(uri("deleteGroup")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).bodyValue(group).retrieve().toBodilessEntity()
						.block()));
	}

	@Override
	public Page<UsersGroup> findUsersGroupByQbe(UsersGroup qbe, Pageable pageable) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("qbe", qbe);
		body.put("page", pageable.getPageNumber());
		body.put("size", pageable.getPageSize());
		PageResult<UsersGroup> result = call("findUsersGroupByQbe",
				() -> webClient.post().uri(uri("findUsersGroupByQbe")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(body)
						.retrieve().bodyToMono(new org.springframework.core.ParameterizedTypeReference<PageResult<UsersGroup>>() {
						}).block());
		return toPage(result, pageable);
	}

	@Override
	public List<UsersGroup> getAllGroups() {
		UsersGroup[] groups = call("getAllGroups", () -> webClient.get().uri(uri("getAllGroups"))
				.headers(this::applyCallerToken).accept(MediaType.APPLICATION_JSON).retrieve()
				.bodyToMono(UsersGroup[].class).block());
		return groups == null ? List.of() : List.of(groups);
	}

	@Override
	public List<UserInfos> getAllUsers() {
		ai.gebo.security.model.UserInfosImpl[] users = call("getAllUsers",
				() -> webClient.get().uri(uri("getAllUsers")).headers(this::applyCallerToken)
						.accept(MediaType.APPLICATION_JSON).retrieve()
						.bodyToMono(ai.gebo.security.model.UserInfosImpl[].class).block());
		return users == null ? List.of() : List.of(users);
	}

	@Override
	public void createUserIfNotExists(Oauth2UserIdentity identity) {
		String email = identity.getUsername();
		AuthProvider authProvider = identity.getProvider();
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.setEventType(SecurityAuditTaxonomy.EventType.USER_ADMINISTRATION);
		event.setCategory(SecurityAuditTaxonomy.Category.USER_ADMINISTRATION);
		event.setAction(SecurityAuditTaxonomy.Action.USER_AUTO_PROVISION);
		event.setResourceId(email);
		// The whole identity the sign-in resolved: the service that owns the user store
		// creates the user with its login configuration, permanent id and e-mail, and
		// refuses the user of an OAuth2 provider that comes without a login
		// configuration.
		Map<String, Object> body = identityBody(identity);
		event.setResourceType(RESOURCE_TYPE_USER);
		event.getDetails().put("remote", true);
		event.getDetails().put("securityMicroserviceId", microserviceId);
		event.getDetails().put("authProvider", authProvider == null ? null : authProvider.toString());
		// The login configuration, never the permanent id: that one is not for the logs.
		event.getDetails().put("oauth2RegistrationId", identity.getOauth2RegistrationId());
		try {
			call("createUserIfNotExists",
					() -> webClient.post().uri(uri("createUserIfNotExists")).headers(this::applyCallerToken)
							.contentType(MediaType.APPLICATION_JSON).bodyValue(body).retrieve().toBodilessEntity()
							.block());
			event.setOutcome(SecurityAuditTaxonomy.Outcome.SUCCESS);
		} catch (RuntimeException e) {
			event.getDetails().put("error", e.getMessage());
			event.setOutcome(SecurityAuditTaxonomy.Outcome.FAILURE);
			throw e;
		} finally {
			securityAuditLoggerService.log(event);
		}
	}

	@Override
	public void changePassword(String username, String password) throws GeboCryptSecretException {
		Map<String, String> body = new LinkedHashMap<>();
		body.put("username", username);
		body.put("password", password);
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		auditedCall(event, SecurityAuditTaxonomy.Action.PASSWORD_CHANGE_ADMIN, RESOURCE_TYPE_USER, username,
				() -> call("changePassword",
						() -> webClient.post().uri(uri("changePassword")).headers(this::applyCallerToken)
								.contentType(MediaType.APPLICATION_JSON).bodyValue(body).retrieve()
								.toBodilessEntity().block()));
	}

	// What a sign-in learned of a user, written by the service that owns the user
	// store. A write, so audited here as every other: the callers ask only when the
	// sign-in says something the user does not carry yet, not on every request.
	@Override
	public EditableUser recordOauth2Identity(Oauth2UserIdentity identity) {
		SecurityEvent event = securityAuditLoggerService.newSecurityEvent();
		event.getDetails().put("authProvider",
				identity.getProvider() == null ? null : identity.getProvider().toString());
		// The login configuration, never the permanent id: that one is not for the logs.
		event.getDetails().put("oauth2RegistrationId", identity.getOauth2RegistrationId());
		Map<String, Object> body = identityBody(identity);
		return auditedCall(event, SecurityAuditTaxonomy.Action.USER_OAUTH2_IDENTITY_RECORD, RESOURCE_TYPE_USER,
				identity.getUsername(),
				() -> call("recordOauth2Identity",
						() -> webClient.post().uri(uri("recordOauth2Identity")).headers(this::applyCallerToken)
								.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON)
								.bodyValue(body).retrieve().bodyToMono(EditableUser.class).block()));
	}

	// The three lookups of the OAuth2 user matching, answered by the service that owns
	// the user store. Their arguments travel in a body, not in the url: the provider's
	// permanent id is kept out of what an access log writes, and the '+' of an e-mail
	// does not survive a query string. None of them is cached: see the class comment.
	@Override
	public EditableUser findUserByOauth2Subject(String oauth2RegistrationId, String oauth2Subject) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("oauth2RegistrationId", oauth2RegistrationId);
		body.put("oauth2Subject", oauth2Subject);
		// More than one user carrying the id is an error on heimdall, and so one here:
		// the IllegalStateException the interface asks for.
		return call("findUserByOauth2Subject",
				() -> webClient.post().uri(uri("findUserByOauth2Subject")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(body)
						.retrieve().bodyToMono(EditableUser.class).block());
	}

	@Override
	public List<EditableUser> findUsersByEmail(String email, String oauth2RegistrationId) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("email", email);
		body.put("oauth2RegistrationId", oauth2RegistrationId);
		EditableUser[] users = call("findUsersByEmail",
				() -> webClient.post().uri(uri("findUsersByEmail")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(body)
						.retrieve().bodyToMono(EditableUser[].class).block());
		return users == null ? List.of() : List.of(users);
	}

	@Override
	public long countUsersOfOauth2Configuration(String oauth2RegistrationId, AuthProvider provider) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("oauth2RegistrationId", oauth2RegistrationId);
		body.put("provider", provider);
		Long count = call("countUsersOfOauth2Configuration",
				() -> webClient.post().uri(uri("countUsersOfOauth2Configuration")).headers(this::applyCallerToken)
						.contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON).bodyValue(body)
						.retrieve().bodyToMono(Long.class).block());
		if (count == null) {
			// No answer is not "no users": the guards that ask let a configuration be
			// deleted on 0.
			throw new IllegalStateException("Users admin call 'countUsersOfOauth2Configuration' failed: no answer");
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

	// --- Internals ----------------------------------------------------------

	private <T> Page<T> toPage(PageResult<T> result, Pageable pageable) {
		if (result == null) {
			return Page.empty(pageable);
		}
		List<T> content = result.getContent() == null ? List.of() : result.getContent();
		Pageable effective = PageRequest.of(result.getNumber(), Math.max(result.getSize(), 1));
		return new PageImpl<>(content, effective, result.getTotalElements());
	}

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

	private String baseUrl() {
		Optional<String> baseUrl = urlResolver.baseUrlForMicroserviceId(microserviceId);
		return baseUrl.orElseThrow(() -> new IllegalStateException("Cannot resolve the base url of the security "
				+ "microservice '" + microserviceId + "': it is not a member of the topology and has no 'direct' "
				+ "entry (gebo.microservices.topology.url.direct)."));
	}

	/**
	 * The interface methods do not declare checked exceptions (beyond
	 * {@code changePassword}'s {@code GeboCryptSecretException}, never actually thrown
	 * from here since encoding happens on heimdall's side), so a transport failure
	 * surfaces as an unchecked one rather than being swallowed into a misleading empty
	 * result.
	 */
	private <T> T call(String operation, Supplier<T> remoteCall) {
		try {
			return remoteCall.get();
		} catch (WebClientResponseException ex) {
			LOGGER.error("Remote {} failed: {} {}", operation, ex.getStatusCode(), ex.getResponseBodyAsString());
			throw new IllegalStateException("Users admin call '" + operation + "' failed: " + ex.getStatusCode(),
					ex);
		} catch (RuntimeException ex) {
			LOGGER.error("Remote {} failed", operation, ex);
			throw new IllegalStateException("Users admin call '" + operation + "' failed", ex);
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

	/** Mirrors {@code UsersAdminClusterController.PageResult<T>}'s wire shape. */
	public static class PageResult<T> {
		private List<T> content;
		private long totalElements;
		private int number;
		private int size;

		public List<T> getContent() {
			return content;
		}

		public void setContent(List<T> content) {
			this.content = content;
		}

		public long getTotalElements() {
			return totalElements;
		}

		public void setTotalElements(long totalElements) {
			this.totalElements = totalElements;
		}

		public int getNumber() {
			return number;
		}

		public void setNumber(int number) {
			this.number = number;
		}

		public int getSize() {
			return size;
		}

		public void setSize(int size) {
			this.size = size;
		}
	}
}
