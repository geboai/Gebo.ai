/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * AI generated comments This interface defines methods for managing the
 * visibility of knowledge bases. It provides functionalities to retrieve
 * various types of visible knowledge bases.
 */
public interface IGKnowledgebaseVisibilityService {

	/**
	 * Retrieves all visible knowledge bases.
	 * 
	 * @return a list of all visible GKnowledgeBase instances.
	 */
	public List<GKnowledgeBase> allVisibleKnowledgebases();

	/**
	 * Retrieves all visible root knowledge bases.
	 * 
	 * @return a list of visible root GKnowledgeBase instances.
	 */
	public List<GKnowledgeBase> allVisibleRootKnowledgebases();

	/**
	 * Retrieves personal knowledge bases.
	 * 
	 * @return a list of personal GKnowledgeBase instances.
	 */
	public List<GKnowledgeBase> getPersonalKnowledgebases();

	/**
	 * Retrieves visible knowledge bases and their child knowledge bases based on a
	 * list of root knowledge base codes.
	 * 
	 * @param rootkbCodes - a list of root knowledge base codes to filter.
	 * @return a list of visible GKnowledgeBase instances including their children.
	 */
	public List<GKnowledgeBase> visiblesAndChildKnowledgebases(List<String> rootkbCodes);

	/**
	 * Retrieves visible root knowledge bases based on a list of root knowledge base
	 * codes.
	 * 
	 * @param rootkbCodes - a list of root knowledge base codes to filter.
	 * @return a list of visible root GKnowledgeBase instances.
	 */
	public List<GKnowledgeBase> visiblesRootKnowledgebases(List<String> rootkbCodes);

	public List<GKnowledgeBase> getVisibleKnowledgeBaseByCodes(@NotNull @NotEmpty List<String> codes);

	public List<GProject> getVisibleProjectsByKnowledgeBaseCode(@NotNull @NotEmpty String kbCode);

	public List<GProject> getVisibleProjectsByParentProjectCode(@NotNull @NotEmpty String pjCode);

	public List<GProjectEndpoint> getVisibleProjectsEndpointByParentProjectCode(@NotNull @NotEmpty String pjCode);

	public List<GVirtualFolder> getVisibleProjectEndpointRootsByParentEndpoint(String code, String className);
	
	public List<GVirtualFolder> getVisibleChildVirtualFolders(String parentVirtualFolderCode);

	/**
	 * The documents the current user can see in a folder, as a hierarchy: the childs
	 * of a document listed here are not, {@link #getVisibleChildDocumentsOfDocument}
	 * gives them (see {@link ai.gebo.knlowledgebase.model.contents.DocumentsHierarchy}).
	 */
	public List<GDocumentReference> getVisibleChildDocuments(String parentVirtualFolderCode);

	/**
	 * The documents the current user can see among the childs of a document: the
	 * attachments, notes, comments of a ticket, a page, an e-mail.
	 */
	public List<GDocumentReference> getVisibleChildDocumentsOfDocument(String parentDocumentCode);

	/** A page of the folders the user can see matching the query, by name. */
	public Page<GVirtualFolder> browseVisibleVirtualFolders(VirtualFilesystemQuery query, Pageable pageable);

	/**
	 * A page of the documents the user can see matching the query, by name. What a
	 * folder lists ({@link VirtualFilesystemQuery#isFolderListing()}) is a hierarchy as
	 * {@link #getVisibleChildDocuments} gives it.
	 */
	public Page<GDocumentReference> browseVisibleDocuments(VirtualFilesystemQuery query, Pageable pageable);

	/** How many documents the user can see match the query. */
	public long countVisibleDocuments(VirtualFilesystemQuery query);

	/**
	 * Which of the given documents the current user may read: every one of them
	 * for who reads every content (an administrator, a user a product lets bypass
	 * the ACL), else those whose ACL gives them a READ, when the ACL of each of
	 * their parent documents does too. For the readers that
	 * reach documents by their code, outside the filtered searches.
	 *
	 * @param documentCodes codes of document references; null counts as none
	 * @return the readable ones among them
	 */
	public java.util.Set<String> readableDocumentCodes(java.util.Collection<String> documentCodes);

}