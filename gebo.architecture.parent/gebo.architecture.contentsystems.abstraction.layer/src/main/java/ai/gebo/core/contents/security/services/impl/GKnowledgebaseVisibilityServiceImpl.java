/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.services.impl;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.AggregationOptions;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import org.springframework.stereotype.Service;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclGrantedAccessor;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.core.contents.security.services.IGKnowledgebaseVisibilityService;
import ai.gebo.core.contents.security.services.VirtualFilesystemQuery;
import ai.gebo.knlowledgebase.model.contents.DocumentsHierarchy;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.DocumentReferenceRepository;
import ai.gebo.knowledgebase.repositories.KnowledgeBaseRepository;
import ai.gebo.knowledgebase.repositories.ProjectRepository;
import ai.gebo.knowledgebase.repositories.VirtualFolderRepository;
import ai.gebo.knowledgebase.repositories.access.DocumentParentsAccess;
import ai.gebo.security.model.UserInfos;
import ai.gebo.security.services.IGSecurityService;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;

/**
 * Service implementation for managing the visibility of knowledge bases. AI
 * generated comments
 */
@Service
@AllArgsConstructor
public class GKnowledgebaseVisibilityServiceImpl implements IGKnowledgebaseVisibilityService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GKnowledgebaseVisibilityServiceImpl.class);

	/** Where a page of a folder keeps, while it is read, the parent of each document. */
	private static final String LISTED_PARENT = "listedParent";

	// Repository for accessing knowledge base data
	final KnowledgeBaseRepository kbRepository;
	// Security service for managing access control
	final IGSecurityService securityService;

	final ProjectRepository pjRepository;

	final IGPersistentObjectManager persistentObjectManager;
	final VirtualFolderRepository virtualFoldersRepository;
	final DocumentReferenceRepository documentsRepository;
	final MongoOperations mongoOperations;
	/** Hides the childs of the documents the user may not read. */
	final DocumentParentsAccess parentsAccess;

	/**
	 * Retrieves all knowledge bases that are visible to the current user.
	 *
	 * @return List of visible knowledge bases.
	 */
	@Override
	public List<GKnowledgeBase> allVisibleKnowledgebases() {
		return securityService.filterCanDoAction(kbRepository.findAll(), true, AclGrantType.READ);
	}

	/**
	 * Retrieves visible knowledge bases and their child knowledge bases based on
	 * provided root codes.
	 *
	 * @param rootkbCodes - List of root knowledge base codes.
	 * @return List of visible knowledge bases including children.
	 */
	@Override
	public List<GKnowledgeBase> visiblesAndChildKnowledgebases(List<String> rootkbCodes) {
		List<GKnowledgeBase> list = kbRepository.findByKnowledgeBaseCodesAndChildKnowledgeBases(rootkbCodes);
		return securityService.filterCanDoAction(list, true, AclGrantType.READ);
	}

	/**
	 * Retrieves personal knowledge bases of the current user.
	 *
	 * @return List of personal knowledge bases.
	 */
	@Override
	public List<GKnowledgeBase> getPersonalKnowledgebases() {
		UserInfos user = securityService.getCurrentUser();
		List<GKnowledgeBase> kb = kbRepository.findByUsername(user.getUsername());
		return securityService.filterAccessible(kb, false);
	}

	/**
	 * Retrieves visible root knowledge bases based on provided root codes.
	 *
	 * @param rootkbCodes - List of root knowledge base codes.
	 * @return List of visible root knowledge bases.
	 */
	@Override
	public List<GKnowledgeBase> visiblesRootKnowledgebases(List<String> rootkbCodes) {
		List<GKnowledgeBase> list = kbRepository.findByCodeInAndParentKnowledgebaseCodeIsNull(rootkbCodes);
		return securityService.filterCanDoAction(list, true, AclGrantType.READ);
	}

	/**
	 * Retrieves all visible root knowledge bases.
	 *
	 * @return List of all visible root knowledge bases.
	 */
	@Override
	public List<GKnowledgeBase> allVisibleRootKnowledgebases() {
		List<GKnowledgeBase> list = kbRepository.findByParentKnowledgebaseCodeIsNull();
		return securityService.filterCanDoAction(list, true, AclGrantType.READ);
	}

	@Override
	public List<GKnowledgeBase> getVisibleKnowledgeBaseByCodes(@NotNull @NotEmpty List<String> codes) {
		List<GKnowledgeBase> list = kbRepository.findAllById(codes);
		return securityService.filterCanDoAction(list, true, AclGrantType.READ);
	}

	@Override
	public List<GProject> getVisibleProjectsByKnowledgeBaseCode(@NotNull @NotEmpty String kbCode) {
		final List<GProject> list;
		try (Stream<GProject> stream = pjRepository.findByRootKnowledgeBaseCode(kbCode)) {
			list = stream.toList();
		}
		return securityService.filterCanDoAction(list, true, AclGrantType.READ);
	}

	@Override
	public List<GProject> getVisibleProjectsByParentProjectCode(@NotNull @NotEmpty String pjCode) {
		final List<GProject> list;
		try (Stream<GProject> stream = pjRepository.findByParentProjectCode(pjCode)) {
			list = stream.toList();
		}
		return securityService.filterCanDoAction(list, true, AclGrantType.READ);
	}

	@Override
	public List<GProjectEndpoint> getVisibleProjectsEndpointByParentProjectCode(@NotNull @NotEmpty String pjCode) {
		try {
			List<GProjectEndpoint> endpoints = persistentObjectManager
					.findAllByQbeSettingFunction(GProjectEndpoint.class, (endpoint) -> {
						endpoint.setParentProjectCode(pjCode);
					});
			return securityService.filterAclCanDoAction(endpoints, true, AclGrantType.READ);
		} catch (GeboPersistenceException e) {
			throw new RuntimeException("Exception accessing all endpoints child of: " + pjCode, e);
		} finally {
		}

	}

	@Override
	public List<GVirtualFolder> getVisibleProjectEndpointRootsByParentEndpoint(String code, String className) {
		boolean isAdmin = securityService.isCurrentUserAdmin();
		boolean useAcl = securityService.isContentAclEnforced();
		if (useAcl) {
			IAclGrantedAccessor aclInfos = securityService.getCurrentAclGrantedAccessor(AclGrantType.READ);
			try (Stream<GVirtualFolder> roots = virtualFoldersRepository
					.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndParentVirtualFolderCodeIsNullAndAclAliasesIn(
							className, code, aclInfos.getAllOwnedAclAliases())) {
				return roots.toList();
			}
		} else {
			try (Stream<GVirtualFolder> roots = virtualFoldersRepository
					.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndParentVirtualFolderCodeIsNull(
							className, code)) {
				return roots.toList();
			}
		}

	}

	@Override
	public List<GVirtualFolder> getVisibleChildVirtualFolders(String parentVirtualFolderCode) {
		boolean isAdmin = securityService.isCurrentUserAdmin();
		boolean useAcl = securityService.isContentAclEnforced();
		if (useAcl) {
			IAclGrantedAccessor aclInfos = securityService.getCurrentAclGrantedAccessor(AclGrantType.READ);
			try (Stream<GVirtualFolder> folders = virtualFoldersRepository
					.findByParentVirtualFolderCodeAndAclAliasesIn(parentVirtualFolderCode, aclInfos.getAllOwnedAclAliases())) {
				return folders.toList();
			}
		} else {
			try (Stream<GVirtualFolder> folders = virtualFoldersRepository
					.findByParentVirtualFolderCode(parentVirtualFolderCode)) {
				return folders.toList();
			}
		}

	}

	@Override
	public List<GDocumentReference> getVisibleChildDocuments(String parentVirtualFolderCode) {
		boolean isAdmin = securityService.isCurrentUserAdmin();
		boolean useAcl = securityService.isContentAclEnforced();
		if (useAcl) {
			IAclGrantedAccessor aclInfos = securityService.getCurrentAclGrantedAccessor(AclGrantType.READ);
			try (Stream<GDocumentReference> documents = documentsRepository
					.findByParentVirtualFolderCodeAndAclAliasesIn(parentVirtualFolderCode, aclInfos.getAllOwnedAclAliases())) {
				return DocumentsHierarchy.topLevel(
						parentsAccess.withReadableParents(documents.toList(), aclInfos.getAllOwnedAclAliases()));
			}
		} else {
			try (Stream<GDocumentReference> documents = documentsRepository
					.findByParentVirtualFolderCode(parentVirtualFolderCode)) {
				return DocumentsHierarchy.topLevel(documents.toList());
			}
		}
	}

	@Override
	public List<GDocumentReference> getVisibleChildDocumentsOfDocument(String parentDocumentCode) {
		final boolean useAcl = securityService.isContentAclEnforced();
		final List<Integer> aliases = useAcl
				? securityService.getCurrentAclGrantedAccessor(AclGrantType.READ).getAllOwnedAclAliases()
				: null;
		final List<GDocumentReference> childs;
		try (Stream<GDocumentReference> documents = useAcl
				? documentsRepository.findByParentDocumentCodeAndAclAliasesIn(parentDocumentCode, aliases)
				: documentsRepository.findByParentDocumentCode(parentDocumentCode)) {
			childs = useAcl ? parentsAccess.withReadableParents(documents.toList(), aliases) : documents.toList();
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("getVisibleChildDocumentsOfDocument(" + parentDocumentCode + ") ACL enforced:" + useAcl + " -> "
					+ childs.size());
		}
		return childs;
	}

	@Override
	public Page<GVirtualFolder> browseVisibleVirtualFolders(VirtualFilesystemQuery query, Pageable pageable) {
		return browse(query, visibleCriteria(query), pageable, GVirtualFolder.class);
	}

	@Override
	public Page<GDocumentReference> browseVisibleDocuments(VirtualFilesystemQuery query, Pageable pageable) {
		final Criteria criteria = visibleDocumentsCriteria(query);
		return criteria != null && query.isFolderListing() ? browseFolderDocuments(query, criteria, pageable)
				: browse(query, criteria, pageable, GDocumentReference.class);
	}

	@Override
	public long countVisibleDocuments(VirtualFilesystemQuery query) {
		final Criteria criteria = visibleDocumentsCriteria(query);
		final long count = criteria != null ? mongoOperations.count(new Query(criteria), GDocumentReference.class) : 0;
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("countVisibleDocuments(" + query + ") -> " + count);
		}
		return count;
	}

	/** A page of the objects of a type the user can see matching the query, by name. */
	private <T> Page<T> browse(VirtualFilesystemQuery query, Criteria criteria, Pageable pageable, Class<T> type) {
		if (criteria == null) {
			return new PageImpl<>(List.of(), pageable, 0);
		}
		final long total = mongoOperations.count(new Query(criteria), type);
		final List<T> items = mongoOperations
				.find(new Query(criteria).with(pageable).with(Sort.by(Sort.Order.asc("name"))), type);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("browse(" + type.getSimpleName() + ", " + query + ", page:" + pageable.getPageNumber() + " size:"
					+ pageable.getPageSize() + ") -> " + items.size() + " of " + total);
		}
		return new PageImpl<>(items, pageable, total);
	}

	/**
	 * A page of the documents a folder lists: without the childs of another of its
	 * documents, as {@link DocumentsHierarchy#topLevel} leaves them out of a whole
	 * listing. They are left out by the query, for the pages and the total to be right.
	 */
	private Page<GDocumentReference> browseFolderDocuments(VirtualFilesystemQuery query, Criteria criteria,
			Pageable pageable) {
		final String folder = notBlank(query.getParentVirtualFolderCode()) ? query.getParentVirtualFolderCode() : null;
		final AggregationOperation parent = context -> new Document("$lookup",
				new Document("from", mongoOperations.getCollectionName(GDocumentReference.class))
						.append("localField", "parentDocumentCode").append("foreignField", "_id")
						.append("as", LISTED_PARENT));
		final AggregationOperation topLevel = context -> new Document("$match",
				new Document(LISTED_PARENT,
						new Document("$not", new Document("$elemMatch", new Document("hasChilds", true)
								.append("deleted", new Document("$ne", true)).append("parentVirtualFolderCode", folder)))));
		final List<Document> counted = mongoOperations.aggregate(
				Aggregation.newAggregation(Aggregation.match(criteria), parent, topLevel,
						context -> new Document("$count", "total")),
				GDocumentReference.class, Document.class).getMappedResults();
		final long total = counted.isEmpty() ? 0 : ((Number) counted.get(0).get("total")).longValue();
		final List<GDocumentReference> items = total == 0 ? List.of()
				: mongoOperations.aggregate(
						Aggregation.newAggregation(Aggregation.match(criteria),
								Aggregation.sort(pageable.getSort().and(Sort.by(Sort.Order.asc("name")))), parent,
								topLevel, Aggregation.skip(pageable.getOffset()), Aggregation.limit(pageable.getPageSize()),
								context -> new Document("$project", new Document(LISTED_PARENT, 0)))
								.withOptions(AggregationOptions.builder().allowDiskUse(true).build()),
						GDocumentReference.class, GDocumentReference.class).getMappedResults();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("browseFolderDocuments(" + query + ", page:" + pageable.getPageNumber() + " size:"
					+ pageable.getPageSize() + ") -> " + items.size() + " of " + total);
		}
		return new PageImpl<>(items, pageable, total);
	}

	/**
	 * As {@link #visibleCriteria}, for the documents: without the childs of those the
	 * user may not read.
	 */
	Criteria visibleDocumentsCriteria(VirtualFilesystemQuery query) {
		final Criteria criteria = visibleCriteria(query);
		if (criteria == null || !securityService.isContentAclEnforced()) {
			return criteria;
		}
		final Set<String> unreadable = parentsAccess.unreadableParents(criteria,
				securityService.getCurrentAclGrantedAccessor(AclGrantType.READ).getAllOwnedAclAliases());
		return unreadable.isEmpty() ? criteria
				: new Criteria().andOperator(criteria, Criteria.where("parentDocumentCode").nin(unreadable));
	}

	/**
	 * The criteria of the visible, not deleted, objects matching the query inside its
	 * knowledge bases (the user's ACL aliases when the platform uses them); null when
	 * the query names no knowledge base.
	 */
	Criteria visibleCriteria(VirtualFilesystemQuery query) {
		if (query == null || query.getKnowledgeBaseCodes() == null || query.getKnowledgeBaseCodes().isEmpty()) {
			return null;
		}
		final Criteria criteria = Criteria.where("rootKnowledgebaseCode").in(query.getKnowledgeBaseCodes())
				.and("deleted").ne(true);
		if (notBlank(query.getProjectCode())) {
			criteria.and("parentProjectCode").is(query.getProjectCode());
		}
		if (notBlank(query.getProjectEndpointCode())) {
			criteria.and("projectEndpointReference.code").is(query.getProjectEndpointCode());
		}
		if (notBlank(query.getParentVirtualFolderCode())) {
			criteria.and("parentVirtualFolderCode").is(query.getParentVirtualFolderCode());
		} else if (query.isRootsOnly()) {
			criteria.and("parentVirtualFolderCode").is(null);
		}
		if (notBlank(query.getParentDocumentCode())) {
			criteria.and("parentDocumentCode").is(query.getParentDocumentCode());
		}
		if (notBlank(query.getNameContains())) {
			criteria.and("name").regex(Pattern.quote(query.getNameContains().trim()), "i");
		}
		if (query.getUniqueIds() != null && !query.getUniqueIds().isEmpty()) {
			criteria.and("uniqueId").in(query.getUniqueIds());
		}
		if (query.getCodes() != null && !query.getCodes().isEmpty()) {
			criteria.and("code").in(query.getCodes());
		}
		final boolean useAcl = securityService.isContentAclEnforced();
		if (useAcl) {
			final IAclGrantedAccessor aclInfos = securityService.getCurrentAclGrantedAccessor(AclGrantType.READ);
			criteria.and("aclAliases").in(aclInfos.getAllOwnedAclAliases());
		}
		return criteria;
	}

	private static boolean notBlank(String value) {
		return value != null && !value.isBlank();
	}

	@Override
	public java.util.Set<String> readableDocumentCodes(java.util.Collection<String> documentCodes) {
		final java.util.Set<String> asked = new java.util.LinkedHashSet<>();
		if (documentCodes != null) {
			documentCodes.stream().filter(code -> code != null).forEach(asked::add);
		}
		if (asked.isEmpty() || !securityService.isContentAclEnforced()) {
			return asked;
		}
		final List<Integer> aliases = securityService.getCurrentAclGrantedAccessor(AclGrantType.READ)
				.getAllOwnedAclAliases();
		final java.util.Set<String> readable = new java.util.LinkedHashSet<>();
		documentsRepository.findDocumentReferenceViewByCodeInAndAclAliasesIn(new java.util.ArrayList<>(asked), aliases)
				.forEach(view -> readable.add(view.getCode()));
		readable.removeAll(parentsAccess.hiddenByParents(readable, aliases));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("readableDocumentCodes: " + readable.size() + " of " + asked.size()
					+ " documents are readable by the current user");
		}
		return readable;
	}

}
