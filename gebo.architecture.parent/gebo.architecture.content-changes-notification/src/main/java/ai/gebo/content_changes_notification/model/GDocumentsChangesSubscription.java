/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.content_changes_notification.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.core.messages.GChangedContentEventPayload.ChangedEventType;
import ai.gebo.core.messages.GDataSourceChangesPollingRequestPayload.TriggeredEvent;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import lombok.Data;

/**
 * A subscription to the changes of the documents of a data source: all there is of
 * it, so it goes on when the application restarts and any instance can serve it.
 */
@Data
@Document
public class GDocumentsChangesSubscription {
	/** The id the subscriber gave: the correlation id of its polls and events. */
	@Id
	private String correlationId = null;
	private GObjectRef<GProjectEndpoint> dataSource = null;
	/** The modification date from which a document is notified, null for every one. */
	private Date minimumModificationTimestamp = null;
	private List<TriggeredEvent> triggeringEvents = new ArrayList<>();
	/** The component the changes are sent to. */
	private String targetModuleId = null;
	private String targetComponentId = null;
	/**
	 * The component of the data source's handler that takes the polls. Kept, as a data
	 * source deleted has no handler to find any more: its poll is what tells so.
	 */
	private String handlerModuleId = null;
	private String handlerComponentId = null;
	/** The minutes between a poll and the next. */
	private long pollingPeriod = 0l;
	/** When the next poll is due. */
	@Indexed
	private Date nextPollAt = null;
	/** The last check job started for it, null when none was acknowledged. */
	private String lastJobId = null;

	public boolean isTriggeredBy(ChangedEventType type) {
		return switch (type) {
		case NEW_ELEMENT -> triggeringEvents.contains(TriggeredEvent.NEW_CONTENT);
		case MODIFIED -> triggeringEvents.contains(TriggeredEvent.MODIFIED_CONTENT);
		case DELETED -> false;
		};
	}
}
