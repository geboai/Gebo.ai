/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.abstraction.layer.vectorstores;

import java.io.Closeable;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutionException;

import org.springframework.ai.vectorstore.VectorStore;

import ai.gebo.llms.abstraction.layer.vectorstores.model.VectorizedFragmentMetadata;

/**
 * Gebo.ai comment agent This interface IGExtendedVectorStore extends the
 * VectorStore interface and adds functionality for resource management by also
 * extending the Closeable interface.
 */
public interface IGExtendedVectorStore extends VectorStore, Closeable {
	public List<VectorizedFragmentMetadata> readMetadataByIds(List<String> ids) throws ExecutionException, InterruptedException;

	public void patchMetadataByIds(List<VectorizedFragmentMetadata> entries) throws ExecutionException, InterruptedException;

	/**
	 * Whether the store finds the vectors of a document by its code, without their
	 * ids: only then {@link #setAclOfDocuments} and
	 * {@link #countDocumentsVectorsWithOtherAcl} can be called.
	 */
	public default boolean isAclOfDocumentsSupported() {
		return false;
	}

	/**
	 * Writes the ACL on every vector of the documents, in place: nothing is embedded
	 * again.
	 *
	 * @param documentCodes the values of {@code DocumentMetaInfos.CONTENT_CODE}
	 * @param aclAliases    the alias numbers; empty for none
	 */
	public default void setAclOfDocuments(List<String> documentCodes, List<Integer> aclAliases)
			throws ExecutionException, InterruptedException {
		throw new UnsupportedOperationException(getClass().getName() + " does not find vectors by document");
	}

	/** How many vectors of the documents have another ACL, whatever the order of its numbers. */
	public default long countDocumentsVectorsWithOtherAcl(List<String> documentCodes, List<Integer> aclAliases)
			throws ExecutionException, InterruptedException {
		throw new UnsupportedOperationException(getClass().getName() + " does not find vectors by document");
	}

	

	/**
	 * This default method provides an implementation for the close() method from
	 * the Closeable interface, allowing implementing classes to handle any resource
	 * cleanup when the store is no longer needed.
	 * 
	 * @throws IOException if an I/O error occurs during closing.
	 */
	@Override
	default void close() throws IOException {
		// No specific resource cleanup is implemented in this default method.
	}
}