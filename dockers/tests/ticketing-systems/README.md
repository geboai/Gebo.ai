# Ticketing systems test layer

Test instances of Redmine, OpenProject, GLPI and Zammad, started next to the
development stack of `dockers/docker-compose-deploy` (compose project
`gebo-monolith`) and joined to its network, to try the four handlers end to end
from the UI: add the system, add a data source, publish. The administrator's
guide of the four integrations is `docs/TICKETING-SYSTEMS-INTEGRATIONS.md`.

Every secret in these files is a throwaway test value: the ports are bound to
127.0.0.1 only, never expose these instances.

## Start and seed

The development stack must be up (its network `gebo-monolith_gebo-monolith-net`
must exist). Start one system at a time, OpenProject and Zammad take about 2 GB
each:

```bash
F=dockers/tests/ticketing-systems/docker-compose.yml
docker compose -f $F --profile redmine up -d
bash dockers/tests/ticketing-systems/seed.sh redmine
# ... test it from the UI ...
docker compose -f $F --profile redmine stop
```

`seed.sh` (bash; Git Bash on Windows) waits for the system, loads the contents of
the handler's integration test (`gebo.apps.parent/gebo.ai.app/src/test/resources/
<SYSTEM>-IT`, `redmine-seed.rb` here for Redmine) and writes the credentials to
give Gebo.ai to `.credentials/<system>.env` (git-ignored, never printed). A system
already seeded is left alone; to start over, remove its `.env` and its volumes
(`docker compose -f $F --profile <system> down -v`).

| System | Profile | System address in Gebo.ai | Browser | Credentials in `.credentials/<system>.env` |
|---|---|---|---|---|
| Redmine 6 | `redmine` | `http://redmine-test:3000` | http://localhost:3080 | `ADMIN_KEY` (admin), `READER_KEY` (a Reporter of Gebo demo only) |
| OpenProject 17 | `openproject` | `http://openproject-test` | http://localhost:8081 | `ADMIN_KEY` |
| GLPI 11 | `glpi` | `http://glpi-test` | http://localhost:8083 | `CLIENT_ID`, `CLIENT_SECRET`, `USERNAME`, `PASSWORD` |
| Zammad 7.3 | `zammad` | `http://zammad-test:3000` | http://localhost:8082 | `ADMIN_KEY` (access token) |

## Test from the UI

For each system:

1. *Setup > Enterprise integrations > &lt;system&gt; integration > + &lt;system&gt;
   system*: the address of the table above and the credentials. Saving tests the
   connection.
2. *Admin > Knowledge bases & projects*: a project in a test knowledge base, then
   *+Add data source > +&lt;system&gt;*, the system, the contents in the tree
   selector, *Save*. (The tree shows a new project or data source after a page
   reload.)
3. Open the data source, *Publish!*, and follow the publication log.

## Expected results

Measured on 2026-11-28 on the development stack, develop at `fbad964c1`:

| System | Selected | Documents | Notes |
|---|---|---|---|
| Redmine | project Gebo demo | 10 | 3 issues, the private note apart, the issue attachment, 3 wiki pages and their attachment, the project file. Gebo demo subproject is a separate entry (its issue makes 11, as in the integration test); nothing of Gebo secret |
| GLPI | entity Root entity > Gebo test entity | 11 | 2 tickets, 2 follow-ups + 1 on the second, the task, the solution, the log file, the PDF, 2 knowledge base articles |
| OpenProject | projects Gebo demo and Gebo demo sub | 11 | 5 work packages, document, meeting, news, 3 attachments. The internal comment is not listed by OpenProject Community (the integration test selects it by its path: 12) |
| Zammad | Tickets of Gebo Support and Gebo help center | 9 | 2 ticket conversations, the internal note, 2 attachments, 3 answers (published and internal) and the answer's attachment; no draft, archived or Gebo Secret contents |

Error paths checked the same day: GLPI stopped, and the OpenProject API key
revoked after saving, then *Publish!*: one error per selected item with the
reason, every document kept. Zammad data source deleted from the UI: record,
documents, jobs and acknowledgements gone; made again under the same name, it got
the same code and indexed everything again.

Known open points seen in that run: a publication whose every read fails never
closes its job (it stays "processing"); GLPI names the failing item by its raw
position (`{root=ENTITY:1, steps=[]}`) instead of a readable name.
