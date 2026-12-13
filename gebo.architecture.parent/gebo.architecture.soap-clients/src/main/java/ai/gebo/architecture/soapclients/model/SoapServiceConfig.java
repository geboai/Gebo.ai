/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.soapclients.model;


import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.architecture.openapiclients.model.IGHttpAuthenticatedService;
import ai.gebo.architecture.openapiclients.model.OpenApiAuthenticationType;
import ai.gebo.architecture.openapiclients.model.OpenApiKeyLocation;
import ai.gebo.model.IGObjectWithSecurity;
import ai.gebo.model.base.GBaseObject;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * A SOAP web service registered from its WSDL: the port called, how the calls are
 * authenticated, and its operations, the chosen ones being tools.
 *
 * <p>
 * The calls are protected at three levels, each with a secret of its own, which can
 * be combined: the HTTP authentication (the same ways as the web services registered
 * from their OpenAPI description), the client certificate of the TLS connection
 * (mutual TLS), and WS-Security in the header of the message (a UsernameToken, an
 * X.509 signature, or both).
 * </p>
 */
@Data
@Document
public class SoapServiceConfig extends GBaseObject
		implements IAclInheritingResource, IGObjectWithSecurity, IGHttpAuthenticatedService {
	@NotNull
	private SoapDescriptionSource descriptionSource = null;
	/** The address of the WSDL, when it has one. */
	private String descriptionUrl = null;
	/** The text of the WSDL, when the administrator gave the document. */
	private String descriptionContent = null;

	/** The name and the target namespace the WSDL has. */
	private String describedTitle = null;
	private String describedNamespace = null;
	/** The SOAP ports the WSDL declares, to choose from. */
	private List<SoapDescribedPort> describedPorts = null;

	/** The port chosen: its operations are the ones of its binding. */
	private String serviceName = null;
	private String portName = null;
	private SoapVersion soapVersion = null;
	/** The address the calls are made to: no argument of a call can change it. */
	private String endpointUrl = null;

	// ------------------------------------------------------------- HTTP authentication

	private OpenApiAuthenticationType authenticationType = null;
	/** The secret of the HTTP authentication: of a kind the way chosen takes. */
	private String secretCode = null;
	/** API_KEY only: the name of the header, of the query parameter or of the cookie. */
	private String apiKeyName = null;
	private OpenApiKeyLocation apiKeyLocation = null;
	/** OAUTH2_CLIENT_CREDENTIALS only: where the access tokens are asked for. */
	private String oauth2TokenUrl = null;
	/** OAUTH2_CLIENT_CREDENTIALS and GOOGLE_SERVICE_ACCOUNT: the scopes asked for, separated by spaces. */
	private String oauth2Scopes = null;
	/** AWS_SIGNATURE only: the AWS service called, {@code execute-api} when blank. */
	private String awsServiceName = null;

	// ------------------------------------------------------------- mutual TLS

	/** The X.509 secret the TLS connections present as client certificate; null: none is presented. */
	private String clientCertificateSecretCode = null;

	// ------------------------------------------------------------- WS-Security

	/** Whether the header has a UsernameToken. */
	private Boolean wssUsernameToken = null;
	/** The user name and the password of the UsernameToken. */
	private String wssUsernameSecretCode = null;
	private SoapPasswordType wssPasswordType = null;
	/** Whether the body and the timestamp (and the UsernameToken, when there is one) are signed. */
	private Boolean wssSignature = null;
	/** The X.509 secret whose private key signs. */
	private String wssSignatureSecretCode = null;
	private SoapSignatureAlgorithm wssSignatureAlgorithm = null;
	private SoapKeyReference wssKeyReference = null;
	/** Whether the header has a timestamp; null: when it has a UsernameToken or a signature. */
	private Boolean wssTimestamp = null;
	/** How long, in seconds, the message is valid after it is written: 300 when null. */
	@Min(1)
	private Integer wssTimestampTtlSeconds = null;

	// ------------------------------------------------------------- WS-Addressing

	/** Whether the header says the action, the address and the identifier of the message (WS-Addressing). */
	private Boolean wsAddressing = null;

	/** Put before the name of each tool: it tells the service apart, and no two services share a tool name. */
	private String exportingPrefix = null;
	/** How long, in seconds, a call waits for its answer; null: the time of the installation. */
	@Min(1)
	private Integer requestTimeoutSeconds = null;
	private List<SoapOperation> operations = null;

	private List<String> accessibleGroups = null;
	private List<String> accessibleUsers = null;
	private Boolean accessibleToAll = null;
	private List<Integer> aclAliases = null;
	private Boolean aclInherited = null;

	@Override
	public String owner() {
		return getUserCreated();
	}

	/** Whether the header of the messages has a WS-Security part. */
	public boolean hasWsSecurity() {
		return Boolean.TRUE.equals(wssUsernameToken) || Boolean.TRUE.equals(wssSignature)
				|| Boolean.TRUE.equals(wssTimestamp);
	}
}
