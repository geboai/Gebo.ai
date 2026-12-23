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

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.mapping.MongoPersistentEntity;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import ai.gebo.acl.IGAclMigrationStep;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;

/**
 * The folders and the documents published before the ACL-only model: those
 * without an ACL take the one of their data source, as a publication now gives
 * it to them going down the folders. They are readable at once by who the data
 * source is for; their chunks get the same ACL when the data source is published
 * again, a document whose ACL changed being ingested again.
 * <p>
 * A folder or a document that has an ACL (set by a connector from the source
 * system) is not touched.
 * </p>
 */
@Component
public class PublishedContentsAclMigrationStep implements IGAclMigrationStep {
	private static final Logger LOGGER = LoggerFactory.getLogger(PublishedContentsAclMigrationStep.class);
	private final MongoOperations mongo;

	public PublishedContentsAclMigrationStep(MongoOperations mongo) {
		this.mongo = mongo;
	}

	@Override
	public String getId() {
		return "published-contents-take-the-data-source-acl";
	}

	@Override
	public long migrate() {
		long changed = 0;
		for (MongoPersistentEntity<?> kind : mongo.getConverter().getMappingContext().getPersistentEntities()) {
			final Class<?> type = kind.getType();
			if (!GProjectEndpoint.class.isAssignableFrom(type)
					|| java.lang.reflect.Modifier.isAbstract(type.getModifiers())
					|| !kind.isAnnotationPresent(org.springframework.data.mongodb.core.mapping.Document.class)) {
				continue;
			}
			final Query withAcl = Query.query(Criteria.where("aclAliases.0").exists(true));
			for (Object record : mongo.find(withAcl, type, kind.getCollection())) {
				final GProjectEndpoint endpoint = (GProjectEndpoint) record;
				final long folders = stamp(endpoint, GVirtualFolder.class);
				final long documents = stamp(endpoint, GDocumentReference.class);
				changed += folders + documents;
				LOGGER.debug("Data source {} ({}): {} folders and {} documents without ACL took its ACL",
						endpoint.getCode(), type.getSimpleName(), folders, documents);
			}
		}
		return changed;
	}

	private long stamp(GProjectEndpoint endpoint, Class<?> contents) {
		final List<Integer> acl = endpoint.getAclAliases();
		final Criteria ofTheSource = Criteria.where("projectEndpointReference.code").is(endpoint.getCode())
				.and("projectEndpointReference.className").is(endpoint.getClass().getName());
		final Criteria withoutAcl = new Criteria().orOperator(Criteria.where("aclAliases").exists(false),
				Criteria.where("aclAliases").is(null), Criteria.where("aclAliases").size(0));
		return mongo.updateMulti(Query.query(new Criteria().andOperator(ofTheSource, withoutAcl)),
				new Update().set("aclAliases", acl), contents).getModifiedCount();
	}
}
