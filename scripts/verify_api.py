#!/usr/bin/env python3
"""Exercise the running local REST API and save real HTTP responses to doc/rest/."""
import datetime
import html
import json
from pathlib import Path
import urllib.request
import urllib.error

BASE = 'http://localhost:8080'
OUT = Path(__file__).resolve().parents[1] / 'doc' / 'rest'
OUT.mkdir(parents=True, exist_ok=True)
records = []

def request(label, method, path, expected, body=None):
    data = None if body is None else json.dumps(body).encode()
    req = urllib.request.Request(BASE + path, data=data, method=method,
                                 headers={'Content-Type': 'application/json', 'Accept': 'application/json'})
    try:
        response = urllib.request.urlopen(req)
    except urllib.error.HTTPError as error:
        response = error
    raw = response.read().decode()
    parsed = json.loads(raw) if raw else None
    assert response.status == expected, (label, response.status, raw)
    rendered = f'{method} {BASE}{path}\n'
    if body is not None:
        rendered += 'Request JSON:\n' + json.dumps(body, indent=2) + '\n'
    rendered += f'\nHTTP {response.status} {response.reason}\n'
    rendered += ''.join(f'{key}: {value}\n' for key, value in response.headers.items())
    rendered += '\n' + (json.dumps(parsed, indent=2) if parsed is not None else '(empty body)')
    records.append((label, rendered))
    print(label + ': HTTP ' + str(response.status))
    if expected == 201:
        assert response.headers['Location'].endswith('/' + str(parsed['id']))
    if expected == 204:
        assert raw == ''
    return parsed

student = {'firstName': 'John', 'lastName': 'ApiEvidence', 'email': 'john.api@example.com', 'course': 'REST API'}
created = request('02-post', 'POST', '/api/students', 201, student)
sid = created['id']
request('03-get-list', 'GET', '/api/students', 200)
assert request('04-get-id', 'GET', f'/api/students/{sid}', 200)['firstName'] == 'John'
updated = dict(student, course='Advanced REST', id=999999)
assert request('05-put', 'PUT', f'/api/students/{sid}', 200, updated)['id'] == sid
filtered = request('06-filter', 'GET', '/api/students?name=oHn', 200)
assert sid in [item['id'] for item in filtered]
request('07-invalid-body', 'POST', '/api/students', 400, dict(student, email='invalid'))
request('08-not-found', 'GET', '/api/students/999999', 404)
request('09-delete', 'DELETE', f'/api/students/{sid}', 204)
request('10-deleted-not-found', 'GET', f'/api/students/{sid}', 404)
info = request('11-info', 'GET', '/api/info', 200)
assert info['studentId'] == '73438'
# Keep a clearly named demonstration record for the GUI shared-storage screenshot.
shared = request('12-shared-storage-api', 'POST', '/api/students', 201,
                 dict(student, firstName='John', lastName='SharedStorage', email='shared@example.com'))
(OUT / 'shared-id.txt').write_text(str(shared['id']) + '\n')
stamp = datetime.datetime.now(datetime.timezone.utc).isoformat()
style = '<style>body{font:16px system-ui;margin:32px;background:#f4f6fa;color:#172135}pre{white-space:pre-wrap;background:white;border:1px solid #ccd3de;border-radius:8px;padding:24px;font:15px monospace}h1{font-size:25px}p{color:#4b5563}</style>'
for label, rendered in records:
    page = '<!doctype html><meta charset="utf-8">' + style
    page += '<h1>First Java CRUD REST · ' + html.escape(label) + '</h1>'
    page += '<p>Actual local HTTP request and response · ' + stamp + '</p><pre>' + html.escape(rendered) + '</pre>'
    (OUT / (label + '.html')).write_text(page)
(OUT / 'http-transcript.txt').write_text('Actual HTTP checks: ' + stamp + '\n\n' + '\n\n'.join(text for _, text in records))
print('All HTTP assertions passed; shared GUI record ID:', shared['id'])
