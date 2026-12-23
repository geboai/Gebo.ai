/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.humanintheloop.actions;

import ai.gebo.architecture.agents.model.ConditionTarget;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.mongodb.core.FindAndModifyOptions;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import ai.gebo.architecture.agents.actions.ActionRequestStatus;
import jakarta.annotation.PostConstruct;

/** The action requests in MongoDB. */
@Repository
public class MongoActionRequestsStore implements IActionRequestsStore {
	private static final Logger LOGGER = LoggerFactory.getLogger(MongoActionRequestsStore.class);
	private static final Sort LATEST = Sort.by(Direction.DESC, "requestedAt");
	private final ObjectProvider<MongoOperations> mongo;

	public MongoActionRequestsStore(ObjectProvider<MongoOperations> mongo) {
		this.mongo = mongo;
	}

	private MongoOperations mongo() {
		return mongo.getObject();
	}

	@PostConstruct
	public void createIndexes() {
		final MongoOperations operations = mongo.getIfAvailable();
		if (operations == null) {
			LOGGER.warn("No MongoDB operations: the action requests are not indexed");
			return;
		}
		try {
			for (String field : List.of("conversationCode", "owner", "decidedBy")) {
				operations.indexOps(GActionRequest.class).createIndex(new Index().on(field, Direction.ASC));
			}
			operations.indexOps(GActionRequest.class)
					.createIndex(new Index().on("status", Direction.ASC).on("decidedAt", Direction.DESC));
		} catch (RuntimeException e) {
			LOGGER.warn("Cannot index the action requests: " + e.getMessage());
		}
	}

	@Override
	public boolean insert(GActionRequest request) {
		try {
			mongo().insert(request);
			return true;
		} catch (DuplicateKeyException taken) {
			return false;
		}
	}

	@Override
	public GActionRequest save(GActionRequest request) {
		return mongo().save(request);
	}

	@Override
	public Optional<GActionRequest> find(String code) {
		return code != null ? Optional.ofNullable(mongo().findById(code, GActionRequest.class)) : Optional.empty();
	}

	@Override
	public List<GActionRequest> findAll(Collection<String> codes) {
		return mongo().find(new Query(Criteria.where("_id").in(codes)), GActionRequest.class);
	}

	@Override
	public List<GActionRequest> ofRun(String conversationCode, String runCode, String toolName) {
		return mongo().find(new Query(Criteria.where("conversationCode").is(conversationCode).and("runCode").is(runCode)
				.and("toolName").is(toolName)).with(LATEST), GActionRequest.class);
	}

	@Override
	public List<GActionRequest> ofConversation(String conversationCode) {
		return mongo().find(new Query(Criteria.where("conversationCode").is(conversationCode)).with(LATEST),
				GActionRequest.class);
	}

	@Override
	public List<GActionRequest> waiting() {
		return mongo().find(new Query(Criteria.where("status").is(ActionRequestStatus.WAITING.name())).with(LATEST),
				GActionRequest.class);
	}

	@Override
	public List<GActionRequest> decided(String username, int limit) {
		final Criteria decided = Criteria.where("status").ne(ActionRequestStatus.WAITING.name());
		return mongo().find(new Query(username == null ? decided
				: decided.orOperator(Criteria.where("owner").is(username), Criteria.where("decidedBy").is(username)))
				.with(Sort.by(Direction.DESC, "decidedAt")).limit(limit), GActionRequest.class);
	}

	@Override
	public boolean withdraw(String code) {
		return mongo().remove(
				new Query(Criteria.where("_id").is(code).and("status").is(ActionRequestStatus.WAITING.name())),
				GActionRequest.class).getDeletedCount() > 0;
	}

	@Override
	public Optional<GActionRequest> waitFrom(String code, ConditionTarget target, Date at) {
		// one write, on a request that still waits: a decision taken at the same moment is not undone
		return Optional.ofNullable(mongo().findAndModify(
				new Query(Criteria.where("_id").is(code).and("status").is(ActionRequestStatus.WAITING.name())),
				new Update().set("target", target).set("dateModified", at),
				FindAndModifyOptions.options().returnNew(true), GActionRequest.class));
	}

	@Override
	public Optional<GActionRequest> decide(String code, ActionRequestStatus status, String decidedBy, Date decidedAt,
			String message, String decisionId) {
		return Optional.ofNullable(mongo().findAndModify(
				new Query(Criteria.where("_id").is(code).and("status").is(ActionRequestStatus.WAITING.name())),
				new Update().set("status", status.name()).set("decidedBy", decidedBy).set("decidedAt", decidedAt)
						.set("message", message).set("decisionId", decisionId).set("dateModified", decidedAt),
				FindAndModifyOptions.options().returnNew(true), GActionRequest.class));
	}
}
