/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.secrets.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * The credentials of a GitHub App: the platform signs a short JSON Web Token
 * with the App's private key and exchanges it for an installation access token,
 * which the calls are made with.
 *
 * <p>
 * The App is named by its App ID or its Client ID, both shown on the App's
 * settings page; the private key is the PEM file GitHub generates for the App.
 * The installation is the one installed on the account to read; when it is not
 * given, the App's only installation, or the one on the owner the system names
 * first, is used.
 * </p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class GeboGitHubAppContent extends AbstractGeboSecretContent {

	/** The App ID or the Client ID of the GitHub App. */
	private String appId = null;

	/** The private key of the App, the PEM text GitHub generates (PKCS#1 or PKCS#8). */
	@ToString.Exclude
	private String privateKey = null;

	/** The id of the App's installation to act as; null: found from the App's installations. */
	private Long installationId = null;

	@Override
	public GeboSecretType type() {
		return GeboSecretType.GITHUB_APP;
	}
}
