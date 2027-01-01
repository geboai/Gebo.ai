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
import java.util.Date;
import java.util.List;

import ai.gebo.knowledgebase.repositories.DocumentReferenceView;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** The views of documents a service answers another with, and how many it has in all. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentsLookupPage {
	/** A view as it is read from an answer. */
	@Data
	@NoArgsConstructor
	public static class View implements DocumentReferenceView {
		private String extension;
		private String contentType;
		private String rootKnowledgebaseCode;
		private String parentProjectCode;
		private String parentVirtualFolderCode;
		private Boolean hasChilds;
		private String parentDocumentCode;
		private String name;
		private Boolean deleted;
		private String messagingModuleId;
		private String relativePath;
		private String code;
		private String description;
		private Date creationDate;
		private Date modificationDate;

		static View of(DocumentReferenceView view) {
			final View out = new View();
			out.setExtension(view.getExtension());
			out.setContentType(view.getContentType());
			out.setRootKnowledgebaseCode(view.getRootKnowledgebaseCode());
			out.setParentProjectCode(view.getParentProjectCode());
			out.setParentVirtualFolderCode(view.getParentVirtualFolderCode());
			out.setHasChilds(view.getHasChilds());
			out.setParentDocumentCode(view.getParentDocumentCode());
			out.setName(view.getName());
			out.setDeleted(view.getDeleted());
			out.setMessagingModuleId(view.getMessagingModuleId());
			out.setRelativePath(view.getRelativePath());
			out.setCode(view.getCode());
			out.setDescription(view.getDescription());
			out.setCreationDate(view.getCreationDate());
			out.setModificationDate(view.getModificationDate());
			return out;
		}
	}

	private List<View> documents = new ArrayList<>();
	private long total;

	public static DocumentsLookupPage of(List<DocumentReferenceView> views, long total) {
		return new DocumentsLookupPage(views.stream().map(View::of).toList(), total);
	}
}
