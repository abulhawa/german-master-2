import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
const config = JSON.parse(readFileSync(new URL('../vercel.json', import.meta.url), 'utf8'));
const tokens = readFileSync(new URL('../design/generated/tokens.css', import.meta.url), 'utf8').trim();
for (const [route, heading] of [['privacy', 'Privacy Policy'], ['delete-account', 'Account Deletion']]) {
  const html = readFileSync(new URL('../apps/web/dist/learner-product/' + route + '.html', import.meta.url), 'utf8');
  assert.match(html, new RegExp('<h1[^>]*>' + heading + '</h1>'));
  assert.match(html, /qortxai@outlook\.com/);
  assert.ok(!html.includes('id="root"'), 'Legal page must not be the SPA shell');
  assert.ok(html.includes(tokens), 'Legal page must match current generated GM2 theme tokens');
  assert.match(html, /german-master-v2:appearance-v1/);
  assert.match(html, /\/icons\/icon-192\.png/);
  const i = config.rewrites.findIndex(r => r.source === '/' + route && r.destination === '/' + route + '.html');
  assert.ok(i >= 0 && i < config.rewrites.findIndex(r => r.destination === '/index.html'), 'Legal route must precede SPA fallback');
}
console.log('Production legal documents and route precedence verified.');
