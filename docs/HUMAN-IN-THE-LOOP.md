# Human in the loop

An agent can need a person: to answer a question, or to allow something it wants to do.
This document says what a person is asked, where, what the agents do meanwhile, and how the
panel of the requests is extended. How a network of agents stops and starts again is in
[AGENTS-NETWORK-SUSPENSION-AND-RESPAWN.md](AGENTS-NETWORK-SUSPENSION-AND-RESPAWN.md).

## The two kinds of action

A call to a tool that a person has to allow is one of two kinds, and an administrator
chooses which (`ToolCallConfirmation`):

| | The agents wait (`AGENTS_WAIT`) | Action request (`ACTION_REQUEST`) |
|---|---|---|
| The network of agents | is suspended, and starts again with the answer | goes on |
| What the agent gets | the result of the call, or the refusal | an **operation identifier** (`OP-` and ten characters) |
| When the call is made | by the agent, after the answer | by the platform, as soon as somebody allows it |
| Where a person decides | in the conversation, or in the human in the loop requests when nobody is in it | in the human in the loop requests |
| What came of it | in the answer of the agents | in the human in the loop requests, in a message to who the agents worked for, and read by the agents with the identifier |
| Which tools | every tool | the ones that call outside: web services and MCP servers (`IGExternalToolCallback`) |

`NOT_NEEDED` is the third value: the call is made as the model makes it.

### Who chooses

- **For a web service**, each operation is set where the service is registered (see
  [WEB-SERVICES-AS-TOOLS.md](WEB-SERVICES-AS-TOOLS.md)). It holds for every agent.
- **For every other tool**, the configuration of the agent: `toolsNeedingConfirmation` lists
  the tools a person confirms, `toolsRequestedAsActions` the ones of them that are action
  requests. A tool that works on the files or on the state of the run cannot be performed
  when the run is over: listed there, it keeps the agents waiting.

What a tool says by itself wins over the configuration of the agent. A tool says it by
implementing `IGConfirmableToolCallback`.

### Interactive or not

The request a network of agents answers says whether a person is there:
`GeboChatRequest.requestContextType`, `CHAT` (also when it is not given) or
`NON_INTERACTIVE_SERVICE`. A call that keeps the agents waiting is asked in the conversation
in the first case, among the human in the loop requests in the second. An action request is
always among the human in the loop requests.

### What the person reads

A table, attribute and value (`ToolCallAttribute`): the web service, the operation, its
address, what it does, then each parameter with its description and the value the model
gave. The same table is shown in the conversation, in the panel, and beside what came of the
action.

Where the requests are listed, and in the messages about them, the call is a line: what it
does, in the first words of its description, and the service or the tool that does it. In the
conversation the question stays as a Markdown table, the values the model gave written as
code, so that they are read as they are.

## An action request, from the call to its outcome

1. The agent calls the tool. `ConfirmingToolCallback` does not call it: it files the request
   (`IActionRequestsRegistry`), and the model reads that the action is requested and not
   performed, its operation identifier, and that it has to go on without the result.
   The same call made again by the same run - an agent executed again after a suspension, or
   one that insists - is the same request. One that did not succeed can be asked again.
2. Who decides is told with a system message, and finds the request in the panel. Who may
   decide is who may answer any other request of the conversation
   (`IConditionRespondersAuthorization`): its owner and who it is shared with, or only the
   people it is addressed to, and the administrators.
3. **Allowed**, the platform performs it: the tool is called as the owner of the conversation,
   with the rights they have at that moment and with the arguments that were shown. Nothing
   is called when the tool is gone, when the owner may not use it any more, or when the
   operation or the address is not the one that was shown. **Refused**, nothing is called.
   One decision is taken: whoever decides second is told so.
4. What came of it is kept with the request, told to the owner with a system message, and
   shown under "Decided actions" in the panel and in the conversation. It does not start the
   agents again.
5. From the first request on, the agents of the conversation that have tools have one more,
   `getActionRequestDecision`: its description lists the operation identifiers of the
   conversation, and it answers, for the identifiers it is given, whether somebody decided,
   who, what they wrote and what the called system answered.

The requests (`GActionRequest`) outlive their conversation. One that was being performed when
the platform stopped is closed after an hour as not succeeded, saying that whether the other
system did it has to be verified there: it is never performed twice.

What calls a tool without being an agent - a job, a step of a workflow - files a request too
(`ActionRequestFiling.askedBy`): it says what it is, in words, who decides when that is not who
answers the requests of the conversation, and whether it waits. One that is **waited for** is
shown as such, and its outcome is not told with a message: what waits reads it with the
operation identifier (`IActionRequestsRegistry.read`), the files the called system returned
included, and takes the request back when it does not need it any more (`withdraw`).

Where no request can be filed - a run outside any conversation - an action request becomes a
call that waits, and where nobody can ever answer, the model is told that the tool is not
available.

## The panel

`/ui/human-in-the-loop` is the page of every user ("Human in the loop" in the menu), and
`/ui/human-in-the-loop-admin` the one of the administrators, with every user's requests. Both
are the same component, `<gebo-ai-human-in-the-loop-monitoring-panel>`
(`GeboAIHumanInTheLoopMonitoringPanelModule` of `@Gebo.ai/reusable-ui`).

A network of agents and a group a request is waited from are said by name. Who may answer is
told by the codes: `ConditionTarget.groupNames` is there to be read only, and is never kept
(`ConditionTargetNames`).

### More requests: a source

A module that asks people something of its own implements `IHumanInTheLoopRequestsSource` as a
Spring bean, and its requests are in the panel with the others: what waits for a user and for
all of them, the question to show, and the answer. The action requests are one
(`ActionRequestsSource`). A block with `onlyAnswered` can only be answered: going on without
an answer and abandoning belong to the runs of agents.

### Something else in the panel: templates and components

The panel has slots (`GeboAIHumanInTheLoopSlot`). What is given for `empty`, `title` and
`statement` takes the place of what the panel draws there; what is given for `toolbar`,
`blockDetails`, `conditionDetails` and `blockActions` is added.

The page that embeds the panel gives a template:

```html
<gebo-ai-human-in-the-loop-monitoring-panel>
  <ng-template geboAIHumanInTheLoopTemplate="title" let-block="block">{{block.title}}</ng-template>
</gebo-ai-human-in-the-loop-monitoring-panel>
```

A module gives a component, drawn wherever the panel is:

```ts
{ provide: GEBO_AI_HUMAN_IN_THE_LOOP_EXTENSION, multi: true, useValue: [{
    id: "my-details", slot: "blockDetails", component: MyDetailsComponent,
    accepts: context => context.block?.source === "MY_SOURCE" }] }
```

The component has one input, `context`: the request, what is waited for, whether the panel is
the administrators' one, and the panel itself, to read the list again or to open the answer.
`GEBO_AI_HUMAN_IN_THE_LOOP_SETTINGS` sets how often the list is read and where a conversation
and the panel are opened. The editor of a kind of request is registered with
`GEBO_AI_CHAT_CONDITION_EDITOR`, as for the chat.

## API

| Who | Path | What |
|---|---|---|
| Users | `api/users/WaitingConditionsController/waitingConditions` | What waits for the user, or is theirs and waits for somebody else |
| Users | `api/users/HumanInTheLoopRequestsController` | A request with its question, and its answer |
| Users | `api/users/ActionRequestsController/decidedActionRequests` | The decided actions the user follows |
| Users | `api/users/ActionRequestsController/conversationActionRequests` | The actions requested in a conversation |
| Administrators | `api/admin/WaitingConditionsAdminController/allWaitingConditions` | Everything that waits |
| Administrators | `api/admin/ActionRequestsAdminController/allDecidedActionRequests` | Every decided action |

## Tests

`ConfirmingToolCallbackTest`, `ActionRequestToolCallsTest`,
`GMongoNetworkOfAgentsSuspensionHandlerTest`, `ActionRequestsTest`,
`HumanInTheLoopRequestsServiceImplTest`, `HumanInTheLoopTargetPolicyTest`,
`WaitingConditionsServiceImplTest`; end to end in `gebo.ai.app` with the scripted model and a
web service, `WebServiceConfirmationEndToEndTest`.
