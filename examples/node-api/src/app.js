'use strict';

const http = require('node:http');

const startedAt = Date.now();

function json(res, status, body) {
  res.writeHead(status, { 'Content-Type': 'application/json' });
  res.end(JSON.stringify(body));
}

function createApp({ version = process.env.APP_VERSION || 'dev' } = {}) {
  return http.createServer((req, res) => {
    if (req.method !== 'GET') {
      return json(res, 405, { error: 'method not allowed' });
    }

    switch (req.url) {
      case '/healthz':
        return json(res, 200, { status: 'ok' });
      case '/version':
        return json(res, 200, { version });
      case '/':
        return json(res, 200, {
          service: 'node-api',
          uptimeSeconds: Math.round((Date.now() - startedAt) / 1000),
        });
      default:
        return json(res, 404, { error: 'not found' });
    }
  });
}

module.exports = { createApp };
