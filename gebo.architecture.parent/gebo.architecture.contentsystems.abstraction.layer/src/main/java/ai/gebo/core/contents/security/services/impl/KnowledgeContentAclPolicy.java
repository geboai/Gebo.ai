/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.core.contents.security.services.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.acl.IGAclClassPolicy;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.KnowledgeBaseRepository;
import ai.gebo.knowledgebase.repositories.ProjectRepository;
import ai.gebo.systems.abstraction.layer.IGKnowledgeBaseHierarchyLookupService;

/**
 * The hierarchy of the knowledge contents, as far as their configuration goes:
 * knowledge base, project (and its sub-projects), data source. A project created
 * without an ACL takes its knowledge base's, a data source its project's; when
 * the ACL of one of them changes, those below that took it take the new one.
 *
 * <p>
 * The folders and the documents below a data source take its ACL when the data
 * source is published, not here: they are too many to rewrite at a change, and a
 * changed ACL has to reach their chunks, which only an ingestion writes.
 * </p>
 *
 * <p>
 * A service can keep its data sources in a database of its own, apart from the one
 * of the projects: a parent not found here is asked to the service that owns it.
 * The copy down of a changed ACL reaches only what this service stores; a data
 * source stored elsewhere takes its project's again as each of its ingestions
 * starts.
 * </p>
 */
@Component
public class KnowledgeContentAclPolicy implements IGAclClassPolicy {
	private static final Logger LOGGER = LoggerFactory.getLogger(KnowledgeContentAclPolicy.class);
	private final KnowledgeBaseRepository knowledgeBases;
	private final ProjectRepository projects;
	// a provider: the persistence manager applies the ACL rules, which ask this policy
	private final ObjectProvider<IGPersistentObjectManager> persistence;
	private final ObjectProvider<IGKnowledgeBaseHierarchyLookupService> hierarchy;

	public KnowledgeContentAclPolicy(KnowledgeBaseRepository knowledgeBases, ProjectRepository projects,
			ObjectProvider<IGPersistentObjectManager> persistence,
			ObjectProvider<IGKnowledgeBaseHierarchyLookupService> hierarchy) {
		this.knowledgeBases = knowledgeBases;
		this.projects = projects;
		this.persistence = persistence;
		this.hierarchy = hierarchy;
	}

	@Override
	public boolean supports(IAclGrantedResource resource) {
		return resource instanceof GKnowledgeBase || resource instanceof GProject
				|| resource instanceof GProjectEndpoint;
	}

	@Override
	public boolean isHierarchical(Class<?> type) {
		return GProject.class.isAssignableFrom(type) || GProjectEndpoint.class.isAssignableFrom(type);
	}

	/**
	 * {@inheritDoc}
	 *
	 * @throws IllegalStateException when the service that owns the parent does not
	 *                               answer: not knowing the parent is not having none
	 */
	@Override
	public IAclGrantedResource parentOf(IAclGrantedResource resource) {
		if (resource instanceof GProject project) {
			if (project.getParentProjectCode() != null && !project.getParentProjectCode().isBlank()) {
				return projectOf(project.getParentProjectCode());
			}
			return project.getRootKnowledgeBaseCode() != null ? knowledgeBaseOf(project.getRootKnowledgeBaseCode())
					: null;
		}
		if (resource instanceof GProjectEndpoint endpoint) {
			return endpoint.getParentProjectCode() != null ? projectOf(endpoint.getParentProjectCode()) : null;
		}
		// a knowledge base is a root, also when it names a parent knowledge base
		return null;
	}

	private interface Reading<T> {
		T read(IGKnowledgeBaseHierarchyLookupService owner) throws GeboPersistenceException;
	}

	private GProject projectOf(String code) {
		return projects.findById(code).orElseGet(() -> fromItsOwner("project", code, x -> x.readProjectByCode(code)));
	}

	private GKnowledgeBase knowledgeBaseOf(String code) {
		return knowledgeBases.findById(code)
				.orElseGet(() -> fromItsOwner("knowledge base", code, x -> x.readKnowledgeBaseByCode(code)));
	}

	/** A parent this service does not store, from the service that owns it; null when it does not exist. */
	private <T> T fromItsOwner(String kind, String code, Reading<T> reading) {
		final IGKnowledgeBaseHierarchyLookupService owner = hierarchy.getIfAvailable();
		if (owner == null) {
			LOGGER.debug("The {} {} is not stored here and no other service is known to own it", kind, code);
			return null;
		}
		try {
			final T found = reading.read(owner);
			LOGGER.debug("The {} {} is not stored here, asked to its owner: {}", kind, code,
					found != null ? "found" : "it does not exist");
			return found;
		} catch (GeboPersistenceException e) {
			throw new IllegalStateException("Cannot read the " + kind + " " + code + " to know its ACL", e);
		}
	}

	@Override
	public List<? extends IAclInheritingResource> childrenOf(IAclGrantedResource resource) {
		final List<IAclInheritingResource> children = new ArrayList<>();
		if (resource instanceof GKnowledgeBase knowledgeBase && knowledgeBase.getCode() != null) {
			try (Stream<GProject> stream = projects.findByRootKnowledgeBaseCode(knowledgeBase.getCode())) {
				// its sub-projects hang under their project, not under the knowledge base
				stream.filter(
						project -> project.getParentProjectCode() == null || project.getParentProjectCode().isBlank())
						.forEach(children::add);
			}
		} else if (resource instanceof GProject project && project.getCode() != null) {
			try (Stream<GProject> stream = projects.findByParentProjectCode(project.getCode())) {
				stream.forEach(children::add);
			}
			children.addAll(endpointsOf(project.getCode()));
		}
		LOGGER.debug("{} {} has {} children in the ACL hierarchy", resource.getClass().getSimpleName(),
				resource instanceof ai.gebo.model.base.GBaseObject object ? object.getCode() : "", children.size());
		return children;
	}

	/** The data sources of a project, of every type. */
	private List<GProjectEndpoint> endpointsOf(String projectCode) {
		final IGPersistentObjectManager manager = persistence.getIfAvailable();
		if (manager == null) {
			return List.of();
		}
		try {
			return manager.findAllByQbeSettingFunction(GProjectEndpoint.class,
					endpoint -> endpoint.setParentProjectCode(projectCode));
		} catch (GeboPersistenceException e) {
			throw new IllegalStateException("Cannot read the data sources of project " + projectCode, e);
		}
	}

	@Override
	public void store(IAclInheritingResource child) {
		if (child instanceof GProject project) {
			projects.save(project);
			return;
		}
		if (child instanceof GProjectEndpoint endpoint) {
			final IGPersistentObjectManager manager = persistence.getIfAvailable();
			if (manager == null) {
				throw new IllegalStateException("No persistence manager to store data source " + endpoint.getCode());
			}
			try {
				// through the manager, which knows the repository of each data source type; the
				// rules it applies find the ACL already equal to the parent's and change nothing
				manager.update(endpoint);
			} catch (GeboPersistenceException e) {
				throw new IllegalStateException("Cannot store data source " + endpoint.getCode(), e);
			}
			return;
		}
		throw new IllegalArgumentException("Not a child of the knowledge content hierarchy: " + child.getClass());
	}

	@Override
	public List<AclGrantType> legacyListsGrants(IAclGrantedResource resource) {
		// knowledge bases, projects and data sources are read: no check asks more of them
		return List.of(AclGrantType.READ);
	}

	@Override
	public List<AclGrantType> everyoneGrantsAtCreation(IAclGrantedResource resource) {
		// a knowledge base created without an ACL is readable by everyone; a personal one
		// is created with its owner's ACL and never gets here
		return resource instanceof GKnowledgeBase ? List.of(AclGrantType.READ) : List.of();
	}
}
