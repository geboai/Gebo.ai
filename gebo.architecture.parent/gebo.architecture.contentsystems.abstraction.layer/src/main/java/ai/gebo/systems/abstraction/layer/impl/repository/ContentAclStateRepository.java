/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.systems.abstraction.layer.impl.repository;

import java.util.Collection;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import ai.gebo.systems.abstraction.layer.model.ContentAclState;

/**
 * The ACL the stores confirmed on the chunks of each content (see
 * {@link ContentAclState}).
 */
public interface ContentAclStateRepository extends MongoRepository<ContentAclState, String> {

	/**
	 * Deletes the records of the contents whose codes are given.
	 *
	 * @param contentCodes the content codes
	 */
	public void deleteByContentCodeIn(Collection<String> contentCodes);

	/**
	 * Deletes the records whose content code matches a regular expression.
	 *
	 * @param regex the regular expression the content codes match
	 * @return the number of records deleted
	 */
	@Query(value = "{ '_id': { $regex: ?0 } }", delete = true)
	public long deleteByContentCodeMatching(String regex);
}
