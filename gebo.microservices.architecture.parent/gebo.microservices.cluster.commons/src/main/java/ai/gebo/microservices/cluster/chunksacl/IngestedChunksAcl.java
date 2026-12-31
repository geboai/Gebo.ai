/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.cluster.chunksacl;

import java.util.List;

import ai.gebo.acl.IGIngestedChunksAclUpdater.StoreKind;

/**
 * The ACL the chunks of some documents are to have in a kind of store: what a content
 * service sends to the service that keeps the store.
 *
 * @param store         the kind of store
 * @param documentCodes the codes of the documents
 * @param aclAliases    the alias numbers of the ACL; empty for none
 */
public record IngestedChunksAcl(StoreKind store, List<String> documentCodes, List<Integer> aclAliases) {
}
