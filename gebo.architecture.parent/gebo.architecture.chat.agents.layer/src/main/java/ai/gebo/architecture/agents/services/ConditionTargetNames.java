/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.agents.services;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.agents.model.ConditionTarget;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.security.services.IGSecurityDirectory;

/**
 * Says what the groups a condition is waited from are called. A target keeps their
 * codes, which say nothing to who reads a request.
 */
@Service
public class ConditionTargetNames {
	private static final Logger LOGGER = LoggerFactory.getLogger(ConditionTargetNames.class);
	private final ObjectProvider<IGSecurityDirectory> directory;

	public ConditionTargetNames(ObjectProvider<IGSecurityDirectory> directory) {
		this.directory = directory;
	}

	/**
	 * Names the targets of one answer to a client: the groups are read once, when the
	 * first target that lists one is met. A target that lists no group, or null, is
	 * given back as it is; a group nobody knows keeps its code.
	 */
	public UnaryOperator<ConditionTarget> naming() {
		final Map<String, String> names = new HashMap<String, String>();
		final boolean[] read = new boolean[] { false };
		return target -> {
			if (target == null || target.getGroups() == null || target.getGroups().isEmpty()) {
				return target;
			}
			if (!read[0]) {
				read[0] = true;
				names.putAll(namesOfTheGroups());
			}
			return target.named(names::get);
		};
	}

	private Map<String, String> namesOfTheGroups() {
		final Map<String, String> names = new HashMap<String, String>();
		final IGSecurityDirectory known = directory != null ? directory.getIfAvailable() : null;
		if (known == null) {
			return names;
		}
		try {
			final List<UsersGroup> groups = known.findAllGroups();
			if (groups != null) {
				for (UsersGroup group : groups) {
					if (group != null && group.getCode() != null) {
						names.put(group.getCode(), group.getDescription());
					}
				}
			}
		} catch (RuntimeException failed) {
			LOGGER.warn("The names of the groups cannot be read: they are shown by their codes", failed);
		}
		return names;
	}
}
