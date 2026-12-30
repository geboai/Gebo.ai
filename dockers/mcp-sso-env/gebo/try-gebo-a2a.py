#!/usr/bin/env python3
"""The remote A2A agent of the environment in the mode "single sign-on of the person", on the Gebo.ai
instance run-gebo.sh starts on port 12997, or with GEBO_MICROSERVICES=1 on the microservices stack
run-gebo-microservices.sh starts (brain through its gateway on port 13000). Run try-gebo-login.py first: it sets
up the administrator, the login configuration on Janssen and alice. This script adds the OAuth2 configuration
of the client at Keycloak, makes alice, bob and carol administrators of this throwaway instance, signs each of
them in through the single sign-on as the browser application does, presses the connectivity check of the agent
as each of them and as the local administrator, and saves the agent. On an instance that has a chat model it
then makes a network of agents whose answering agent hands the question to the remote agent, exports it as a
tool of an MCP server of Gebo.ai, and has alice, bob and the local administrator call that tool: the remote
agent answers with the person it saw. Can be run again. No secret is printed.

With the argument same-provider the agent is the one that relies on Janssen itself (a2a-agent-idp, port 3201):
no client is chosen, the client of the login configuration asks the token of the agent too."""
import os, time, re, ssl, sys, json, http.cookiejar, urllib.request, urllib.parse, urllib.error

# One address for the monolith run-gebo.sh starts. With GEBO_MICROSERVICES=1 the stack run-gebo-microservices.sh
# starts: brain through the gateway, and heimdall at its own port, because the address the identity provider
# sends the browser back to is built from the request heimdall receives (docs/Microservices-ui-gap.md, 4.5).
MICROSERVICES = os.environ.get('GEBO_MICROSERVICES') == '1'
BASE = os.environ.get('GEBO_BASE', 'http://localhost:12997')
HEIMDALL = os.environ.get('GEBO_HEIMDALL_BASE', 'http://localhost:13018/heimdall')
BRAIN = os.environ.get('GEBO_BRAIN_BASE', 'http://localhost:13000/brain')


def base_of(path):
    """The address a path is served at: the logins, users and OAuth2 configurations on heimdall, the remote A2A
    agents and the MCP servers Gebo.ai exports on brain."""
    if not MICROSERVICES:
        return BASE
    return BRAIN if 'A2AClient' in path or 'GeboMCPServer' in path or path.startswith('/mcp/') else HEIMDALL
IDP = 'https://idp.localhost'
AS = 'http://as.localhost:8080/realms/mcp'
SAME_PROVIDER = len(sys.argv) > 1 and sys.argv[1] == 'same-provider'
CARD = ('http://a2a-idp.localhost:3201' if SAME_PROVIDER else 'http://a2a.localhost:3200') + '/.well-known/agent-card.json'
PREFIX = 'idp-a2a' if SAME_PROVIDER else 'env-a2a'
EXPORT = 'env-agents'
TOOL = 'ask_agent_on_the_identity_provider' if SAME_PROVIDER else 'ask_agent_of_the_environment'
HERE = os.path.dirname(os.path.abspath(__file__))
ENVDIR = os.path.dirname(HERE)
env = dict(l.strip().split('=', 1) for l in open(os.path.join(ENVDIR, '.env')) if '=' in l)

ctx = ssl.create_default_context(cafile=os.path.join(ENVDIR, 'trust', 'janssen-idp.pem'))
ctx.verify_flags &= ~ssl.VERIFY_X509_STRICT


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *a, **k):
        return None


def opener(jar=None):
    handlers = [urllib.request.HTTPSHandler(context=ctx), NoRedirect]
    if jar is not None:
        handlers.append(urllib.request.HTTPCookieProcessor(jar))
    return urllib.request.build_opener(*handlers)


def call(op, url, data=None, headers=None, method=None):
    request = urllib.request.Request(url, data=data, headers=headers or {}, method=method)
    try:
        r = op.open(request, timeout=120)
        return r.status, r.headers, r.read().decode('utf-8', 'replace')
    except urllib.error.HTTPError as e:
        return e.code, e.headers, e.read().decode('utf-8', 'replace')


plain = opener()


def api(path, body=None, token=None, extra=None):
    headers = {'Content-Type': 'application/json', 'Accept': 'application/json'}
    if token:
        headers['Authorization'] = 'Bearer ' + token
    headers.update(extra or {})
    status, _, text = call(plain, base_of(path) + path, json.dumps(body).encode() if body is not None else None, headers,
                           'POST' if body is not None else 'GET')
    try:
        return status, json.loads(text) if text else None
    except ValueError:
        return status, text[:400]


def sso_login(registration, username, password):
    """Signs a person in through the single sign-on; answers the token Gebo.ai hands out and its headers."""
    browser = opener(http.cookiejar.CookieJar())
    url = base_of('/public') + '/public/oauth2LoginAttempt?' + urllib.parse.urlencode({'registrationId': registration, 'nextUri': '/ui/chat'})
    data = None
    page = None
    for _ in range(20):
        status, headers, body = call(browser, url, data)
        data = None
        if status in (301, 302, 303, 307):
            url = urllib.parse.urljoin(url, headers['Location'])
            continue
        if status == 200 and 'loginForm' in body and url.startswith(IDP):
            view = re.search(r'name="jakarta\.faces\.ViewState"[^>]*value="([^"]*)"', body) or re.search(r'value="([^"]*)"[^>]*name="jakarta\.faces\.ViewState"', body)
            action = re.search(r'<form[^>]*id="loginForm"[^>]*action="([^"]*)"', body)
            data = urllib.parse.urlencode({'loginForm': 'loginForm', 'loginForm:username': username, 'loginForm:password': password,
                                           'loginForm:loginButton': 'Sign In', 'jakarta.faces.ViewState': view.group(1) if view else ''}).encode()
            url = urllib.parse.urljoin(url, action.group(1).replace('&amp;', '&')) if action else url
            continue
        if urllib.parse.urlparse(url).path.endswith('/ui/chat'):
            url = base_of('/public') + '/public/oauth2LoginSPAAttemptSuccess?' + urllib.parse.urlencode({'nextUri': '/ui/chat'})
            continue
        page = body
        break
    found = re.search(r'const data=(.*?);\s*\n', page or '')
    if not found:
        print('  the login of %s did not end on the delivery page: %s' % (username, re.sub(r'\s+', ' ', re.sub(r'<[^>]+>', ' ', page or ''))[:300]))
        return None, None
    header = json.loads(found.group(1)).get('result') or {}
    return header.get('token'), {'X-AuthType': str(header.get('authType')), 'X-Authprovider-id': str(header.get('authProviderId')),
                                 'X-tenant-id': str(header.get('authTenantId'))}


def show(status, answer):
    """What the check answered, as the form shows it."""
    if not isinstance(answer, dict):
        print('  ', status, str(answer)[:400])
        return
    for m in answer.get('messages') or []:
        print('   [%s] %s: %s' % (m.get('severity'), m.get('summary'), m.get('detail')))
    result = answer.get('result')
    if isinstance(result, dict):
        print('   -> authorization server %s | resource %s | scopes %s | skills %s | an authorization server of its own: %s' % (
            result.get('oauth2AuthorizationServer'), result.get('oauth2Resource'), result.get('oauth2Scopes'),
            [s.get('id') for s in result.get('skills') or []], result.get('oauth2SeparateAuthorizationServer')))
    else:
        print('   -> no result')


calls = [0]
QUESTION = ('Ask the remote agent this, word for word: "Who am I for you?". Then tell me exactly what it answered, '
            'or exactly what went wrong when you asked it.')


def mcp(bearer, headers, method, params=None, session=None, notification=False):
    """One request to the MCP server Gebo.ai exports, over streamable HTTP; answers the session and the reply."""
    calls[0] += 1
    request = {'jsonrpc': '2.0', 'method': method}
    if not notification:
        request['id'] = calls[0]
    if params is not None:
        request['params'] = params
    sent = {'Content-Type': 'application/json', 'Accept': 'application/json, text/event-stream', 'Authorization': 'Bearer ' + bearer}
    sent.update(headers or {})
    if session:
        sent['Mcp-Session-Id'] = session
    status, answered, text = call(plain, base_of('/mcp/') + '/mcp/' + EXPORT, json.dumps(request).encode(), sent, 'POST')
    replies = []
    if 'text/event-stream' in (answered.get('Content-Type') or ''):
        for line in text.splitlines():
            if line.startswith('data:') and line[5:].strip():
                replies.append(json.loads(line[5:].strip()))
    elif text.strip().startswith('{'):
        replies.append(json.loads(text))
    reply = next((r for r in replies if r.get('id') == request.get('id')), None)
    return status, answered.get('Mcp-Session-Id') or session, reply if reply is not None else text[:300]


def ask_the_agent(who, bearer, headers):
    """The person calls the tool of the exported server: Gebo.ai runs the remote agent in their name."""
    status, session, reply = mcp(bearer, headers, 'initialize', {'protocolVersion': '2025-06-18', 'capabilities': {},
                                                                 'clientInfo': {'name': 'try-gebo-a2a', 'version': '1'}})
    if status != 200 or not isinstance(reply, dict) or 'result' not in reply:
        print('   as %s: the exported server did not open: %s %s' % (who, status, str(reply)[:300]))
        return
    mcp(bearer, headers, 'notifications/initialized', session=session, notification=True)
    status, _, reply = mcp(bearer, headers, 'tools/call', {'name': TOOL, 'arguments': {'request': QUESTION}}, session)
    result = reply.get('result') if isinstance(reply, dict) else None
    if isinstance(result, dict):
        text = ' '.join(c.get('text') or '' for c in result.get('content') or [] if isinstance(c, dict))
        print('   as %s: %s%s' % (who, 'the tool answered an error: ' if result.get('isError') else '', re.sub(r'\s+', ' ', text)[:500]))
    else:
        print('   as %s: %s %s' % (who, status, str(reply)[:400]))


# --- the administrator and the login configuration try-gebo-login.py made
cred_file = os.path.join(HERE, 'run', 'admin.json')
if not os.path.exists(cred_file):
    sys.exit('run gebo/try-gebo-login.py first')
admin = json.load(open(cred_file))
status, answer = api('/auth/login', {'username': admin['username'], 'password': admin['password']})
token = answer['result']['securityHeaderData']['token']
status, configurations = api('/api/admin/OAuth2AdminController/getOauth2Configurations', token=token)
by_description = {c.get('description'): c for c in configurations or []}
print('OAuth2 configurations:', [(c.get('registrationId') or c.get('code'), c.get('description'), c.get('configurationType')) for c in configurations or []])
login = by_description.get('Janssen (local environment)')
if not login:
    sys.exit('run gebo/try-gebo-login.py first: no login configuration on Janssen')
registration = login.get('registrationId') or login.get('code')

# --- the client registered at the agent's authorization server (Keycloak): the one try-gebo-mcp.py adds too
client = by_description.get('Gebo.ai at Keycloak (local environment)')
if SAME_PROVIDER:
    client_code = None
elif not client:
    body = {'authProvider': 'oauth2_generic', 'description': 'Gebo.ai at Keycloak (local environment)', 'configurationType': 'INTEGRATION',
            'authClientMethod': 'CLIENT_SECRET_BASIC', 'authGrantType': 'AUTHORIZATION_CODE',
            'providerConfiguration': {'provider': 'oauth2_generic', 'issuerUri': AS,
                                      'authorizationUri': AS + '/protocol/openid-connect/auth', 'tokenUri': AS + '/protocol/openid-connect/token',
                                      'userInfoUri': AS + '/protocol/openid-connect/userinfo', 'jwkSetUri': AS + '/protocol/openid-connect/certs',
                                      'userNameAttribute': 'preferred_username'},
            'oauth2ClientContent': {'providerName': 'oauth2_generic', 'clientId': env['KC_CLIENT_ID'], 'secret': env['KC_GEBO_CLIENT_SECRET'],
                                    'scopes': ['mcp:tools']}}
    status, answer = api('/api/admin/OAuth2AdminController/insertOauth2ProviderRegistration', body, token)
    client_code = answer.get('code') if isinstance(answer, dict) else None
    print('insert of the client configuration:', status, client_code or answer)
    if MICROSERVICES:
        # the services learn a new client configuration from heimdall within a minute
        time.sleep(65)
else:
    client_code = client.get('registrationId') or client.get('code')
if not client_code and not SAME_PROVIDER:
    sys.exit(1)

# --- the people: administrators of this throwaway instance, so that each can press the check
people = [('alice', 'alice@example.com', 'Alice', 'Rossi', env['ALICE_PASS']), ('bob', 'bob@example.com', 'Bob', 'Bianchi', env['BOB_PASS']),
          ('carol', 'carol@example.com', 'Carol', 'Verdi', env['CAROL_PASS'])]
for _, email, name, surname, _ in people:
    status, found = api('/api/admin/UsersAdminController/findUserByUsername?email=' + urllib.parse.quote(email), token=token)
    if isinstance(found, dict) and found.get('username'):
        if 'ADMIN' not in (found.get('roles') or []):
            found['roles'] = ['ADMIN', 'USER']
            status, answer = api('/api/admin/UsersAdminController/updateUser', found, token)
            print('%s made administrator: %s' % (email, status))
    else:
        status, answer = api('/api/admin/UsersAdminController/insertUser',
                             {'user': {'name': name, 'sourname': surname, 'username': email, 'email': email, 'roles': ['ADMIN', 'USER'],
                                       'authProvider': 'oauth2_generic', 'oauth2RegistrationId': registration, 'disabled': False},
                              'password': None}, token)
        print('insert of %s: %s' % (email, status))

# --- the agent as the form sends it before the check
agent = {'description': 'A2A agent of the environment' + (', on the identity provider' if SAME_PROVIDER else ''), 'agentCardUrl': CARD,
         'transportType': 'JSONRPC', 'authMode': 'IDENTITY_ASSERTION_GRANT', 'oauth2LoginConfigurationCode': registration,
         'oauth2AuthenticatorCode': client_code, 'exportingPrefix': PREFIX, 'accessibleToAll': True, 'enabled': True}
CHECK = '/api/admin/A2AClientConfigController/testAndDiscovery'

if not SAME_PROVIDER:
    # the form before a client is chosen: the check tells it that the agent has an authorization server of its
    # own ("an authorization server of its own: True"), and the form then shows the field of the client
    print('\nthe check with no client chosen yet, as the local administrator:')
    show(*api(CHECK, dict(agent, oauth2AuthenticatorCode=None), token))

print('\nthe check as the local administrator (a password login):')
show(*api(CHECK, agent, token))

checked = None
sessions = []
for username, email, _, _, password in people:
    print('\nthe check as %s, signed in through the single sign-on:' % username)
    handed, headers = sso_login(registration, username, password)
    if not handed:
        continue
    sessions.append((username, handed, headers))
    status, answer = api(CHECK, agent, handed, headers)
    show(status, answer)
    if username == 'alice' and isinstance(answer, dict) and isinstance(answer.get('result'), dict):
        checked = answer['result']
        alice = (handed, headers)

if not SAME_PROVIDER and checked:
    # with no client the token is asked with the client of the login, which Keycloak's server does not take:
    # the check fails where it fails for a call, and still tells the form what it found
    print('\nthe check with no client chosen yet, as alice:')
    show(*api(CHECK, dict(agent, oauth2AuthenticatorCode=None), alice[0], alice[1]))

if not checked:
    sys.exit('the check as alice gave no result: nothing is saved')

# --- saved as alice's check answered it, and its card read again as the form's button does
status, stored = api('/api/admin/A2AClientConfigController/list?page=0&size=100', token=token)
existing = [c for c in ((stored.get('content') or []) if isinstance(stored, dict) else []) if c.get('exportingPrefix') == PREFIX]
if existing:
    checked['code'] = existing[0]['code']
    status, answer = api('/api/admin/A2AClientConfigController/updateA2AAgent', checked, token)
else:
    status, answer = api('/api/admin/A2AClientConfigController/insertA2AAgent', checked, token)
saved = answer.get('result') if isinstance(answer, dict) else None
print('\nthe agent saved:', status, {k: saved.get(k) for k in ('code', 'authMode', 'oauth2AuthorizationServer', 'oauth2Resource', 'oauth2Scopes')} if saved else answer)
if not saved:
    sys.exit(1)
print('\n"Refresh agent card" of the saved agent, pressed as alice:')
show(*api('/api/admin/A2AClientConfigController/refreshAgentCard', saved, alice[0], alice[1]))

# --- a network of agents that reaches the remote agent: an agent that works in a loop and coordinates other
# agents, with the chat model of the instance, hands the question to the remote agent. Each person asks it through
# an MCP server Gebo.ai exports, which runs the network in the name of whoever calls the tool: the remote agent
# answers with the person it saw.
status, llms = api('/api/admin/GeboFastLLMSSetupController/getLLMSSetupStatus', token=token)
if not (isinstance(llms, dict) and llms.get('chatModelSetup')):
    print('\nthe agent is asked something by each person once this instance has a chat model: configure one and run this script again')
    sys.exit(0)
REMOTE = 'a2a:' + PREFIX
# the coordinating agent: made as the default agent of the free chats is, on the service that hands work over
status, agents = api('/api/admin/GeboAgentsNetworkAdminController/getAgentConfigs', token=token)
agents = agents if isinstance(agents, list) else []
coordinator = next((a for a in agents if a.get('description') == 'Coordinates the remote agents of the environment'), None)
if not coordinator:
    model = next((a for a in agents if a.get('code') == 'agenticLoopPureChatAgent'), None) or {}
    status, coordinator = api('/api/admin/GeboAgentAdminController/insertAgent',
                              {'description': 'Coordinates the remote agents of the environment', 'agentServiceId': 'LoopControllerNetworkAgentService',
                               'agentRoleCode': model.get('agentRoleCode'), 'mainLoopPromptUseCode': model.get('mainLoopPromptUseCode'),
                               'useDefaultChatModel': True, 'subscribeAllTools': False, 'accessibleToAll': True}, token)
    print('\nthe coordinating agent:', status, coordinator.get('code') if isinstance(coordinator, dict) else str(coordinator)[:400])
if not isinstance(coordinator, dict) or not coordinator.get('code'):
    sys.exit(1)
COORDINATOR = coordinator['code']
description = 'Asks the remote A2A agent ' + PREFIX
network = {'description': description, 'accessibleToAll': True, 'maxLoopIteration': 4,
           'agentsNetworkServiceFactoryId': 'REACTIVE_CHAT_AGENTS_NETWORK',
           'scenarioDescription': 'The agent that answers the user hands their question to the remote agent, and tells the user what it answered.',
           'agents': [{'agentConfigCode': 'chatRuntimeDataQueryAdapter', 'inputNode': True, 'outputNode': False,
                       'communicationList': [COORDINATOR]},
                      {'agentConfigCode': COORDINATOR, 'inputNode': False, 'outputNode': True, 'controller': True,
                       'canCallOtherAgents': True, 'communicationList': [REMOTE]},
                      {'agentConfigCode': REMOTE, 'inputNode': False, 'outputNode': False, 'communicationList': []}]}
status, networks = api('/api/admin/GeboAgentsNetworkAdminController/getAgentsNetwork', token=token)
stored = next((n for n in networks or [] if isinstance(n, dict) and n.get('description') == description), None) if isinstance(networks, list) else None
if stored:
    status, answer = api('/api/admin/GeboAgentsNetworkAdminController/updateAgentsNetwork', dict(network, code=stored['code']), token)
else:
    status, answer = api('/api/admin/GeboAgentsNetworkAdminController/insertAgentsNetwork', network, token)
made = answer.get('result') if isinstance(answer, dict) and isinstance(answer.get('result'), dict) else answer
network_code = made.get('code') if isinstance(made, dict) else None
print('\nthe network of agents:', status, network_code or str(answer)[:400],
      [(m.get('severity'), m.get('summary'), m.get('detail')) for m in answer.get('messages') or []] if isinstance(answer, dict) else '')
if not network_code:
    sys.exit(1)

status, servers = api('/api/admin/GeboMCPServerAdminController/getAllMcpServers', token=token)
server = next((s for s in servers or [] if isinstance(s, dict) and s.get('exportedUniqueRelativeUrl') == EXPORT), None) if isinstance(servers, list) else None
tool = {'agentsNetworkCode': network_code, 'toolName': TOOL}
if server:
    server['agentNetworkAsTools'] = [t for t in server.get('agentNetworkAsTools') or [] if t.get('toolName') != TOOL] + [tool]
    status, answer = api('/api/admin/GeboMCPServerAdminController/updateMcpServer', server, token)
else:
    status, answer = api('/api/admin/GeboMCPServerAdminController/insertMcpServer',
                         {'description': 'The agents of the environment', 'exportedUniqueRelativeUrl': EXPORT, 'enabled': True,
                          'accessibleToAll': True, 'agentNetworkAsTools': [tool]}, token)
print('the MCP server Gebo.ai exports:', status, [t.get('toolName') for t in answer.get('agentNetworkAsTools') or []] if isinstance(answer, dict) else str(answer)[:300])

print('\nthe remote agent asked who the caller is, through the tool %s:' % TOOL)
for username, handed, headers in sessions[:2]:
    ask_the_agent(username, handed, headers)
ask_the_agent('the local administrator', token, None)
