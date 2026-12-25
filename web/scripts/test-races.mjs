// Things saved at the same moment, against a LOCAL Worker (wrangler dev): company settings and print files,
// sign-ups with one name, the card limit. Usage: node scripts/test-races.mjs [http://localhost:8787]
import assert from 'node:assert/strict';

const BASE = process.argv[2] || 'http://localhost:8787';
if (!/^http:\/\/(localhost|127\.0\.0\.1)(:\d+)?$/.test(BASE)) throw new Error('Local only');
const call = async (method, path, body, cookie) => {
  const r = await fetch(`${BASE}/api${path}`, { method, headers: { 'content-type': 'application/json', ...(cookie ? { cookie } : {}) }, body: body && JSON.stringify(body) });
  return { status: r.status, data: await r.json().catch(() => ({})), cookie: (r.headers.get('set-cookie') || '').split(';')[0] };
};
const test = async (name, fn) => { await fn(); console.log(`ok  ${name}`); };
const tag = Date.now().toString(36);
const register = (username) => call('POST', '/auth/register', { username, email: `${username}@example.test`, password: 'Str0ng-pass-word-99' });
const card = (label) => ({ card: { name: 'Test', label } });
const svg = `data:image/svg+xml;base64,${btoa('<svg xmlns="http://www.w3.org/2000/svg" width="10" height="10"><rect width="10" height="10"/></svg>')}`;
const art = (side) => call('PUT', `/print/art/${side}`, { name: `${side}.svg`, data: svg }, me);
const print = async () => (await call('GET', '/print', null, me)).data;

let me = '';
await test('one name, several sign-ups at once: one account, the others are told', async () => {
  const all = await Promise.all([1, 2, 3, 4, 5].map(() => register(`t${tag}`)));
  assert.deepEqual(all.map((r) => r.status).sort(), [201, 409, 409, 409, 409]);
  me = all.find((r) => r.status === 201).cookie;
});
await test('the 10-card limit holds when cards are added together', async () => {
  assert.equal((await call('POST', '/cards', card('Main'), me)).status, 201);
  const all = await Promise.all(Array.from({ length: 20 }, (_, i) => call('POST', '/cards', card(`Card ${i}`), me)));
  assert.ok(all.every((r) => r.status === 201 || r.status === 409));
  assert.equal((await call('GET', '/me', null, me)).data.cards.length, 10);
});
await test('saving the company settings keeps the print design, logo and sign-in settings', async () => {
  assert.equal((await call('POST', '/org', { name: 'Company' }, me)).status, 201);
  assert.equal((await art('front')).status, 200);
  assert.equal((await call('PUT', '/print/layout', { layout: (await print()).layout || {}, allowStaff: true }, me)).status, 200);
  const before = await print();
  const r = await call('PUT', '/org', { name: 'Company 2', settings: { website: 'https://example.com' } }, me);
  assert.equal(r.status, 200);
  const after = await print();
  assert.equal(after.org.name, 'Company 2');
  assert.ok(after.files.front && after.allowStaff);
  assert.deepEqual([after.layout, after.files], [before.layout, before.files]);
});
await test('front and back uploaded together, with the settings saved as well: nothing is lost', async () => {
  for (let i = 0; i < 15; i++) {
    await call('DELETE', '/print/art/front', null, me);
    await call('DELETE', '/print/art/back', null, me);
    const all = await Promise.all([art('front'), art('back'), call('PUT', '/org', { name: `Company ${i}`, settings: {} }, me)]);
    assert.deepEqual(all.map((r) => r.status), [200, 200, 200]);
    const p = await print();
    assert.ok(p.files.front && p.files.back && p.allowStaff, `round ${i}`);
    assert.equal(p.org.name, `Company ${i}`);
  }
});
console.log('all passed');
