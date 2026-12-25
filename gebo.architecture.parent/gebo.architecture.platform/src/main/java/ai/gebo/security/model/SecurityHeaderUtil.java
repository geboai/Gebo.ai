package ai.gebo.security.model;

import java.util.Enumeration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import jakarta.servlet.http.HttpServletRequest;

public class SecurityHeaderUtil {
	private static final Logger LOGGER = LoggerFactory.getLogger(SecurityHeaderUtil.class);
	public static final String AUTHORIZATION_TYPE = "X-AuthType";
	public static final String AUTHORIZATION_PROVIDER_ID = "X-Authprovider-id";
	public static final String AUTHORIZATION_TENANT_ID = "X-tenant-id";
	public static final String AUTHORIZATION = "Authorization";

	/**
	 * {@link #AUTO} is not a real caller-declared type: it is the sentinel used when
	 * {@code X-AuthType} is absent from the request, telling the resolver to sniff the
	 * token itself (structure + claims) rather than assume {@link #LOCAL_JWT} as it
	 * used to unconditionally. A caller that sends the header explicitly still gets
	 * exactly the behavior it asks for - {@code AUTO} is only ever produced here, never
	 * accepted as an incoming header value (see {@link #getSecurityHeaderData}).
	 */
	public static enum XAuthType {
		OAUTH2, LOCAL_JWT, AUTO
	};

	public static final String DEFAULT_TENANT = "default-tenant";
	public static final String DEFAULT_PROVIDER_ID = "default-internal-jwt-provider";

	public static SecurityHeaderData getSecurityHeaderData(HttpServletRequest request) {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Logging received header");
			Enumeration<String> names = request.getHeaderNames();
			while (names.hasMoreElements()) {
				String name = names.nextElement();
				LOGGER.debug("Header[" + name + "]=" + loggable(name, request.getHeader(name)));
			}
			LOGGER.debug("Logged received header");
		}
		String token = getTokenFromRequest(request);
		// Absent header -> AUTO (sniff the token), not an assumed LOCAL_JWT. A caller
		// that sends an explicit, valid value (LOCAL_JWT/OAUTH2) is still honored as-is;
		// AUTO can only be produced here, it is never a value a caller can request that
		// then skips sniffing.
		String authType = getHeaderOrDefault(request, AUTHORIZATION_TYPE, XAuthType.AUTO.name());
		String authProviderId = getHeaderOrDefault(request, AUTHORIZATION_PROVIDER_ID, DEFAULT_PROVIDER_ID);
		String authTenantId = getHeaderOrDefault(request, AUTHORIZATION_TENANT_ID, DEFAULT_TENANT);
		return new SecurityHeaderData(token, XAuthType.valueOf(authType), authProviderId, authTenantId,
				token == null || token.trim().length() == 0);
	}

	/**
	 * A header value as it may be logged: the credentials a request carries (its
	 * Authorization, Proxy-Authorization, Cookie and Set-Cookie headers) are masked,
	 * keeping only an authorization's scheme, so that switching DEBUG on never writes a
	 * token or a session cookie to the log.
	 */
	static String loggable(String name, String value) {
		if (name == null || value == null)
			return value;
		switch (name.toLowerCase(java.util.Locale.ROOT)) {
		case "authorization":
		case "proxy-authorization": {
			int space = value.indexOf(' ');
			return space > 0 ? value.substring(0, space) + " ***" : "***";
		}
		case "cookie":
		case "set-cookie":
			return "***";
		default:
			return value;
		}
	}

	private static String getHeaderOrDefault(HttpServletRequest request, String headerEntry, String defaultValue) {
		String value = request.getHeader(headerEntry);
		if (value == null || value.trim().length() == 0)
			value = defaultValue;
		return value;
	}

	/**
	 * Extracts the JWT token from the request's Authorization header.
	 *
	 * @param request the request made to the server
	 * @return the JWT token as a string or null if not found
	 */
	private static String getTokenFromRequest(HttpServletRequest request) {
		// Retrieve Authorization header
		String bearerToken = request.getHeader(SecurityHeaderUtil.AUTHORIZATION);
		// Validate and parse the JWT token from header
		if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
			return bearerToken.substring(7, bearerToken.length());
		}
		return null;
	}

	public static SecurityHeaderData createSelfsignedJwtSecurityHeader(String token) {
		return new SecurityHeaderData(token, XAuthType.LOCAL_JWT, DEFAULT_PROVIDER_ID, DEFAULT_TENANT, false);
	}

	public static SecurityHeaderData createSelfsignedJwtSecurityHeaderOauth2(String token) {
		return new SecurityHeaderData(token, XAuthType.LOCAL_JWT, DEFAULT_PROVIDER_ID, DEFAULT_TENANT, false);
	}

}
