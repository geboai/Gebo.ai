/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.deepsearch.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.service.ISearchResultAccessCheck;
import ai.gebo.architecture.search.service.ISearchService;
import ai.gebo.architecture.search.service.ISearchServiceRepositoryPattern;
import ai.gebo.llms.deepsearch.service.IGExternalSearchSecurityService;
import lombok.AllArgsConstructor;

/**
 * The content of a result of an external search is readable by who may search
 * the source it comes from ({@link IGExternalSearchSecurityService}): a result
 * names its search service as its origin component.
 */
@Service
@AllArgsConstructor
public class GSearchResultAccessCheckImpl implements ISearchResultAccessCheck {
	private static final Logger LOGGER = LoggerFactory.getLogger(GSearchResultAccessCheckImpl.class);
	private final IGExternalSearchSecurityService externalSearchSecurityService;
	private final ISearchServiceRepositoryPattern searchServices;

	@Override
	public boolean isReadableByCurrentUser(SearchResult result) {
		final String serviceId = result != null && result.getOriginComponent() != null
				? result.getOriginComponent().getMessagingComponentId()
				: null;
		if (serviceId == null) {
			LOGGER.debug("A search result without origin component is readable by nobody");
			return false;
		}
		try {
			final ISearchService service = searchServices
					.findImplementation(candidate -> serviceId.equals(candidate.getMessagingSystemId()));
			final boolean readable = service != null && externalSearchSecurityService.isEnabledForCurrentUser(service);
			LOGGER.debug("Search result of the source {}: source found: {}, readable by the current user: {}",
					serviceId, service != null, readable);
			return readable;
		} catch (Exception e) {
			LOGGER.warn("The access to the search source " + serviceId + " could not be checked: its result is not read",
					e);
			return false;
		}
	}
}
