/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.core.contents.security.aclupdate.impl;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.mongodb.core.MongoOperations;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import ai.gebo.acl.IGAclLifecycle;
import ai.gebo.acl.IGIngestedChunksAclUpdater;
import ai.gebo.acl.IGIngestedChunksAclUpdater.StoreKind;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.core.contents.security.aclupdate.ContentsAclUpdateConfig;
import ai.gebo.core.contents.security.aclupdate.IGContentsAclUpdatePartService;
import ai.gebo.core.contents.security.aclupdate.IGContentsAclUpdateService;
import ai.gebo.core.contents.security.aclupdate.IGContentsAclUpdateVeto;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePage;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePartProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateScope;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateState;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateStatus;
import ai.gebo.core.contents.security.services.impl.DataSourceProjectAcl;
import ai.gebo.core.contents.security.services.impl.KnowledgeContentAclPolicy;
import ai.gebo.core.messages.GDocumentReferencePayload;
import ai.gebo.jobs.services.IGGeboIngestionJobQueueService;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knowledgebase.repositories.JobStatusRepository;
import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.systems.abstraction.layer.IGDataSourceContentsAclContributor;
import ai.gebo.systems.abstraction.layer.model.ContentHandshakeData;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/**
 * Updates the ACL of the ingested contents of the data sources stored here.
 *
 * <p>
 * The root folder of a data source tells which ACL its contents were given last: a
 * publication writes on it the one of the data source, and all below copy it but
 * those with one of their own. Contents are to be updated when the ACL the data
 * source would publish now is another one; those that have the root folder's follow
 * the data source, the others keep theirs.
 * </p>
 *
 * <p>
 * A page of documents is written in the stores of the chunks first, on the records
 * last, and the root folder after everything: what an interruption or a failure
 * leaves behind still tells itself apart, and the next update or publication takes
 * it from there.
 * </p>
 */
@Service
public class ContentsAclUpdateServiceImpl implements IGContentsAclUpdateService, IGContentsAclUpdatePartService {
	private static final Logger LOGGER = LoggerFactory.getLogger(ContentsAclUpdateServiceImpl.class);
	private static final String ACL = "aclAliases";
	/** A chain of projects longer than this is a loop in the data, not a hierarchy. */
	private static final int MAX_DEPTH = 64;
	private final IGPersistentObjectManager persistence;
	private final KnowledgeContentAclPolicy hierarchy;
	private final MongoOperations mongo;
	private final JobStatusRepository jobStatuses;
	private final ObjectProvider<IGGeboIngestionJobQueueService> ingestions;
	private final ObjectProvider<IGIngestedChunksAclUpdater> stores;
	private final ObjectProvider<IGDataSourceContentsAclContributor> contributors;
	private final ObjectProvider<IGContentsAclUpdateVeto> vetoes;
	private final ObjectProvider<IGAclLifecycle> aclLifecycle;
	private final ContentsAclUpdateConfig config;
	/** The updates running, and the ended ones until another starts. */
	private final Map<String, Job> jobs = new ConcurrentHashMap<>();

	public ContentsAclUpdateServiceImpl(IGPersistentObjectManager persistence, KnowledgeContentAclPolicy hierarchy,
			MongoOperations mongo, JobStatusRepository jobStatuses,
			ObjectProvider<IGGeboIngestionJobQueueService> ingestions,
			ObjectProvider<IGIngestedChunksAclUpdater> stores,
			ObjectProvider<IGDataSourceContentsAclContributor> contributors,
			ObjectProvider<IGContentsAclUpdateVeto> vetoes, ObjectProvider<IGAclLifecycle> aclLifecycle,
			ContentsAclUpdateConfig config) {
		this.persistence = persistence;
		this.hierarchy = hierarchy;
		this.mongo = mongo;
		this.jobStatuses = jobStatuses;
		this.ingestions = ingestions;
		this.stores = stores;
		this.contributors = contributors;
		this.vetoes = vetoes;
		this.aclLifecycle = aclLifecycle;
		this.config = config;
	}

	/** A data source whose contents have the ACL it had before. */
	private record Target(GObjectRef<GProjectEndpoint> dataSource, String name, String rootFolder,
			List<Integer> formerAcl, List<Integer> acl) {
		String key() {
			return dataSource.getClassName() + "-" + dataSource.getCode();
		}
	}

	private static class Job {
		private final List<Target> targets;
		/** Whether other services do the rest of the update: they all end together. */
		private final boolean part;
		private final ContentsAclUpdateProgress progress = new ContentsAclUpdateProgress();
		private final Sinks.Many<ContentsAclUpdateProgress> sink = Sinks.many().replay().latest();
		private boolean stopAsked = false;
		private boolean restoreAsked = false;
		private boolean completeAsked = false;
		private boolean contentsDone = false;
		private long lastAsked = System.nanoTime();

		private Job(List<Target> targets, boolean part) {
			this.targets = targets;
			this.part = part;
			progress.setJobId(UUID.randomUUID().toString());
			progress.setDataSources(targets.size());
			sink.tryEmitNext(progress.copy());
		}

		/** Changes the progress and tells who is following it. */
		private synchronized void change(Runnable change) {
			change.run();
			sink.tryEmitNext(progress.copy());
			if (progress.isLastMessage()) {
				sink.tryEmitComplete();
			}
		}

		private synchronized ContentsAclUpdateProgress progress() {
			return progress.copy();
		}

		private synchronized boolean isStopAsked() {
			return stopAsked;
		}

		private synchronized boolean isEnded() {
			return progress.getState().isEnded();
		}

		private synchronized ContentsAclUpdatePartProgress partProgress() {
			lastAsked = System.nanoTime();
			return new ContentsAclUpdatePartProgress(progress.copy(), contentsDone || progress.getState().isEnded());
		}

		private synchronized boolean isNotAskedFor(Duration time) {
			return System.nanoTime() - lastAsked > time.toNanos();
		}
	}

	/**
	 * Whether the chunks can be reached from here: a service that keeps its data
	 * sources apart from the vector stores leaves the change to the publications.
	 */
	private boolean isAvailable() {
		return config.isEnabled() && stores.stream().anyMatch(x -> x.getStoreKind() == StoreKind.VECTORS);
	}

	private void dataSourcesBelow(Object resource, int depth, Map<String, GProjectEndpoint> found) {
		if (depth > MAX_DEPTH) {
			LOGGER.error("The projects are nested deeper than {} levels: the ones below are left out", MAX_DEPTH);
			return;
		}
		if (resource instanceof GProjectEndpoint dataSource) {
			found.put(dataSource.getClass().getName() + "-" + dataSource.getCode(), dataSource);
		} else if (resource instanceof IAclGrantedResource parent) {
			hierarchy.childrenOf(parent).forEach(child -> dataSourcesBelow(child, depth + 1, found));
		}
	}

	private Collection<GProjectEndpoint> dataSourcesBelow(GObjectRef<? extends GBaseObject> changed)
			throws GeboPersistenceException {
		@SuppressWarnings("unchecked")
		final GBaseObject resource = persistence.findByReference((GObjectRef<GBaseObject>) changed, GBaseObject.class);
		final Map<String, GProjectEndpoint> found = new java.util.LinkedHashMap<>();
		if (resource instanceof IAclGrantedResource granted && hierarchy.supports(granted)) {
			dataSourcesBelow(resource, 0, found);
		} else {
			LOGGER.debug("{} {} has no contents below it", changed.getClassName(), changed.getCode());
		}
		return found.values();
	}

	private static Criteria of(GObjectRef<GProjectEndpoint> dataSource) {
		return Criteria.where("projectEndpointReference.code").is(dataSource.getCode())
				.and("projectEndpointReference.className").is(dataSource.getClassName());
	}

	/** The records with this ACL, whatever the order of its alias numbers. */
	private static Criteria withAcl(List<Integer> acl) {
		if (acl == null || acl.isEmpty()) {
			return new Criteria().orOperator(Criteria.where(ACL).is(null), Criteria.where(ACL).size(0));
		}
		return new Criteria().andOperator(Criteria.where(ACL).size(acl.size()), Criteria.where(ACL).all(acl));
	}

	private static Query both(Criteria one, Criteria other) {
		return Query.query(new Criteria().andOperator(one, other));
	}

	private boolean isVetoed(GProjectEndpoint dataSource) {
		return vetoes.stream().anyMatch(x -> x.isAclChangedByPublicationOnly(dataSource));
	}

	/** Its contents are being read or written in the stores, maybe with the ACL of before. */
	private boolean isBeingIngested(GObjectRef<GProjectEndpoint> dataSource) {
		final IGGeboIngestionJobQueueService queue = ingestions.getIfAvailable();
		return queue != null && queue.isRunningSyncJob(dataSource) || !jobStatuses
				.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndProcessingTrue(
						dataSource.getClassName(), dataSource.getCode())
				.isEmpty();
	}

	/** The data sources whose contents are to be updated. */
	private List<Target> targetsOf(Collection<GProjectEndpoint> dataSources) {
		final List<Target> targets = new ArrayList<>();
		for (GProjectEndpoint dataSource : dataSources) {
			final GObjectRef<GProjectEndpoint> reference = GObjectRef.of(dataSource);
			final GVirtualFolder root = mongo.findOne(
					Query.query(of(reference).and("parentVirtualFolderCode").is(null).and("name").is(".")
							.and("parentProjectCode").is(dataSource.getParentProjectCode())),
					GVirtualFolder.class);
			if (root == null) {
				LOGGER.debug("Data source {}: never published, no contents to update", dataSource.getCode());
				continue;
			}
			final List<Integer> acl = distinct(
					IGDataSourceContentsAclContributor.contentsAclOf(dataSource, contributors.stream().toList()));
			final List<Integer> former = distinct(root.getAclAliases());
			if (IGAclLifecycle.sameAcl(acl, former)) {
				LOGGER.debug("Data source {}: its contents have its ACL already", dataSource.getCode());
				continue;
			}
			if (isVetoed(dataSource)) {
				LOGGER.debug("Data source {}: the ACL of its contents changes by publishing it only",
						dataSource.getCode());
				continue;
			}
			LOGGER.debug("Data source {}: its contents have the ACL of before", dataSource.getCode());
			LOGGER.trace("Data source {}: contents ACL {} => {}", dataSource.getCode(), former, acl);
			targets.add(new Target(reference,
					dataSource.getDescription() != null ? dataSource.getDescription() : dataSource.getCode(),
					root.getCode(), former, acl));
		}
		return targets;
	}

	private static List<Integer> distinct(List<Integer> acl) {
		return acl != null ? acl.stream().distinct().toList() : List.of();
	}

	@Override
	public ContentsAclUpdateStatus getStatus(GObjectRef<? extends GBaseObject> changed)
			throws GeboPersistenceException {
		if (!isAvailable()) {
			LOGGER.debug("Update of the contents ACL not available here");
			return new ContentsAclUpdateStatus();
		}
		final ContentsAclUpdateStatus status = statusOf(dataSourcesBelow(changed));
		LOGGER.debug("Contents ACL below {} {}: {}", changed.getClassName(), changed.getCode(), status);
		return status;
	}

	@Override
	public ContentsAclUpdateStatus getPartStatus(ContentsAclUpdateScope scope) throws GeboPersistenceException {
		if (!isAvailable()) {
			LOGGER.debug("Update of the contents ACL not available here");
			return new ContentsAclUpdateStatus();
		}
		final ContentsAclUpdateStatus status = statusOf(dataSourcesOf(scope));
		LOGGER.debug("Contents ACL of the data sources kept here of {}: {}", scope, status);
		return status;
	}

	/** The data sources of the scope that are kept here, with the ACL their project has now. */
	private Collection<GProjectEndpoint> dataSourcesOf(ContentsAclUpdateScope scope) throws GeboPersistenceException {
		final List<GProjectEndpoint> found = new ArrayList<>();
		if (scope.getDataSource() != null) {
			found.add(persistence.findByReference(scope.getDataSource(), GProjectEndpoint.class));
		}
		if (scope.getProjectCodes() != null) {
			for (String code : scope.getProjectCodes()) {
				found.addAll(persistence.findAllByQbeSettingFunction(GProjectEndpoint.class,
						dataSource -> dataSource.setParentProjectCode(code)));
			}
		}
		final IGAclLifecycle lifecycle = aclLifecycle.getIfAvailable();
		final List<GProjectEndpoint> current = new ArrayList<>();
		for (GProjectEndpoint dataSource : found) {
			if (dataSource != null) {
				current.add(lifecycle != null ? DataSourceProjectAcl.take(persistence, lifecycle, dataSource)
						: dataSource);
			}
		}
		return current;
	}

	private ContentsAclUpdateStatus statusOf(Collection<GProjectEndpoint> dataSources) {
		final ContentsAclUpdateStatus status = new ContentsAclUpdateStatus();
		for (Target target : targetsOf(dataSources)) {
			// the root folder itself is no content anybody ingested
			if (!mongo.exists(Query.query(of(target.dataSource())), GDocumentReference.class)
					&& !mongo.exists(Query.query(of(target.dataSource()).and("_id").ne(target.rootFolder())),
							GVirtualFolder.class)) {
				continue;
			}
			final Job running = runningOn(target);
			if (running != null) {
				status.setRunningJobId(running.progress().getJobId());
			}
			if (isBeingIngested(target.dataSource())) {
				status.getDataSourcesBeingIngested().add(target.name());
			} else {
				status.setDataSources(status.getDataSources() + 1);
			}
		}
		status.setUpdateNeeded(status.getDataSources() > 0);
		return status;
	}

	private Job runningOn(Target target) {
		return jobs.values().stream().filter(x -> !x.isEnded())
				.filter(x -> x.targets.stream().anyMatch(y -> y.key().equals(target.key()))).findFirst().orElse(null);
	}

	@Override
	public ContentsAclUpdateProgress start(GObjectRef<? extends GBaseObject> changed) throws GeboPersistenceException {
		if (!isAvailable()) {
			throw new IllegalStateException("The access rights of ingested contents cannot be updated here");
		}
		return start(new Job(targetsOf(dataSourcesBelow(changed)), false),
				changed.getClassName() + " " + changed.getCode()).progress();
	}

	@Override
	public ContentsAclUpdatePartProgress startPart(ContentsAclUpdateScope scope) throws GeboPersistenceException {
		if (!isAvailable()) {
			throw new IllegalStateException("The access rights of ingested contents cannot be updated here");
		}
		return start(new Job(targetsOf(dataSourcesOf(scope)), true), scope.toString()).partProgress();
	}

	private Job start(Job job, String of) {
		synchronized (jobs) {
			for (Target target : job.targets) {
				if (runningOn(target) != null) {
					throw new IllegalStateException(
							"The access rights of the contents of " + target.name() + " are being updated already");
				}
			}
			// who coordinates a part may still have to ask how it ended
			jobs.values().removeIf(
					x -> x.isEnded() && (!x.part || x.isNotAskedFor(config.getOtherServicePatience())));
			jobs.put(job.progress().getJobId(), job);
		}
		LOGGER.info("Update {} of the ACL of the contents below {}: {} data source(s)", job.progress().getJobId(), of,
				job.targets.size());
		final Thread thread = new Thread(() -> run(job), "contents-acl-update-" + job.progress().getJobId());
		thread.setDaemon(true);
		thread.start();
		return job;
	}

	@Override
	public ContentsAclUpdateProgress stop(String jobId, boolean restore) {
		final Job job = jobId != null ? jobs.get(jobId) : null;
		if (job == null) {
			return null;
		}
		synchronized (job) {
			if (job.progress.getState() == ContentsAclUpdateState.RUNNING) {
				LOGGER.info("Update {} of the contents ACL: asked to stop{}", jobId, restore ? " and restore" : "");
				job.stopAsked = true;
				job.restoreAsked = restore;
				job.notifyAll();
				job.change(() -> job.progress.setState(ContentsAclUpdateState.STOPPING));
			}
			return job.progress();
		}
	}

	@Override
	public Flux<ContentsAclUpdateProgress> getProgress(String jobId) {
		final Job job = jobId != null ? jobs.get(jobId) : null;
		return job != null ? job.sink.asFlux() : Flux.empty();
	}

	@Override
	public ContentsAclUpdatePartProgress getPartProgress(String jobId) {
		final Job job = jobId != null ? jobs.get(jobId) : null;
		return job != null ? job.partProgress() : null;
	}

	@Override
	public ContentsAclUpdatePartProgress stopPart(String jobId, boolean restore) {
		stop(jobId, restore);
		return getPartProgress(jobId);
	}

	@Override
	public ContentsAclUpdatePartProgress completePart(String jobId) {
		final Job job = jobId != null ? jobs.get(jobId) : null;
		if (job == null) {
			return null;
		}
		synchronized (job) {
			LOGGER.debug("Update {} of the contents ACL: the parts of the other services are done too", jobId);
			job.completeAsked = true;
			job.notifyAll();
			return job.partProgress();
		}
	}

	/**
	 * Its contents are done, those of the other services maybe not: until they are, a
	 * stop may still ask to restore them all.
	 */
	private void waitForTheOtherParts(Job job) {
		final Duration patience = config.getOtherServicePatience();
		synchronized (job) {
			job.contentsDone = true;
			job.lastAsked = System.nanoTime();
			while (!job.stopAsked && !job.completeAsked) {
				if (job.isNotAskedFor(patience)) {
					LOGGER.warn("Update {} of the contents ACL: nobody asked for it since {}, it completes by itself",
							job.progress.getJobId(), patience);
					return;
				}
				try {
					job.wait(Math.max(1, Math.min(1000, patience.toMillis())));
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					return;
				}
			}
		}
	}

	private void run(Job job) {
		final String jobId = job.progress().getJobId();
		ContentsAclUpdateState end;
		try {
			countContents(job);
			for (Target target : job.targets) {
				if (job.isStopAsked()) {
					break;
				}
				update(job, target);
				if (!job.isStopAsked()) {
					job.change(() -> job.progress.setDataSourcesDone(job.progress.getDataSourcesDone() + 1));
				}
			}
			if (job.part) {
				waitForTheOtherParts(job);
			}
			final boolean stopped, restore;
			synchronized (job) {
				// from here on a stop has nothing left to stop
				stopped = job.stopAsked;
				restore = job.restoreAsked;
				if (!stopped) {
					job.progress.setState(ContentsAclUpdateState.COMPLETED);
				}
			}
			if (restore) {
				job.change(() -> job.progress.setState(ContentsAclUpdateState.RESTORING));
				restore(job);
			}
			end = restore ? ContentsAclUpdateState.RESTORED
					: stopped ? ContentsAclUpdateState.STOPPED : ContentsAclUpdateState.COMPLETED;
		} catch (RuntimeException e) {
			LOGGER.error("Update " + jobId + " of the contents ACL failed", e);
			end = ContentsAclUpdateState.FAILED;
			job.change(() -> job.progress.setErrorMessage(messageOf(e)));
		}
		try {
			mongo.remove(Query.query(Criteria.where("jobId").is(jobId)), ContentsAclUpdatePage.class);
		} catch (RuntimeException e) {
			LOGGER.warn("Update " + jobId + " of the contents ACL: its pages are left to expire", e);
		}
		final ContentsAclUpdateState state = end;
		job.change(() -> {
			job.progress.setState(state);
			job.progress.setLastMessage(true);
		});
		LOGGER.info("Update {} of the contents ACL ended: {}", jobId, job.progress());
	}

	private static String messageOf(Exception e) {
		return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
	}

	private void countContents(Job job) {
		long total = 0, kept = 0;
		for (Target target : job.targets) {
			for (Class<?> kind : List.of(GVirtualFolder.class, GDocumentReference.class)) {
				final long toUpdate = mongo.count(both(of(target.dataSource()), withAcl(target.formerAcl())), kind);
				final long updated = mongo.count(both(of(target.dataSource()), withAcl(target.acl())), kind);
				total += toUpdate;
				kept += mongo.count(Query.query(of(target.dataSource())), kind) - toUpdate - updated;
			}
		}
		final long counted = total, own = Math.max(0, kept);
		job.change(() -> {
			job.progress.setTotal(counted);
			job.progress.setKept(own);
		});
	}

	private void update(Job job, Target target) {
		if (isBeingIngested(target.dataSource())) {
			LOGGER.info("Data source {}: being ingested, its contents take the ACL at its next publication",
					target.dataSource().getCode());
			job.change(() -> job.progress.getDataSourcesBeingIngested().add(target.name()));
			return;
		}
		final long failedBefore = job.progress().getFailed();
		// the folders first: they are few, and close the browsing of what is below them
		updatePages(job, target, GVirtualFolder.class);
		updatePages(job, target, GDocumentReference.class);
		if (!job.isStopAsked() && job.progress().getFailed() == failedBefore) {
			updatePage(job, target, GVirtualFolder.class, List.of(target.rootFolder()));
		} else {
			LOGGER.debug("Data source {}: not all of its contents have the new ACL, its root folder keeps the old one",
					target.dataSource().getCode());
		}
	}

	private void updatePages(Job job, Target target, Class<? extends GAbstractVirtualFilesystemObject> kind) {
		final int pageSize = Math.max(1, config.getPageSize());
		final Query query = both(of(target.dataSource()).and("_id").ne(target.rootFolder()),
				withAcl(target.formerAcl())).cursorBatchSize(pageSize);
		query.fields().include("_id");
		List<String> page = new ArrayList<>(pageSize);
		// one cursor for all: what is updated leaves the query, a page by page search
		// would read again all that precedes
		try (Stream<org.bson.Document> codes = mongo.stream(query, org.bson.Document.class,
				mongo.getCollectionName(kind))) {
			for (java.util.Iterator<org.bson.Document> it = codes.iterator(); it.hasNext() && !job.isStopAsked();) {
				page.add(it.next().getString("_id"));
				if (page.size() == pageSize) {
					updatePage(job, target, kind, page);
					page = new ArrayList<>(pageSize);
				}
			}
		}
		if (!page.isEmpty() && !job.isStopAsked()) {
			updatePage(job, target, kind, page);
		}
	}

	private void updatePage(Job job, Target target, Class<? extends GAbstractVirtualFilesystemObject> kind,
			List<String> codes) {
		final ContentsAclUpdatePage page = new ContentsAclUpdatePage();
		page.setJobId(job.progress().getJobId());
		page.setDocuments(kind == GDocumentReference.class);
		page.setCodes(codes);
		page.setFormerAcl(target.formerAcl());
		page.setAcl(target.acl());
		try {
			mongo.insert(page);
			final long written = write(page.isDocuments(), codes, target.formerAcl(), target.acl());
			job.change(() -> job.progress.setDone(job.progress.getDone() + written));
		} catch (Exception e) {
			LOGGER.error("Data source " + target.dataSource().getCode() + ": the ACL of " + codes.size()
					+ " contents could not be updated, they take it at the next publication", e);
			job.change(() -> {
				job.progress.setFailed(job.progress.getFailed() + codes.size());
				job.progress.setErrorMessage(messageOf(e));
			});
		}
	}

	/** Writes the ACL on the contents: their chunks, what tells they are ingested, their records. */
	private long write(boolean documents, List<String> codes, List<Integer> from, List<Integer> to) throws Exception {
		if (documents) {
			for (IGIngestedChunksAclUpdater store : stores) {
				store.setAcl(codes, to);
				final long left = store.countWithOtherAcl(codes, to);
				if (left > 0) {
					throw new IllegalStateException(
							left + " chunks still have another ACL in the store " + store.getStoreKind());
				}
			}
			// an acknowledgement that does not know its ACL keeps asking for an ingestion
			mongo.updateMulti(
					Query.query(Criteria.where("contentCode").in(codes).and(ACL).ne(null)),
					new Update().set(ACL, GDocumentReferencePayload.normalizedAclAliases(to)),
					ContentHandshakeData.class);
		}
		final long written = mongo.updateMulti(both(Criteria.where("_id").in(codes), withAcl(from)),
				new Update().set(ACL, to), documents ? GDocumentReference.class : GVirtualFolder.class)
				.getModifiedCount();
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("ACL written on {} of {} {}", written, codes.size(), documents ? "documents" : "folders");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("ACL {} => {} written on {}", from, to, codes);
		}
		return written;
	}

	/** Gives the contents written by the update the ACL they had. */
	private void restore(Job job) {
		final Query ofTheJob = Query.query(Criteria.where("jobId").is(job.progress().getJobId())).cursorBatchSize(1);
		try (Stream<ContentsAclUpdatePage> pages = mongo.stream(ofTheJob, ContentsAclUpdatePage.class)) {
			pages.forEach(page -> {
				try {
					final long written = write(page.isDocuments(), page.getCodes(), page.getAcl(),
							page.getFormerAcl());
					job.change(() -> {
						job.progress.setDone(Math.max(0, job.progress.getDone() - written));
						job.progress.setRestored(job.progress.getRestored() + written);
					});
				} catch (Exception e) {
					LOGGER.error("The ACL of " + page.getCodes().size()
							+ " contents could not be restored, their next publication gives them the one of their data source",
							e);
					job.change(() -> {
						job.progress.setFailed(job.progress.getFailed() + page.getCodes().size());
						job.progress.setErrorMessage(messageOf(e));
					});
				}
			});
		}
	}
}
