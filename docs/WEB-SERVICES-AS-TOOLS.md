# Web services as tools

A web service with an OpenAPI description (3.x, or Swagger 2.0) is registered once, in the
setup of the platform, and the operations chosen of it become tools of the agents. No code is
written, and no agent has them until they are chosen for it.

## Registering one

*Setup → AI Models, agents & interoperability → Configure Web Services*.

1. **The description**: at an address the installation reaches, or in a document (JSON or
   YAML). The server reads it, and lists its operations, none of them chosen.
2. **The address** its operations are called at. The description proposes it. No agent can call
   another one: the host is fixed, and a parameter of the path cannot leave it. An address of
   the internal network is allowed.
3. **The authentication**, with a secret the platform keeps:

   | Way | Secrets |
   |---|---|
   | None | |
   | Basic | user name and password, token |
   | Bearer | token, OAuth2 Google, custom |
   | API key in a header, in the query or in a cookie | token, custom |
   | OAuth2 client credentials | OAuth2 |
   | Google service account | Google Cloud JSON credentials |
   | AWS Signature Version 4 | AWS connection |

   The agents never see the credentials.
4. **The operations**: each one chosen is a tool, named with the prefix of the service and the
   name of the operation. Its description can be rewritten, and its access restricted.
5. **Before each call**, for each operation: *called directly*, *confirmed, the agents wait*,
   or *action request, the agents go on*. Reading operations (`GET`, `HEAD`, `OPTIONS`) are
   proposed as called directly, all the others as confirmed. See
   [HUMAN-IN-THE-LOOP.md](HUMAN-IN-THE-LOOP.md).
6. **Access**: who may use the tools. An operation follows its service, or has a list of its
   own.

Only who registered a web service, or an administrator, changes it. Reading the description
again keeps what was chosen, and marks the new operations and the ones that are gone. A tool
keeps its name.

## Giving them to an agent

They are in the chooser of the tools under "Web services tools", beside the ones of the
platform and of the MCP servers. An agent set to mount every tool does not get them: an
operation can write in a system of the company.

## What a tool does

- The parameters of the path, of the query, of the headers, of the cookies and of the body are
  one JSON object for the model, described by a JSON schema made of the description. The
  parameters that carry the credentials are left out.
- A text answer is the result. One longer than `maxAnswerCharacters` is cut, and kept whole as
  a file of the conversation; a file is kept in the conversation, and the model gets its name.
- A failed call is a result that begins with `ERROR: `, for the model to read and correct.
- An operation that needs a confirmation makes no call nobody allowed: where no agent can ask,
  it says so.

## Settings

| Property (`ai.gebo.openapi.clients`) | Default | Meaning |
|---|---|---|
| `requestTimeoutSeconds` | 60 | How long a call waits for its answer, for a service with no time of its own |
| `maxDescriptionBytes` | 20971520 | The largest description read |
| `maxAnswerBytes` | 20971520 | The largest answer read |
| `maxAnswerCharacters` | 100000 | How much of a text answer the tool gives |
| `accessTokenTtlSeconds` | 300 | How long an access token is used again |

## Compliance

A registered web service is in the register of the data flows of the networks of agents whose
agents have its tools (`ToolDataFlowTarget.Kind.WEB_SERVICE`): local or external, by its
address. Registering, changing and deleting one is in the security audit.

## The pieces

- `gebo.architecture.openapi-clients`: the reader of the descriptions
  (`OpenApiDescriptionReader`), the registration (`OpenApiServiceConfig`,
  `OpenApiServiceManagementService`), the tools (`OpenApiToolsSource`, `OpenApiToolCallback`)
  and the calls (`OpenApiOperationCaller`, `OpenApiAuthenticator`, `OpenApiHttpClient`).
- `gebo.architecture.openapi-clients.controllers`: `api/admin/OpenApiServiceConfigController`.
- `gebo.ui`: `GeboAIOpenApiServiceAdminComponent` and the list of the setup wizard,
  `OpenApiServicesWizardComponent`.
