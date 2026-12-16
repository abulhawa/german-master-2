import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
const config = JSON.parse(readFileSync(new URL('../vercel.json', import.meta.url), 'utf8'));
for (const [route, heading] of [['privacy', 'Privacy Policy'], ['delete-account', 'Account Deletion']]) {
  const html = readFileSync(new URL('../apps/web/dist/learner-product/' + route + '.html', import.meta.url), 'utf8');
  assert.match(html, new RegExp('<h1[^>]*>' + heading + '</h1>'));
  assert.match(html, /qortxai@outlook\.com/);
  assert.ok(!html.includes('id="root"'), 'Legal page must not be the SPA shell');
  const i = config.rewrites.findIndex(r => r.source === '/' + route && r.destination === '/' + route + '.html');
  assert.ok(i >= 0 && i < config.rewrites.findIndex(r => r.destination === '/index.html'), 'Legal route must precede SPA fallback');
}
console.log('Production legal documents and route precedence verified.');
