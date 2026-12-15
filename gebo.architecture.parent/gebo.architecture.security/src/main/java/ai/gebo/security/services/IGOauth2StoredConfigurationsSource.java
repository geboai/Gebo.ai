/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.services;

import ai.gebo.architecture.patterns.IGDynamicConfigurationSource;
import ai.gebo.security.model.oauth2.Oauth2RuntimeConfiguration;

/**
 * The stored OAuth2 configurations, read from the service that keeps them.
 *
 * <p>
 * Present as a bean only on a service that does not keep them itself: in a
 * microservices deployment the administrators save the configurations on one
 * service, and every other one must verify the tokens of the same providers. When
 * such a bean is there, the configurations DAO reads the stored configurations
 * through it, and its own store is left alone. It gives them as they are stored:
 * the DAO completes each with its provider's endpoints and its client, as it does
 * with those of its own store.
 * </p>
 */
public interface IGOauth2StoredConfigurationsSource extends IGDynamicConfigurationSource<Oauth2RuntimeConfiguration> {
}
