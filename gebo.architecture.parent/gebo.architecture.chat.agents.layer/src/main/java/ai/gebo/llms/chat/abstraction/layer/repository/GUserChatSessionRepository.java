/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.chat.abstraction.layer.repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.Query;

import ai.gebo.architecture.persistence.IGBaseMongoDBRepository;
import ai.gebo.llms.chat.abstraction.layer.model.GUserChatInfo;
import ai.gebo.llms.chat.abstraction.layer.session.model.GUserChatSession;

/**
 * Gebo.ai comment agent Repository interface for managing GUserChatContext
 * entities with MongoDB. Extends the generic IGBaseMongoDBRepository providing
 * additional methods for specific query operations.
 */
public interface GUserChatSessionRepository extends IGBaseMongoDBRepository<GUserChatSession> {

	/**
	 * Returns the managed type of the repository, which is GUserChatContext. This
	 * method overrides the default implementation from the parent interface.
	 * 
	 * @return the class type GUserChatContext
	 */
	@Override
	default Class<GUserChatSession> getManagedType() {
		return GUserChatSession.class;
	}

	/**
	 * Finds all chat information based on the given example and pageable
	 * parameters.
	 *
	 * @param qbe  an Example of GUserChatContext to use for query by example.
	 * @param page a Pageable object to manage pagination information.
	 * @return a Page of GUserChatInfo data.
	 */
	public Page<GUserChatInfo> findAllBy(Example<GUserChatSession> qbe, Pageable page);

	/**
	 * Finds chat information by the given username and pageable parameters.
	 *
	 * @param username a String representing the username to search for.
	 * @param page     a Pageable object to manage pagination.
	 * @return a Page of GUserChatInfo data for the specified username.
	 */
	public Page<GUserChatInfo> findByUsername(String username, Pageable page);

	public List<GUserChatInfo> findByUsername(String username);

	/**
	 * Finds chat information by the given username and context code.
	 *
	 * @param username    a String representing the username to search for.
	 * @param contextCode a String representing the external context code to search
	 *                    for.
	 * @return a List of GUserChatInfo data for the specified username and context
	 *         code.
	 */
	public List<GUserChatInfo> findByUsernameAndContextCode(String username, String contextCode);

	/**
	 * Finds chat information for the given username among chats that do not
	 * belong to any external context.
	 *
	 * @param username a String representing the username to search for.
	 * @return a List of GUserChatInfo data for the specified username with no
	 *         context code.
	 */
	public List<GUserChatInfo> findByUsernameAndContextCodeIsNull(String username);

	/**
	 * Finds chat information for the given username and pageable parameters
	 * among chats that do not belong to any external context.
	 *
	 * @param username a String representing the username to search for.
	 * @param page     a Pageable object to manage pagination.
	 * @return a Page of GUserChatInfo data for the specified username with no
	 *         context code.
	 */
	public Page<GUserChatInfo> findByUsernameAndContextCodeIsNull(String username, Pageable page);

	/**
	 * The chats of a person that belong to no external context, leaving out the
	 * conversations runs from outside a chat opened for themselves
	 * ({@link GUserChatSession#getTransientRun()}); {@code transientRun} is the
	 * value left out, {@code Boolean.TRUE}.
	 */
	public List<GUserChatInfo> findByUsernameAndContextCodeIsNullAndTransientRunNot(String username,
			Boolean transientRun);

	/** The same, paged. */
	public Page<GUserChatInfo> findByUsernameAndContextCodeIsNullAndTransientRunNot(String username,
			Boolean transientRun, Pageable page);

	/**
	 * The chats of a person that belong to no external context, without the
	 * transient conversations, the last used first: sorted on
	 * {@link GUserChatSession#getLastInteractionDateTime()}, then on the creation
	 * date for the chats saved before the last use was kept.
	 */
	public List<GUserChatInfo> findByUsernameAndContextCodeIsNullAndTransientRunNotOrderByLastInteractionDateTimeDescDateCreatedDesc(
			String username, Boolean transientRun);

	/** The same, paged. */
	public Page<GUserChatInfo> findByUsernameAndContextCodeIsNullAndTransientRunNotOrderByLastInteractionDateTimeDescDateCreatedDesc(
			String username, Boolean transientRun, Pageable page);

	/** The chats of a person in an external context, without the transient conversations, the last used first. */
	public List<GUserChatInfo> findByUsernameAndContextCodeAndTransientRunNotOrderByLastInteractionDateTimeDescDateCreatedDesc(
			String username, String contextCode, Boolean transientRun);

	/**
	 * The chats of a person that belong to no external context, without the
	 * transient conversations, whose title or one of whose questions holds the
	 * pattern (case ignored), the last used first. Use
	 * {@link #findMyChatsHolding(String, String, Pageable)}, which turns the text
	 * searched into the pattern.
	 */
	@Query(value = "{ 'username': ?0, 'contextCode': null, 'transientRun': { $ne: true }, $or: [ { 'description': { $regex: ?1, $options: 'i' } }, { 'interactions.request.query': { $regex: ?1, $options: 'i' } } ] }", fields = "{ 'interactions': 0 }", sort = "{ 'lastInteractionDateTime': -1, 'dateCreated': -1 }")
	public Page<GUserChatInfo> findByUsernameAndTextPattern(String username, String pattern, Pageable page);

	/**
	 * The chats of a person, outside any external context, whose title or one of
	 * whose questions holds the text (case ignored, taken literally), the last used
	 * first.
	 */
	public default Page<GUserChatInfo> findMyChatsHolding(String username, String text, Pageable page) {
		return findByUsernameAndTextPattern(username, Pattern.quote(text), page);
	}

	/** The chats of a person in an external context, leaving out the transient conversations. */
	public List<GUserChatInfo> findByUsernameAndContextCodeAndTransientRunNot(String username, String contextCode,
			Boolean transientRun);

	/**
	 * The transient conversations opened before the given moment: the ones whose run
	 * never came back to drop them.
	 */
	public List<GUserChatSession> findByTransientRunTrueAndDateCreatedBefore(Date before);

	/** The conversation another system opened by its own key (see {@code ExternalSessionRef}), unique together. */
	public Optional<GUserChatSession> findByExternalSystemAndExternalSessionKey(String externalSystem,
			String externalSessionKey);

}