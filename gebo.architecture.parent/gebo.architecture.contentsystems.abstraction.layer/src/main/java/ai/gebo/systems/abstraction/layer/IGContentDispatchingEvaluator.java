/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.systems.abstraction.layer;

import java.util.Map;
import java.util.stream.Stream;

import ai.gebo.application.messaging.model.GContentAclHandshakePayload;
import ai.gebo.application.messaging.workflow.model.WorkflowContext;
import ai.gebo.core.messages.GAbstractContentMessageFragmentPayload;
import ai.gebo.core.messages.GContentEmbeddingHandshakePayload;
import ai.gebo.systems.abstraction.layer.model.ContentHandshakeData;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.system.ingestion.GeboIngestionException;

/**
 * Gebo.ai comment agent
 * Interface for evaluating and dispatching content based on certain policies.
 * Provides methods to evaluate content handshakes, stream content based on
 * specific conditions, and check if content is processable.
 */
public interface IGContentDispatchingEvaluator {

    /**
     * Enumeration to define various policies for sending evaluation.
     * - TIMESTAMP_HASH_POLICY: Evaluates based on timestamp and hash values.
     * - SEND_ALWAYS: Always sends the content without condition.
     * - SEND_SUCCESSFULLY_ONCE: Sends the content only if not previously sent successfully.
     */
    public static enum SendEvaluationPolicy {
        TIMESTAMP_HASH_POLICY, SEND_ALWAYS, SEND_SUCCESSFULLY_ONCE
    }

    /**
     * Evaluates the content handshake.
     * 
     * @param handshake The content embedding handshake payload.
     */
    public void evaluateContentHandshake(GContentEmbeddingHandshakePayload handshake);

    /**
     * Streams abstract content message fragments based on the specified policy, document reference,
     * and handler information.
     * 
     * @param policy The policy dictating how content is to be streamed.
     * @param reference The document reference to be used in streaming.
     * @param handler The content management system handler.
     * @param handlerCache Cache supporting the handler operations.
     * @return A stream of abstract content message fragment payloads.
     * @throws GeboIngestionException If an error occurs during content ingestion.
     */
    public Stream<GAbstractContentMessageFragmentPayload> stream(SendEvaluationPolicy policy,
            GDocumentReference reference, IGContentManagementSystemHandler handler, Map<String, Object> handlerCache)
            throws GeboIngestionException;

    /**
     * Determines if content is processable given a particular evaluation policy.
     * 
     * @param evaluationPolicy The policy for evaluating content processability.
     * @param docref The reference to the document in question.
     * @param handler The content management system handler managing the document.
     * @param handlerCache Cache supporting the handler operations.
     * @return True if the content is processable, false otherwise.
     */
    public boolean isProcessable(SendEvaluationPolicy evaluationPolicy, GDocumentReference docref,
            IGContentManagementSystemHandler handler,
            Map<String, Object> handlerCache);

    /**
     * The last acknowledgement of the content's ingestion: what the content was
     * (hash, modification date, size) when an indexing step last stored it.
     *
     * @param contentCode the code of the content (its document reference)
     * @return the newest processed acknowledgement, null when the content was never
     *         ingested
     */
    public ContentHandshakeData lastIngested(String contentCode);

    /**
     * Forgets the acknowledgements of the contents: their stores were erased, so
     * nothing of them is ingested any more. A content met again is then ingested as
     * one never seen, whatever it was when last ingested.
     *
     * @param contentCodes the codes of the contents (their document references)
     */
    public void forgetIngested(java.util.Collection<String> contentCodes);

    /**
     * Forgets the acknowledgements of every content of a data source: the data
     * source is deleted, its stores erased. Its contents are found by their codes,
     * which all start with {@code <knowledge base>/<project>/<data source>/}, so
     * this works once the document references are gone too. A data source made
     * again under the same name, and so with the same code, then ingests its
     * contents as never seen, instead of skipping the unchanged ones.
     *
     * @param projectCode  the code of the data source's project
     * @param endpointCode the code of the data source
     * @return the number of acknowledgements forgotten
     */
    public long forgetIngestedOfDataSource(String projectCode, String endpointCode);

    /**
     * Whether the full-text chunks of a content must be given the ACL its source
     * reports now, in place (see {@code GStoreAclUpdaters}): only in ACL mode, only
     * where full-text indexing is enabled for the content, and only when the ACL the
     * full-text store last confirmed differs from the reported one, or was never
     * confirmed for a content already ingested. A content never ingested gets its
     * ACL when it is indexed.
     *
     * @param docref       the content as its source reports it at this crawl
     * @param lastIngested its last ingestion acknowledgement, null if never ingested
     * @param context      the workflow context of the crawl
     * @return true when the ACL change must be sent
     */
    public default boolean isFullTextAclToUpdate(GDocumentReference docref, ContentHandshakeData lastIngested,
            WorkflowContext context) {
        return false;
    }

    /**
     * Records the ACL a store confirmed it holds on the chunks of a content.
     *
     * @param handshake the store's answer
     */
    public default void evaluateAclHandshake(GContentAclHandshakePayload handshake) {
    }

}
