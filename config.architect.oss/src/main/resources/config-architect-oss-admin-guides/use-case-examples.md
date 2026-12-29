# Gebo.ai use cases: practical examples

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
