/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.atlassian.confluence.onpremise.client;

import java.nio.charset.Charset;
import java.util.List;

import org.springframework.http.HttpHeaders;

import ai.gebo.atlassian.confluence.onpremise.model.OnPremiseConfluenceListItem;
import ai.gebo.restintegration.abstraction.layer.RestTemplateWrapperService;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * AI generated comments
 * Represents a connection to an on-premise Confluence server.
 * Allows for creating HTTP headers for requests and initializes the connection.
 */
public class OnPremiseConfluenceConnection {

    /** The username for authentication. */
    @Getter
    @Setter
    String username = null;

    /** The password for authentication. */
    @Getter
    @Setter
    String password = null;

    /** The base URL of the Confluence server. */
    @Getter
    @Setter
    String baseUrl = null;

    /** The RestTemplate wrapper service used for HTTP requests. */
    final RestTemplateWrapperService restTemplate;

    /**
     * Constructs a new OnPremiseConfluenceConnection with the specified RestTemplateWrapperService.
     * 
     * @param templateWrapperService the RestTemplateWrapperService to use for HTTP requests
     */
    public OnPremiseConfluenceConnection(RestTemplateWrapperService templateWrapperService) {
        this.restTemplate = templateWrapperService;
    }

    /**
     * Creates HTTP headers with Basic Authentication using the provided username and password.
     * 
     * @return HttpHeaders containing the Basic Authorization header
     */
    public HttpHeaders createHeaders() {
        return new HttpHeaders() {
            {
                // Concatenates username and password with a colon for authentication
                String auth = username + ":" + password;
                // Encodes the authentication string using Base64 encoding
                // Prepares the 'Authorization' header
                String authHeader = "Basic " + java.util.Base64.getEncoder()
                        .encodeToString(auth.getBytes(Charset.forName("US-ASCII")));
                // Sets the 'Authorization' header
                set("Authorization", authHeader);
            }
        };
    }

    /**
     * Initializes the connection to the Confluence server.
     * This method can be extended to perform more complex initialization logic.
     */
    public void initialize() {

    }

    /**
     * Confluence gives the web addresses relative to its own: makes them whole, to be
     * opened from the documents.
     *
     * @param items what Confluence answered with
     */
    void completeWebAddresses(List<? extends OnPremiseConfluenceListItem> items) {
        for (OnPremiseConfluenceListItem item : items) {
            if (item.get_links() != null && item.get_links().getWebui() != null) {
                item.get_links().setWebui(RestTemplateWrapperService.urlConcat(baseUrl, item.get_links().getWebui()));
            }
        }
    }
}
