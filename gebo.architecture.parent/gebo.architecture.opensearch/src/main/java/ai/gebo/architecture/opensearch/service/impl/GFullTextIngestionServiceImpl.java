package ai.gebo.architecture.opensearch.service.impl;

import java.io.IOException;
import java.util.List;
import java.util.stream.Stream;

import org.opensearch.client.opensearch._types.OpenSearchException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.fulltext.model.FullTextChunk;
import ai.gebo.architecture.fulltext.model.FullTextDocument;
import ai.gebo.architecture.fulltext.service.FullTextException;
import ai.gebo.architecture.fulltext.service.IGFullTextIngestionService;
import lombok.AllArgsConstructor;

@ConditionalOnProperty(prefix = "ai.gebo.opensearch", name = "enabled", havingValue = "true")
@Service
@AllArgsConstructor
public class GFullTextIngestionServiceImpl implements IGFullTextIngestionService {
	
	private final OpenSearchFullTextChunkIndexService indexService;

	@Override
	public void deleteDocuments(List<FullTextDocument> documents) throws FullTextException {
		try {
			indexService.deleteByDocuments(documents);
		} catch (OpenSearchException | IOException e) {
			throw new FullTextException("Exception in deleteDocuments", e);
		}

	}

	@Override
	public long deleteByKnowledgeBase(String knowledgeBaseCode) throws FullTextException {
		try {
			return indexService.deleteByKnowledgeBase(knowledgeBaseCode);
		} catch (OpenSearchException | IOException e) {
			throw new FullTextException("Exception in deleteByKnowledgeBase", e);
		}
	}

	@Override
	public long deleteByProject(String projectCode) throws FullTextException {
		try {
			return indexService.deleteByProject(projectCode);
		} catch (OpenSearchException | IOException e) {
			throw new FullTextException("Exception in deleteByProject", e);
		}
	}

	@Override
	public long deleteByProjectEndpoint(String projectCode, String endpointCode) throws FullTextException {
		try {
			return indexService.deleteByProjectEndpoint(projectCode, endpointCode);
		} catch (OpenSearchException | IOException e) {
			throw new FullTextException("Exception in deleteByProjectEndpoint", e);
		}
	}

	@Override
	public long updateAclAliases(String documentCode, List<Integer> aclAliases) throws FullTextException {
		try {
			return indexService.updateAclAliases(documentCode, aclAliases);
		} catch (IOException | RuntimeException e) {
			// RuntimeException covers OpenSearchException and the refused updates
			throw new FullTextException("Exception in updateAclAliases of " + documentCode, e);
		}
	}

	@Override
	public void upsert(List<FullTextChunk> chunks) throws FullTextException {
		try {
			indexService.bulkUpsertChunks(chunks);
		} catch (OpenSearchException | IOException e) {
			throw new FullTextException("Exception in deleteDocuments", e);
		}

	}

}
