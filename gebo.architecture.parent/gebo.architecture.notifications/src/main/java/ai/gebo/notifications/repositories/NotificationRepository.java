/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.notifications.repositories;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import ai.gebo.notifications.model.GNotification;

public interface NotificationRepository extends MongoRepository<GNotification, String> {
	List<GNotification> findByUsernameOrderByUpdatedAtDesc(String username, Pageable page);

	long countByUsernameAndReadAtIsNull(String username);

	List<GNotification> findByUsernameAndReadAtIsNull(String username);

	List<GNotification> findBySourceAndKey(String source, String key);
}
