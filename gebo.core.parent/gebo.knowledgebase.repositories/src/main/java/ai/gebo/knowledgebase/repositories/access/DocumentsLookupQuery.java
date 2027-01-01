/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.knowledgebase.repositories.access;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Sort;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** What a service asks another about the documents it keeps: see {@link IGDocumentsLookup}. */
@Data
@NoArgsConstructor
public class DocumentsLookupQuery {
	/** An order of the documents found, by one of the properties of their views. */
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class SortedBy {
		private String property;
		private boolean descending;
	}

	/** The codes of the documents, for a lookup by code. */
	private List<String> documentCodes = new ArrayList<>();
	/** Where to look for the name, for a search by name. */
	private List<String> knowledgeBaseCodes = new ArrayList<>();
	private String name;
	/** The ACL alias numbers the reader holds. */
	private List<Integer> readerAliases = new ArrayList<>();
	/** The reader reads every document, whatever the aliases: false when it is not said. */
	private boolean readsEverything;
	/** How many documents at most, the first ones in the order asked; null for all. */
	private Integer limit;
	private List<SortedBy> sort = new ArrayList<>();

	/** @param aliases null for who reads every document, as in {@link IGDocumentsLookup} */
	public DocumentsLookupQuery readBy(List<Integer> aliases) {
		this.readsEverything = aliases == null;
		this.readerAliases = aliases == null ? new ArrayList<>() : aliases;
		return this;
	}

	/** The aliases as {@link IGDocumentsLookup} takes them: null only for who was said to read everything. */
	public List<Integer> aliasesOfReader() {
		return readsEverything ? null : readerAliases == null ? List.of() : readerAliases;
	}

	public DocumentsLookupQuery sortedBy(Sort order) {
		this.sort = order.stream().map(x -> new SortedBy(x.getProperty(), x.isDescending())).toList();
		return this;
	}

	public Sort order() {
		return sort == null || sort.isEmpty() ? Sort.unsorted()
				: Sort.by(sort.stream()
						.map(x -> x.isDescending() ? Sort.Order.desc(x.getProperty()) : Sort.Order.asc(x.getProperty()))
						.toList());
	}
}
