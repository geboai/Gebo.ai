/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.topology;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The messaging module of the content handler that reads each class of data
 * source, resolved from the shared topology configuration (built-in
 * {@link GeboStandardMicroservices#DEFAULT_DATA_SOURCE_HANDLER_MODULES}, entries
 * added or overridden via
 * {@code gebo.microservices.topology.data-source-handler-modules}).
 * <p>
 * Published as a bean by
 * {@link ai.gebo.microservices.topology.config.GeboMicroservicesTopologyAutoConfiguration},
 * so a service that does not own a data source (and cannot read it: it is in the
 * database of the handler's microservice) still knows which module to address
 * from the class name a {@code GObjectRef} carries.
 */
public final class GeboDataSourceHandlerModules {

	private final Map<String, String> classToModule;

	/**
	 * @param classToModule data source class names to messaging module ids;
	 *                      {@code null}/blank keys or values are ignored
	 */
	public GeboDataSourceHandlerModules(Map<String, String> classToModule) {
		Map<String, String> copy = new LinkedHashMap<>();
		if (classToModule != null) {
			classToModule.forEach((className, moduleId) -> {
				if (className != null && !className.isBlank() && moduleId != null && !moduleId.isBlank()) {
					copy.put(className.trim(), moduleId.trim());
				}
			});
		}
		this.classToModule = Collections.unmodifiableMap(copy);
	}

	/**
	 * @param dataSourceClassName the class name of a data source (as in its
	 *                            {@code GObjectRef})
	 * @return the messaging module of the handler that reads it, empty if none is
	 *         declared
	 */
	public Optional<String> moduleFor(String dataSourceClassName) {
		return dataSourceClassName == null ? Optional.empty()
				: Optional.ofNullable(classToModule.get(dataSourceClassName));
	}

	/**
	 * @return every declared data source class name with its handler module
	 */
	public Map<String, String> asMap() {
		return classToModule;
	}

	@Override
	public String toString() {
		return "GeboDataSourceHandlerModules" + classToModule;
	}
}
