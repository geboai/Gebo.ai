# Web services as tools

A web service with an OpenAPI description (3.x, or Swagger 2.0), or a SOAP web service with
its WSDL, is registered once, in the setup of the platform, and the operations chosen of it
become tools of the agents. No code is written, and no agent has them until they are chosen
for it. The SOAP web services are told apart in [SOAP web services](#soap-web-services); all
the rest holds for both.

## Registering one

*Setup → AI Models, agents & interoperability → Configure Web Services*.

1. **The description**: at an address the installation reaches, or in a document (JSON or
   YAML). The server reads it, and lists its operations, none of them chosen.
2. **The address** its operations are called at. The description proposes it: its `servers`
   (or `host` and `basePath` in Swagger 2.0), then the `servers` of its paths and operations,
   and, when the description declares none of its own, the address it was read at. No agent can call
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

   The agents never see the credentials. The secrets of the web services are kept in the
   context `openapi-tools` (`soap-tools` for the SOAP ones).

   A protected description: it is read first without credentials. When its address answers
   HTTP 401 or 403, the editor highlights the authentication: once a way and its secret are
   chosen, the description is read again with them, and they stay registered with the web
   service for its calls. They go to the address of the description only when it asks for
   them, wherever it is: choose them for a description you trust.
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

They are in the chooser of the tools under "Web services tools" ("SOAP web services tools"
for the SOAP ones), beside the ones of the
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

## SOAP web services

*Setup → AI Models, agents & interoperability → Configure SOAP Web Services*.

1. **The WSDL** (1.1): at an address the installation reaches, often the address of the
   service followed by `?wsdl`, or in a document. The XML schemas and WSDL it imports are read
   from the same host only, at most `maxImportedDocuments` of them; a WSDL given as a
   document imports nothing.
2. **The port**: a binding, SOAP 1.1 or 1.2, at an address. The first SOAP 1.1 port is
   proposed; another one is chosen in the editor, and the WSDL is read again for it. Its
   address is proposed as the address of the web service, which the administrator can change.
3. **The security**, three layers, each optional and each with secrets the platform keeps:
   - the **HTTP authentication**, the same ways and secrets as the web services with an
     OpenAPI description;
   - the **client certificate** (mutual TLS): an *X.509 certificate* secret, presented when
     the https connection is opened, also to read the WSDL: a server that refuses the
     connection without it has the editor highlight the certificate;
   - **WS-Security** in the header of each message: a *UsernameToken* (a user name and
     password or token secret; the password as a digest, with a nonce and the time, or as
     text), an *X.509 signature* of the body, the timestamp, the UsernameToken and the
     WS-Addressing headers (an *X.509 certificate* secret; RSA-SHA256, RSA-SHA1 or
     ECDSA-SHA256, exclusive canonicalization; the certificate in the message or referred by
     its issuer and serial number), and a *timestamp*. Messages are signed, not encrypted.

   What the WS-Policy of the binding asks for (UsernameToken, X.509 token, client
   certificate, WS-Addressing) is proposed, with a message for each secret to choose.
4. **WS-Addressing**: the action, the address and the identifier of each message in its
   header, proposed when the WSDL asks for it.
5. **The operations**, **before each call** and **access** as above. The operations whose
   names say they read (`get`, `find`, `list`, `search`, `query`, `read`...) are proposed as
   called directly, all the others as confirmed. An `rpc/encoded` operation cannot be a tool.

The *X.509 certificate* secret is a certificate with its private key: PEM texts (the
certificate, followed by its chain, and the key, PKCS#8, PKCS#1 or EC, encrypted or not) or a
PKCS#12 keystore (`.p12`, `.pfx`) with its password and the alias of the key. The secrets
editor reads the files.

What a tool does:

- The parts of the input message, document/literal (wrapped or not) or rpc/literal, and the
  header parts, are one JSON object for the model, described by a JSON schema made from the
  XML schemas: elements, attributes, sequences, choices, extensions, lists, enumerations;
  recursive types are cut at `maxArgumentsDepth`.
- The answer is the body of the envelope as indented XML without namespaces (the root part of
  an MTOM answer); a SOAP fault is an `ERROR: ` result with its code, its reason and its detail.

| Property (`ai.gebo.soap.clients`) | Default | Meaning |
|---|---|---|
| `maxDescriptionBytes` | 20971520 | The largest WSDL or schema read |
| `maxImportedDocuments` | 100 | How many schemas and WSDL a WSDL may import |
| `maxAnswerBytes` | 20971520 | The largest answer read |
| `maxAnswerCharacters` | 100000 | How much of an answer the tool gives |
| `maxArgumentsDepth` | 12 | How deep the arguments of an operation go |

The time a call waits and the access tokens are the ones of `ai.gebo.openapi.clients`.

## The pieces

- `gebo.architecture.openapi-clients`: the reader of the descriptions
  (`OpenApiDescriptionReader`), the registration (`OpenApiServiceConfig`,
  `OpenApiServiceManagementService`), the tools (`OpenApiToolsSource`, `OpenApiToolCallback`)
  and the calls (`OpenApiOperationCaller`, `OpenApiAuthenticator`, `OpenApiHttpClient`).
- `gebo.architecture.openapi-clients.controllers`: `api/admin/OpenApiServiceConfigController`.
- `gebo.architecture.soap-clients`: the reader of the WSDL (`WsdlReader`, `SoapSchemas`), the
  registration (`SoapServiceConfig`, `SoapServiceManagementService`), the tools
  (`SoapToolsSource`, `SoapToolCallback`) and the calls (`SoapOperationCaller`,
  `SoapEnvelopeWriter`, `SoapWsSecurity`, `SoapCredentials`); the HTTP authentication and
  client are the ones of `gebo.architecture.openapi-clients`.
- `gebo.architecture.soap-clients.controllers`: `api/admin/SoapServiceConfigController`.
- `gebo.ui`: `GeboAIOpenApiServiceAdminComponent`, `GeboAISoapServiceAdminComponent` and the
  lists of the setup wizard, `OpenApiServicesWizardComponent` and `SoapServicesWizardComponent`;
  the *X.509 certificate* secret in `GeboAiSecretsAdminEditComponent`.
