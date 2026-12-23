/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.knlowledgebase.model.contents;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.springframework.data.mongodb.core.index.HashIndexed;
import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.model.base.GeboComponentInfo;
import ai.gebo.model.base.IGComponentOriginatedDocument;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

/**
 * AI generated comments Represents a document reference within the virtual
 * filesystem. This includes properties such as extension, content type, file
 * size, etc. The document is stored and indexed in a MongoDB database.
 */
// the browse of a folder by name, and the roots of an endpoint
@CompoundIndexes({ @CompoundIndex(name = "parent_name", def = "{'parentVirtualFolderCode': 1, 'name': 1}"),
		@CompoundIndex(name = "endpoint_parent_name", def = "{'projectEndpointReference.code': 1, 'projectEndpointReference.className': 1, 'parentVirtualFolderCode': 1, 'name': 1}") })
@Document
@Data
@EntityDescription(description = "A document read from a data source into a knowledge base: its path, extension, content type and size", entityCategory = GAbstractVirtualFilesystemObject.class)
public class GDocumentReference extends GAbstractVirtualFilesystemObject implements IGComponentOriginatedDocument {

	/**
	 * Serial version UID for serialization.
	 */
	private static final long serialVersionUID = 3645646023522604382L;

	/**
	 * Unique identifier for synchronization purposes.
	 */
	private String synchronizationUUID = null;

	/**
	 * File extension (e.g., 'pdf', 'docx'). Indexed with a hash for fast lookup.
	 */
	// no query reads by it: not indexed
	private String extension = null;

	/**
	 * Content type of the file (e.g., 'text/plain', 'application/pdf'). Indexed
	 * with a hash for fast lookup.
	 */
	// no query reads by it: not indexed
	private String contentType = null;

	/**
	 * Identifier for the archetype of the file. Indexed with a hash for fast
	 * lookup.
	 */
	@HashIndexed
	private String geboFileArchetypeId = null;

	/**
	 * Size of the file in bytes.
	 */
	private Long fileSize = null;

	/**
	 * Flag indicating whether the content type is unmanaged.
	 */
	private Boolean unmanagedContentType = null;

	/**
	 * Type of the reference (FILE or WEB).
	 */
	private ReferenceType referenceType = null;

	/**
	 * Flag indicating whether vectorization of the content was skipped.
	 */
	private Boolean skippedVectorizationContent = null;

	/**
	 * Artificially generated content of the document.
	 */
	private String artificiallyGeneratedContent = null;
	@NotNull
	private GeboComponentInfo originComponent = null;
	// no query reads by it (a multikey index of whole subdocuments would serve
	// none): not indexed
	private List<GDocumentAttributeValue> attributesValues = null;
	// no query reads by it: not indexed
	private String langCode = null;
	// no query reads by it: not indexed
	private String translationOfDocumentCode = null;
	// no query reads by it: not indexed
	private List<String> categoryCodes = null;
	// no query reads by it: not indexed
	private Date publishedDate = null;
	// no query reads by it: not indexed
	private String author = null;
	/****************************
	 * Breaking change 09/12/2026, from now documents are part of a hierarchy and
	 * can have child documents too
	 */
	// set to true when this document has child documents, not comparable to
	// filesystems, but in various CMS systems
	// like in tickets systems a document item can have attachments or other childs
	// documents
	@HashIndexed
	private Boolean hasChilds = null;
	// reference of parent document
	@HashIndexed
	private String parentDocumentCode = null;
	/**
	 * The root of the tree this document is part of, this document itself when it is
	 * a root: set on a document with childs and on its childs, null on a document
	 * that is alone. The whole tree is read again from it.
	 */
	// no query reads by it: not indexed
	private GDocumentTreeRoot treeRoot = null;
}