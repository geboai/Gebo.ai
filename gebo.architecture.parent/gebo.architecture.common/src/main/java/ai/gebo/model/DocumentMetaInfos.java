/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.model;

import java.util.List;

/**
 * AI generated comments The {@code DocumentMetaInfos} class contains a
 * collection of constant string values that represent various metadata keys
 * associated with documents. These keys are utilized to manage and organize
 * document attributes effectively.
 */
public class DocumentMetaInfos {

	// Constants representing different metadata attributes
	public static final String CONTENT_CODE = "CONTENT_CODE";
	public static final String CONTENT_PAGE = "CONTENT_PAGE";
	public static final String SUBTITLE = "SUBTITLE";
	public static final String TITLE = "TITLE";
	/** The author of a document, as its file tells it. */
	public static final String AUTHOR = "AUTHOR";
	public static final String CONTENT_EXTENSION = "CONTENT_EXTENSION";
	public static final String CONTENT_ORIGINAL_URL = "CONTENT_ORIGINAL_URL";
	public static final String CONTENT_TYPE = "Content-type";
	public static final String PROJECT_CODE = "PROJECT_CODE";
	public static final String KNOWLEDGEBASE_CODE = "KNOWLEDGEBASE_CODE";
	/**
	 * The code of the data source a content comes from, to be read with
	 * {@link #PROJECT_ENDPOINT_CLASS}: the chunks written before it was recorded have
	 * neither.
	 */
	public static final String PROJECT_ENDPOINT_CODE = "PROJECT_ENDPOINT_CODE";
	/** The class name of the data source a content comes from. */
	public static final String PROJECT_ENDPOINT_CLASS = "PROJECT_ENDPOINT_CLASS";
	/**
	 * The attributes that serve to find the chunks and tell nothing of their contents:
	 * left out of the text the embedding models embed.
	 */
	public static final List<String> NOT_EMBEDDED_ATTRIBUTES = List.of(PROJECT_ENDPOINT_CODE, PROJECT_ENDPOINT_CLASS);
	public static final String CONTENT_DESCRIPTION = "CONTENT_DESCRIPTION";
	public static final String LANGUAGE = "LANGUAGE";
	public static final String LANGUAGE_CONFIDENCE = "LANGUAGE_CONFIDENCE";
	public static final String GEBO_FILE_TYPE_ID = "GEBO_FILE_TYPE_ID";
	public static final String GEBO_FILE_TYPE_DESCRIPTION = "GEBO_FILE_TYPE_DESCRIPTION";
	public static final String GEBO_FILE_TREAT_AS = "GEBO_FILE_TREAT_AS";
	public static final String GEBO_FILE_NAME = "GEBO_FILE_NAME";
	public static final String GEBO_FILE_RELATIVE_PATH = "GEBO_FILE_RELATIVE_PATH";
	public static final String GEBO_FILE_FULLPATH = "GEBO_FILE_FULLPATH";
	public static final String GEBO_FILE_ARCHETYPEID = "GEBO_FILE_ARCHETYPEID";
	public static final String GEBO_ARCHIVE_FULLPATH = "GEBO_ARCHIVE_FULLPATH";
	public static final String GEBO_ARCHIVE_INTERNALPATH = "GEBO_ARCHIVE_INTERNALPATH";
	public static final String GEBO_TOKEN_LENGTH = "GEBO_TOKEN_LENGTH";
	public static final String GEBO_BYTES_LENGTH = "GEBO_BYTES_LENGTH";
	public static final String GEBO_EMBEDDING_METADATA = "GEBO_EMBEDDING_METADATA";
	public static final String GEBO_REFERENCE_TYPE = "GEBO_REFERENCE_TYPE";
	public static final String GEBO_CHUNK_POSITION = "GEBO_CHUNK_POSITION";
	public static final String GEBO_CHUNKS_COUNT = "GEBO_CHUNKS_COUNT";
	public static final String GEBO_ACL_ALIASES = "GEBO_ACL_ALIASES";
	/** The uniqueId of the document reference a content comes from. */
	public static final String GEBO_UNIQUE_ID = "GEBO_UNIQUE_ID";
	public static final String CATEGORIES = "CATEGORIES";
	/**
	 * What a vector embeds (see {@link EmbedType}): a part of the document's contents,
	 * its file name, its title or its author. The vectors of the contents written
	 * before the other ones existed have none.
	 */
	public static final String EMBED_TYPE = "EMBED_TYPE";
	public static final String GEBO_EXTERNAL_SEARCH_RESULT_JSON = "GEBO_SEARCH_RESULT_JSON";
	/**
	 * A list of all attribute constants defined in this class. This list provides
	 * an easy way to access and iterate over all available metadata attributes.
	 */
	public static final List<String> ALL_ATTRIBUTES = List.of(CONTENT_CODE, CONTENT_PAGE, CONTENT_EXTENSION,
			CONTENT_ORIGINAL_URL, CONTENT_TYPE, PROJECT_CODE, KNOWLEDGEBASE_CODE, PROJECT_ENDPOINT_CODE,
			PROJECT_ENDPOINT_CLASS,
			CONTENT_DESCRIPTION, GEBO_FILE_NAME, GEBO_FILE_TREAT_AS, GEBO_FILE_TYPE_DESCRIPTION, GEBO_FILE_TYPE_ID,
			GEBO_FILE_FULLPATH, GEBO_ARCHIVE_FULLPATH, GEBO_ARCHIVE_INTERNALPATH, GEBO_FILE_ARCHETYPEID,
			GEBO_FILE_RELATIVE_PATH, GEBO_TOKEN_LENGTH, GEBO_BYTES_LENGTH, GEBO_EMBEDDING_METADATA, GEBO_REFERENCE_TYPE,
			GEBO_CHUNK_POSITION, LANGUAGE, LANGUAGE_CONFIDENCE, GEBO_CHUNKS_COUNT, GEBO_ACL_ALIASES,
			GEBO_EXTERNAL_SEARCH_RESULT_JSON, CATEGORIES, GEBO_UNIQUE_ID, EMBED_TYPE);

}