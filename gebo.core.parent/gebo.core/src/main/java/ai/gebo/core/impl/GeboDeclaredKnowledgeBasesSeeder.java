/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.core.impl;

import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.persistence.GAbstractDeclaredEntitiesSeeder;
import ai.gebo.core.config.GeboKnowledgeBaseHierarchyConfig;
import org.springframework.beans.factory.annotation.Autowired;
import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GAclEntry;
import ai.gebo.acl.IAclAliasesDao;
import ai.gebo.acl.IAclGrantedAccess;
import ai.gebo.knlowledgebase.model.contents.GKnowledgeBase;
import java.util.List;
import ai.gebo.knowledgebase.repositories.KnowledgeBaseRepository;

/**
 * Writes the knowledge bases declared under {@code ai.gebo.knowledgebases} into
 * the store at startup.
 *
 * <p>
 * First of the hierarchy, since a project names the knowledge base it belongs
 * to and a data source names the project.
 * </p>
 *
 * Gebo.ai comment agent
 */
@Service
public class GeboDeclaredKnowledgeBasesSeeder
		extends GAbstractDeclaredEntitiesSeeder<GKnowledgeBase, KnowledgeBaseRepository> {

	private final GeboKnowledgeBaseHierarchyConfig config;
	/**
	 * Field-injected and optional, as in the declared data sources seeder: a
	 * deployment without the ACL aliases store still starts, and a declared
	 * knowledge base then carries no ACL.
	 */
	@Autowired(required = false)
	private IAclAliasesDao aclAliasesDao;

	/**
	 * @param config             the declared hierarchy.
	 * @param repository         the knowledge base repository.
	 * @param applicationContext this bean's own context.
	 */
	public GeboDeclaredKnowledgeBasesSeeder(GeboKnowledgeBaseHierarchyConfig config,
			KnowledgeBaseRepository repository, ApplicationContext applicationContext) {
		super(repository, applicationContext);
		this.config = config;
	}

	@Override
	protected List<GKnowledgeBase> getDeclarations() {
		return config.getKnowledgebases();
	}

	@Override
	protected void setReadonly(GKnowledgeBase entity, Boolean value) {
		entity.setReadonly(value);
	}

	@Override
	protected Boolean getReadonly(GKnowledgeBase entity) {
		return entity.getReadonly();
	}

	@Override
	protected String describeKind() {
		return "knowledge base";
	}

	@Override
	public int getOrder() {
		return KNOWLEDGE_BASE_ORDER;
	}

	/**
	 * A declared knowledge base is part of the deployment, so it is readable by
	 * everyone unless the declaration says otherwise: {@code accessibleToAll} and
	 * the alias number of the everyone-read ACL entry, both applied only when left
	 * unset so an explicit restriction in the file is honoured.
	 */
	@Override
	protected void applyDeclarationDefaults(GKnowledgeBase kb) {
		if (kb.getAccessibleToAll() == null) {
			kb.setAccessibleToAll(Boolean.TRUE);
		}
		if (kb.getAclAliases() == null || kb.getAclAliases().isEmpty()) {
			List<Integer> everyoneRead = everyoneReadAliases();
			if (everyoneRead != null) {
				kb.setAclAliases(everyoneRead);
				LOGGER.debug("Declared knowledge base {}: no ACL declared, readable by everyone (aliases {})",
						kb.getCode(), everyoneRead);
			} else {
				LOGGER.debug("Declared knowledge base {}: no ACL declared and no ACL aliases store, left without ACL",
						kb.getCode());
			}
		}
	}

	/**
	 * The alias numbers of the everyone-read ACL entry, created when missing; null
	 * in a deployment without the ACL aliases store.
	 */
	private List<Integer> everyoneReadAliases() {
		if (aclAliasesDao == null) {
			return null;
		}
		List<Integer> aliases = aclAliasesDao.findAliasesByAclGrantedUniqueIdAndAclGrantType(
				IAclGrantedAccess.EVERYONE_ACL_UNIQUE_ID, AclGrantType.READ);
		if (aliases != null && !aliases.isEmpty()) {
			return aliases;
		}
		return List.of(aclAliasesDao.addAcl(GAclEntry.EVERYONE_READ_ACCESS));
	}
}
