#!/usr/bin/env python3
"""Signs a person in at the environment's Janssen through its login page (authorization code flow)
and writes the token answer (JSON) to standard output.
Settings (environment): JANS_GEBO_CLIENT_ID, JANS_GEBO_CLIENT_SECRET, LOGIN_USER, LOGIN_PASS,
optional LOGIN_REDIRECT and LOGIN_SCOPE. The redirect address is never called."""
import os, re, ssl, sys, json, base64, hashlib, secrets, http.cookiejar, urllib.request, urllib.parse, urllib.error

IDP = 'https://idp.localhost'
client_id, client_secret = os.environ['JANS_GEBO_CLIENT_ID'], os.environ['JANS_GEBO_CLIENT_SECRET']
redirect = os.environ.get('LOGIN_REDIRECT', 'http://localhost:12999/login/oauth2/code/janssen')
scope = os.environ.get('LOGIN_SCOPE', 'openid profile email offline_access')
# Janssen's certificate is self-signed: the copy up.sh keeps in trust/ is the only one accepted.
ctx = ssl.create_default_context(cafile=os.path.join(os.path.dirname(os.path.abspath(__file__)), 'trust', 'janssen-idp.pem'))
ctx.verify_flags &= ~ssl.VERIFY_X509_STRICT  # the installer's certificate has no key identifiers


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, *a, **k):
        return None


jar = http.cookiejar.CookieJar()
opener = urllib.request.build_opener(urllib.request.HTTPSHandler(context=ctx), urllib.request.HTTPCookieProcessor(jar), NoRedirect)


def call(url, data=None):
    try:
        r = opener.open(urllib.request.Request(url, data=data), timeout=30)
        return r.status, r.headers, r.read().decode('utf-8', 'replace')
    except urllib.error.HTTPError as e:
        return e.code, e.headers, e.read().decode('utf-8', 'replace')


def follow(url, data=None):
    """Follows redirects inside the identity provider; stops at the client's redirect address."""
    for _ in range(12):
        status, headers, body = call(url, data)
        data = None
        if status in (301, 302, 303, 307):
            url = urllib.parse.urljoin(url, headers['Location'])
            if url.startswith(redirect):
                return 'redirect', url, ''
            continue
        return status, url, body
    raise SystemExit('too many redirects')


state = secrets.token_urlsafe(12)
verifier = secrets.token_urlsafe(48)  # this Janssen asks every client for PKCE
challenge = base64.urlsafe_b64encode(hashlib.sha256(verifier.encode()).digest()).decode().rstrip('=')
query = urllib.parse.urlencode({'response_type': 'code', 'client_id': client_id, 'redirect_uri': redirect, 'scope': scope,
                                'state': state, 'nonce': secrets.token_urlsafe(12), 'code_challenge': challenge,
                                'code_challenge_method': 'S256'})
status, url, body = follow(IDP + '/jans-auth/restv1/authorize?' + query)
if status != 'redirect':
    if status != 200 or 'loginForm' not in body:
        raise SystemExit('no login page: %s %s %s' % (status, url, body[:300]))
    view = re.search(r'name="jakarta\.faces\.ViewState"[^>]*value="([^"]*)"', body) or re.search(r'value="([^"]*)"[^>]*name="jakarta\.faces\.ViewState"', body)
    action = re.search(r'<form[^>]*id="loginForm"[^>]*action="([^"]*)"', body)
    form = {'loginForm': 'loginForm', 'loginForm:username': os.environ['LOGIN_USER'], 'loginForm:password': os.environ['LOGIN_PASS'],
            'loginForm:loginButton': 'Sign In', 'jakarta.faces.ViewState': view.group(1) if view else ''}
    post_to = urllib.parse.urljoin(url, action.group(1).replace('&amp;', '&')) if action else url
    status, url, body = follow(post_to, urllib.parse.urlencode(form).encode())
    if status != 'redirect':
        raise SystemExit('login not completed: %s %s %s' % (status, url, re.sub(r'\s+', ' ', re.sub(r'<[^>]+>', ' ', body))[:400]))
answer = urllib.parse.parse_qs(urllib.parse.urlparse(url).query)
if answer.get('state', [''])[0] != state or 'code' not in answer:
    raise SystemExit('no code in the answer: %s' % {k: v for k, v in answer.items() if k != 'code'})
basic = base64.b64encode(('%s:%s' % (client_id, client_secret)).encode()).decode()
request = urllib.request.Request(IDP + '/jans-auth/restv1/token', data=urllib.parse.urlencode(
    {'grant_type': 'authorization_code', 'code': answer['code'][0], 'redirect_uri': redirect, 'code_verifier': verifier}).encode(), headers={'Authorization': 'Basic ' + basic})
with urllib.request.build_opener(urllib.request.HTTPSHandler(context=ctx)).open(request, timeout=30) as r:
    sys.stdout.write(r.read().decode())
