/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.model;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.model.IGObjectWithSecurity;
import ai.gebo.model.base.GBaseObject;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * A web service registered from its OpenAPI description: where it is, how its calls
 * are authenticated, who may use it, and its operations, of which the ones chosen by
 * the administrator are tools of the platform.
 */
@Data
@Document
public class OpenApiServiceConfig extends GBaseObject
		implements IAclInheritingResource, IGObjectWithSecurity, IGHttpAuthenticatedService {

	@NotNull
	private OpenApiDescriptionSource descriptionSource = null;
	/** The address of the description, when it has one. */
	private String descriptionUrl = null;
	/** The text of the description, when the administrator gave the document. */
	private String descriptionContent = null;

	/** The address the calls are made to: no argument of a call can change it. */
	private String baseUrl = null;
	/** The addresses the description declares, to choose from. */
	private List<String> describedAddresses = null;
	/** The title and the version the description has. */
	private String describedTitle = null;
	private String describedVersion = null;
	private List<OpenApiDescribedAuthentication> describedAuthentications = null;

	private OpenApiAuthenticationType authenticationType = null;
	/** The secret the calls are authenticated with: of a kind the way chosen takes. */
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

	/** Put before the name of each tool: it tells the service apart, and no two services share a tool name. */
	private String exportingPrefix = null;
	/** How long, in seconds, a call waits for its answer; null: the time of the installation. */
	@Min(1)
	private Integer requestTimeoutSeconds = null;

	private List<OpenApiOperation> operations = null;

	private List<String> accessibleGroups = null;
	private List<String> accessibleUsers = null;
	private Boolean accessibleToAll = null;
	private List<Integer> aclAliases = null;
	private Boolean aclInherited = null;

	@Override
	public String owner() {
		return getUserCreated();
	}
}
