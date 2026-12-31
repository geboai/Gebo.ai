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

import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;

/**
 * Gives a data source that inherits the ACL its project has now. A change of the
 * project's ACL is copied to the data sources stored with it; one kept by another
 * service, one declared in the configuration and one read by the scheduler are not
 * saved again before they are read, and would hand out the ACL of before.
 */
public final class DataSourceProjectAcl {
	private static final Logger LOGGER = LoggerFactory.getLogger(DataSourceProjectAcl.class);

	private DataSourceProjectAcl() {
	}

	/**
	 * Stores the ACL of its project on the data source, when it inherits and the ACL
	 * changed.
	 *
	 * @return the data source as it is stored now: the caller's instance may be older
	 *         and is not written back
	 * @throws GeboPersistenceException when the project cannot be read: its ACL is not
	 *                                  known
	 */
	public static GProjectEndpoint take(IGPersistentObjectManager persistence, IGAclLifecycle aclLifecycle,
			GProjectEndpoint dataSource) throws GeboPersistenceException {
		final GProjectEndpoint stored = persistence.findByReference(GObjectRef.of(dataSource), GProjectEndpoint.class);
		final List<Integer> before = stored.getAclAliases();
		try {
			aclLifecycle.beforeUpdate(stored, stored);
		} catch (IllegalStateException e) {
			throw new GeboPersistenceException("Cannot know the ACL of the data source " + dataSource.getCode(), e);
		}
		if (!IGAclLifecycle.sameAcl(before, stored.getAclAliases())) {
			persistence.update(stored);
			LOGGER.info("Data source " + dataSource.getCode() + ": the ACL of its project "
					+ dataSource.getParentProjectCode() + " changed, it takes it now");
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("Data source " + dataSource.getCode() + " ACL before:" + before + " now:"
						+ stored.getAclAliases());
			}
		}
		return stored;
	}
}
