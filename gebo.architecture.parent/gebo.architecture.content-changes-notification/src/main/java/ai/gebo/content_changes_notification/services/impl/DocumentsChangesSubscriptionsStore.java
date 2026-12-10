/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.content_changes_notification.services.impl;

import java.util.Date;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import ai.gebo.content_changes_notification.model.GDocumentsChangesSubscription;
import lombok.RequiredArgsConstructor;

/**
 * The stored subscriptions. Each change is one atomic operation on the fields it is
 * about: an instance never writes back a whole subscription it read before, which
 * would undo another's poll or bring back one removed.
 */
@Component
@RequiredArgsConstructor
class DocumentsChangesSubscriptionsStore {
	private static final String NEXT_POLL = "nextPollAt";
	private final MongoTemplate mongo;

	/** Adds a subscription; false when there is one with its id. */
	boolean add(GDocumentsChangesSubscription subscription) {
		try {
			mongo.insert(subscription);
			return true;
		} catch (DuplicateKeyException alreadyThere) {
			return false;
		}
	}

	/** The subscription with an id, null when there is none. */
	GDocumentsChangesSubscription find(String correlationId) {
		return mongo.findById(correlationId, GDocumentsChangesSubscription.class);
	}

	/** Removes a subscription and returns it, null when there is none. */
	GDocumentsChangesSubscription remove(String correlationId) {
		return mongo.findAndRemove(byId(correlationId), GDocumentsChangesSubscription.class);
	}

	/** Keeps the check job a poll started and sets the next poll, if it is still there. */
	void polled(String correlationId, String jobId, Date next) {
		mongo.updateFirst(byId(correlationId), Update.update("lastJobId", jobId).set(NEXT_POLL, next),
				GDocumentsChangesSubscription.class);
	}

	/**
	 * Sets the period of a subscription, and its next poll when it is later than the
	 * one given; false when there is none with its id.
	 */
	boolean changePeriod(String correlationId, long period, Date latestNext) {
		return mongo.updateFirst(byId(correlationId), Update.update("pollingPeriod", period).min(NEXT_POLL, latestNext),
				GDocumentsChangesSubscription.class).getMatchedCount() > 0;
	}

	/** The subscriptions whose poll is due. */
	List<GDocumentsChangesSubscription> due(Date now) {
		return mongo.find(Query.query(Criteria.where(NEXT_POLL).lte(now)), GDocumentsChangesSubscription.class);
	}

	/**
	 * Takes the due poll of a subscription and sets when it is due again. False when it is
	 * not there to take: another instance took it, or the subscription was removed.
	 */
	boolean claimPoll(GDocumentsChangesSubscription due, Date next) {
		return mongo.findAndModify(
				Query.query(Criteria.where("_id").is(due.getCorrelationId()).and(NEXT_POLL).is(due.getNextPollAt())),
				Update.update(NEXT_POLL, next), FindAndModifyOptions.none(),
				GDocumentsChangesSubscription.class) != null;
	}

	private static Query byId(String correlationId) {
		return Query.query(Criteria.where("_id").is(correlationId));
	}
}
