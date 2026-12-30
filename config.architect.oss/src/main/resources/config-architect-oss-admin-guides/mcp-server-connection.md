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
| Credential | **None**, or an **API Key**: one key or token of the product, kept in the secrets of Gebo.ai and sent as `Authorization: Bearer <key>`, or bare in the header the server names (for example `X-API-Key`). |
| Who uses the tools | Decided by the Gebo.ai administrator: on the whole server and, where needed, on a single tool. |
| Where it is configured | **Setup > AI Models, agents & interoperability > Configure MCP Servers**. |

> **Security:** a tool does on the product what its key is allowed to do. Give Gebo.ai the key of a dedicated account of the product, limited to what the agents have to do, and connect only a server of the vendor of the product or of a publisher you trust.

### Before you start

- The address of the MCP server **as the Gebo.ai server reaches it** (for example `https://mcp.your-vendor.com`), and the path of its endpoint when the documentation gives one (for example `/mcp`).
- The key or token of the product, when the server asks one (A.3).
- A Gebo.ai administrator account and the Gebo.ai address (`http://localhost:12999` in this guide).

## Part A. In the product that publishes the MCP server

### A.1 Find the server of the product

1. Look in the documentation of the product for its MCP server: vendors usually have a page named "MCP server" or "AI integrations" with the address of the server and how to sign in.
2. Or look in the public registry of the MCP servers, `https://registry.modelcontextprotocol.io`, where publishers declare their servers: the Config Monster of Gebo.ai searches it for you by the name of the product or of its vendor and lists the servers Gebo.ai connects to, each with the values of the connection.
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

When the Config Monster proposes the connection, the same form opens already filled with what it found: check each value against the documentation of the server.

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
| **Authentication Mode** | **None** for a server asking no credential, **API Key** for one asking a key or a token. |
| **Identity credential (secret)** | With API Key: the secret holding the key (B.3). Required with API Key. |
| **API key header** | With API Key: the header the server reads its key from, for example `X-API-Key` (A.3). Left empty, the key is sent as `Authorization: Bearer <key>`. |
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
| MCP servers of Gebo.ai | `http://localhost:12999` > **Setup > AI Models, agents & interoperability > Configure MCP Servers** |
| Agents of Gebo.ai | `http://localhost:12999` > **Admin > Agents/Networks of agents** |
