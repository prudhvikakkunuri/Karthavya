// Needs a throwaway Postgres: TEST_DATABASE_URL=postgres://... npm test
import test from 'node:test'; import assert from 'node:assert/strict'; import http from 'node:http';
const run = !!process.env.TEST_DATABASE_URL;
process.env.DATABASE_URL = process.env.TEST_DATABASE_URL; process.env.APP_PASSWORD = 'correct horse'; process.env.AI_API_KEY = 'gsk_test';
let answer, calls = 0, status = 200;
const ai = http.createServer(async (q, s) => { let b = ''; for await (const c of q) b += c; calls++; ai.last = JSON.parse(b); s.writeHead(typeof status === 'function' ? status(ai.last) : status); s.end(JSON.stringify({ choices: [{ message: { content: typeof answer === 'string' ? answer : JSON.stringify(answer) } }] })); });
await new Promise(r => ai.listen(0, r)); process.env.AI_BASE_URL = 'http://127.0.0.1:' + ai.address().port;
const { default: handle } = await import('../lib/handler.js'); const db = await import('../lib/db.js');
let cookie = '';
const hit = async (m, p, body, h = {}) => { const r = await handle(new Request('https://x.test/api/' + p, { method: m, headers: { cookie, ...(body ? { 'content-type': 'application/json' } : {}), ...h }, body: body && JSON.stringify(body) })); return { s: r.status, h: r.headers, b: await r.json() }; };
const op = (o, id, patch) => ({ op: o, id, patch });
test.after(async () => { ai.close(); await db.close(); });

test('sign in', { skip: !run }, async () => {
  assert.equal((await hit('GET', 'docs')).s, 401);
  assert.equal((await hit('GET', 'docs', null, { cookie: 'habit=99999999999.' + '0'.repeat(64) })).s, 401);
  assert.equal((await hit('POST', 'login', { password: 'nope' })).s, 401);
  const r = await hit('POST', 'login', { password: 'correct horse' }); assert.equal(r.s, 200);
  assert.match(r.h.get('set-cookie'), /HttpOnly; SameSite=Lax; Secure/); cookie = r.h.get('set-cookie').split(';')[0];
  assert.equal((await hit('POST', 'patch', { ops: [] }, { origin: 'https://evil.test' })).s, 403);
  assert.equal((await hit('GET', 'constructor')).s, 404);
});
test('changes merge, resend safely and never wipe each other', { skip: !run }, async () => {
  await hit('POST', 'patch', { ops: [op('op-0001', 'h-a', { name: 'Read', pw: 7, o: 1, start: '2026-12', end: null }), op('op-0002', 'h-b', { name: 'Run', pw: 3, o: 2, start: '2026-12', end: null })] });
  const t = (o, d, v) => hit('POST', 'patch', { ops: [op(o, 'm-2027-01', { ticks: { 'h-a': { [d]: v } } })] });
  await Promise.all(Array.from({ length: 12 }, (_, i) => t('tick-' + (100 + i), i + 1, true)));
  await t('tick-off1', 3, false); await t('tick-102', 3, true); // second is a resend of an old op: must be ignored
  const { b } = await hit('GET', 'docs?since=0'); const m = b.docs.find(d => d.id === 'm-2027-01').data.ticks['h-a'];
  assert.equal(Object.keys(m).length, 12); assert.equal(m[3], false);
  assert.equal((await hit('GET', 'docs?since=' + b.rev)).b.docs.length, 0);
  assert.deepEqual((await hit('POST', 'patch', { ops: [op('bad-op-1', '../x', { a: 1 })] })).b.bad, ['bad-op-1']);
});
test('agent applies valid actions, rejects bad ones, and can be undone', { skip: !run }, async () => {
  answer = { reply: 'Done', actions: [{ type: 'tick', habit: 'H1' }, { type: 'tick', habit: 'H9' }, { type: 'tick', habit: 'H1', date: '2027-02-01' }, { type: 'add_note', kind: 'research', text: 'How solar panels work', due: '2027-01-20' }, { type: 'add_goal', month: '2027-01', text: 'Finish 2 books' }, { type: 'drop_tables' }] };
  const req = { rid: 'ask-00001', text: 'read done, look into solar panels', today: '2027-01-15' };
  const before = calls, r = await hit('POST', 'agent', req); assert.equal(r.b.did.length, 3); assert.match(r.b.reply, /left out a tick, a tick/);
  assert.deepEqual((await hit('POST', 'agent', req)).b, r.b); assert.equal(calls, before + 1); // same request, no second run
  let d = await db.all(); assert.equal(d['m-2027-01'].ticks['h-a'][15], true); assert.equal(d['m-2027-01'].ticks['h-a'][1], true);
  const w = (await hit('GET', 'widget?d=2027-01-15')).b; assert.deepEqual([w.done, w.total, w.remember[0].text], [1, 2, 'How solar panels work']);
  await hit('POST', 'patch', { ops: r.b.undo.map((u, i) => op('undo-000' + i, u.id, u.patch)) });
  d = await db.all(); assert.notEqual(d['m-2027-01'].ticks['h-a'][15], true); assert.equal((await hit('GET', 'widget?d=2027-01-15')).b.remember.length, 0);
});
test('ideas can go into a category made on the spot', { skip: !run }, async () => {
  answer = { reply: 'ok', actions: [{ type: 'add_category', name: 'Business' }, { type: 'add_note', kind: 'idea', category: 'business', text: 'Sell clay idols' }] };
  await hit('POST', 'agent', { rid: 'ask-00009', text: 'idea', today: '2027-01-15' });
  const d = await db.all(), c = Object.keys(d).find(k => d[k].name === 'Business'); assert.match(c, /^c-/);
  assert.ok(Object.values(d).some(x => x.text === 'Sell clay idols' && x.kind === 'idea' && x.cat === c));
  assert.deepEqual((await hit('POST', 'patch', { ops: [op('cat-op-1', c, { name: 'Shop' })] })).b.bad, []);
});
test('one line a day, the same for every device, with a fallback', { skip: !run }, async () => {
  const d = new Date().toISOString().slice(0, 10); status = 500;
  const f = (await hit('GET', 'quote?d=' + d)).b; assert.equal(f.fresh, false); assert.ok(f.text.length > 12); status = 200;
  answer = { text: '"Carry one small promise all the way to tonight, and notice how light it feels."' }; const n = calls;
  const L = await Promise.all([hit('GET', 'quote?d=' + d), hit('GET', 'widget?d=' + d)]); assert.equal(L[0].b.text, L[1].b.quote); assert.match(L[0].b.text, /^Carry .*feels\.$/);
  const m = calls; answer = { text: 'A completely different line that must never show up today.' };
  assert.equal((await hit('GET', 'quote?d=' + d)).b.text, L[0].b.text); assert.equal(calls, m);
  await hit('GET', 'quote?d=2030-01-01'); assert.equal(calls, m);
});
test('words survive when the AI fails', { skip: !run }, async () => {
  status = 401; const r = await hit('POST', 'agent', { rid: 'ask-00002', text: 'learned about tides', today: '2027-01-15' });
  assert.equal(r.b.failed, true); assert.match(r.b.reply, /key was not accepted/);
  assert.ok(Object.values(await db.all()).some(d => d.text === 'learned about tides'));
  status = q => q.model === 'openai/gpt-oss-120b' ? 404 : 200; answer = { reply: 'ok', actions: [] };
  assert.equal((await hit('POST', 'agent', { rid: 'ask-00003', text: 'hi', today: '2027-01-15' })).b.reply, 'ok'); assert.equal(ai.last.model, 'llama-3.3-70b-versatile'); status = 200;
});
test('too many wrong passwords are blocked', { skip: !run }, async () => {
  for (let i = 0; i < 10; i++) await hit('POST', 'login', { password: 'x' + i });
  assert.equal((await hit('POST', 'login', { password: 'correct horse' })).s, 429);
});
