/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.security.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import ai.gebo.security.model.oauth2.GOauth2TokenSession;

public interface Oauth2TokenSessionRepository extends MongoRepository<GOauth2TokenSession, String> {

	/** The session a token was handed out for, by the hash of the token. */
	Optional<GOauth2TokenSession> findFirstByTokensTokenId(String tokenId);

	/** The sessions of a user on a login configuration that were not ended, the latest login first. */
	List<GOauth2TokenSession> findByUsernameAndRegistrationIdAndClosedIsNullOrderByDateCreatedDesc(String username,
			String registrationId);

	/** Drops the sessions whose last token expired before the given time. */
	long deleteByCurrentTokenExpiresAtBefore(Date time);

	/** Drops the sessions of tokens without a known expiration opened before the given time. */
	long deleteByCurrentTokenExpiresAtIsNullAndDateCreatedBefore(Date time);
}
