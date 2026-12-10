/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.core.messages;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import lombok.Getter;
import lombok.Setter;

/**
 * AI generated comments
 * Represents a payload containing a reference to a document within a message fragment.
 * This class serves as a data structure for holding such a document reference.
 */
@Getter
@Setter
public class GDocumentReferencePayload extends GAbstractContentMessageFragmentPayload {

    /**
     * What the document was when it was last ingested (the indexing step's
     * acknowledgement kept by its content handler), null when it never was: the
     * hash of its content, its modification date and its size. The chunker reads
     * the document again only if its date or size changed, and sends it on only if
     * the hash of what it read changed.
     */
    private String lastIngestedHash = null;
    private Date lastIngestedModificationDate = null;
    private Long lastIngestedFileSize = null;

    /**
     * The ACL aliases the document had when it was last ingested, as its
     * acknowledgement recorded them ({@link #normalizedAclAliases}); null when the
     * acknowledgement recorded none (made before the ACL was recorded) or when the
     * document never was ingested.
     */
    private List<Integer> lastIngestedAclAliases = null;

    /**
     * Whether a change of the document's ACL makes it ingested again, as a change of
     * its content does: set by the content handler in ACL mode only, where the ACL on
     * the chunks filters what each user retrieves. The chunks carry the ACL of their
     * ingestion, so a document whose ACL changed while its content did not is
     * ingested again for its chunks to carry the new one; an unknown last ingested
     * ACL counts as changed.
     */
    private boolean aclChangeReingests = false;
    /** The correlation id of the job the document was discovered by, when it has one. */
    private String correlationId = null;
    /**
     * In a changes check, the date from which a change is notified; null when every
     * change is.
     */
    private Date minimumModificationTimestamp = null;

    /**
     * Default constructor for creating an instance of GDocumentReferencePayload.
     * Initializes a new instance without setting any initial properties or values.
     */
    public GDocumentReferencePayload() {
        // No specific initialization required for this constructor
    }

    /**
     * An ACL as it is recorded and compared: distinct aliases, sorted, without nulls;
     * an empty list for no ACL (never null, so that "no ACL" is told apart from
     * "not recorded").
     */
    public static List<Integer> normalizedAclAliases(List<Integer> aclAliases) {
        if (aclAliases == null) {
            return new ArrayList<Integer>();
        }
        return new ArrayList<Integer>(aclAliases.stream().filter(Objects::nonNull).distinct().sorted().toList());
    }

}