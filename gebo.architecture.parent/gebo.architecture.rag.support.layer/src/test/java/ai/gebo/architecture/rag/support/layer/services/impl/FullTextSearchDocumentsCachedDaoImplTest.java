package ai.gebo.architecture.rag.support.layer.services.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import ai.gebo.architecture.fulltext.model.FullTextSearchMetaDataFilter;
import ai.gebo.architecture.fulltext.service.IGFullTextSearchService;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentReferenceItem;
import ai.gebo.architecture.rag.support.layer.model.AIDocumentsSet;
import ai.gebo.knowledgebase.repositories.access.DocumentParentsAccess;

/**
 * Pins that the full-text search, like the semantic one, searches nothing
 * without a knowledge base: the index drops an empty knowledge base term, so the
 * query would reach every indexed chunk under the ACL alone.
 */
class FullTextSearchDocumentsCachedDaoImplTest {
	private final IGFullTextSearchService index = mock(IGFullTextSearchService.class);
	private final DocumentParentsAccess parents = mock(DocumentParentsAccess.class);
	private final FullTextSearchDocumentsCachedDaoImpl dao = new FullTextSearchDocumentsCachedDaoImpl(index,
			new ReadableParentsFilter(parents));

	private static FullTextSearchMetaDataFilter of(List<String> knowledgeBases) {
		final FullTextSearchMetaDataFilter filter = new FullTextSearchMetaDataFilter();
		filter.setKnowledgebaseCodes(knowledgeBases);
		filter.setAclAliases(List.of(1));
		return filter;
	}

	@Test
	void withoutAKnowledgeBaseNothingIsSearched() throws Exception {
		assertEquals(0, dao.search("invoices", 10, of(List.of())).countFragments());
		assertEquals(0, dao.search(List.of("invoices"), 10, of(null)).countFragments());
		assertEquals(0, dao.search("invoices", 10, null).countFragments());

		verify(index, never()).search(anyString(), anyInt(), any());
		verify(index, never()).search(anyList(), anyInt(), any());
	}

	@Test
	void withAKnowledgeBaseTheIndexIsSearched() throws Exception {
		when(index.search(anyString(), anyInt(), any())).thenReturn(List.of());

		dao.search("invoices", 10, of(List.of("kb-1")));

		verify(index).search(anyString(), anyInt(), any());
	}

	/** What a search finds of a document whose parent the user may not read is left out of what it gives. */
	@Test
	void theChildsOfADocumentTheUserCannotReadAreNotGiven() {
		when(parents.hiddenByParents(List.of("ticket", "attachment"), List.of(1))).thenReturn(Set.of("attachment"));
		final ReadableParentsFilter filter = new ReadableParentsFilter(parents);

		final AIDocumentsSet kept = filter.filter(found("ticket", "attachment"), List.of(1));
		assertEquals(List.of("ticket"), kept.getDocumentItems().stream().map(AIDocumentReferenceItem::getCode).toList());
		// a search the ACL does not filter is an administrator's: nothing is asked
		assertEquals(2, filter.filter(found("ticket", "attachment"), null).getDocumentItems().size());
	}

	private static AIDocumentsSet found(String... codes) {
		final AIDocumentsSet found = new AIDocumentsSet();
		for (String code : codes) {
			final AIDocumentReferenceItem item = new AIDocumentReferenceItem();
			item.setCode(code);
			found.getDocumentItems().add(item);
		}
		return found;
	}
}
