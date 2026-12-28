# Gebo.ai software capabilities

What this Gebo.ai installation (the open source edition) offers an organization, where an
administrator configures each capability, and which guide gives its step-by-step procedure.
A capability is usable once its entries are configured: what is configured now is the
configuration of the platform, not this text.

## What Gebo.ai is

An enterprise AI and retrieval-augmented generation platform installed in the company: people
ask questions and get answers built on the company's own documents and systems, with large
language models chosen by the company, in the cloud or on premise, with no lock-in on an AI
vendor. The interface is multilanguage and the platform is multiuser: every person has an
account, and what a person can read and use is decided by the administrator.

The path of a new installation: configure the language models, connect the enterprise systems
and file systems, publish the knowledge bases, give the chat profiles to the users.

## Where the administrator works

Side menu of the application:

| Menu | What it is for |
| --- | --- |
| **Setup** | The guided configuration, in six groups (below). A group with mandatory steps still to do is marked. |
| **Admin** | The administration pages: **Dashboard**, **LLMs configurations**, **Users and groups**, **Knowledge bases & projects**, **Rag chat profiles**, **Prompts**, **Agents/Networks of agents**, **Logs**, **Compliance**. |
| **Chat** | The chats the users work with. |
| **Human in the loop** | The requests the agents put to people: questions, confirmations, operations to do. |
| **Notifications** | The notifications and the system messages of the person signed in. |
| **Api Keys/MCP** | The personal API keys of the person signed in and the exposed MCP servers they can reach. |
| **Config Monster** | This assistant. |

Groups of **Setup**:

| Group | Sections |
| --- | --- |
| **Platform** | Gebo.ai work directory; Notifications (in the platform only, or by e-mail too). |
| **AI Models, agents & interoperability** | Large language models setup; Provider deals and model prices; Agents/Networks of agents; Agentic chat networks; Configure MCP Servers; Configure Exposed MCP Servers; Import external A2A agents; Expose Gebo agents over A2A. |
| **Security** | Users & Groups; Single signon, oauth2 authentication; Configure Administrative API Keys. |
| **Enterprise integrations** | One section per system whose contents can be indexed (below). |
| **Knowledge & chat** | Configure at least a knowledge base; Configure at least a "R.A.G." chat profile; Graph rag/Knowledge extraction setup; R.a.g. autotune; Chat pipeline configurations. |
| **External search** | Configure web search; Configure Deep search. |

## Language models

- Providers: OpenAI, Anthropic Claude, AWS Bedrock (Claude, Amazon Nova, Llama, Mistral and more),
  Google Vertex AI / Gemini (experimental), xAI Grok, Nvidia, Groq, Deepseek, MistralAI, Regolo.ai
  (Italian/European), OpenRouter.ai, Subconscious.dev, Awan LLM, llmax.ai, CheapestInference,
  Profundo AI; local models through Ollama or vLLM; every provider or local server compatible with
  the OpenAI API.
- Kinds of model: chat and embedding (at least one of each makes the platform work), image
  generation, text to speech, speech to text, reranking (improves the relevance of the retrieval).
- Most providers have a guided fast setup with ready model presets and an automatic lookup of
  their models.
- Each model configuration can be given tools and functions, web search included.
- Where: **Setup > AI Models, agents & interoperability > Large language models setup**, or
  **Admin > LLMs configurations**.

## Enterprise contents: systems, knowledge bases, data sources

A **system** is a configured connection to a place contents are read from. A **knowledge base**
collects documents; it is organized in **projects**; each project has one or more **data
sources**, each reading a part of a system (a site, a space, a folder, a project, a repository).
A data source is **published** to index its contents, and can be scheduled to keep them up to
date. Knowledge bases, projects and data sources each say who can read them: users and groups.

Systems that can be connected, each with a section in **Setup > Enterprise integrations**:

| System | Contents | Step-by-step guide |
| --- | --- | --- |
| Microsoft SharePoint Online | the site pages and the files of the document libraries of the sites | SharePoint connection guide |
| Microsoft OneDrive for Business (section Microsoft Sharepoint integration) | folders and files | OneDrive connection guide |
| Atlassian Confluence (Cloud and Data Center) | pages with their attachments, with their subpages when chosen | Confluence connection guide |
| Atlassian Jira Cloud | the issues of the chosen projects with comments, attachments and child issues | Jira connection guide |
| Google Drive (Workspace shared drives) | shared drives, folders or single files | Google Drive connection guide |
| Amazon S3 (and S3-compatible) | buckets, folders (key prefixes) or single files | AWS S3 connection guide |
| WebDAV servers (Nextcloud, ownCloud, OpenCloud, Pydio Cells, Seafile, ONLYOFFICE Workspace, Synology...) | folders and files | WebDAV connection guide |
| GitHub and GitHub Enterprise Server | sources, issues, pull requests, discussions, releases, action logs, projects | GitHub connection guide |
| Git repositories (GitLab, Bitbucket, Azure DevOps, Gitea/Forgejo...) | the files of a branch of a repository (on the ready Git system: the data source uses a stored identity) | Git repositories connection guide |
| Redmine | issues with notes and attachments, wiki pages, files | Redmine connection guide |
| OpenProject | work packages with activity, relations and attachments, documents, meetings, news | OpenProject connection guide |
| GLPI | helpdesk tickets with follow-ups, tasks, solutions and documents, knowledge base articles | GLPI connection guide |
| Zammad | tickets of the chosen groups with conversations and attachments, knowledge base answers | Zammad connection guide |
| Company shared filesystems | the folders of a path the Gebo.ai server reaches | Setup > Enterprise integrations > Shared filesystems paths setup |
| Uploaded files | files an administrator uploads into a data source | Admin > Knowledge bases & projects |

Each connection guide gives: Part A, what to do in the external system (exact addresses, the
account, the key, token or secret); Part B, adding the system in Gebo.ai with the connection
test; Part C, adding a data source to a knowledge base, publishing it and checking it in the
chat; Part D, troubleshooting; and the list of every address of the external system.

Where: systems in **Setup > Enterprise integrations**; knowledge bases, projects and data
sources in **Admin > Knowledge bases & projects**; the dashboards of the indexing jobs in
**Admin > Dashboard**.

## Chat for the users

- Chat with a model, without the company documents.
- Chat with the knowledge bases (retrieval-augmented generation): the answer rests on the
  documents found and cites them.
- **Agentic chat**: the AI agent takes the question step by step with its own tools. It searches
  the knowledge bases, the web and the connected enterprise systems, ranks the results with the
  reranking model, runs deep searches, browses the knowledge bases and reads whole documents.
- Chat with documents uploaded in the conversation.
- Browse the knowledge bases and pick the documents to work with.
- **Deep search**: a question is split into several searches run in parallel on the sources the
  user may use (knowledge bases, Confluence, Jira, SharePoint/OneDrive, Google Drive, GLPI,
  Redmine, OpenProject, Zammad, the web); what is found is read, the irrelevant is dropped, and a
  final analysis is written with its references. The user picks the sources of each question.
- Image generation in the chat, with a configured image generation model.
- Voice: speech to text and text to speech, with the configured models.

A **chat profile** (Admin > Rag chat profiles) is a chatbot for a task: its knowledge bases
(fixed, or chosen by the user among them), its chat model, its retrieval settings, the network
of agents that answers it, and the users and groups it is given to. Examples: a profile for the
customer support team on the product manuals and the tickets; a profile for production on the
internal technical documentation; a profile for new employees on procedures and policies.

## Web search

One provider at a time, chosen in **Setup > External search > Configure web search**: Google
Programmable Search, Tavily, Brave Search, SerpApi, NestDaddy (also news search and news feeds)
or a self-hosted SearXNG. It is checked with a real search before being saved. It serves as a
tool the chatbot calls in a conversation, as a deep search source, and as a searching agent in
the networks of agents.

## Agents and networks of agents

- Agents and networks of agents are built from the administration pages, without code: each
  agent has its job, its model, its prompt (the standard one or a customized copy) and the tools
  it may call, picked from one catalogue (knowledge base search and browsing, the searches on the
  connected systems, web search, MCP tools and more).
- A network is composed on a visual graph; the administrator chooses which network answers each
  chat type and each chat profile.
- **MCP**: Gebo.ai connects to Model Context Protocol servers to give the chatbots more tools and
  data, and exposes itself as an MCP server.
- **A2A**: external Agent2Agent agents can be imported as participants of the networks, and the
  agents and networks of Gebo.ai can be published as A2A agents.
- Where: **Setup > AI Models, agents & interoperability**, **Admin > Agents/Networks of agents**,
  **Admin > Prompts**.

## Knowledge graphs

Graph RAG and knowledge extraction (experimental): models extract a knowledge graph from the
documents, kept in Neo4j. Where: **Setup > Knowledge & chat > Graph rag/Knowledge extraction
setup**.

## Users, groups and single sign-on

- Users and groups are created by the administrator (**Admin > Users and groups**); knowledge
  bases, projects, data sources and chat profiles are given to users and groups.
- People sign in with a local account or through the company single sign-on. Providers:
  Microsoft Entra (Microsoft accounts and multitenant), Google, AWS Cognito, AWS IAM Identity
  Center, Keycloak, and any standard OAuth2 / OpenID Connect provider through the generic one
  (for example Okta, Auth0). Where: **Setup > Security > Single signon, oauth2 authentication**.
- Each provider has a step-by-step single sign-on guide: creating the client at the provider
  (exact console addresses, every setting, the client secret), the login configuration in
  Gebo.ai field by field, registering the redirect address, inviting the users and testing the
  login, troubleshooting.
- Administrative API keys for automation and MCP integrations: **Setup > Security > Configure
  Administrative API Keys**.

## Usage, costs and compliance

- **LLM usage dashboards**: calls and tokens by provider, model, kind of model, user and month;
  the administrator sees everybody, a user sees their own.
- **Costs**: provider deals and model prices (imported automatically for OpenRouter.ai and
  Regolo.ai), cost evaluation on the usage dashboard, response time and time to first token of
  each model, daily or monthly token limits on each deal with a warning to the administrators.
  Where: **Setup > AI Models, agents & interoperability > Provider deals and model prices**.
- **Security audit log** (NIS2-oriented, Wazuh/SIEM compatible): logins, changes to the model
  configurations, model invocations (metadata only), changes to secrets, API keys and
  integrations, user administration.
- **Compliance register** (GDPR Art. 30, NIS2 Art. 21): the record of processing activities built
  from the components actually running, with the personal-data scope of each source, retention
  and erasure of each store, the data-flow graph and a CSV export. Where: **Admin > Compliance**.

## How a use case is configured

The order the entries depend on each other, the same for every use case below:

1. **Language models**: at least a chat model and an embedding model (Setup > AI Models, agents &
   interoperability > Large language models setup). They index the contents and answer in the chat.
2. **People**: the users, and a group for each team that reads the same contents (Admin > Users
   and groups); or the single sign-on of the company (Setup > Security > Single signon, oauth2
   authentication), so that people sign in with their company accounts.
3. **Systems**: each place the contents are in (Setup > Enterprise integrations, the section of
   that system). The connection guide of the system gives what to prepare in it first: the
   account, the key, token or secret, with the exact addresses.
4. **Knowledge base, projects, data sources** (Admin > Knowledge bases & projects): the knowledge
   base, a project for each set of contents, in each project the data sources reading the chosen
   part of a system; who can read them (groups, users); then **publish** each data source and
   give it a schedule to keep it up to date.
5. **Chat profile** (Admin > Rag chat profiles): the knowledge bases it answers from, its chat
   model, the groups and users it is given to.
6. **Check**: in the chat, with the profile and a few real questions of the people concerned;
   then a person of the group signs in and asks the same, and one outside the group does not see
   the contents.

A use case that reuses contents already published needs only the steps after them: a new
project or data source, a new group, a new chat profile.

## Use cases: practical examples

Examples to recognize the situations of an organization and to ask about them in its own
terms: which of these is near to what happens here? Each says who it serves, where the
contents are, how it is configured in Gebo.ai step by step (the sections named are the ones of
Setup > Enterprise integrations) and what people then ask. They combine: the same
knowledge base can serve several of them, each with its chat profile and its readers.

### 1. Service technicians looking for answers in manuals and past interventions

- Situation: technicians lose time searching machine or product manuals and old service reports,
  and the same fault is diagnosed again from scratch.
- Ask: where are the manuals and the service reports (shared folders, SharePoint, a ticketing
  system)? Which product family generates most calls?
- People: service and maintenance technicians, the help desk that answers customers.
- Sources: shared filesystems or SharePoint/WebDAV for the manuals; GLPI, Zammad, Redmine,
  OpenProject or Jira for the past cases.
- Configuration, in order:
  1. A group for the technicians (and one for the help desk, when it reads less).
  2. The system of the manuals (Shared filesystems paths setup, Microsoft Sharepoint integration
     or WebDAV integration) and the ticketing system of the past cases (GLPI, Zammad, Redmine,
     OpenProject or Atlassian jira integration), each from its connection guide.
  3. A knowledge base for the service, with a project "Manuals" and a project "Past cases"; in
     each, a data source on the folders or on the projects, groups and entities of the pilot
     product family; readers: the technicians' group.
  4. Publish the data sources; schedule them, daily for the past cases.
  5. A chat profile on that knowledge base for the technicians' group.
  6. Check with five recent service questions: the answer cites the right manual and revision,
     and tells a past case from an approved procedure.
- People ask: "Which manual section covers alarm E217 on model X?" "Have we seen this fault
  before, and how was it solved?"

### 2. Customer support answering faster and in the same way

- Situation: support agents answer the same questions differently, and the right answer is in a
  closed ticket or in the product documentation nobody finds.
- Ask: which ticketing system is used? Where is the product documentation? Which answers are
  approved to be reused?
- People: first and second level support.
- Sources: the helpdesk tickets and its knowledge base answers (Zammad, GLPI), the product
  documentation (Confluence, SharePoint, Google Drive).
- Configuration, in order:
  1. A group for each support level.
  2. The helpdesk system (Zammad integration or GLPI integration) and the documentation system
     (Atlassian confluence, Microsoft Sharepoint or Google Drive/Workspaces integration).
  3. A knowledge base for the support, with a project for the tickets (the groups or entities of
     the support) and one for the product documentation; readers: the support groups.
  4. Publish; schedule the tickets often, the documentation daily.
  5. A chat profile for the support groups.
  6. Check with the questions customers asked most last month: the answer cites its source.
- People ask: "How do we answer a customer who cannot activate the licence?" "Which tickets
  describe this error message?"

### 3. Internal IT help desk

- Situation: IT staff answer the same requests on accounts, VPN, printers and software, and the
  procedures are scattered between a wiki and old tickets.
- Ask: where are the IT procedures? Which tool tracks the requests?
- People: IT staff, and all employees for the self-service questions.
- Sources: GLPI or Zammad tickets and knowledge base, the IT wiki (Confluence), the procedures on
  shared folders.
- Configuration, in order:
  1. A group for the IT staff; the procedures for everybody need no group.
  2. The ticketing system (GLPI integration or Zammad integration) and the wiki or the folders of
     the procedures (Atlassian confluence integration, Shared filesystems paths setup).
  3. Two knowledge bases: "IT procedures", readable by everybody, and "IT tickets", readable by
     the IT group only; a data source in each.
  4. Publish and schedule both.
  5. Two chat profiles: a self-service one for all employees on the procedures, one for the IT
     staff on both knowledge bases.
  6. Check that an employee outside IT gets the procedures and not the tickets.
- People ask: "How do I configure the VPN on a new laptop?" "What did we do last time the print
  server stopped?"

### 4. Onboarding of new employees

- Situation: new people ask colleagues where things are and how routine tasks are done; the
  answers exist in procedures and policies they do not know how to find.
- Ask: where are the company procedures, the policies and the onboarding material? Who should
  read which?
- People: new employees, their managers, human resources.
- Sources: SharePoint, Google Drive, Confluence or shared folders with procedures and policies.
- Configuration, in order:
  1. A group for the new employees (people leave it when the onboarding ends).
  2. The system holding procedures and policies (Microsoft Sharepoint, Google Drive/Workspaces,
     Atlassian confluence integration or Shared filesystems paths setup).
  3. A knowledge base of procedures and policies, with a data source on the onboarding material
     and one on the procedures; readers: everybody, or the group when part is reserved.
  4. Publish; schedule weekly.
  5. A chat profile "Onboarding" given to the group.
  6. Check with the questions a new person asked in the first week.
- People ask: "How do I request holidays?" "Who approves a purchase and with which form?"

### 5. Engineering and technical documentation

- Situation: designers and engineers search specifications, drawings notes, test reports and
  standards across several repositories, and reuse little of what was already done.
- Ask: where is the technical documentation kept? Is it organized by project or by product?
- People: engineering, research and development, the technical office.
- Sources: SharePoint, WebDAV servers (Nextcloud, ownCloud...), shared filesystems, Confluence.
- Configuration, in order:
  1. A group for each engineering team that reads different projects.
  2. The documentation system (Microsoft Sharepoint integration, WebDAV integration, Shared
     filesystems paths setup or Atlassian confluence integration).
  3. A knowledge base for the technical documentation with a project for each product line or
     project, a data source on its folder or site, readers by team.
  4. Publish; schedule daily where documents change.
  5. A chat profile for engineering; deep search configured for the questions that cross
     projects (Setup > External search > Configure Deep search).
  6. Check with a question whose answer is known to be in an old project.
- People ask: "Which tolerance did we specify for this component, and in which document?" "Which
  projects already used this supplier's part?"

### 6. Software development knowledge

- Situation: developers lose time understanding how a module works, why a decision was taken and
  where a similar problem was solved.
- Ask: where is the code (GitHub, GitLab, Bitbucket...)? Where are the issues and the design
  notes?
- People: developers, technical leads, the people joining a project.
- Sources: GitHub (sources, issues, pull requests, discussions, releases) or Git repositories;
  Jira, Redmine or OpenProject for the issues; Confluence for the design notes.
- Configuration, in order:
  1. A group for each development team.
  2. The code host (GitHub integration; the other Git servers, GitLab, Bitbucket, Azure DevOps...,
     need no system: their data source uses a stored identity, see the Git repositories
     connection guide), the issue tracker (Atlassian jira, Redmine or OpenProject integration) and
     the design notes (Atlassian confluence integration).
  3. A knowledge base for development with a project for each product: data sources on its
     repositories, on its issues and on its design space; readers: the team.
  4. Publish; schedule the repositories and the issues daily.
  5. A chat profile for the developers; the agentic chat for the questions that need several
     searches (Setup > AI Models, agents & interoperability > Agentic chat networks).
  6. Check with a question on a module the team knows well.
- People ask: "Where is the invoice number generated, and which issue changed it last?" "Why was
  this library replaced?"

### 7. Quality, procedures and compliance

- Situation: quality procedures, work instructions, audit reports and non-conformities are many
  and change often; people work on an old version or do not find the rule that applies.
- Ask: where is the quality system documentation? Who must read which procedures?
- People: quality managers, auditors, production and office staff.
- Sources: SharePoint, shared filesystems, Google Drive, Confluence.
- Configuration, in order:
  1. Groups by department, and one for the quality office.
  2. The system of the quality documentation (Microsoft Sharepoint, Google Drive/Workspaces,
     Atlassian confluence integration or Shared filesystems paths setup).
  3. A knowledge base of the quality system: a project for procedures and work instructions
     readable by everybody concerned, a project for audits and non-conformities readable by the
     quality office.
  4. Publish; schedule daily, so that people always read the version in force.
  5. A chat profile by department and one for the quality office.
  6. Check that a superseded procedure is no longer cited after its replacement is published;
     read the record of processing activities in Admin > Compliance.
- People ask: "Which procedure applies to a returned product?" "What did the last audit find on
  calibration?"

### 8. Sales and commercial support

- Situation: sales people answer technical and commercial questions slowly because offers,
  product sheets, price conditions and past proposals are in many folders.
- Ask: where are the product sheets, the past offers and the commercial conditions? Who may read
  the prices?
- People: sales, pre-sales, account managers.
- Sources: SharePoint or OneDrive, Google Drive, shared folders.
- Configuration, in order:
  1. A group for the sales team, and a narrower one for who may read prices.
  2. The system of the commercial material (Microsoft Sharepoint integration for SharePoint and
     OneDrive, Google Drive/Workspaces integration, Shared filesystems paths setup).
  3. A knowledge base of the commercial material: a project for product sheets and past offers
     readable by the sales group, a project for prices and conditions readable by the narrower
     group.
  4. Publish; schedule daily.
  5. A chat profile for the sales team.
  6. Check that a sales person outside the narrower group gets no price document.
- People ask: "Which product fits a customer who needs this capacity?" "What did we offer to a
  similar customer last year?"

### 9. Project knowledge and lessons learned

- Situation: when a project ends its knowledge is lost: decisions, problems and solutions stay in
  issues, meeting notes and documents nobody opens again.
- Ask: which tool manages the projects? Where are the minutes and the project documents?
- People: project managers, the teams starting a similar project.
- Sources: OpenProject (work packages, documents, meetings, news), Redmine, Jira, Confluence, the
  project folders.
- Configuration, in order:
  1. A group for each project team, or for each customer.
  2. The project tool (OpenProject, Redmine or Atlassian jira integration), the minutes and the
     documents (Atlassian confluence integration, Shared filesystems paths setup).
  3. A knowledge base of the projects with a project for each project or customer: data sources
     on its work packages or issues and on its folder; readers: its team, and the project
     managers for all.
  4. Publish; schedule the running projects daily, publish the closed ones once.
  5. A chat profile for the project managers on the whole knowledge base, one for each team.
  6. Check with a decision everybody remembers, and where it was written.
- People ask: "Which problems did we have on the last installation of this kind?" "Who decided
  to change the schedule, and why?"

### 10. Research across several company sources

- Situation: a question needs information that is partly in documents, partly in tickets, partly
  on the web, and somebody spends hours collecting it.
- Ask: which questions take long to answer today because the information is spread? Is the use of
  the web allowed?
- People: managers, analysts, technical experts.
- Sources: the knowledge bases, the connected systems searched live, the web through the
  configured search provider.
- Configuration, in order:
  1. The knowledge bases and the systems of the other use cases, already published.
  2. A web search provider, when the web is allowed (Setup > External search > Configure web
     search): Google Programmable Search, Tavily, Brave Search, SerpApi, NestDaddy or a
     self-hosted SearXNG.
  3. Deep search (Setup > External search > Configure Deep search); for each data source, the
     users and groups allowed to use it.
  4. Check with a question that needs two sources, and read the references of the analysis.
- People ask: "Collect what we know about this customer's complaints and what the standard
  requires." "Compare our procedure with the current regulation."

### 11. Human resources and company policies

- Situation: employees ask human resources the same questions about contracts, benefits, leave
  and internal rules.
- Ask: which documents can every employee read, and which are reserved?
- People: all employees for the public policies, human resources for the reserved ones.
- Sources: SharePoint, Google Drive or shared folders of human resources.
- Configuration, in order:
  1. A group for the human resources office; the public policies need no group.
  2. The system of the human resources documents (Microsoft Sharepoint, Google Drive/Workspaces
     integration or Shared filesystems paths setup).
  3. Two knowledge bases: "Company policies", readable by everybody, and "HR reserved", readable
     by the human resources group only.
  4. Publish; schedule weekly.
  5. A chat profile for all employees on the policies, one for human resources on both.
  6. Check that an employee gets the policies and nothing of the reserved documents.
- People ask: "How many days of parental leave do I have?" "What is the rule for remote work?"

### 12. Production and maintenance of the plant

- Situation: operators and maintainers need work instructions, machine documentation and the
  history of interventions near the line, quickly.
- Ask: where are the work instructions and the machine documentation? Is there a tool tracking
  maintenance requests?
- People: production operators, maintenance, plant managers.
- Sources: shared filesystems, SharePoint, a ticketing system used for maintenance requests.
- Configuration, in order:
  1. A group for each shift team or plant area, and one for maintenance.
  2. The system of the work instructions and machine documentation (Shared filesystems paths
     setup or Microsoft Sharepoint integration) and the tool of the maintenance requests (GLPI,
     Zammad, Redmine or OpenProject integration).
  3. A knowledge base of the plant with a project for each area or line: data sources on its
     instructions and on its maintenance requests; readers: the teams of that area.
  4. Publish; schedule daily.
  5. A chat profile for the shift teams, one for maintenance.
  6. Check at the line with a real changeover or fault question.
- People ask: "What is the changeover procedure for this format?" "When was this motor replaced
  and what was found?"

### 13. A private and controlled alternative to public AI chats

- Situation: people already use public AI services with company information, without control on
  what leaves the company and what it costs.
- Ask: which AI services are used today? Must the data stay on premise or in a given region?
  Is there a budget to respect?
- People: everybody, with the management and the IT responsible for the rules.
- Sources: none needed to start; the knowledge bases are added next.
- Configuration, in order:
  1. The language models the company allows (Setup > AI Models, agents & interoperability > Large
     language models setup): a cloud provider, a European one, or local models with Ollama or
     vLLM when data must stay on premise.
  2. The provider deals with the model prices and the daily or monthly token limits (Provider
     deals and model prices).
  3. The single sign-on of the company (Setup > Security > Single signon, oauth2 authentication,
     from the single sign-on guide of the provider), or the users and groups by hand.
  4. The chat with the models for everybody; the knowledge bases and the chat profiles of the
     other use cases are added next.
  5. Check the usage dashboard (Admin > Dashboard) after the first week.
- People ask: anything they asked a public chat before, here with the company's models and
  rules.

### 14. Work done step by step by AI agents

- Situation: some requests need several steps: search, read, compare, call another system, ask a
  person to confirm.
- Ask: which recurring tasks follow the same steps every time? Which need a person's
  confirmation?
- People: the teams whose recurring tasks they are.
- Sources and tools: the knowledge bases, the searches on the connected systems, web search, the
  tools of MCP servers, external A2A agents.
- Configuration, in order:
  1. The knowledge bases and the systems the task works on, already published.
  2. The tools the task needs beside them: a web search provider (Setup > External search), MCP
     servers (Configure MCP Servers), external A2A agents (Import external A2A agents).
  3. The agents, each with its job, its model, its prompt and its tools, and the network that
     composes them (Admin > Agents/Networks of agents; a system network can be copied to start).
  4. The network that answers the agentic chat or a chat profile (Agentic chat networks).
  5. Check with a real request, and answer in Human in the loop what the agents ask.
- People ask: "Prepare the summary of the open tickets of this customer with the manual sections
  that apply." "Check this request against the procedure and tell me what is missing."
