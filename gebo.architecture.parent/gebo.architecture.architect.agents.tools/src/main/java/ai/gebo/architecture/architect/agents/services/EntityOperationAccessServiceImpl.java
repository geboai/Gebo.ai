/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.security.services.IGSecurityService;

/**
 * The platform's usual rule: an administrator, the creator of the entity, or
 * whoever its ACL grants {@link AclGrantType#WRITE}. An entity with no ACL is for
 * administrators and its creator. The REST service the form saves to checks the
 * user again, by its own rule.
 */
@Service
public class EntityOperationAccessServiceImpl implements IEntityOperationAccessService {
	private static final Logger LOGGER = LoggerFactory.getLogger(EntityOperationAccessServiceImpl.class);
	private final IGPersistentObjectManager persistentObjectManager;
	private final IGSecurityService securityService;

	public EntityOperationAccessServiceImpl(IGPersistentObjectManager persistentObjectManager,
			IGSecurityService securityService) {
		this.persistentObjectManager = persistentObjectManager;
		this.securityService = securityService;
	}

	@Override
	public boolean isCanChange(Class<? extends GBaseObject> type, String code) {
		final GBaseObject entity;
		try {
			entity = persistentObjectManager.findById(type, code);
		} catch (GeboPersistenceException e) {
			LOGGER.error("The entity of type:" + type.getName() + " code:" + code + " cannot be read", e);
			return false;
		}
		final boolean can = entity != null && isGranted(entity);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Entity of type:" + type.getName() + " code:" + code + " found:" + (entity != null)
					+ " may be changed by the current user:" + can);
		}
		return can;
	}

	private boolean isGranted(GBaseObject entity) {
		if (securityService.isCurrentUserAdmin()) {
			return true;
		}
		try {
			securityService.checkBeingCreator(entity);
			return true;
		} catch (SecurityException notTheCreator) {
			// not theirs: the ACL decides
		}
		return entity instanceof IAclGrantedResource resource
				&& securityService.isCanDoAction(resource, true, AclGrantType.WRITE);
	}
}
