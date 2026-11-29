# Ticketing and project systems: Redmine, OpenProject, GLPI, Zammad

Gebo.ai indexes the contents of four ticketing and project management systems
into knowledge bases, and searches them live from the chat. Each one is set up
the same way:

1. **a system**: where the server is and the account Gebo.ai reads with
   (*Setup > Enterprise integrations > &lt;system&gt; integration*);
2. **a data source** in a knowledge base project: which contents of that system
   are shared (*Admin > Knowledge bases & projects > &lt;project&gt; > +Add data
   source > +&lt;system&gt;*);
3. **Publish!**: the data source is read, and every ticket, comment, attachment
   and article becomes a document of the knowledge base.

Gebo.ai reads **what the system's account can see**. Use a dedicated account
limited to the projects, entities or groups you mean to share: private notes,
internal comments and internal answers that account can read are indexed too
(each as a document of its own, flagged in its metadata).

| | Redmine | OpenProject | GLPI | Zammad |
|---|---|---|---|---|
| Tested release | 6 | 17.9 (Community) | 11.0, 12.0 | 7.3 |
| Credentials | API key, or user name and password | API key | OAuth client (password grant, `api` scope) + GLPI user | Access token |
| Selectable contents | projects, their issues/wiki/files sections, single issues, wiki pages, files | projects, their work packages/documents/meetings/news sections, single work packages, documents, meetings, news | entities, their Tickets or Knowledge base sections, single tickets, single articles | groups, single tickets, knowledge bases, their categories, single answers |
| Microservice (port) | redmine.gebo.ai (13021) | openproject.gebo.ai (13023) | glpi.gebo.ai (13022) | zammad.gebo.ai (13024) |

Every data source also has: a contents organization criteria text (it tells the
AI how the shared contents are organized), the update checks schedule (not
scheduled: the data source is read again only when published by hand), *Open zip
attachments*, and *Contains personal data* for the compliance register.

The address of a system must be the one **the Gebo.ai server** reaches: in a
docker deployment, the name of the container on the shared network, not
`localhost`.

## Redmine

**In Redmine**: enable the REST web service (*Administration > Settings > API*),
then copy the API key of the account (*My account > API access key*).

**System** (*Setup > Enterprise integrations > Redmine integration > + Redmine
system*): description, authentication method (API key, or user name and
password), base internet address (e.g. `https://redmine.example.com`), account
(for reference only), API key. Saving tests the connection: wrong credentials
or an unreachable server are shown and the system is not saved.

![Redmine system](images/ticketing-systems/redmine-1-system.png)

**Data source**: pick the Redmine system, then the contents in the tree selector,
which browses Redmine live. Subprojects are listed as projects of their own:
selecting a project does not select its subprojects.

![Redmine data source](images/ticketing-systems/redmine-2-data-source.png)
![Redmine contents selector](images/ticketing-systems/redmine-3-contents-selector.png)

**Documents**: one per issue (subject, description, public notes), one per
private note, one per attachment, one per wiki page and its attachments, one per
project file.

**Live search** (chat tools): issues by project, issue number, text in subject,
description and notes (any or all terms), tracker, status, open/closed,
priority, assigned to the person asking, creation and update dates.

## OpenProject

**In OpenProject**: create an API token for the account (*My account > Access
tokens > API*).

**System**: description, base internet address without `/api/v3`
(e.g. `https://openproject.example.com`), API key. Saving tests the connection.

![OpenProject system](images/ticketing-systems/openproject-1-system.png)

**Data source**: pick the system, then projects, their sections or single items.
As with Redmine, subprojects are separate entries.

![OpenProject data source](images/ticketing-systems/openproject-2-data-source.png)
![OpenProject contents selector](images/ticketing-systems/openproject-3-contents-selector.png)

**Documents**: one per work package (with its activity and relations), one per
attachment, one per document, meeting (with its agenda) and news item.

**Internal comments**: OpenProject Community does not list internal comments
among a work package's activities, so a project or work package selection does
not include them. With an OpenProject edition that lists them they are indexed,
each as a document of its own flagged as internal; on Community a single
internal comment can still be selected by its path.

**Live search**: work packages by project, number, text in subject, description
and comments, type, status, open/closed, priority, assigned to the person
asking, creation and update dates.

## GLPI

**In GLPI** (11 or later, high-level API v2): enable the API (*Setup > General >
API*), then register an OAuth client (*Setup > OAuth clients*) allowing the
**Password** grant and the **api** scope, and copy its client id and secret.

**System**: description, GLPI address (e.g. `https://glpi.example.com`), the
OAuth client id and secret, the user name and password of the GLPI user Gebo.ai
reads as. Saving asks GLPI for a token, so wrong credentials are caught there.

![GLPI system](images/ticketing-systems/glpi-1-system.png)

**Data source**: pick whole entities, their Tickets or Knowledge base sections,
single tickets or single articles.

![GLPI data source](images/ticketing-systems/glpi-2-data-source.png)
![GLPI contents selector](images/ticketing-systems/glpi-3-contents-selector.png)

**Documents**: one per ticket body, one per follow-up, task and solution, one per
attached document (PDFs and office files are read), one per knowledge base
article.

**Live search**: tickets and/or knowledge base articles by entity, ticket number,
words in the title or in the content, ticket status, type (incident, request),
priority, ITIL category and creation date.

## Zammad

**In Zammad**: enable token access (*Settings > System > API*), then create an
access token for an agent (*Profile > Token Access*) with the `ticket.agent` and
`knowledge_base.reader` permissions. Elasticsearch is not required.

**System**: description, base internet address without `/api/v1`
(e.g. `https://helpdesk.example.com`), access token. Saving tests the token.

![Zammad system](images/ticketing-systems/zammad-1-system.png)

**Data source**: groups (every ticket of the group), single tickets, knowledge
bases, their categories or single answers.

![Zammad data source](images/ticketing-systems/zammad-2-data-source.png)
![Zammad contents selector](images/ticketing-systems/zammad-3-contents-selector.png)

**Documents**: one per ticket conversation, one per internal note, one per
article attachment, one per published or internal knowledge base answer and its
attachments. Draft and archived answers are not indexed.

**Live search**: tickets by group, ticket number, text in titles and messages,
state, open/closed, priority, owned by the person asking, creation and update
dates; the same text terms also search the knowledge base answers unless the
person asks for tickets only.

## When something goes wrong

A failure while reading is reported once per selected item in the data source's
publication log, with the reason the system gave (for example *OpenProject
refused the credentials (401): check the API key of the OpenProject system, it
may have been revoked or its user locked*). The documents already indexed are
kept: a read failure never deletes them.

Deleting a data source removes its documents, its vectors and the record of
what was ingested: a data source created again under the same name indexes
everything again.

## Testing locally

`dockers/tests/ticketing-systems` starts the four systems next to the
development stack and seeds them with the integration tests' contents; its
README walks through the whole procedure and lists the expected results.
