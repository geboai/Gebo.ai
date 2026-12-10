/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.controllers;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import ai.gebo.security.services.IGSecurityService;
import ai.gebo.acl.AclGrantType;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.TextCriteria;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.utils.DataPage;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.ReferenceType;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knowledgebase.repositories.DocumentReferenceRepository;
import ai.gebo.knowledgebase.repositories.DocumentReferenceView;
import ai.gebo.knowledgebase.repositories.access.DocumentParentsAccess;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Controller for managing content meta-information related to documents.
 * Provides various endpoints to retrieve document metadata, content objects,
 * and perform searches. AI generated comments
 */
@RestController
@RequestMapping("api/users/ContentMetaInfosController")
public class ContentMetaInfosController {
	private static final Logger LOGGER = LoggerFactory.getLogger(ContentMetaInfosController.class);
	// Injects the repository to handle document references
	@Autowired
	DocumentReferenceRepository repository;

	// Resolves which knowledge bases the current user may see, used to scope a
	// name search when the caller does not pin it to a specific set.
	@Autowired
	IGKnowledgebaseVisibilityService visibilityService;

	// Says whether the current user may read a document, and with which ACL aliases
	@Autowired
	IGSecurityService securityService;

	// Hides the childs of the documents the current user may not read
	@Autowired
	DocumentParentsAccess parentsAccess;

	/**
	 * Class to hold metadata information about content.
	 */
	public static class ContentMetaInfo {
		// Indicates if the content exists
		public boolean exists = false;
		// Code representing the document
		public String code = null;
		// File extension of the document
		public String extension = null;
		// Content type of the document
		public String contentType = null;
		// Name of the file
		public String fileName = null;
		// Code of the parent project associated with the document
		public String parentProjectCode = null;
		// Root knowledge base associated with the document
		public String rootKnowledgeBase = null;
		// Identifier for the module
		public String moduleId = null;
		// URL to access the document
		public String url = null;
		public ReferenceType referenceType;
		// Whether the document has child documents
		public Boolean hasChilds = null;
		// Code of the document this one is a child of, null when of none
		public String parentDocumentCode = null;

	}

	// Default constructor for the content meta info controller
	public ContentMetaInfosController() {

	}

	/**
	 * Gets metadata information for a document based on its code.
	 *
	 * @param code The code of the document.
	 * @return ContentMetaInfo The metadata information for the document.
	 */
	@GetMapping(value = "getContentMetaInfos", produces = MediaType.APPLICATION_JSON_VALUE)
	public ContentMetaInfo getContentMetaInfos(@RequestParam("code") String code) {
		ContentMetaInfo meta = null;
		Optional<GDocumentReference> content = readable(repository.findById(code));
		// Check if content exists
		if (content.isPresent()) {
			meta = new ContentMetaInfo();
			meta.exists = true;
			GDocumentReference document = content.get();
			meta.code = document.getCode();
			meta.contentType = document.getContentType();
			meta.extension = document.getExtension();
			meta.fileName = document.getName();
			meta.parentProjectCode = document.getParentProjectCode();
			meta.rootKnowledgeBase = document.getRootKnowledgebaseCode();
			meta.url = document.getUri();
			meta.moduleId = document.getMessagingModuleId();
			meta.referenceType = document.getReferenceType();
			meta.hasChilds = document.getHasChilds();
			meta.parentDocumentCode = document.getParentDocumentCode();
		}
		return meta;
	}

	/**
	 * Class to represent a content object with its content.
	 */
	public static class ContentObject {
		public String content = null;

		// Default constructor
		public ContentObject() {
		}

		// Constructor to initialize the content
		public ContentObject(String c) {
			this.content = c;
		}
	}

	/**
	 * Gets the content object for a document based on its code.
	 *
	 * @param code The code of the document.
	 * @return ContentObject The content object of the document.
	 * @throws FileNotFoundException if the file cannot be found.
	 * @throws IOException           if an error occurs while reading the file.
	 */
	@GetMapping(value = "getContentObject", produces = MediaType.APPLICATION_JSON_VALUE)
	public ContentObject getContentObject(@RequestParam("code") String code) throws FileNotFoundException, IOException {

		Optional<GDocumentReference> content = readable(repository.findById(code));

		if (content.isPresent()) {
			GDocumentReference document = content.get();

			// Check if the document is nested in an archive
			if (document.getNestedInArchive() != null && document.getNestedInArchive()) {
				String absolutearchiveFile = document.getAbsoluteArchivePath();
				File file = new File(absolutearchiveFile);
				if (!file.exists()) {
					return null;
				}
				// Read content from the archive
				try (ZipFile zipFile = new ZipFile(file)) {
					ZipEntry entry = zipFile.getEntry(document.getArchiveInternalPath());
					if (entry == null) {
						return null;
					}

					try (InputStream is = zipFile.getInputStream(entry)) {
						return copyOutput(is);
					}
				}
			} else if (document.getAbsolutePath() != null) {
				// Check if the document has an absolute path
				File file = new File(document.getAbsolutePath());
				if (!file.exists()) {
					return null;
				}
				try (FileInputStream fis = new FileInputStream(file)) {
					return copyOutput(fis);
				}
			} else if (document.getArtificiallyGeneratedContent() != null) {
				// Check if the document has artificially generated content
				return new ContentObject(document.getArtificiallyGeneratedContent());
			}

		}
		return null;
	}

	/**
	 * Copies content from an InputStream and returns it wrapped in a ContentObject.
	 *
	 * @param is InputStream to read the content from.
	 * @return ContentObject The content object containing the read content.
	 * @throws IOException if an error occurs during reading.
	 */
	private ContentObject copyOutput(InputStream is) throws IOException {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		byte buffer[] = new byte[8192];
		int nRead = 0;
		while ((nRead = is.read(buffer)) > 0) {
			bos.write(buffer, 0, nRead);
		}
		return new ContentObject(bos.toString("UTF-8"));
	}

	/**
	 * Finds and returns views of document references by their codes.
	 * 
	 * @param codes List of document reference codes to search for.
	 * @return List of DocumentReferenceView for the specified codes.
	 */
	@PostMapping(value = "findDocumentReferenceViewByCode", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public List<DocumentReferenceView> findDocumentReferenceViewByCode(@RequestBody List<String> codes) {
		final List<Integer> aliases = readerAliases();
		List<DocumentReferenceView> view = aliases == null ? this.repository.findDocumentReferenceViewByCodeIn(codes)
				: withReadableParents(
						this.repository.findDocumentReferenceViewByCodeInAndAclAliasesIn(codes, aliases), aliases);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("findDocumentReferenceViewByCode: " + (codes != null ? codes.size() : 0) + " asked, "
					+ view.size() + " readable, ACL enforced: " + (aliases != null));
		}
		return view;
	}

	/**
	 * Class representing parameters for searching document by name.
	 */
	public static class SearchDocumentByNameParam {
		@NotNull
		public String name = null; // Document name to search for
		// Optional: when null/empty the search spans every knowledge base the caller
		// is allowed to see (resolved server-side), so a name search works from a chat
		// that is not pinned to a specific knowledge base.
		public List<String> knowledgeBaseCodes = null; // List of knowledge base codes

	}

	/**
	 * Class extending SearchDocumentByNameParam to include pagination parameters.
	 */
	public static class SearchDocumentByNamePagedParam extends SearchDocumentByNameParam {
		@NotNull
		public DataPage page = null; // Pagination data

	}

	/**
	 * Paged search for document references by document name.
	 * 
	 * @param param Parameters including name, knowledge base codes, and pagination.
	 * @return Page of DocumentReferenceView that match the search criteria.
	 */
	@PostMapping(value = "searchByDocumentNamePaged", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public Page<DocumentReferenceView> searchByDocumentNamePaged(
			@NotNull @Valid @RequestBody SearchDocumentByNamePagedParam param) {
		Pageable pageable = param.page.toPageable();
		final List<Integer> aliases = readerAliases();
		final List<String> knowledgeBases = resolveKnowledgeBaseCodes(param.knowledgeBaseCodes);
		if (aliases != null) {
			// left out by the query, for the pages and their total to be right
			final Set<String> unreadableParents = parentsAccess
					.unreadableParents(
							Criteria.where("rootKnowledgebaseCode").in(knowledgeBases).and("name")
									.regex(Pattern.quote(param.name)).and("aclAliases").in(aliases),
							aliases);
			return unreadableParents.isEmpty()
					? repository.findDocumentReferenceViewByRootKnowledgebaseCodeInAndNameContainsAndAclAliasesIn(
							knowledgeBases, param.name, aliases, pageable)
					: repository
							.findDocumentReferenceViewByRootKnowledgebaseCodeInAndNameContainsAndAclAliasesInAndParentDocumentCodeNotIn(
									knowledgeBases, param.name, aliases, unreadableParents, pageable);
		}
		return repository.findDocumentReferenceViewByRootKnowledgebaseCodeInAndNameContains(knowledgeBases,
				param.name, pageable);
	}

	/**
	 * Search for document references by document name.
	 * 
	 * @param param Parameters including name and knowledge base codes.
	 * @return List of DocumentReferenceView matching the search criteria.
	 */
	@PostMapping(value = "searchByDocumentName", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
	public List<DocumentReferenceView> searchByDocumentName(
			@NotNull @Valid @RequestBody SearchDocumentByNameParam param) {

		final List<Integer> aliases = readerAliases();
		final List<String> knowledgeBases = resolveKnowledgeBaseCodes(param.knowledgeBaseCodes);
		if (aliases != null) {
			return withReadableParents(
					repository.findDocumentReferenceViewByRootKnowledgebaseCodeInAndNameContainsAndAclAliasesIn(
							knowledgeBases, param.name, aliases),
					aliases);
		}
		return repository.findDocumentReferenceViewByRootKnowledgebaseCodeInAndNameContains(knowledgeBases,
				param.name);
	}

	/** The documents without the childs of those the user may not read. */
	private List<DocumentReferenceView> withReadableParents(List<DocumentReferenceView> documents,
			List<Integer> aliases) {
		return parentsAccess.withReadableParents(documents, DocumentReferenceView::getCode,
				DocumentReferenceView::getParentDocumentCode, aliases);
	}

	/**
	 * The document, when the current user may read it: a document that is not
	 * theirs to read answers as one that does not exist.
	 */
	private Optional<GDocumentReference> readable(Optional<GDocumentReference> content) {
		if (content.isPresent() && !securityService.isCanReadContent(content.get())) {
			LOGGER.debug("Document {} is not readable by the current user: answered as not existing",
					content.get().getCode());
			return Optional.empty();
		}
		return content;
	}

	/**
	 * The ACL aliases the current user reads the documents with; null for who reads
	 * every document (an administrator, a user a product lets bypass the ACL).
	 */
	private List<Integer> readerAliases() {
		if (!securityService.isContentAclEnforced()) {
			return null;
		}
		return securityService.getCurrentAclGrantedAccessor(AclGrantType.READ).getAllOwnedAclAliases();
	}

	/**
	 * Returns the knowledge base codes to search within: every root knowledge base
	 * the current user is allowed to see, narrowed to the caller's selection when
	 * it pinned one. Keeping the resolution server-side ensures the ACL is always
	 * applied and a name search never leaks documents from knowledge bases the user
	 * cannot access, whatever codes the caller sends.
	 *
	 * @param requested the codes the caller asked for, possibly null or empty.
	 * @return a non-null, ACL-scoped list of knowledge base codes to search.
	 */
	private List<String> resolveKnowledgeBaseCodes(List<String> requested) {
		if (requested == null || requested.isEmpty()) {
			return visibilityService.allVisibleRootKnowledgebases().stream().map(GKnowledgeBase::getCode).toList();
		}
		final List<String> allowed = visibilityService.getVisibleKnowledgeBaseByCodes(requested).stream()
				.map(GKnowledgeBase::getCode).toList();
		if (allowed.size() != requested.size() && LOGGER.isDebugEnabled()) {
			LOGGER.debug("Name search: " + (requested.size() - allowed.size()) + " of the " + requested.size()
					+ " knowledge bases asked are not visible to the current user and are left out");
		}
		return allowed;
	}

}