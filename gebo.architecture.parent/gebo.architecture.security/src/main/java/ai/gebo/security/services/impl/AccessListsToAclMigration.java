/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.security.services.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.bson.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.mapping.MongoPersistentEntity;
import org.springframework.data.mongodb.core.mapping.MongoPersistentProperty;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.acl.IGAclMigrationStep;
import ai.gebo.model.IGObjectWithSecurity;

/**
 * The one-time passage of an installation to the ACL-only model.
 *
 * <p>
 * Before it, who could use a record was written in its access lists
 * ({@code accessibleToAll}, {@code accessibleUsers}, {@code accessibleGroups});
 * now only its ACL ({@code aclAliases}) is read. At the first start on this
 * version, for every stored kind of record that has both:
 * </p>
 * <ol>
 * <li>a record <b>whose ACL is null or empty</b> gets the ACL its lists stood
 * for: the grants its kind checks, for everyone when the flag was set and for
 * each user and group listed. A record that already has an ACL is not touched,
 * and neither are the lists, which stay as they were, unread. The same is done
 * on the secured records embedded in it (the tools of an MCP client, the rows of
 * the deep search settings); an embedded record with neither lists nor ACL takes
 * the ACL of the record it is in, when its kind inherits;</li>
 * <li>then, in the kinds that have a parent, a record still without ACL takes
 * its parent's;</li>
 * <li>then the modules' own steps run ({@link IGAclMigrationStep}).</li>
 * </ol>
 * <p>
 * Each collection and each step is recorded when it ends without an error
 * ({@value #STATE_COLLECTION}) and never done again: an ACL an administrator
 * empties afterwards stays empty. What fails is logged and tried again at the
 * next start.
 * </p>
 */
@Component
public class AccessListsToAclMigration {
	private static final Logger LOGGER = LoggerFactory.getLogger(AccessListsToAclMigration.class);
	/** Where the collections and the steps already migrated are recorded. */
	public static final String STATE_COLLECTION = "gebo_acl_only_migration";
	static final String LISTS = "lists:";
	static final String PARENTS = "parents:";
	static final String STEP = "step:";
	static final String ACL_FIELD = "aclAliases";
	static final String INHERITED_FIELD = "aclInherited";
	/** A hierarchy deeper than this is not a hierarchy: the parents pass stops. */
	static final int MAX_PASSES = 64;
	private final ObjectProvider<MongoOperations> mongoProvider;
	private final ObjectProvider<IGAclLifecycle> lifecycleProvider;
	private final ObjectProvider<IGAclMigrationStep> steps;

	public AccessListsToAclMigration(ObjectProvider<MongoOperations> mongoProvider,
			ObjectProvider<IGAclLifecycle> lifecycleProvider, ObjectProvider<IGAclMigrationStep> steps) {
		this.mongoProvider = mongoProvider;
		this.lifecycleProvider = lifecycleProvider;
		this.steps = steps;
	}

	@EventListener(ApplicationReadyEvent.class)
	public void onApplicationReady() {
		try {
			migrate();
		} catch (RuntimeException e) {
			LOGGER.error("The passage of the access lists to the ACLs stopped: it is tried again at the next start", e);
		}
	}

	/** What a run did, by collection or step. */
	public Map<String, Long> migrate() {
		final Map<String, Long> done = new LinkedHashMap<>();
		final MongoOperations mongo = mongoProvider.getIfAvailable();
		final IGAclLifecycle lifecycle = lifecycleProvider.getIfAvailable();
		if (mongo == null || lifecycle == null) {
			LOGGER.debug("Access lists migration skipped: database available: {}, ACL rules available: {}",
					mongo != null, lifecycle != null);
			return done;
		}
		final List<MongoPersistentEntity<?>> kinds = securedKinds(mongo);
		LOGGER.debug("Access lists migration: {} stored kinds of records carry an ACL", kinds.size());
		for (MongoPersistentEntity<?> kind : kinds) {
			if (IGObjectWithSecurity.class.isAssignableFrom(kind.getType()) || !embeddedSecured(kind).isEmpty()) {
				once(mongo, LISTS + kind.getCollection(), done, () -> transcode(mongo, lifecycle, kind));
			}
		}
		inheritAcrossKinds(mongo, lifecycle, kinds, done);
		for (IGAclMigrationStep step : steps) {
			once(mongo, STEP + step.getId(), done, step::migrate);
		}
		if (!done.isEmpty()) {
			LOGGER.info("Passage to the ACL-only model, records changed by collection or step: {}", done);
		}
		return done;
	}

	private interface Work {
		long run();
	}

	/** Runs the work unless it is recorded as done, and records it when it ends without an error. */
	private void once(MongoOperations mongo, String id, Map<String, Long> done, Work work) {
		if (mongo.exists(Query.query(Criteria.where("_id").is(id)), STATE_COLLECTION)) {
			LOGGER.debug("Access lists migration: {} already done", id);
			return;
		}
		try {
			final long changed = work.run();
			mongo.save(new Document("_id", id).append("done", new Date()).append("changed", changed), STATE_COLLECTION);
			done.put(id, changed);
			LOGGER.info("Passage to the ACL-only model: {} done, {} records changed", id, changed);
		} catch (RuntimeException e) {
			LOGGER.error("Passage to the ACL-only model: " + id + " failed, it is tried again at the next start", e);
		}
	}

	/**
	 * Step 2 over the kinds that have a parent. The parent of a record is often of
	 * another kind (a data source's is a project, a project's a knowledge base), kept
	 * in another collection that may come later in the list: the kinds are gone
	 * through again until a whole round changes nothing, and only then recorded as
	 * done. A kind whose pass fails is left out and tried again at the next start.
	 */
	private void inheritAcrossKinds(MongoOperations mongo, IGAclLifecycle lifecycle,
			List<MongoPersistentEntity<?>> kinds, Map<String, Long> done) {
		final Map<MongoPersistentEntity<?>, Long> pending = new LinkedHashMap<>();
		for (MongoPersistentEntity<?> kind : kinds) {
			if (!lifecycle.isHierarchical(kind.getType())) {
				continue;
			}
			if (mongo.exists(Query.query(Criteria.where("_id").is(PARENTS + kind.getCollection())), STATE_COLLECTION)) {
				LOGGER.debug("Access lists migration: {} already done", PARENTS + kind.getCollection());
				continue;
			}
			pending.put(kind, 0L);
		}
		for (int round = 0; round < MAX_PASSES && !pending.isEmpty(); round++) {
			long inRound = 0;
			for (MongoPersistentEntity<?> kind : new ArrayList<>(pending.keySet())) {
				try {
					final long changed = inherit(mongo, lifecycle, kind);
					pending.merge(kind, changed, Long::sum);
					inRound += changed;
				} catch (RuntimeException e) {
					pending.remove(kind);
					LOGGER.error("Passage to the ACL-only model: " + PARENTS + kind.getCollection()
							+ " failed, it is tried again at the next start", e);
				}
			}
			LOGGER.debug("Access lists migration: round {} over the kinds with a parent, {} records changed", round,
					inRound);
			if (inRound == 0) {
				break;
			}
		}
		pending.forEach((kind, changed) -> {
			final String id = PARENTS + kind.getCollection();
			mongo.save(new Document("_id", id).append("done", new Date()).append("changed", changed), STATE_COLLECTION);
			done.put(id, changed);
			LOGGER.info("Passage to the ACL-only model: {} done, {} records changed", id, changed);
		});
	}

	/** The stored kinds of records that carry an ACL, one per collection. */
	private static List<MongoPersistentEntity<?>> securedKinds(MongoOperations mongo) {
		final Map<String, MongoPersistentEntity<?>> byCollection = new LinkedHashMap<>();
		for (MongoPersistentEntity<?> entity : mongo.getConverter().getMappingContext().getPersistentEntities()) {
			final Class<?> type = entity.getType();
			if (!IAclGrantedResource.class.isAssignableFrom(type) || type.isInterface()
					|| java.lang.reflect.Modifier.isAbstract(type.getModifiers())
					|| !entity.isAnnotationPresent(org.springframework.data.mongodb.core.mapping.Document.class)
					|| !entity.hasIdProperty()) {
				continue;
			}
			byCollection.putIfAbsent(entity.getCollection(), entity);
		}
		return new ArrayList<>(byCollection.values());
	}

	/** The properties of the kind holding a collection of secured records of their own. */
	private static List<MongoPersistentProperty> embeddedSecured(MongoPersistentEntity<?> kind) {
		final List<MongoPersistentProperty> found = new ArrayList<>();
		kind.doWithProperties((MongoPersistentProperty property) -> {
			final Class<?> component = property.isCollectionLike() ? property.getComponentType() : null;
			if (component != null && IAclGrantedResource.class.isAssignableFrom(component)
					&& IGObjectWithSecurity.class.isAssignableFrom(component)) {
				found.add(property);
			}
		});
		return found;
	}

	private static Criteria withoutAcl() {
		return new Criteria().orOperator(Criteria.where(ACL_FIELD).exists(false), Criteria.where(ACL_FIELD).is(null),
				Criteria.where(ACL_FIELD).size(0));
	}

	/** Step 1 on a collection: the lists of the records without ACL become their ACL. */
	private long transcode(MongoOperations mongo, IGAclLifecycle lifecycle, MongoPersistentEntity<?> kind) {
		final List<MongoPersistentProperty> embedded = embeddedSecured(kind);
		final boolean ownLists = IGObjectWithSecurity.class.isAssignableFrom(kind.getType());
		// with embedded secured records every record is read: their lists are not at the top
		final Query query = embedded.isEmpty()
				? Query.query(new Criteria().andOperator(withoutAcl(),
						new Criteria().orOperator(Criteria.where("accessibleToAll").is(true),
								Criteria.where("accessibleUsers.0").exists(true),
								Criteria.where("accessibleGroups.0").exists(true))))
				: new Query();
		long changed = 0;
		for (Object record : mongo.find(query, kind.getType(), kind.getCollection())) {
			final Update update = new Update();
			boolean touched = false;
			final IAclGrantedResource resource = (IAclGrantedResource) record;
			if (ownLists && fromLists(lifecycle, resource)) {
				update.set(ACL_FIELD, resource.getAclAliases());
				if (resource instanceof IAclInheritingResource inheriting) {
					// lists that said what the parent's say were no choice of its own: it follows the parent
					final boolean asTheParent = sameAsTheParent(lifecycle, resource);
					inheriting.setAclInherited(asTheParent);
					update.set(INHERITED_FIELD, asTheParent);
					if (asTheParent) {
						LOGGER.debug("Access lists migration: {} {} had the lists of its parent, it follows it",
								kind.getType().getSimpleName(), kind.getIdentifierAccessor(record).getIdentifier());
					}
				}
				touched = true;
			}
			for (MongoPersistentProperty property : embedded) {
				final Object value = kind.getPropertyAccessor(record).getProperty(property);
				if (value instanceof Collection<?> rows && embedded(lifecycle, resource, rows)) {
					update.set(property.getFieldName(), value);
					touched = true;
				}
			}
			if (touched) {
				final Object id = kind.getIdentifierAccessor(record).getIdentifier();
				mongo.updateFirst(Query.query(Criteria.where("_id").is(id)), update, kind.getType(),
						kind.getCollection());
				changed++;
				LOGGER.debug("Access lists migration: {} {} has its ACL from its lists, {} aliases",
						kind.getType().getSimpleName(), id,
						resource.getAclAliases() != null ? resource.getAclAliases().size() : 0);
			}
		}
		return changed;
	}

	/**
	 * Whether the ACL a record just took from its lists is the one its parent ends
	 * the migration with: such a record is marked as inheriting, so that a later
	 * change of the parent reaches it. A root, and a record whose lists differ from
	 * its parent's, keep the ACL as their own.
	 */
	private static boolean sameAsTheParent(IGAclLifecycle lifecycle, IAclGrantedResource resource) {
		if (!lifecycle.isHierarchical(resource.getClass())) {
			return false;
		}
		final IAclGrantedResource parent = lifecycle.parentOf(resource);
		if (parent == null) {
			return false;
		}
		final List<Integer> ofTheParent = lifecycle.aliasesOnceMigrated(parent);
		return !ofTheParent.isEmpty() && IGAclLifecycle.sameAcl(resource.getAclAliases(), ofTheParent);
	}

	/** Gives the record the ACL of its lists when it has none; true when it now has one. */
	private static boolean fromLists(IGAclLifecycle lifecycle, IAclGrantedResource resource) {
		if (!(resource instanceof IGObjectWithSecurity lists)
				|| (resource.getAclAliases() != null && !resource.getAclAliases().isEmpty())) {
			return false;
		}
		final List<Integer> aliases = lifecycle.aliasesOfLegacyLists(resource, lists.getAccessibleToAll(),
				lists.getAccessibleUsers(), lists.getAccessibleGroups());
		if (aliases.isEmpty()) {
			return false;
		}
		resource.setAclAliases(aliases);
		if (resource instanceof IAclInheritingResource inheriting) {
			inheriting.setAclInherited(Boolean.FALSE);
		}
		return true;
	}

	/** The embedded records of an owner: their lists, else the owner's ACL where their kind inherits. */
	private static boolean embedded(IGAclLifecycle lifecycle, IAclGrantedResource owner, Collection<?> rows) {
		boolean changed = false;
		for (Object row : rows) {
			if (!(row instanceof IAclGrantedResource secured)
					|| (secured.getAclAliases() != null && !secured.getAclAliases().isEmpty())) {
				continue;
			}
			if (fromLists(lifecycle, secured)) {
				changed = true;
			} else if (secured instanceof IAclInheritingResource inheriting && IGAclLifecycle.inherit(secured, owner)) {
				inheriting.setAclInherited(Boolean.TRUE);
				changed = true;
			}
		}
		return changed;
	}

	/** Step 2 on a collection: the records still without ACL take their parent's, level after level. */
	private long inherit(MongoOperations mongo, IGAclLifecycle lifecycle, MongoPersistentEntity<?> kind) {
		long changed = 0;
		for (int pass = 0; pass < MAX_PASSES; pass++) {
			long inPass = 0;
			for (Object record : mongo.find(Query.query(withoutAcl()), kind.getType(), kind.getCollection())) {
				final IAclGrantedResource resource = (IAclGrantedResource) record;
				if (!lifecycle.inheritFromParent(resource)) {
					continue;
				}
				final Object id = kind.getIdentifierAccessor(record).getIdentifier();
				final Update update = new Update().set(ACL_FIELD, resource.getAclAliases());
				if (resource instanceof IAclInheritingResource) {
					update.set(INHERITED_FIELD, Boolean.TRUE);
				}
				mongo.updateFirst(Query.query(Criteria.where("_id").is(id)), update, kind.getType(),
						kind.getCollection());
				inPass++;
				LOGGER.debug("Access lists migration: {} {} takes the ACL of its parent",
						kind.getType().getSimpleName(), id);
			}
			changed += inPass;
			if (inPass == 0) {
				break;
			}
		}
		return changed;
	}
}
