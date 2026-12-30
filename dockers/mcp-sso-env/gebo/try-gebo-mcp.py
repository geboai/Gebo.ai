#!/usr/bin/env python3
"""The connection to the environment's MCP server in the mode "single sign-on of the person", on the Gebo.ai
instance run-gebo.sh starts on port 12997, or with GEBO_MICROSERVICES=1 on the microservices stack
run-gebo-microservices.sh starts (brain through its gateway on port 13000). Run try-gebo-login.py first: it sets up the administrator, the
login configuration on Janssen and alice. This script adds the OAuth2 configuration of the client at
Keycloak, makes alice, bob and carol administrators of this throwaway instance, signs each of them in
through the single sign-on as the browser application does, and presses "Check MCP Server connectivity"
as each of them and as the local administrator. Can be run again. No secret is printed.

With the argument same-provider the connection is the one to the server that relies on Janssen itself
(mcp-server-idp, port 3101): no client is chosen, the client of the login configuration asks the token
of the server too."""
import os, time, re, ssl, sys, json, http.cookiejar, urllib.request, urllib.parse, urllib.error

# One address for the monolith run-gebo.sh starts. With GEBO_MICROSERVICES=1 the stack run-gebo-microservices.sh
# starts: brain through the gateway, and heimdall at its own port, because the address the identity provider
# sends the browser back to is built from the request heimdall receives (docs/Microservices-ui-gap.md, 4.5).
MICROSERVICES = os.environ.get('GEBO_MICROSERVICES') == '1'
BASE = os.environ.get('GEBO_BASE', 'http://localhost:12997')
HEIMDALL = os.environ.get('GEBO_HEIMDALL_BASE', 'http://localhost:13018/heimdall')
BRAIN = os.environ.get('GEBO_BRAIN_BASE', 'http://localhost:13000/brain')
MCPCLIENT = os.environ.get('GEBO_MCPCLIENT_BASE', 'http://localhost:13000/mcpclient')


def base_of(path):
    """The address a path is served at: the logins, users and OAuth2 configurations on heimdall, the MCP
    connections on brain, the browsing of a server's resources on mcpclient."""
    if not MICROSERVICES:
        return BASE
    if 'MCPClientBrowsingController' in path:
        return MCPCLIENT
    return BRAIN if 'McpClient' in path or 'MCPClient' in path else HEIMDALL
IDP = 'https://idp.localhost'
AS = 'http://as.localhost:8080/realms/mcp'
SAME_PROVIDER = len(sys.argv) > 1 and sys.argv[1] == 'same-provider'
MCP_BASE = 'http://mcp-idp.localhost:3101' if SAME_PROVIDER else 'http://mcp.localhost:3100'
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
        print('   -> authorization server %s | resource %s | scopes %s | tools %s | an authorization server of its own: %s' % (
            result.get('oauth2AuthorizationServer'), result.get('oauth2Resource'), result.get('oauth2Scopes'),
            [t.get('name') for t in result.get('tools') or []], result.get('oauth2SeparateAuthorizationServer')))
    else:
        print('   -> no result')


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

# --- the client registered at the MCP server's authorization server (Keycloak)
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

# --- the connection as the form sends it before the check
connection = {'description': 'MCP server of the environment' + (', on the identity provider' if SAME_PROVIDER else ''), 'baseUrl': MCP_BASE, 'mcpEndpoint': '/mcp', 'transportType': 'STREAMABLE_HTTP',
              'authMode': 'IDENTITY_ASSERTION_GRANT', 'oauth2LoginConfigurationCode': registration, 'oauth2AuthenticatorCode': client_code,
              'exportingPrefix': 'idp-' if SAME_PROVIDER else 'env-', 'accessibleToAll': True}

if not SAME_PROVIDER:
    # the form before a client is chosen: the check tells it that the server has an authorization server of its
    # own ("an authorization server of its own: True"), and the form then shows the field of the client
    print('\nthe check with no client chosen yet, as the local administrator:')
    show(*api('/api/admin/McpClientConfigController/testAndDiscovery', dict(connection, oauth2AuthenticatorCode=None), token))

print('\nthe check as the local administrator (a password login):')
show(*api('/api/admin/McpClientConfigController/testAndDiscovery', connection, token))

checked = None
for username, email, _, _, password in people:
    print('\nthe check as %s, signed in through the single sign-on:' % username)
    handed, headers = sso_login(registration, username, password)
    if not handed:
        continue
    status, answer = api('/api/admin/McpClientConfigController/testAndDiscovery', connection, handed, headers)
    show(status, answer)
    if username == 'alice' and isinstance(answer, dict) and isinstance(answer.get('result'), dict):
        checked = answer['result']
        alice = (handed, headers)

if not SAME_PROVIDER and checked:
    # with no client the token is asked with the client of the login, which Keycloak's server does not take:
    # the check fails where it fails for a call, and still tells the form what it found
    print('\nthe check with no client chosen yet, as alice:')
    show(*api('/api/admin/McpClientConfigController/testAndDiscovery', dict(connection, oauth2AuthenticatorCode=None), alice[0], alice[1]))

# --- saved as alice's check answered it, and found again
if checked:
    status, stored = api('/api/admin/McpClientConfigController/listMCPClientConfig', {'page': 0, 'pageSize': 100}, token)
    existing = [c for c in ((stored.get('content') or []) if isinstance(stored, dict) else []) if c.get('description') == connection['description']]
    if existing:
        checked['code'] = existing[0]['code']
        status, answer = api('/api/admin/McpClientConfigController/updateMCPClientConfig', checked, token)
    else:
        status, answer = api('/api/admin/McpClientConfigController/insertMCPClientConfig', checked, token)
    saved = answer.get('result') if isinstance(answer, dict) else None
    print('\nthe connection saved:', status, {k: saved.get(k) for k in ('code', 'authMode', 'oauth2AuthorizationServer', 'oauth2Resource', 'oauth2Scopes')} if saved else answer)
    print('\nthe check of the saved connection, pressed again as alice:')
    show(*api('/api/admin/McpClientConfigController/testAndDiscovery', saved or checked, alice[0], alice[1]))

    # --- the resources of the saved connection, browsed as the data source editor does: the content handler
    # reads the server as the application Gebo.ai itself, so every administrator sees the same tree, the one the
    # ingestion of a knowledge base will read
    code = (saved or checked).get('code')
    status, roots = api('/api/admin/MCPClientBrowsingController/getMCPClientRoots?mcpClientConfigCode=' + urllib.parse.quote(code), token=alice[0], extra=alice[1])
    root = ((roots.get('result') or [None])[0]) if isinstance(roots, dict) else None
    print('\nthe resources of the server, browsed on the saved connection:')
    sessions = [('alice', alice)]
    for username, _, _, _, password in people[1:]:
        sessions.append((username, sso_login(registration, username, password)))
    sessions += [('alice again', alice), ('the local administrator', (token, None))]
    for who, (bearer, headers) in sessions:
        status, answer = api('/api/admin/MCPClientBrowsingController/browseMCPClientPath?mcpClientConfigCode=' + urllib.parse.quote(code),
                             {'root': root, 'path': None}, bearer, headers)
        if isinstance(answer, dict):
            print('   as %s: %s %s %s' % (who, status, [p.get('name') for p in answer.get('result') or []],
                                         [(m.get('summary'), m.get('detail')) for m in answer.get('messages') or []]))
        else:
            print('   as %s: %s %s' % (who, status, str(answer)[:300]))

    # --- the knowledge base: a data source on the saved connection, published. No person asks the ingestion:
    # the server is listed and read as the application. Skipped beside the microservices, where this
    # environment starts only the services of the single sign-on and not the ingestion pipeline.
    if not MICROSERVICES and root:
        stamp = time.strftime('%H%M%S')
        status, kb = api('/api/admin/KnowledgeBaseController/insertKnowledgeBase',
                         {'description': 'MCP resources %s' % stamp, 'accessibleToAll': True}, token)
        print('\nthe knowledge base:', status, kb.get('code') if isinstance(kb, dict) else str(kb)[:300])
        status, project = api('/api/admin/ProjectsController/insertProject',
                              {'description': 'MCP resources %s' % stamp, 'rootKnowledgeBaseCode': kb.get('code')}, token)
        print('the project:', status, project.get('code') if isinstance(project, dict) else str(project)[:300])
        status, endpoint = api('/api/admin/MCPClientSystemsController/insertMCPClientEndpoint',
                               {'description': 'The MCP server %s' % stamp, 'parentProjectCode': project.get('code'),
                                'mcpClientConfigCode': code, 'paths': [{'root': root}]}, token)
        print('the data source:', status, endpoint.get('code') if isinstance(endpoint, dict) else str(endpoint)[:300])
        status, published = api('/api/admin/MCPClientSystemsController/publishMCPClientEndpoint', endpoint, token)
        job = (published.get('result') or {}) if isinstance(published, dict) else {}
        print('published:', status, job.get('code'), [(m.get('summary'), m.get('detail')) for m in (published.get('messages') or [])] if isinstance(published, dict) else str(published)[:300])
        for _ in range(36):
            if not job.get('code'):
                break
            time.sleep(5)
            status, summary = api('/api/admin/JobStatusController/getJobSummary?jobCode=' + urllib.parse.quote(job['code']), token=token)
            state = summary.get('workflowStatus') if isinstance(summary, dict) else None
            if isinstance(summary, dict) and summary.get('endDateTime'):
                break
        if job.get('code'):
            print('the job:', status, json.dumps(summary)[:1500] if isinstance(summary, dict) else str(summary)[:300])
