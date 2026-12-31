/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.atlassian.confluence.cloud.client;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.architecture.utils.NodesSorterUtil;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSpacesList;
import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceSpacesListItem;
import ai.gebo.confluence.cloud.client.api.SpaceApi;
import ai.gebo.confluence.cloud.client.model.MultiEntityResultSpace;
import ai.gebo.confluence.cloud.client.model.SpaceBulk;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import lombok.AllArgsConstructor;

/**
 * The spaces of a Confluence Cloud site, read with the REST API v2
 */
@AllArgsConstructor
public class CloudConfluenceSpaceApi {
	// Connection to Confluence Cloud API
	protected final CloudConfluenceConnection api;

	/**
	 * All the spaces the user of the connection can see, sorted by name.
	 *
	 * @throws GeboRestIntegrationException if there is a REST integration failure.
	 */
	public CloudConfluenceSpacesList getAllSpaces() throws GeboRestIntegrationException {
		List<SpaceBulk> spaces = api.v2All(client -> cursor -> {
			MultiEntityResultSpace page = new SpaceApi(client).getSpaces(null, null, null, null, null, null, null,
					null, null, null, cursor, CloudConfluenceConnection.LISTING_LIMIT);
			return new CloudConfluenceConnection.Listing<SpaceBulk>(page.getResults(), page.getLinks());
		});
		CloudConfluenceSpacesList out = listOf(spaces);
		out.setResults(NodesSorterUtil.sort(x -> x.getName(), out.getResults()));
		return out;
	}

	/**
	 * Asks for one space: whether the site answers to the user of the connection.
	 *
	 * @throws GeboRestIntegrationException when it does not
	 */
	public void checkAccess() throws GeboRestIntegrationException {
		api.v2(client -> new SpaceApi(client).getSpaces(null, null, null, null, null, null, null, null, null, null,
				null, 1));
	}

	/**
	 * Retrieves the space with a key.
	 *
	 * @param key The key of the space to retrieve.
	 * @return the space, with the id of its homepage, or an empty list.
	 * @throws GeboRestIntegrationException if there is a REST integration failure.
	 */
	public CloudConfluenceSpacesList getSpace(String key) throws GeboRestIntegrationException {
		return listOf(api.v2(client -> new SpaceApi(client).getSpaces(null, List.of(key), null, null, null, null, null,
				null, null, null, null, null)).getResults());
	}

	private CloudConfluenceSpacesList listOf(List<SpaceBulk> spaces) {
		CloudConfluenceV2Mapper mapper = new CloudConfluenceV2Mapper(api);
		CloudConfluenceSpacesList out = new CloudConfluenceSpacesList();
		out.setResults(new ArrayList<CloudConfluenceSpacesListItem>(
				spaces != null ? spaces.stream().map(mapper::space).toList() : List.of()));
		return out;
	}
}
