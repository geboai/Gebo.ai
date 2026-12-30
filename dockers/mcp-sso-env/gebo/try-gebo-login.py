#!/usr/bin/env python3
"""The Gebo.ai instance run-gebo.sh starts on port 12997: sets up an administrator, a login configuration
on the environment's Janssen and the user alice; signs alice in through the single sign-on as the browser
application does; calls the API with the token the login hands out; and takes that token through
request 1, request 2 and the MCP tool. Can be run again. No secret is printed."""
import os, re, ssl, sys, json, base64, secrets, subprocess, http.cookiejar, urllib.request, urllib.parse, urllib.error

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
        r = op.open(request, timeout=60)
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


def messages(answer):
    if isinstance(answer, dict):
        return [m.get('summary') or m.get('detail') for m in (answer.get('messages') or [])]
    return answer


# --- the administrator of this throwaway instance
os.makedirs(os.path.join(HERE, 'run'), exist_ok=True)
cred_file = os.path.join(HERE, 'run', 'admin.json')  # generated, not versioned
if not os.path.exists(cred_file):
    json.dump({'username': 'ssoenv-admin@example.com', 'password': 'Adm1n-' + secrets.token_urlsafe(12)}, open(cred_file, 'w'))
    os.chmod(cred_file, 0o600)
admin = json.load(open(cred_file))
status, answer = api('/public/GeboFastSetupController/getInstallationStatus')
print('installation status:', status, answer.get('result') if isinstance(answer, dict) else answer)
status, answer = api('/auth/login', {'username': admin['username'], 'password': admin['password']})
if not (isinstance(answer, dict) and (answer.get('result') or {}).get('securityHeaderData')):
    status, answer = api('/public/GeboFastSetupController/createSetup',
                         {'username': admin['username'], 'password': admin['password'], 'passwordC': admin['password'],
                          'licenceAgreement': 'throwaway local test instance', 'lang': 'en'})
    print('createSetup:', status, messages(answer))
    status, answer = api('/auth/login', {'username': admin['username'], 'password': admin['password']})
token = answer['result']['securityHeaderData']['token']
print('administrator logged in:', status)

# --- the login configuration on Janssen
status, configurations = api('/api/admin/OAuth2AdminController/getOauth2LoginConfigurations', token=token)
print('login configurations:', status, [(c.get('registrationId') or c.get('code'), c.get('description')) for c in configurations or []])
registration = next((c.get('registrationId') or c.get('code') for c in configurations or []
                     if 'Janssen' in (c.get('description') or '')), None)
if not registration:
    body = {'authProvider': 'oauth2_generic', 'description': 'Janssen (local environment)', 'configurationType': 'AUTHENTICATION',
            'authClientMethod': 'CLIENT_SECRET_BASIC', 'authGrantType': 'AUTHORIZATION_CODE',
            'userMatching': os.environ.get('USER_MATCHING', 'EMAIL'),
            'providerConfiguration': {'provider': 'oauth2_generic', 'issuerUri': IDP,
                                      'authorizationUri': IDP + '/jans-auth/restv1/authorize', 'tokenUri': IDP + '/jans-auth/restv1/token',
                                      'userInfoUri': IDP + '/jans-auth/restv1/userinfo', 'jwkSetUri': IDP + '/jans-auth/restv1/jwks',
                                      'revocationUri': IDP + '/jans-auth/restv1/revoke', 'userNameAttribute': 'sub'},
            'oauth2ClientContent': {'providerName': 'oauth2_generic', 'clientId': env['JANS_GEBO_CLIENT_ID'], 'secret': env['JANS_GEBO_CLIENT_SECRET'],
                                    'scopes': ['openid', 'profile', 'email', 'offline_access']}}
    status, answer = api('/api/admin/OAuth2AdminController/insertOauth2ProviderRegistration', body, token)
    registration = answer.get('code') if isinstance(answer, dict) else None
    print('insert of the login configuration:', status, registration or answer)
if not registration:
    sys.exit(1)
redirect = '%s/login/oauth2/code/%s' % (base_of('/login'), registration)
# the address is added to the ones the client has: the other scripts sign in with theirs
current = json.loads(subprocess.run([os.path.join(ENVDIR, 'jans-api.sh'), 'https://jans.io/oauth/config/openid/clients.readonly', 'GET',
                                     '/openid/clients/' + env['JANS_GEBO_CLIENT_ID']], capture_output=True, text=True).stdout).get('redirectUris') or []
patch = json.dumps([{'op': 'replace', 'path': '/redirectUris', 'value': current + [redirect] if redirect not in current else current}])
out = subprocess.run([os.path.join(ENVDIR, 'jans-api.sh'), 'https://jans.io/oauth/config/openid/clients.write', 'PATCH',
                      '/openid/clients/' + env['JANS_GEBO_CLIENT_ID'], '-H', 'Content-Type: application/json-patch+json', '-d', patch],
                     capture_output=True, text=True).stdout
print('redirect address at Janssen:', json.loads(out).get('redirectUris'))

# --- the user
status, answer = api('/api/admin/UsersAdminController/findUserByUsername?email=' + urllib.parse.quote('alice@example.com'), token=token)
if not (isinstance(answer, dict) and answer.get('username')):
    status, answer = api('/api/admin/UsersAdminController/insertUser',
                         {'user': {'name': 'Alice', 'sourname': 'Rossi', 'username': 'alice@example.com', 'email': 'alice@example.com',
                                   'roles': ['USER'], 'authProvider': 'oauth2_generic', 'oauth2RegistrationId': registration,
                                   'disabled': False}, 'password': None}, token)
    print('insert of alice:', status, {k: answer.get(k) for k in ('username', 'authProvider', 'oauth2RegistrationId')} if isinstance(answer, dict) else answer)
else:
    print('alice exists:', {k: answer.get(k) for k in ('username', 'authProvider', 'oauth2RegistrationId', 'oauth2Subject')})

# --- alice signs in through the single sign-on
jar = http.cookiejar.CookieJar()
browser = opener(jar)
url = base_of('/public') + '/public/oauth2LoginAttempt?' + urllib.parse.urlencode({'registrationId': registration, 'nextUri': '/ui/chat'})
data = None
trail = []
page = None
for _ in range(20):
    status, headers, body = call(browser, url, data)
    data = None
    trail.append('%s %s' % (status, url.split('?')[0]))
    if status in (301, 302, 303, 307):
        url = urllib.parse.urljoin(url, headers['Location'])
        continue
    if status == 200 and 'loginForm' in body and url.startswith(IDP):
        view = re.search(r'name="jakarta\.faces\.ViewState"[^>]*value="([^"]*)"', body) or re.search(r'value="([^"]*)"[^>]*name="jakarta\.faces\.ViewState"', body)
        action = re.search(r'<form[^>]*id="loginForm"[^>]*action="([^"]*)"', body)
        data = urllib.parse.urlencode({'loginForm': 'loginForm', 'loginForm:username': 'alice', 'loginForm:password': env['ALICE_PASS'],
                                       'loginForm:loginButton': 'Sign In', 'jakarta.faces.ViewState': view.group(1) if view else ''}).encode()
        url = urllib.parse.urljoin(url, action.group(1).replace('&amp;', '&')) if action else url
        continue
    if urllib.parse.urlparse(url).path.endswith('/ui/chat'):
        # the browser application asks for the result of the attempt, as oauth2-login.service.ts does
        url = base_of('/public') + '/public/oauth2LoginSPAAttemptSuccess?' + urllib.parse.urlencode({'nextUri': '/ui/chat'})
        continue
    page = body
    break
print('the path of the login:')
for step in trail:
    print('  ', step)
found = re.search(r'const data=(.*?);\s*\n', page or '')
if not found:
    print('the login did not end on the delivery page:', re.sub(r'\s+', ' ', re.sub(r'<[^>]+>', ' ', page or ''))[:500])
    sys.exit(1)
delivered = json.loads(found.group(1))
header = (delivered.get('result') or {})
print('delivered:', {k: (v if k != 'token' else '<%d chars>' % len(v or '')) for k, v in header.items()}, 'messages:', messages(delivered))
handed = header.get('token') or ''
parts = handed.split('.')
if len(parts) == 3:
    claims = json.loads(base64.urlsafe_b64decode(parts[1] + '=' * (-len(parts[1]) % 4)))
    print('the token handed out is a JWT:', {k: claims.get(k) for k in ('iss', 'aud', 'sub', 'grant', 'nonce') if k in claims},
          'ID token' if 'nonce' in claims or 'at_hash' in claims else 'access token')
else:
    print('the token handed out is not a JWT (%d chars)' % len(handed))
if handed:
    status, me = api('/api/users/ActualUserController/me', token=handed,
                     extra={'X-AuthType': str(header.get('authType')), 'X-Authprovider-id': str(header.get('authProviderId')),
                            'X-tenant-id': str(header.get('authTenantId'))})
    print('API as alice (me):', status, {k: me.get(k) for k in ('username', 'email', 'roles', 'oauth2RegistrationId', 'oauth2Subject')} if isinstance(me, dict) else me)

# --- the token Gebo.ai handed to the browser, taken through the two requests to the MCP server
AS = 'http://as.localhost:8080/realms/mcp'
MCP = 'http://mcp.localhost:3100/mcp'


def form(op, url, fields, user, password):
    basic = base64.b64encode(('%s:%s' % (user, password)).encode()).decode()
    status, _, text = call(op, url, urllib.parse.urlencode(fields).encode(), {'Authorization': 'Basic ' + basic})
    try:
        return status, json.loads(text)
    except ValueError:
        return status, {'raw': text[:300]}


def shown(answer):
    return {k: (v if k != 'access_token' else '<%d chars>' % len(v)) for k, v in answer.items() if k not in ('not-before-policy', 'refresh_expires_in')}


status, grant = form(plain, IDP + '/jans-auth/restv1/token',
                     {'grant_type': 'urn:ietf:params:oauth:grant-type:token-exchange',
                      'requested_token_type': 'urn:ietf:params:oauth:token-type:id-jag', 'subject_token': handed,
                      'subject_token_type': 'urn:ietf:params:oauth:token-type:id_token', 'audience': AS, 'resource': MCP,
                      'scope': 'mcp:tools'}, env['JANS_GEBO_CLIENT_ID'], env['JANS_GEBO_CLIENT_SECRET'])
print('request 1 at Janssen with the token Gebo.ai handed out:', status, shown(grant))
status, access = form(plain, AS + '/protocol/openid-connect/token',
                      {'grant_type': 'urn:ietf:params:oauth:grant-type:jwt-bearer', 'assertion': grant.get('access_token', ''),
                       'scope': 'mcp:tools'}, env['KC_CLIENT_ID'], env['KC_GEBO_CLIENT_SECRET'])
print('request 2 at Keycloak:', status, shown(access))
bearer = {'Authorization': 'Bearer ' + access.get('access_token', ''), 'Content-Type': 'application/json',
          'Accept': 'application/json, text/event-stream'}
status, headers, body = call(plain, MCP, json.dumps({'jsonrpc': '2.0', 'id': 1, 'method': 'initialize', 'params': {
    'protocolVersion': '2025-06-18', 'capabilities': {}, 'clientInfo': {'name': 'by-hand', 'version': '1'}}}).encode(), bearer)
session = {'Mcp-Session-Id': headers.get('Mcp-Session-Id', '')}
call(plain, MCP, json.dumps({'jsonrpc': '2.0', 'method': 'notifications/initialized'}).encode(), {**bearer, **session})
status, _, body = call(plain, MCP, json.dumps({'jsonrpc': '2.0', 'id': 2, 'method': 'tools/call',
                                                'params': {'name': 'whoami', 'arguments': {}}}).encode(), {**bearer, **session})
found = re.search(r'\{"jsonrpc".*\}', body)
print('the MCP tool whoami:', status, json.loads(found.group(0))['result']['content'][0]['text'].replace('\n', ' | ') if found else body[:300])
status, _, body = call(plain, MCP, b'{}', {'Authorization': 'Bearer ' + handed, 'Content-Type': 'application/json'})
print('the MCP server with the token Gebo.ai handed out, relayed as it is:', status)
