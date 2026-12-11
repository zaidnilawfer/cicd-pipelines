'use strict';

const { test, before, after } = require('node:test');
const assert = require('node:assert/strict');
const { createApp } = require('../src/app');

let server;
let baseUrl;

before(async () => {
  server = createApp({ version: '1.2.3' });
  await new Promise((resolve) => server.listen(0, resolve));
  baseUrl = `http://127.0.0.1:${server.address().port}`;
});

after(() => server.close());

test('GET /healthz returns ok', async () => {
  const res = await fetch(`${baseUrl}/healthz`);
  assert.equal(res.status, 200);
  assert.deepEqual(await res.json(), { status: 'ok' });
});

test('GET /version returns the configured version', async () => {
  const res = await fetch(`${baseUrl}/version`);
  assert.deepEqual(await res.json(), { version: '1.2.3' });
});

test('unknown route returns 404', async () => {
  const res = await fetch(`${baseUrl}/nope`);
  assert.equal(res.status, 404);
});

test('non-GET methods are rejected', async () => {
  const res = await fetch(`${baseUrl}/healthz`, { method: 'POST' });
  assert.equal(res.status, 405);
});
