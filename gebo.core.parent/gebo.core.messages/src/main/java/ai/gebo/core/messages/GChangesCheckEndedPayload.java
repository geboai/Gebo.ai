/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.core.messages;

import java.util.Date;

import ai.gebo.application.messaging.model.GBaseMessagePayload;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Tells who subscribed to the changes of a data source that the workflow of a check
 * ended, whether or not it found a change: the job with this id notifies nothing
 * more, so who was putting together the documents of a hierarchy has all it found.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GChangesCheckEndedPayload extends GBaseMessagePayload {
	private GObjectRef<GProjectEndpoint> dataSource;
	/** The id of the subscription, as in each {@link GChangedContentEventPayload}. */
	private String correlationId;
	/** The job that ended, the one its changes carried. */
	private String jobId;
	/** When that job started: what was notified before it is of an earlier one. */
	private Date jobStartDateTime;
}
