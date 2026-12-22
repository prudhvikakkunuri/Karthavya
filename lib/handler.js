// The whole API, written against standard Request/Response so Vercel, Netlify and Render can all run it.
import crypto from 'node:crypto';
import * as db from './db.js';
import { ask, canTranscribe, transcribe } from './ai.js';
import '../public/agent.js';
const A = globalThis.HabitAgent;

const YEAR = 31536000;
const json = (body, status = 200, headers = {}) => new Response(JSON.stringify(body), { status, headers: { 'content-type': 'application/json', 'cache-control': 'no-store', ...headers } });
class Fail extends Error { constructor(status, message) { super(message); this.status = status; } }

const secret = () => { const p = process.env.APP_PASSWORD; if (!p || p.length < 8) throw new Fail(500, 'Set APP_PASSWORD (8 characters or more) in your hosting settings, then redeploy.'); return p; };
const sign = s => crypto.createHmac('sha256', secret()).update('habit-session:' + s).digest('hex');
const same = (a, b) => { const h = s => crypto.createHash('sha256').update(String(s)).digest(); return crypto.timingSafeEqual(h(a), h(b)); };
const newToken = () => { const exp = Math.floor(Date.now() / 1000) + YEAR; return exp + '.' + sign(exp); };
function signedIn(req) {
  const t = /(?:^|;\s*)habit=([^;]+)/.exec(req.headers.get('cookie') || '')?.[1]; if (!t) return false;
  const [exp, sig] = t.split('.'); return +exp > Date.now() / 1000 && same(sig, sign(exp));
}
async function body(req, max = 2e6) {
  if (!(req.headers.get('content-type') || '').startsWith('application/json')) throw new Fail(415, 'Send JSON');
  const s = await req.text(); if (s.length > max) throw new Fail(413, 'That is too large to save in one go.');
  try { const v = JSON.parse(s); if (v && typeof v === 'object') return v; } catch { /* below */ } throw new Fail(400, 'Bad JSON');
}
const goodId = s => typeof s === 'string' && /^[A-Za-z0-9:_-]{6,120}$/.test(s);
const goodDoc = s => typeof s === 'string' && /^(h|m|j|c|q)-[A-Za-z0-9_-]{1,100}$/.test(s);
const goodOp = o => o && goodId(o.op) && goodDoc(o.id) && o.patch && typeof o.patch === 'object' && !Array.isArray(o.patch) && JSON.stringify(o.patch).length < 200000;
const day = v => { if (!A.isDay(v)) throw new Fail(400, 'Bad date'); return v; };

// Written once a day and stored, so every device shows the same line. The first writer wins.
async function dailyLine(d) {
  const docs = await db.all(); if (docs['q-' + d]?.text) return docs;
  if (Math.abs(Date.parse(d) - Date.now()) > 2 * 864e5) return docs;
  try {
    const p = A.quotePrompt(docs, d), patch = A.quoteFrom(await ask(p.system, p.user, 15000), d);
    await db.apply([{ op: 'quote:' + d, id: 'q-' + d, patch }], 'quote'); return await db.all();
  } catch (e) { console.error('daily line failed:', e.message); return docs; }
}

const routes = {
  async 'POST login'(req, url) {
    if (await db.recentFailures() >= 10) throw new Fail(429, 'Too many wrong passwords. Try again in 15 minutes.');
    const { password } = await body(req, 5000), ok = same(password, secret());
    if (!ok) { await db.noteFailure(); throw new Fail(401, 'That password is not right.'); }
    const https = url.protocol === 'https:' || req.headers.get('x-forwarded-proto') === 'https';
    return json({ ok: true }, 200, { 'set-cookie': `habit=${newToken()}; Path=/; Max-Age=${YEAR}; HttpOnly; SameSite=Lax${https ? '; Secure' : ''}` });
  },
  async 'GET health'() { await db.ready(); return json({ ok: true }); },
  async 'GET docs'(req, url) { return json(await db.changes(Math.max(0, +url.searchParams.get('since') || 0))); },
  async 'POST patch'(req) {
    const { ops } = await body(req); if (!Array.isArray(ops) || ops.length > 500) throw new Fail(400, 'Bad changes');
    await db.apply(ops.filter(goodOp), 'app');
    return json({ ok: true, bad: ops.filter(o => !goodOp(o)).map(o => o?.op) });
  },
  async 'POST agent'(req) {
    const b = await body(req, 20000), text = String(b.text || '').trim().slice(0, 6000), today = day(b.today);
    if (!text || !goodId(b.rid)) throw new Fail(400, 'Nothing to do');
    // The words are stored before the AI sees them, so a failure can never lose them.
    const prior = await db.openAsk(b.rid, text, today);
    if (prior?.reply) return json(prior.reply);
    if (prior) throw new Fail(409, 'Still working on that one.');
    let out;
    try {
      const docs = await db.all(), p = A.prompt(docs, today, text);
      const r = A.plan(await ask(p.system, p.user), docs, today, b.rid, Date.now());
      await db.apply(r.ops.map((o, i) => ({ op: b.rid + ':' + i, ...o })), 'agent');
      out = { reply: r.reply, did: r.did, undo: r.undo };
    } catch (e) {
      console.error('agent failed:', e.message);
      const id = 'j-' + b.rid + '-raw', patch = { kind: 'journal', text, day: today, due: null, done: false, at: Date.now(), unsorted: true };
      await db.apply([{ op: b.rid + ':raw', id, patch }], 'agent-fallback');
      out = { reply: (e.userMessage || 'The AI could not be reached.') + ' I saved your words in the journal so nothing is lost.', did: ['Journal: ' + text], undo: [{ id, patch: { del: true } }], failed: true };
    }
    await db.closeAsk(b.rid, out);
    return json(out);
  },
  async 'POST transcribe'(req) {
    const type = (req.headers.get('content-type') || '').split(';')[0]; if (!type.startsWith('audio/') && !type.startsWith('video/')) throw new Fail(415, 'Send audio');
    const buf = await req.arrayBuffer(); if (buf.byteLength > 4e6) throw new Fail(413, 'That recording is too long.');
    try { return json({ text: await transcribe(buf, type) }); } catch (e) { console.error('transcribe failed:', e.message); throw new Fail(502, e.userMessage || 'Could not turn that recording into text.'); }
  },
  async 'GET config'() { return json({ ai: !!(process.env.AI_API_KEY || process.env.GROQ_API_KEY || process.env.XAI_API_KEY), transcribe: canTranscribe() }); },
  async 'GET widget'(req, url) { const d = day(url.searchParams.get('d')); return json(A.summary(await dailyLine(d), d)); },
  async 'GET quote'(req, url) { const d = day(url.searchParams.get('d')); return json(A.quoteFor(await dailyLine(d), d)); },
  async 'GET backup'() { return json({ app: 'habit-tracker-2027', saved: new Date().toISOString(), docs: await db.all() }); }
};

export default async function handle(req) {
  try {
    const url = new URL(req.url), name = req.method + ' ' + url.pathname.replace(/^\/api\/?/, '').replace(/\/$/, ''), run = Object.hasOwn(routes, name) && routes[name];
    if (!run) throw new Fail(404, 'Not found');
    const origin = req.headers.get('origin'), host = req.headers.get('x-forwarded-host') || req.headers.get('host') || url.host;
    if (req.method === 'POST' && origin && (() => { try { return new URL(origin).host !== host; } catch { return true; } })()) throw new Fail(403, 'Wrong site');
    if (name !== 'POST login' && name !== 'GET health' && !signedIn(req)) throw new Fail(401, 'Sign in first');
    return await run(req, url);
  } catch (e) {
    if (e instanceof Fail) return json({ error: e.message }, e.status);
    console.error(req.method, new URL(req.url).pathname, e);
    return json({ error: e.setup || 'The server had a problem. Your change is kept on this device and will be sent again.' }, 503);
  }
}
