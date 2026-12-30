#!/usr/bin/env python3
"""Prints the header and the claims of a JWT read from standard input (the signature is not printed)."""
import sys, json, base64
t = sys.stdin.read().strip()
p = t.split('.')
if len(p) != 3:
    print('not a JWT (%d chars)' % len(t)); sys.exit(0)
dec = lambda s: json.loads(base64.urlsafe_b64decode(s + '=' * (-len(s) % 4)))
print('  header:', json.dumps(dec(p[0])))
print('  claims:', json.dumps(dec(p[1])))
