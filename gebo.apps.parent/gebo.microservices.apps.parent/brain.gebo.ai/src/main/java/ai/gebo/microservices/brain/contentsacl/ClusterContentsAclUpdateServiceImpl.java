/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.brain.contentsacl;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.core.contents.security.aclupdate.ContentsAclUpdateConfig;
import ai.gebo.core.contents.security.aclupdate.IGContentsAclUpdateService;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePartProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateScope;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateState;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateStatus;
import ai.gebo.core.contents.security.services.impl.KnowledgeContentAclPolicy;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.microservices.topology.GeboDataSourceHandlerModules;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/**
 * An update of the contents ACL whose contents are kept by the content services: each
 * of them does its part, this one starts, follows, stops and ends them together, and
 * tells their progress as one.
 */
public class ClusterContentsAclUpdateServiceImpl implements IGContentsAclUpdateService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ClusterContentsAclUpdateServiceImpl.class);
	/** A chain of projects longer than this is a loop in the data, not a hierarchy. */
	private static final int MAX_DEPTH = 64;
	/** How often the content services are asked how far they are. */
	private static final Duration POLL_INTERVAL = Duration.ofSeconds(1);

	private final IGPersistentObjectManager persistence;
	private final KnowledgeContentAclPolicy hierarchy;
	private final GeboDataSourceHandlerModules handlerModules;
	private final ContentsAclUpdatePartsClient client;
	private final ContentsAclUpdateConfig config;
	/** The updates running, and the ended ones until another starts. */
	private final Map<String, Job> jobs = new ConcurrentHashMap<>();

	public ClusterContentsAclUpdateServiceImpl(IGPersistentObjectManager persistence,
			KnowledgeContentAclPolicy hierarchy, GeboDataSourceHandlerModules handlerModules,
			ContentsAclUpdatePartsClient client, ContentsAclUpdateConfig config) {
		this.persistence = persistence;
		this.hierarchy = hierarchy;
		this.handlerModules = handlerModules;
		this.client = client;
		this.config = config;
	}

	/** What one content service does of an update. */
	private static class Part {
		private final String service;
		private ContentsAclUpdatePartProgress last;
		private long lastAnswer = System.nanoTime();
		/** Why it is not known how it ended, null when it is. */
		private String lost = null;

		private Part(String service, ContentsAclUpdatePartProgress started) {
			this.service = service;
			this.last = started;
		}

		private String jobId() {
			return last.getProgress().getJobId();
		}

		private ContentsAclUpdateState state() {
			return last.getProgress().getState();
		}

		private boolean isEnded() {
			return lost != null || state().isEnded();
		}
	}

	/** Its fields are read and changed holding its lock; never while a service is being asked. */
	private static class Job {
		private final String id = UUID.randomUUID().toString();
		private final List<Part> parts = new ArrayList<>();
		/** Why contents of some service are left out, null when none are. */
		private String leftOut = null;
		private final Sinks.Many<ContentsAclUpdateProgress> sink = Sinks.many().replay().latest();
		private boolean stopAsked = false;
		private boolean restoreAsked = false;
		private boolean completing = false;

		private synchronized boolean isEnded() {
			return parts.stream().allMatch(Part::isEnded);
		}

		private synchronized ContentsAclUpdateState state() {
			if (!isEnded()) {
				return !stopAsked ? ContentsAclUpdateState.RUNNING
						: parts.stream().anyMatch(x -> x.state() == ContentsAclUpdateState.RESTORING)
								? ContentsAclUpdateState.RESTORING
								: ContentsAclUpdateState.STOPPING;
			}
			if (leftOut != null
					|| parts.stream().anyMatch(x -> x.lost != null || x.state() == ContentsAclUpdateState.FAILED)) {
				return ContentsAclUpdateState.FAILED;
			}
			if (!stopAsked) {
				return ContentsAclUpdateState.COMPLETED;
			}
			return restoreAsked ? ContentsAclUpdateState.RESTORED : ContentsAclUpdateState.STOPPED;
		}

		private synchronized ContentsAclUpdateProgress progress() {
			final ContentsAclUpdateProgress sum = new ContentsAclUpdateProgress();
			sum.setJobId(id);
			sum.setState(state());
			sum.setErrorMessage(leftOut);
			for (Part part : parts) {
				final ContentsAclUpdateProgress one = part.last.getProgress();
				sum.setTotal(sum.getTotal() + one.getTotal());
				sum.setDone(sum.getDone() + one.getDone());
				sum.setFailed(sum.getFailed() + one.getFailed());
				sum.setKept(sum.getKept() + one.getKept());
				sum.setRestored(sum.getRestored() + one.getRestored());
				sum.setDataSources(sum.getDataSources() + one.getDataSources());
				sum.setDataSourcesDone(sum.getDataSourcesDone() + one.getDataSourcesDone());
				sum.getDataSourcesBeingIngested().addAll(one.getDataSourcesBeingIngested());
				if (part.lost != null) {
					sum.setErrorMessage(part.lost);
				} else if (one.getErrorMessage() != null) {
					sum.setErrorMessage(one.getErrorMessage());
				}
			}
			sum.setLastMessage(sum.getState().isEnded());
			return sum;
		}
	}

	/** What each content service is asked about, by its id. */
	private Map<String, ContentsAclUpdateScope> scopesOf(GObjectRef<? extends GBaseObject> changed)
			throws GeboPersistenceException {
		final Map<String, ContentsAclUpdateScope> scopes = new java.util.LinkedHashMap<>();
		final ContentsAclUpdateScope scope = new ContentsAclUpdateScope();
		final String module = handlerModules.moduleFor(changed.getClassName()).orElse(null);
		if (module != null) {
			final String service = client.contentServiceOf(module);
			if (service == null) {
				LOGGER.warn("No content service of the topology has the module {} of the data source {} {}", module,
						changed.getClassName(), changed.getCode());
				return scopes;
			}
			final GObjectRef<GProjectEndpoint> dataSource = new GObjectRef<>();
			dataSource.setClassName(changed.getClassName());
			dataSource.setCode(changed.getCode());
			scope.setDataSource(dataSource);
			scopes.put(service, scope);
			return scopes;
		}
		@SuppressWarnings("unchecked")
		final GBaseObject resource = persistence.findByReference((GObjectRef<GBaseObject>) changed, GBaseObject.class);
		final Set<String> projects = new LinkedHashSet<>();
		if (resource instanceof IAclGrantedResource granted && hierarchy.supports(granted)) {
			projectsBelow(granted, 0, projects);
		}
		if (projects.isEmpty()) {
			LOGGER.debug("{} {} has no projects, so no contents below it", changed.getClassName(), changed.getCode());
			return scopes;
		}
		scope.setProjectCodes(List.copyOf(projects));
		client.contentServices().forEach(service -> scopes.put(service, scope));
		return scopes;
	}

	private void projectsBelow(IAclGrantedResource resource, int depth, Set<String> found) {
		if (depth > MAX_DEPTH) {
			LOGGER.error("The projects are nested deeper than {} levels: the ones below are left out", MAX_DEPTH);
			return;
		}
		if (resource instanceof GProject project) {
			found.add(project.getCode());
		}
		hierarchy.childrenOf(resource).forEach(child -> projectsBelow(child, depth + 1, found));
	}

	@Override
	public ContentsAclUpdateStatus getStatus(GObjectRef<? extends GBaseObject> changed)
			throws GeboPersistenceException {
		final ContentsAclUpdateStatus sum = new ContentsAclUpdateStatus();
		if (!config.isEnabled()) {
			LOGGER.debug("Update of the contents ACL switched off");
			return sum;
		}
		scopesOf(changed).forEach((service, scope) -> {
			try {
				final ContentsAclUpdateStatus one = client.getStatus(service, scope);
				sum.setDataSources(sum.getDataSources() + one.getDataSources());
				sum.getDataSourcesBeingIngested().addAll(one.getDataSourcesBeingIngested());
				if (one.getRunningJobId() != null) {
					sum.setRunningJobId(jobOf(service, one.getRunningJobId()));
				}
			} catch (RuntimeException e) {
				LOGGER.warn("The content service " + service
						+ " did not tell whether it has contents with the ACL of before", e);
			}
		});
		sum.setUpdateNeeded(sum.getDataSources() > 0);
		LOGGER.debug("Contents ACL below {} {}: {}", changed.getClassName(), changed.getCode(), sum);
		return sum;
	}

	/** The update a part belongs to, null when it was not started here. */
	private String jobOf(String service, String partJobId) {
		for (Job job : jobs.values()) {
			synchronized (job) {
				if (job.parts.stream().anyMatch(x -> x.service.equals(service) && x.jobId().equals(partJobId))) {
					return job.id;
				}
			}
		}
		return null;
	}

	@Override
	public ContentsAclUpdateProgress start(GObjectRef<? extends GBaseObject> changed) throws GeboPersistenceException {
		if (!config.isEnabled()) {
			throw new IllegalStateException("The access rights of ingested contents cannot be updated here");
		}
		final Job job = new Job();
		for (Map.Entry<String, ContentsAclUpdateScope> one : scopesOf(changed).entrySet()) {
			final String service = one.getKey();
			try {
				job.parts.add(new Part(service, client.start(service, one.getValue())));
			} catch (IllegalStateException refused) {
				LOGGER.info("Update of the ACL of the contents below {} {}: refused by {}: {}", changed.getClassName(),
						changed.getCode(), service, refused.getMessage());
				giveUp(job);
				throw refused;
			} catch (RuntimeException e) {
				LOGGER.error("The content service " + service + " could not start its part of the update", e);
				job.leftOut = service + " could not start: its contents take the access rights at their next publication";
			}
		}
		if (job.parts.isEmpty() && job.leftOut != null) {
			throw new IllegalStateException(job.leftOut);
		}
		jobs.values().removeIf(Job::isEnded);
		jobs.put(job.id, job);
		LOGGER.info("Update {} of the ACL of the contents below {} {}: asked to {}", job.id, changed.getClassName(),
				changed.getCode(), job.parts.stream().map(x -> x.service).toList());
		final ContentsAclUpdateProgress started = job.progress();
		job.sink.tryEmitNext(started);
		final Thread thread = new Thread(() -> follow(job), "contents-acl-update-" + job.id);
		thread.setDaemon(true);
		thread.start();
		return started;
	}

	/** Undoes the parts started before another one was refused. */
	private void giveUp(Job job) {
		for (Part part : job.parts) {
			try {
				client.stop(part.service, part.jobId(), true);
			} catch (RuntimeException e) {
				LOGGER.error("The part of " + part.service + " could not be stopped", e);
			}
		}
	}

	@Override
	public ContentsAclUpdateProgress stop(String jobId, boolean restore) {
		final Job job = jobId != null ? jobs.get(jobId) : null;
		if (job == null) {
			return null;
		}
		synchronized (job) {
			// once they are being completed there is nothing left to stop
			if (!job.stopAsked && !job.completing && !job.isEnded()) {
				LOGGER.info("Update {} of the contents ACL: asked to stop{}", jobId, restore ? " and restore" : "");
				job.stopAsked = true;
				job.restoreAsked = restore;
				job.notifyAll();
			}
			return job.progress();
		}
	}

	@Override
	public Flux<ContentsAclUpdateProgress> getProgress(String jobId) {
		final Job job = jobId != null ? jobs.get(jobId) : null;
		return job != null ? job.sink.asFlux() : Flux.empty();
	}

	private void follow(Job job) {
		ContentsAclUpdateProgress progress;
		while (true) {
			for (Part part : job.parts) {
				ask(job, part);
			}
			synchronized (job) {
				progress = job.progress();
				if (progress.isLastMessage()) {
					break;
				}
				job.sink.tryEmitNext(progress);
				if (!job.stopAsked && !job.completing
						&& job.parts.stream().allMatch(x -> x.isEnded() || x.last.isContentsDone())) {
					LOGGER.debug("Update {} of the contents ACL: every part is done, they are completed", job.id);
					job.completing = true;
					continue;
				}
				try {
					job.wait(POLL_INTERVAL.toMillis());
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					LOGGER.warn("Update {} of the contents ACL: not followed any more, its parts end by themselves",
							job.id);
					job.parts.stream().filter(x -> !x.isEnded()).forEach(x -> x.lost = "The update was interrupted");
				}
			}
		}
		job.sink.tryEmitNext(progress);
		job.sink.tryEmitComplete();
		LOGGER.info("Update {} of the contents ACL ended: {}", job.id, progress);
	}

	/** Tells a service what its part has to do, if anything, and learns how far it is. */
	private void ask(Job job, Part part) {
		final boolean stop, restore, complete;
		synchronized (job) {
			if (part.isEnded()) {
				return;
			}
			stop = job.stopAsked;
			restore = job.restoreAsked;
			complete = job.completing;
		}
		ContentsAclUpdatePartProgress answer = null;
		String lost = null;
		try {
			// asked again at each turn: a request that got lost is repeated
			answer = stop ? client.stop(part.service, part.jobId(), restore)
					: complete ? client.complete(part.service, part.jobId())
							: client.getProgress(part.service, part.jobId());
			if (answer == null) {
				lost = part.service + " does not know the update any more";
			} else if (restore && answer.getProgress().getState() == ContentsAclUpdateState.COMPLETED) {
				lost = part.service + " had completed its part already, its contents keep the new access rights";
			}
		} catch (RuntimeException e) {
			LOGGER.warn("Update " + job.id + " of the contents ACL: no answer from " + part.service, e);
			if (System.nanoTime() - part.lastAnswer > config.getOtherServicePatience().toNanos()) {
				lost = part.service + " does not answer any more";
			}
		}
		synchronized (job) {
			if (answer != null) {
				part.last = answer;
				part.lastAnswer = System.nanoTime();
			}
			if (lost != null) {
				LOGGER.error("Update {} of the contents ACL: {}", job.id, lost);
				part.lost = lost;
			}
		}
	}
}
