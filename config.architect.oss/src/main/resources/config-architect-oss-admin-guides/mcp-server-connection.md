# Gebo.ai: MCP server connection guide

Give the agents and the chatbots of Gebo.ai the tools of an external MCP (Model Context Protocol) server

The guide writes http://localhost:12999 as the address of Gebo.ai, the one of a local installation: use the address of this installation in its place.

## How to use this guide

The guide has four parts, to be followed in order:

| Part | Where | Who | Result |
| --- | --- | --- | --- |
| **A** | the product that publishes the MCP server (vendor) | its administrator | the address of the MCP server and a key for Gebo.ai |
| **B** | Gebo.ai > Setup | Gebo.ai administrator | the MCP server connected, its connection checked and its tools read |
| **C** | Gebo.ai > Setup and Admin | Gebo.ai administrator | who may use the tools decided, the tools given to the agents, its resources published in a knowledge base, verified in the chat |
| **D** | both | both | troubleshooting: symptom, cause, fix, and tests |

Conventions: **bold** marks the exact labels of buttons, menus and fields as they appear on screen; `monospaced text` marks values to type, addresses and commands; *italics* mark page titles.

## Overview

MCP (Model Context Protocol) is the open protocol software vendors use to publish what their product can do for an AI assistant: a set of **tools** (operations with a name, a description and their parameters), and sometimes resources and prompts. Gebo.ai connects to an MCP server as a client, reads the tools it publishes and gives them to its agents and chatbots: while it answers, the AI calls the tool on the product, live, and works with what the product returns.

A content system and an MCP server serve two different needs, and one product can have both:

| | Content system (Setup > Enterprise integrations) | MCP server (this guide) |
| --- | --- | --- |
| What it brings | the contents of the product, indexed in a knowledge base | the operations of the product, as tools of the agents |
| When it works | at publishing: the contents are read, indexed and then searched | at answer time: the AI calls the product while it answers |
| Typical use | "what do our procedures say about..." | "open a ticket", "what is the state of order 4521", "list today's alerts" |

| Item | Details |
| --- | --- |
| What Gebo.ai reads from the server | Its tools, its resources and its prompts, listed in the tabs **Exported Tools**, **Exported Resources** and **Exported Prompts** of the connection. |
| How the server is reached | Over the network, at an address: **Streamable HTTP** (the current transport of MCP, one endpoint, usually `/mcp`) or **SSE Legacy** (Server-Sent Events, usually `/sse`). |
| Credential | **None**; an **API Key**: one key or token of the product, kept in the secrets of Gebo.ai and sent as `Authorization: Bearer <key>`, or bare in the header the server names (for example `X-API-Key`); or the **Single sign-on of the person**: each person reaches the server with a token issued in their own name, obtained from the single sign-on they logged in to Gebo.ai with (B.5). |
| Who uses the tools | Decided by the Gebo.ai administrator: on the whole server and, where needed, on a single tool. |
| Where it is configured | **Setup > AI Models, agents & interoperability > Configure MCP Servers**. |

> **Security:** a tool does on the product what its key is allowed to do. Give Gebo.ai the key of a dedicated account of the product, limited to what the agents have to do, and connect only a server of the vendor of the product or of a publisher you trust.

### Before you start

- The address of the MCP server **as the Gebo.ai server reaches it** (for example `https://mcp.your-vendor.com`), and the path of its endpoint when the documentation gives one (for example `/mcp`).
- The key or token of the product, when the server asks one (A.3).
- For the single sign-on of the person (B.5): the single sign-on of Gebo.ai configured on the identity provider of the organization, which the MCP server relies on too. When the MCP server has an authorization server of its own, also the client registered for Gebo.ai there.
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).

## Part A. In the product that publishes the MCP server

### A.1 Find the server of the product

1. Look in the documentation of the product for its MCP server: vendors usually have a page named "MCP server" or "AI integrations" with the address of the server and how to sign in.
2. Or look in the public registry of the MCP servers, `https://registry.modelcontextprotocol.io`, where publishers declare their servers: the AI Implementation Consultant of Gebo.ai searches it for you by the name of the product or of its vendor and lists the servers Gebo.ai connects to, each with the values of the connection.
3. Write down four things: the **address** of the server, the **path of its endpoint**, the **transport** (Streamable HTTP or SSE) and **how it is signed in to** (no credential, or a key, and in which header).

### A.2 Check who publishes it

The registry lists what each publisher declares, and anybody can publish a server. The first part of the name of a server tells who publishes it:

| Name starts with | Published by |
| --- | --- |
| a reversed internet domain, as `com.your-vendor/...` | whoever owns that domain: for `com.your-vendor`, the owner of `your-vendor.com` |
| `io.github.<account>/...` | that GitHub account |

Prefer the server the vendor of the product publishes under its own domain. Before giving a key to a server of somebody else, read its page and its source code, which the registry links.

### A.3 Get the key from the product

1. In the product, create a dedicated account for Gebo.ai, or choose the one the agents will act as.
2. Give it only the permissions the agents need: the tools do what this account may do.
3. Create its **API key** or **personal access token** in the page of the product the documentation of its MCP server names, and copy it: most products show it once.
4. Note the header the documentation asks the key in. When it shows `Authorization: Bearer <key>`, no header is to be noted; when it names one, as `X-API-Key`, note that name.

### A.4 Check that the server answers

From the machine where Gebo.ai runs, send the server the opening request of MCP (leave the `Authorization` line out for a server asking no key):

```
curl -i -X POST https://mcp.your-vendor.com/mcp \
  -H "Content-Type: application/json" \
  -H "Accept: application/json, text/event-stream" \
  -H "Authorization: Bearer <key>" \
  -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2025-06-18","capabilities":{},"clientInfo":{"name":"curl","version":"1"}}}'
```

| Answer | Meaning |
| --- | --- |
| `200` with a `result` naming the server | The server answers on Streamable HTTP at this address and takes the key. |
| `401` or `403` | The address is right; the key or its header is not (A.3). |
| `404` or `405` | The path of the endpoint is another one, or the server speaks SSE: try its `/sse` path with **SSE Legacy**. |
| no answer | The Gebo.ai server does not reach the address: a firewall, a proxy or a name that is not resolved. |

## Part B. In Gebo.ai: the connection

### B.1 Open the connection form

1. Sign in to Gebo.ai as an administrator.
2. Open **Setup > AI Models, agents & interoperability > Configure MCP Servers**: the page *Setup MCP Server Connections* lists the servers already connected.
3. Press **Add MCP Server**: the form *Editing MCP Client Configuration* opens on its tab **General settings**.

When the AI Implementation Consultant proposes the connection, the same form opens already filled with what it found: check each value against the documentation of the server.

### B.2 Fill the general settings

| Field | What to write |
| --- | --- |
| **Description** | The name of the connection as it will be listed, for example `Helpdesk tools`. Required. |
| **Unique Code** | Written by Gebo.ai when the connection is saved. |
| **Transport Type** | **Streamable HTTP** or **SSE Legacy**, as the server speaks (A.1). The form opens on SSE Legacy. |
| **Exporting Prefix** | What is written before the name of each tool of this server where the agents choose their tools, for example `helpdesk-`. Short, and different for each server. The form proposes `mcp-`. Required. |
| **Base URL** | The address of the server without the path of its endpoint, for example `https://mcp.your-vendor.com`. Required. |
| **MCP Endpoint path** | With Streamable HTTP: the path of the endpoint, for example `/mcp`. Left empty, `/mcp` is used. |
| **SSE Endpoint path** | With SSE Legacy: the path of the events endpoint, for example `/sse`. Left empty, `/sse` is used. |
| **Authentication Mode** | **None** for a server asking no credential, **API Key** for one asking a key or a token, **Single sign-on of the person** for a server of the organization that takes each person's own identity (B.5). |
| **Identity credential (secret)** | With API Key: the secret holding the key (B.3). Required with API Key. |
| **API key header** | With API Key: the header the server reads its key from, for example `X-API-Key` (A.3). Left empty, the key is sent as `Authorization: Bearer <key>`. |
| **Login configuration** | With Single sign-on of the person: the single sign-on configuration of Gebo.ai whose identity provider vouches for the person (B.5). Required with that mode. |
| **Client at the server's authorization server** | With Single sign-on of the person, the form shows this field when **Check MCP Server connectivity** finds that the MCP server has an authorization server of its own: the OAuth2 configuration, of purpose Integration client, holding the application registered for Gebo.ai there (B.5). With an MCP server that relies on the identity provider of the login configuration there is nothing to choose: the client of the login configuration asks the token of the server too. |
| **Scopes** | With Single sign-on of the person: the scopes asked for the person's token, separated by spaces. Left empty, the check fills them with the scopes the server announces. |
| **Authorization server**, **Resource** | With Single sign-on of the person: written by the check, which reads them from the server, and saved with the connection. |
| **Request timeout (seconds)** | How long a request to this server waits for its answer, a tool call for example. Left empty, the time of the installation applies: the field shows it. |

### B.3 Put the key in a secret

1. Set **Authentication Mode** to **API Key**: the field **Identity credential (secret)** becomes active.
2. In **Identity credential (secret)** choose a token already kept for the MCP connections, or create a new one from the field and paste the key of A.3 in it.
3. The key is kept in the secrets of Gebo.ai from then on: the form shows the name of the secret, never the key.

### B.4 Check the connection and read the tools

1. Press **Check MCP Server connectivity**. Gebo.ai connects to the server with the values of the form and reads what it publishes.
2. On success the form says **Connected**: *MCP Server connection verified. Exported tools, resources, and prompts successfully discovered.* The tabs **Exported Tools**, **Exported Resources** and **Exported Prompts** fill with what was read.
3. Open **Exported Tools** and read the list: each tool with its **Name**, its **Description**, its **Access** and its **Status**.
4. Press **Save**.

To read the tools again later, when the product adds or removes some, open the connection with **Edit MCP Server** and press **Refresh MCP Server exports**: the **Status** of each tool then says **Added on Server**, **Deleted on Server** or **Synchronized**. Save to keep the result.

### B.5 Single sign-on of the person

With this authentication each person calls the tools in their own name. The person signs in to Gebo.ai with the single sign-on of the organization; when an agent calls a tool of the server for them, Gebo.ai asks the identity provider for a grant in the name of that person and for that server, exchanges it for an access token of that person, and the call carries it. The server answers with what that person may see and do there, and the person is asked nothing. It is the MCP extension *Enterprise-Managed Authorization*.

Gebo.ai is registered once as an application at the identity provider of the organization: that registration, the one of the login configuration, is what the single sign-on of the people and the access to the MCP servers of the organization both rest on.

**The MCP server relies on the identity provider of the organization.** It is the usual case: the server names that identity provider as its authorization server. Ask its administrator:

| Who | What to ask |
| --- | --- |
| The administrator of the identity provider (the one Gebo.ai signs people in with) | For the Gebo.ai client, the one of the login configuration (its client id is in **Setup > Security > Single signon, oauth2 authentication**): the token exchange grant, with a policy that lets it obtain grants for the MCP server for the people who use it, and the JWT bearer grant, to turn each grant into the access token of the server. |

**The MCP server has an authorization server of its own.** The identity provider issues the grant and the authorization server of the server turns it into the access token. Ask both administrators:

| Who | What to ask |
| --- | --- |
| The administrator of the identity provider | For the Gebo.ai client of the login configuration: the token exchange grant, with a policy that lets it obtain grants for the MCP server for the people who use it. |
| The administrator of the MCP server | A client for Gebo.ai at the authorization server of the MCP server: its client id, its secret and the token address of that authorization server; and that authorization server trusting the identity provider of the organization. Where the authorization server compares the client named in the grant with the client that presents it, the client id is the same as the one Gebo.ai has at the identity provider. |

In Gebo.ai:

1. In **Setup > Security > Single signon, oauth2 authentication**, the single sign-on of the organization is configured as a login configuration (see the single sign-on guides): the people log in with it.
2. In the connection form set **Authentication Mode** to **Single sign-on of the person**.
3. In **Login configuration** choose that login configuration.
4. With an MCP server that relies on the identity provider of the login configuration there is nothing else to choose: the client of the login configuration asks the token of the server too. When the check of step 6 finds that the server has an authorization server of its own, the form shows **Client at the server's authorization server**: choose there the OAuth2 configuration that holds the client Gebo.ai has at that authorization server, or create it from the field: **Configuration purpose** set to **Integration client**, the client id, the secret, and in **Token URL** the token address of the authorization server of the MCP server. A client secret is sent to the token address of its own configuration and to no other.
5. Leave **Scopes** empty to take the scopes the server announces, or write the ones to ask.
6. Press **Check MCP Server connectivity** while signed in to Gebo.ai through that login configuration. The check shows each step with what it read:
   1. the server called without a credential, and the address of its metadata;
   2. the protected resource metadata of the server: its resource identifier, its authorization server, its scopes;
   3. the authorization server: its issuer, its token address, whether it lists the grant, and whether it is the identity provider of the login configuration;
   4. the identity provider of the login configuration;
   5. the two token requests, made in your name: the grant asked of the identity provider, then the access token of the server;
   6. the tools, the resources and the prompts read with that token;
   7. the knowledge bases: the server read as a data source of a knowledge base reads it (C.3), with a token Gebo.ai asks as the application, and the resources the server lists with it.
7. The form says **Connected**, **Authorization server** and **Resource** are filled, and the tabs list what was read. Press **Save**.

Pressed by an administrator signed in with a password, the check makes steps 1 to 4, shows their answers and fills **Authorization server**, **Resource** and **Scopes**; steps 5 and 6 are made when the check is pressed by someone signed in through the login configuration, and step 7, which is not in the name of a person, is made in both cases.

A call a person allows in the **Human in the loop** panel runs in the name of the owner of the conversation, with a token obtained from their open single sign-on session.

## Part C. In Gebo.ai: who uses the tools, and the agents

### C.1 Decide who may use the tools

1. In the connection form open the tab **Security access settings**: it holds the access list of the whole server, with the grants to read and to execute. The people it names are the ones whose chats and agents may call the tools.
2. For a single tool that fewer people should use, open **Exported Tools** and press **Edit Permissions** on its line: the tool gets its own list. The column **Access** says **Own list** for such a tool and **As the client** for a tool following the list of the server.
3. In the column **Not automounted** tick the tools that change or delete data in the product, or that should be used only by an agent built for them: a ticked tool is not mounted by the agents that mount every tool, and reaches only the agents naming the MCP tools.
4. Press **Save**.

### C.2 Give the tools to the agents

1. Open **Admin > Agents/Networks of agents** and the agent that has to use the product.
2. Among the tools the agent may call, the ones of the connected servers are under **MCP Servers tools**, each named with the prefix of its server followed by its name on the server, for example `helpdesk-create_ticket`.
3. An agent that mounts every tool has them at once, the ones ticked **Not automounted** apart; for the other agents choose the tools the agent needs.
4. Tell the agent in its prompt when to use them, in the words of the people who will ask.

### C.3 Publish the resources of the server in a knowledge base

A server that publishes resources (documents, pages, records to read: the tab **Exported Resources** lists them) has them indexed in a knowledge base, beside its tools:

1. Open **Admin > Knowledge bases & projects** and the project that will hold them.
2. Press **+MCP server** (*add an external MCP server data source*).
3. Fill **Description**, choose the connection in **MCP server** and tick the resources to index in **Selected MCP resources**.
4. Press **Save**, then **Publish!**: the resources are read through the same connection and its key, and the chat then answers from them like from any other content.

**A connection with Single sign-on of the person (B.5).** A knowledge base is read once for all its readers, so its data source reads the server as the application Gebo.ai itself: the client of the connection (the one of the login configuration, or the one chosen in **Client at the server's authorization server**) asks the authorization server a token of its own with the client-credentials grant, and the resources are listed and read with it, also in the tree of **Selected MCP resources**. Who reads the knowledge base is decided by the access list of the knowledge base; the tools of the agents on the same connection go on with the token of each person. Ask the administrator of the authorization server:

| Who | What to ask |
| --- | --- |
| The administrator of the authorization server the MCP server relies on (the identity provider of the organization, or the server's own) | For the Gebo.ai client: the client-credentials grant, with the scopes of the connection, and the permission for that application to read the resources to publish. |

Step 7 of **Check MCP Server connectivity** (B.5) shows the answer: the token given to the application and the number of resources the server lists with it.

### C.4 Verify in the chat

1. Open a chat that the agent answers, signed in as one of the people the access list names.
2. Ask something only the product can answer, for example the state of a ticket by its number.
3. The answer shows the call of the tool among its steps, and what the product returned.

## Part D. Troubleshooting

| Symptom | Cause | Fix |
| --- | --- | --- |
| **Check MCP Server connectivity** gets no answer | The Gebo.ai server does not reach the address. | Run the test of A.4 from the machine where Gebo.ai runs; open the firewall or set the proxy. |
| The check fails on a server that answers the test of A.4 | The transport or the path of the endpoint is another one. | Set **Transport Type** as the server speaks and the path the documentation gives in **MCP Endpoint path** or **SSE Endpoint path**. |
| The check is refused (401, 403) | The key is not valid, lacks permissions, or goes in the wrong header. | Create the key again (A.3); when the documentation names a header, write it in **API key header**, otherwise leave that field empty. |
| The check answers *The MCP server refused the credentials* (HTTP 401) on a server with **None** | The server asks a sign-in of its own. | Create an API key or a personal access token in the product, put it in a secret and use **API Key**; the documentation of the server says which token it accepts. |
| With Single sign-on of the person, the check stops at *2. The protected resource metadata of the MCP server* | The server publishes no metadata, or metadata for another address. | Write in **Base URL** and in the endpoint path the address the server names as its resource; ask the administrator of the server for its protected resource metadata. |
| The check stops at *3. The authorization server of the MCP server* | The authorization server lists neither the grant profile nor the JWT bearer grant. | Ask the administrator of the MCP server to enable the identity assertion grant on its authorization server. |
| Step 3 of the check says that *the server has an authorization server of its own* | The MCP server names an authorization server that is not the identity provider of the login configuration, and no client is chosen for it. | Choose in **Client at the server's authorization server**, which the form shows after that check, the OAuth2 configuration of the client Gebo.ai has there (B.5), and press the check again. |
| The check stops at *5. The grant, asked of the identity provider*, with `access_denied` or `invalid_target` | The policy of the identity provider does not name this server for this person. | It is for the administrator of the identity provider: the Gebo.ai client, the person and the server in the policy. |
| The check stops at *5. The access token, asked of the server's authorization server* | The authorization server does not accept the grant: the client is not given the JWT bearer grant, or, at an authorization server of the server's own, it does not trust the identity provider, it does not know the person, or the client differs. | Read the description it gives in the message (for example *User not found*) and ask the administrator of that authorization server. |
| Step *7. The knowledge bases* of the check says that *the authorization server gave no token to the application Gebo.ai* | The client of the connection is not allowed the client-credentials grant. | For a server whose resources go in a knowledge base (C.3), ask the administrator of the authorization server to allow it to the Gebo.ai client. The tools of the agents use the token of each person and work as the steps 5 and 6 show. |
| Step *7. The knowledge bases* says that *the MCP server refused the token of the application* | The server accepts the tokens of the people and not the one of the application. | Ask the administrator of the MCP server to let the Gebo.ai application read the resources to publish. |
| A tool answers that it *needs the person connected to Gebo.ai through the login configuration* | The person signed in with a password or with another login configuration. | The person logs in with the single sign-on named in the message and asks again. |
| A tool answers that *the address of this connection is not the one of the MCP server the connection check found* | **Base URL** or the endpoint path changed after the check. | Press **Refresh MCP Server exports** and save. |
| **Exported Tools** is empty or cannot be opened | The tools were never read. | Press **Check MCP Server connectivity** (or **Refresh MCP Server exports**) and save. |
| A person's chat does not use a tool | The access list does not name them, the tool is ticked **Not automounted**, or the agent does not have it. | Check C.1 and C.2. |
| A tool is marked **Deleted on Server** | The product no longer publishes it. | Remove it from the agents that named it; refresh after the product is updated. |
| A tool call ends before the product answers | The product takes longer than the time allowed. | Raise **Request timeout (seconds)** on the connection. |
| Two servers publish tools with the same name | Their prefixes are the same. | Give each connection its own **Exporting Prefix**. |

## URL references

| What | Address |
| --- | --- |
| Public registry of the MCP servers | `https://registry.modelcontextprotocol.io` |
| The protocol | `https://modelcontextprotocol.io` |
| The extension of the single sign-on of the person | `https://modelcontextprotocol.io/extensions/auth/enterprise-managed-authorization` |
| Single sign-on configurations of Gebo.ai | `http://localhost:12999` > **Setup > Security > Single signon, oauth2 authentication** |
| MCP servers of Gebo.ai | `http://localhost:12999` > **Setup > AI Models, agents & interoperability > Configure MCP Servers** |
| Agents of Gebo.ai | `http://localhost:12999` > **Admin > Agents/Networks of agents** |
