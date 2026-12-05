/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.systems.abstraction.layer.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.mapping.MongoPersistentEntity;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;

import ai.gebo.acl.IGAclMigrationNotice;
import ai.gebo.acl.IGAclMigrationStep;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.systems.abstraction.layer.model.ContentHandshakeData;

/**
 * Tells the administrators, once, which data sources have to be published again
 * after the passage to the ACL-only model: the chunks ingested before it carry
 * no ACL, so what a data source published is found by the administrators only
 * until its next publication, which ingests each of its documents again once.
 * <p>
 * When to publish stays the administrators' choice: an ingestion costs embedding
 * calls. An installation with no published document is told nothing, and neither
 * is one whose ingestions all recorded the ACL of their chunks already: it was
 * on the ACLs before, and its chunks carry them.
 * </p>
 */
@Component
public class RepublicationNoticeAclMigrationStep implements IGAclMigrationStep {
	private static final Logger LOGGER = LoggerFactory.getLogger(RepublicationNoticeAclMigrationStep.class);
	/** The key the notice is told with. */
	public static final String NOTICE_KEY = "publish-the-data-sources-again";
	private final MongoOperations mongo;
	private final ObjectProvider<IGAclMigrationNotice> notice;

	public RepublicationNoticeAclMigrationStep(MongoOperations mongo, ObjectProvider<IGAclMigrationNotice> notice) {
		this.mongo = mongo;
		this.notice = notice;
	}

	@Override
	public String getId() {
		return "tell-which-data-sources-to-publish-again";
	}

	@Override
	public long migrate() {
		final boolean ingestedWithoutAcl = mongo.exists(
				Query.query(new Criteria().orOperator(Criteria.where("aclAliases").exists(false),
						Criteria.where("aclAliases").is(null))),
				ContentHandshakeData.class);
		if (!ingestedWithoutAcl) {
			LOGGER.debug("Every ingestion recorded the ACL of its chunks: nothing to publish again");
			return 0;
		}
		final List<String> toPublish = new ArrayList<>();
		for (MongoPersistentEntity<?> kind : mongo.getConverter().getMappingContext().getPersistentEntities()) {
			final Class<?> type = kind.getType();
			if (!GProjectEndpoint.class.isAssignableFrom(type)
					|| java.lang.reflect.Modifier.isAbstract(type.getModifiers())
					|| !kind.isAnnotationPresent(org.springframework.data.mongodb.core.mapping.Document.class)) {
				continue;
			}
			for (Object record : mongo.findAll(type, kind.getCollection())) {
				final GProjectEndpoint endpoint = (GProjectEndpoint) record;
				final boolean published = mongo.exists(
						Query.query(Criteria.where("projectEndpointReference.code").is(endpoint.getCode())
								.and("projectEndpointReference.className").is(endpoint.getClass().getName())),
						GDocumentReference.class);
				LOGGER.debug("Data source {} ({}): {}", endpoint.getCode(), type.getSimpleName(),
						published ? "has published documents, to publish again" : "no published document");
				if (published) {
					toPublish.add(describe(endpoint));
				}
			}
		}
		if (toPublish.isEmpty()) {
			LOGGER.debug("No data source with published documents: nothing to tell the administrators");
			return 0;
		}
		toPublish.sort(String.CASE_INSENSITIVE_ORDER);
		final String summary = "Publish the data sources again";
		final String detail = "This version reads the contents of the knowledge bases by their access lists. "
				+ "What was published before the upgrade is found by the administrators only, until its data source "
				+ "is published again: that publication reads each of its documents again once. "
				+ "Data sources to publish again (" + toPublish.size() + "): " + String.join("; ", toPublish) + ".";
		LOGGER.warn("{}. {}", summary, detail);
		final IGAclMigrationNotice teller = notice.getIfAvailable();
		if (teller == null) {
			LOGGER.debug("Nothing here reaches the administrators: the notice stays in the log");
		} else {
			teller.tellAdministrators(NOTICE_KEY, summary, detail);
		}
		return toPublish.size();
	}

	/** A data source as an administrator finds it: its name, under its knowledge base and project. */
	private String describe(GProjectEndpoint endpoint) {
		final GProject project = endpoint.getParentProjectCode() != null
				? mongo.findById(endpoint.getParentProjectCode(), GProject.class)
				: null;
		final GKnowledgeBase knowledgeBase = project != null && project.getRootKnowledgeBaseCode() != null
				? mongo.findById(project.getRootKnowledgeBaseCode(), GKnowledgeBase.class)
				: null;
		final StringBuilder text = new StringBuilder();
		if (knowledgeBase != null) {
			text.append(name(knowledgeBase.getDescription(), knowledgeBase.getCode())).append(" / ");
		}
		if (project != null) {
			text.append(name(project.getDescription(), project.getCode())).append(" / ");
		}
		return text.append(name(endpoint.getDescription(), endpoint.getCode())).toString();
	}

	private static String name(String description, String code) {
		return description != null && !description.isBlank() ? description : code;
	}
}
