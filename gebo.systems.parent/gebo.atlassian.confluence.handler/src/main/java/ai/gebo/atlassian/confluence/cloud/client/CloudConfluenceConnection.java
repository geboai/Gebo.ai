/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.atlassian.confluence.cloud.client;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.function.Function;

import org.springframework.http.HttpHeaders;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import ai.gebo.confluence.cloud.client.invoker.ApiClient;
import ai.gebo.confluence.cloud.client.model.MultiEntityLinks;
import ai.gebo.restintegration.abstraction.layer.GeboNotFoundException;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.json.JsonMapper;

/**
 * AI generated comments
 * 
 * Represents a connection to a Confluence Cloud instance.
 * This class provides the necessary configurations to connect
 * to a Confluence Cloud instance using the provided credentials and base URL.
 * It also includes a method to generate HTTP headers required for authentication.
 */
public class CloudConfluenceConnection {
    
    /** Username for authentication with the Confluence Cloud instance */
    @Getter
    @Setter
    String username = null;

    /** Password for authentication with the Confluence Cloud instance */
    @Getter
    @Setter
    String password = null;

    /** Base URL of the Confluence Cloud instance */
    @Getter
    @Setter
    String baseUrl = null;

    /** Wrapper service for REST templates to facilitate API interactions */
    final RestTemplateWrapperService restTemplate;

    /**
     * Constructs a CloudConfluenceConnection with the specified RestTemplateWrapperService.
     *
     * @param templateWrapperService the RestTemplateWrapperService used for making API calls
     */
    public CloudConfluenceConnection(RestTemplateWrapperService templateWrapperService) {
        this.restTemplate = templateWrapperService;
    }

    /**
     * Creates the HTTP headers required for basic authentication.
     *
     * @return HttpHeaders containing the Authorization header with encoded credentials
     */
    public HttpHeaders createHeaders() {
        return new HttpHeaders() {
            {
                // Concatenate username and password with a colon
                String auth = username + ":" + password;
                
                // Encode the authentication string using Base64
                byte[] encodedAuth = Base64.getEncoder().encode(auth.getBytes(Charset.forName("US-ASCII")));
                        //.encodeBase64(auth.getBytes(Charset.forName("US-ASCII")), false);
                
                // Create the Authorization header using Basic authentication scheme
                String authHeader = "Basic " + new String(encodedAuth);
                
                // Set the Authorization header
                set("Authorization", authHeader);
            }
        };
    }

    /**
     * Initializes the connection to the Confluence Cloud instance.
     * This placeholder method can be expanded to include initialization logic.
     */
    public void initialize() {
        // Initialization logic can be added here
    }

    /** Where Confluence is on an Atlassian site */
    static final String WIKI_PATH = "/wiki";

    /** Most entries a v2 listing gives for each call */
    static final int LISTING_LIMIT = 250;

    private static final JsonMapper MAPPER = ApiClient.createDefaultMapper(null);

    /** One page of a v2 listing, and the links telling whether another one follows */
    record Listing<T>(List<T> results, MultiEntityLinks links) {
    }

    /**
     * Calls the REST API v2 through the generated client, signed in as this connection
     */
    <T> T v2(Function<ApiClient, T> call) throws GeboRestIntegrationException {
        return restTemplate.calling(restClient -> {
            RestClient signedIn = restClient.mutate().defaultHeaders(headers -> headers.addAll(createHeaders()))
                    .configureMessageConverters(converters -> converters.registerDefaults()
                            .withJsonConverter(new JacksonJsonHttpMessageConverter(MAPPER)))
                    .build();
            ApiClient client = new ApiClient(signedIn, MAPPER, ApiClient.createDefaultDateFormat());
            client.setBasePath(wikiUrl("/api/v2"));
            return call.apply(client);
        });
    }

    /**
     * Reads a whole v2 listing: each page tells the cursor of the next one, the last none
     *
     * @param listing the call giving the page at a cursor, null for the first one
     */
    <T> List<T> v2All(Function<ApiClient, Function<String, Listing<T>>> listing) throws GeboRestIntegrationException {
        List<T> all = new ArrayList<T>();
        String cursor = null;
        do {
            final String at = cursor;
            Listing<T> page = v2(client -> listing.apply(client).apply(at));
            if (page.results() != null) {
                all.addAll(page.results());
            }
            cursor = nextCursor(page.links());
            if (cursor != null && cursor.equals(at)) {
                throw new GeboRestIntegrationException("Confluence listing not advancing after " + all.size() + " entries");
            }
        } while (cursor != null);
        return all;
    }

    private static String nextCursor(MultiEntityLinks links) {
        if (links == null || links.getNext() == null) {
            return null;
        }
        String cursor = UriComponentsBuilder.fromUriString(links.getNext()).build().getQueryParams().getFirst("cursor");
        return cursor != null ? UriUtils.decode(cursor, StandardCharsets.UTF_8) : null;
    }

    /** The address on this site of a path under /wiki, as Confluence gives its links */
    public String wikiUrl(String relative) {
        String site = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        return site + (relative.startsWith(WIKI_PATH + "/") ? "" : WIKI_PATH) + relative;
    }

    /** The v2 API takes numeric ids: anything else is the id of nothing */
    static Long id(String id) throws GeboNotFoundException {
        try {
            return Long.valueOf(id);
        } catch (NumberFormatException exc) {
            throw new GeboNotFoundException("No Confluence content has id " + id);
        }
    }
}
