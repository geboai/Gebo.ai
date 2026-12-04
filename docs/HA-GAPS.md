# High availability — what has to be refactored

A register of the parts of Gebo.ai that were written for one running instance of a service and
have to be refactored before several instances of that service can run as a matter of course.
An entry says where the part is, what happens with several instances and why, read in the code,
what it costs as things are, what the code already has to build on, and what a refactoring would
need. It records findings, not decisions: the design of each refactoring is taken when it is done.

Entries are added as they are found. Each one names the repository, the Maven module and the step
of the workflow it is about.

## 1. Filesystem content handler: following the changes of the files

**Where.** OSS repository, module `gebo.systems.parent/gebo.filesystem.content.handler`, class
`GFilesystemChangesHandlingService`; the stored changes are `GFilesystemChangesQueueEntry`
(Mongo). The step is the automatic refresh of a filesystem data source flagged
`syncOnFilesModifications`, between one publication and the next. In the microservices deployment
the handler is the `filesystem` service, whose Helm chart
(`deploy/helm/gebo-microservices/templates/backends.yaml`) takes a number of `replicas`.

**With one instance.** A pool of threads wakes at every period, reads the followed data sources
from the database, compares each folder with the picture of it the instance keeps in memory,
stores what changed and, when the changes of a data source gathered for the window and the data
source is not being published, hands the whole group to the ingestion in one session.

**With several instances.** Nothing coordinates the instances, so each one does all of the above
on its own:

1. **Every instance looks at every followed data source.** The followed data sources are read
   from the shared database (`FilesystemProjectEndpointRepository.findBySyncOnFilesModificationsTrue`),
   and each instance has its own pictures (`pictures`, a map in memory). The work of scanning is
   done once per instance.
2. **A change is stored once per instance.** Each instance that sees a file changed writes its own
   `GFilesystemChangesQueueEntry` in the same collection.
3. **A group can be handed over twice.** `handOverDue` reads every entry stored for a data source
   (`findByEndpointCodeOrderByDetectedAtAscPartAsc`), whichever instance stored it, with no claim
   on them. One instance handing over the copies of a change tells each file once (`changesOf`
   merges them). Two instances doing it at the same time, or one after the other before the
   entries of the second are stored, open two sessions of the ingestion for the same change.
4. **What a second session costs.** The ingestion compares a document with what was last ingested
   of it (`GContentDispatchingEvaluatorImpl`), so a file handed over again unchanged is expected
   to be discarded once the acknowledgement of the first session is stored; when the two sessions
   run together the file can be chunked and embedded twice. A file gone is told deleted twice:
   its stores are erased twice, to no effect. This was read in the code, not tried with two
   instances.
5. **An instance does not know that another one is publishing.** Within an instance a hand-over
   and a publication of the same data source exclude each other: both start through
   `GeboIngestionManager.internalStartSession`, which checks and registers in one step, and a
   hand-over refused because a publication began after the look keeps its changes stored (see
   entry 3). Across instances the check is `GeboIngestionManager.isJobRunning`. Unless
   `ai.gebo.config.clustered` is true it answers from a map in the memory of the instance
   (`statusMap`), filled from the start of a session to its end. So an instance can hand over the
   changes of a data source another instance is publishing, and a second publication is refused
   only on the instance already running a session on the data source. With
   `ai.gebo.config.clustered=true` the answer comes from the job statuses in the database, but two
   instances can still both pass it (entry 3). Neither the Helm chart nor the configuration of the
   microservices sets it.
6. **The folders must be the same on every instance.** A data source names its folders by path.
   An instance that does not see a folder leaves it as it last saw it and stores nothing (a folder
   that cannot be listed is not read as emptied), so it deletes nothing; it simply does no part of
   the work for that folder.
7. **The pictures do not outlive an instance.** An instance that starts pictures each folder as it
   finds it. What changed while no instance was looking is found by the next publication. This
   holds for one instance too; with several, the instances started at different moments hold
   different pictures of the same folder.

**What it costs as things are.** Scanning and storing are multiplied by the number of instances,
and a changed file can be embedded once more than needed. Since a publication that reads the whole
data source with no error deletes what it did not meet (entry 3), a hand-over on one instance
running while another instance publishes the data source can get documents deleted by mistake:
the publication deletes what the hand-over worked on after the publication met it. The next
publication brings them back. Following the changes of the files is right with one instance of the
handler.

**What the code already has to build on.**

- `SchedulerLeaderLeaseService` and `GSchedulerLeaderLease` (`gebo.architecture.scheduling`): a
  lease in Mongo, taken and renewed with `findAndModify`, that elects one replica of `tyr` to run
  the tick of the central scheduler.
- The stored changes are already in Mongo and already carry the data source, the folder and the
  moment they were found.
- `ai.gebo.config.clustered` and the job statuses in the database already give an answer to "is
  this data source being published" that holds across instances.

**What a refactoring would need.**

- One instance at a time looking at a data source: a lease for the handler, or one for each data
  source so that the instances share the data sources among them.
- A claim on the stored changes before they are handed over (a field saying who took a group and
  until when, set with `findAndModify`), so a group is handed over once.
- The pictures stored, so that the instance taking over a data source continues from the last
  picture rather than from the folder as it finds it.
- The answer to "is this data source being published" taken from the database wherever several
  instances run, by what the deployment is rather than by a setting left to whoever installs it.

## 2. Security sessions: the activity throttle of heimdall

**Where:** Gebo.ai, Maven module `gebo.architecture.parent/gebo.architecture.security.sessions`,
`GUserSessionServiceImpl.touch`. Workflow step: recording a session's last activity, on heimdall
(and in the monolith) for its own requests, and for the touches the other microservices forward
in batches to `SessionActivityClusterController.touchSessions`.

**What happens with several instances:** the once-a-minute throttle and the rule that a session's
`lastSeen` never goes back read the per-instance `lastTouch` map, and the MongoDB update is a plain
`$set`. With more than one heimdall, a forwarded touch that is older than the last one another
instance recorded can be applied, so `lastSeen` (and the IP and user agent written with it) can move
back by up to one forwarding interval, and the throttle lets through up to one write per instance
per minute.

**What it costs as things are:** a session's last activity on the admin sessions page can be a few
minutes older than the newest one; nothing is lost and revocation is not affected (it reads the
revocation records, not `lastSeen`).

**What the code already has:** `touch(..., seenAt)` already computes the moment it writes, and the
session record already carries `lastSeen`.

**What a refactoring needs:** a conditional update (`lastSeen < seen`) in the MongoDB write instead
of the per-instance check, so every instance applies the same "never back" rule; the per-instance
throttle can stay as a write limiter.

## 3. Ingestion sessions of one data source: one at a time

**Where.** OSS repository, module `gebo.architecture.parent/gebo.architecture.contentsystems.abstraction.layer`:
`GeboIngestionManager` (`internalStartSession`, `internalEndSession`, `isJobRunning`, `statusMap`),
`GGeboIngestionJobQueueServiceImpl` (`createNewAsyncJob`, `executeSyncJob`),
`GeboInversionOfControlIngestionServiceImpl` (`getConsumer`, the sessions their caller feeds, as the
folder watcher of entry 1 does) and `GIOCContentConsumer.endConsuming`. The step is the reading of
a data source (document discovery), in the monolith and in every handler service of the
microservices.

**Why one at a time.** A session that reads the whole data source with no error ends by logically
deleting what it did not meet: the documents and folders of the data source whose `lastesJobId` is
not its own job (`GIOCContentConsumer.endConsuming`, query `…DeletedFalseAndLastesJobIdNot`). A
second session running on the same data source stamps what it meets with its own job, so the first
one, ending, deletes it: its vectors, knowledge graph and full-text contents are erased and its
record stays, deleted. The next whole reading brings it back.

**With one instance.** Every session on a data source starts through
`GeboIngestionManager.internalStartSession`: the check (`isJobRunning`) and the registration (the
job status saved, the data source put in `statusMap`) are one step under the lock of `statusMap`,
and a session running refuses the next one. Publications and scheduled readings
(`createNewAsyncJob`, `executeSyncJob`) and the sessions fed by their caller (`getConsumer`) all
start there. A session leaves `statusMap` when its reading ends (`internalReadAndVectorizeContents`),
when its consumers end (`GConsumers.end`), or when it could not start. A refused publication is
answered as before: a warning to whoever asked, a scheduled one logged and left to its next run. A
refused hand-over keeps its stored changes, with no attempt spent, for the wake-up after the
publication.

**With several instances.**

1. **By default the instances do not see each other's sessions.** Unless `ai.gebo.config.clustered`
   is true (neither the Helm chart nor the configuration of the microservices sets it),
   `isJobRunning` answers from the `statusMap` of the instance. Two instances of a handler service
   can run sessions on the same data source together: a publication asked through the API of one
   and a scheduled one delivered to the other, or a publication and a hand-over (entry 1). Each
   deletes what the other met after it.
2. **With `clustered=true` they see them, but two can still start together.** `isJobRunning`
   answers from the job statuses with `processing=true`
   (`JobStatusRepository.findByProjectEndpointReferenceClassNameAndProjectEndpointReferenceCodeAndProcessingTrue`),
   and a session's status is saved with `processing=true` in the same step, so an instance sees the
   sessions the others started. The check (a find) and the registration (a save) are two
   operations on the database under a lock of one instance only: two instances can both find no
   session running and both start one.
3. **A status stays `processing` longer than the reading.** It is closed when the whole workflow
   of the job ends (chunking, embedding) or, for one left by an instance that stopped, when the
   status daemon finds it past its timeout (`GWorkflowJobCloser`, `GWorkflowStatusDeamonServiceImpl`):
   with `clustered=true` the data source is refused meanwhile.

**What it costs as things are.** With several instances of a handler service, the documents of a
data source can be deleted by mistake when two of its sessions overlap, until the next publication
brings them back. With one instance two sessions never overlap.

**What the code already has to build on.**

- `SchedulerLeaderLeaseService` and `GSchedulerLeaderLease` (`gebo.architecture.scheduling`): a
  lease in Mongo, taken and renewed with `findAndModify`.
- The job statuses in the database, carrying the data source and `processing`.
- `internalStartSession` and `internalEndSession`: the one place where every session on a data
  source starts and ends.

**What a refactoring would need.**

- A claim on the data source taken atomically in the database (a document per data source set
  with `findAndModify`, or a unique index on the running session of a data source), released at
  the end of the reading rather than of the whole workflow, and with an expiry renewed while the
  reading runs so that an instance that stopped does not hold it.
- `isJobRunning` answering from that claim whatever the deployment.

## 4. Remote A2A agents: the card the calls hold

**Where:** Gebo.ai, Maven module `gebo.architecture.parent/gebo.architecture.a2a-clients`,
`A2AClientConnector` (`endpointCache`, `inputModesCache`, `refreshAgentCard`), reached through
`A2AClientConfigController.refreshAgentCard`. Workflow step: the calls to a remote A2A agent of a
network of agents, in the monolith and in brain, the only service that mounts remote agents.

**What happens with several instances:** each instance holds what the remote Agent Card says (the
JSON-RPC endpoint, where an API key goes, the input types) for up to ten minutes after it read it.
"Refresh agent card" on the remote agent form drops that and reads the card again only on the
instance that serves the request; the other instances keep what they hold until it expires.

**What it costs as things are:** after a remote agent changes its card, the calls served by the
other instances can keep the old endpoint or put the key in the old place, and fail, for up to ten
minutes after a refresh.

**What the code already has:** the hold is keyed by the card URL and already expires on its own;
dropping it for one card is `invalidateEndpointCache`.

**What a refactoring needs:** the refresh reaching every instance (a message to all the instances
of the service, or a version of the card kept in MongoDB that the calls compare before using what
they hold).
