package ai.gebo.architecture.rag.support.layer.services.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.fulltext.model.FullTextChunkSearchHit;
import ai.gebo.architecture.fulltext.model.FullTextSearchMetaDataFilter;
import ai.gebo.architecture.fulltext.service.FullTextException;
import ai.gebo.architecture.fulltext.service.IGFullTextIngestionService;
import ai.gebo.architecture.fulltext.service.IGFullTextSearchService;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentFragment;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentReferenceItem;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentsSet;
import ai.gebo.architecture.rag.support.layer.services.IGFullTextSearchDocumentsCachedDao;
import ai.gebo.model.ExtractedDocumentMetaData;
import lombok.AllArgsConstructor;

@ConditionalOnBean(value = IGFullTextSearchService.class)
@Service
@AllArgsConstructor
public class FullTextSearchDocumentsCachedDaoImpl implements IGFullTextSearchDocumentsCachedDao {
	private final IGFullTextSearchService searchService;
	private final ReadableParentsFilter readableParents;

	@Override
	public AIDocumentsSet search(List<String> q, int topK, FullTextSearchMetaDataFilter filter)
			throws FullTextException {
		if (!namesAKnowledgeBase(filter)) {
			return new AIDocumentsSet();
		}
		List<FullTextChunkSearchHit> data = this.searchService.search(q, topK, filter);
		return readableParents.filter(toRagDocumentCachedDaoResult(data), filter.getAclAliases());
	}

	@Override
	public AIDocumentsSet search(String q, int topK, FullTextSearchMetaDataFilter filter) throws FullTextException {
		if (!namesAKnowledgeBase(filter)) {
			return new AIDocumentsSet();
		}
		List<FullTextChunkSearchHit> data = this.searchService.search(q, topK, filter);
		return readableParents.filter(toRagDocumentCachedDaoResult(data), filter.getAclAliases());
	}

	/**
	 * Whether the search is scoped to some knowledge base. Without one nothing is
	 * searched, as the semantic search does: the full-text index drops an empty
	 * knowledge base term, so the query would reach every indexed chunk under the
	 * ACL alone.
	 */
	private static boolean namesAKnowledgeBase(FullTextSearchMetaDataFilter filter) {
		return filter != null && filter.getKnowledgebaseCodes() != null
				&& filter.getKnowledgebaseCodes().stream().anyMatch(code -> code != null && !code.isBlank());
	}

	private AIDocumentsSet toRagDocumentCachedDaoResult(List<FullTextChunkSearchHit> data) {
		Map<String, AIDocumentReferenceItem> docsMap = new HashMap<String, AIDocumentReferenceItem>();
		for (FullTextChunkSearchHit chunk : data) {
			ExtractedDocumentMetaData extractedMeta = ExtractedDocumentMetaData.of(chunk.getChunk().getMetaData());
			Document document = new Document(chunk.getChunk().getId(), chunk.getChunk().getContent(),
					chunk.getChunk().getMetaData());
			String documentCode = chunk.getChunk().getDocument().getCode();
			if (documentCode.startsWith(IGFullTextIngestionService.KBSOURCE)) {
				documentCode = documentCode.substring(IGFullTextIngestionService.KBSOURCE.length());
			}
			AIDocumentFragment fragment = new AIDocumentFragment(document, extractedMeta);
			fragment.setChunkPosition((long) chunk.getChunk().getPosition());
			if (!docsMap.containsKey(documentCode)) {
				AIDocumentReferenceItem rItem = new AIDocumentReferenceItem(extractedMeta);
				docsMap.put(documentCode, rItem);
			}
			docsMap.get(documentCode).addFragmentIfAbsent(fragment);
			docsMap.get(documentCode).recalculateSize();
		}
		AIDocumentsSet out = AIDocumentsSet.fromMap(docsMap);
		out.recalculateSize();
		return out;
	}

}
