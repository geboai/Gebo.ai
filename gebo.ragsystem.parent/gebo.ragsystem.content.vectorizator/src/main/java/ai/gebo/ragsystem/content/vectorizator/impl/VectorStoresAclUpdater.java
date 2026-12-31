/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.ragsystem.content.vectorizator.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import ai.gebo.acl.IGIngestedChunksAclUpdater;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelRuntimeConfigurationDao;
import ai.gebo.llms.abstraction.layer.vectorstores.IGExtendedVectorStore;
import ai.gebo.llms.abstraction.layer.vectorstores.model.AclMetadata;
import ai.gebo.llms.abstraction.layer.vectorstores.model.GVectorizedContent;
import ai.gebo.llms.abstraction.layer.vectorstores.model.VectorizedFragmentMetadata;
import ai.gebo.llms.abstraction.layer.vectorstores.repository.VectorizedContentRepository;
import ai.gebo.model.DocumentMetaInfos;
import lombok.AllArgsConstructor;

/**
 * Changes the ACL of the vectors of documents in the vector store of every embedding
 * model: by document code where the store finds them by it, else by the ids their
 * vectorization recorded.
 */
@Component
@AllArgsConstructor
public class VectorStoresAclUpdater implements IGIngestedChunksAclUpdater {
	private static final Logger LOGGER = LoggerFactory.getLogger(VectorStoresAclUpdater.class);
	private final IGEmbeddingModelRuntimeConfigurationDao embeddingModels;
	private final VectorizedContentRepository vectorizedContents;

	@Override
	public StoreKind getStoreKind() {
		return StoreKind.VECTORS;
	}

	private List<IGConfigurableEmbeddingModel> models() {
		final List<IGConfigurableEmbeddingModel> models = new ArrayList<>();
		final List<IGConfigurableEmbeddingModel> configured = embeddingModels.getConfigurations();
		if (configured != null) {
			for (IGConfigurableEmbeddingModel model : configured) {
				if (model != null && model.getVectorStore() != null) {
					models.add(model);
				}
			}
		}
		return models;
	}

	private List<String> vectorIds(IGConfigurableEmbeddingModel model, List<String> documentCodes) {
		try (Stream<GVectorizedContent> records = vectorizedContents
				.findByIdVectorStoreIdAndIdDocReferenceCodeIn(model.getCode(), documentCodes)) {
			return records.flatMap(x -> x.allVectorsId().stream()).toList();
		}
	}

	@Override
	public void setAcl(List<String> documentCodes, List<Integer> aclAliases) throws Exception {
		for (IGConfigurableEmbeddingModel model : models()) {
			final IGExtendedVectorStore store = model.getVectorStore();
			if (store.isAclOfDocumentsSupported()) {
				LOGGER.debug("Vector store {}: ACL of the vectors of {} documents, by document code", model.getCode(),
						documentCodes.size());
				store.setAclOfDocuments(documentCodes, aclAliases);
			} else {
				final List<String> ids = vectorIds(model, documentCodes);
				LOGGER.debug("Vector store {}: ACL of {} vectors of {} documents, by vector id", model.getCode(),
						ids.size(), documentCodes.size());
				final Map<String, Object> acl = Map.of(DocumentMetaInfos.GEBO_ACL_ALIASES, List.copyOf(aclAliases));
				store.patchMetadataByIds(ids.stream().map(id -> new VectorizedFragmentMetadata(id, acl)).toList());
			}
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("ACL {} written on the vectors of {}", aclAliases, documentCodes);
		}
	}

	@Override
	public long countWithOtherAcl(List<String> documentCodes, List<Integer> aclAliases) throws Exception {
		long count = 0;
		for (IGConfigurableEmbeddingModel model : models()) {
			final IGExtendedVectorStore store = model.getVectorStore();
			if (store.isAclOfDocumentsSupported()) {
				count += store.countDocumentsVectorsWithOtherAcl(documentCodes, aclAliases);
			} else {
				count += store.readMetadataByIds(vectorIds(model, documentCodes)).stream()
						.filter(x -> !AclMetadata.isAcl(x.getMetadata(), aclAliases)).count();
			}
		}
		return count;
	}
}
