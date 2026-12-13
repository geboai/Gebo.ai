/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.github.client.graphql;

import java.util.List;

import org.springframework.web.client.RestClientException;

/**
 * GitHub's GraphQL API answered with errors: it answers 200 and lists them
 * instead of the data (no access, nothing with that number, discussions not
 * enabled, a mutation refused).
 */
public class GitHubGraphQlException extends RestClientException {
	private static final long serialVersionUID = 1L;
	private final List<String> errors;

	public GitHubGraphQlException(String message, List<String> errors) {
		super(message);
		this.errors = errors == null ? List.of() : List.copyOf(errors);
	}

	public List<String> getErrors() {
		return errors;
	}
}
