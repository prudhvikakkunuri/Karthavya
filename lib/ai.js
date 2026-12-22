// Works with a Groq key (gsk_...) or an xAI Grok key (xai-...). They share one API format.
const PROVIDERS = {
  groq: { base: 'https://api.groq.com/openai/v1', models: ['llama-3.1-8b-instant', 'openai/gpt-oss-120b', 'llama-3.3-70b-versatile', 'openai/gpt-oss-20b'] },
  xai: { base: 'https://api.x.ai/v1', models: ['grok-4.5', 'grok-4.3', 'grok-4'] }
};
const fail = (msg, userMessage) => Object.assign(new Error(msg), { userMessage });
function conf() {
  const key = (process.env.AI_API_KEY || process.env.GROQ_API_KEY || process.env.XAI_API_KEY || '').trim();
  if (!key) throw fail('no key', 'No AI key is set up yet.');
  const kind = key.startsWith('xai-') ? 'xai' : 'groq', p = PROVIDERS[kind];
  return { key, kind, base: process.env.AI_BASE_URL || p.base, models: [process.env.AI_MODEL, ...p.models].filter(Boolean) };
}
const explain = s => s === 401 || s === 403 ? 'The AI key was not accepted.' : s === 429 ? 'The AI is over its usage limit for now.' : 'The AI had a problem.';

export async function ask(system, user, budget = 45000) {
  const c = conf(), end = Date.now() + budget;
  const call = (model, strict) => fetch(c.base + '/chat/completions', { method: 'POST', signal: AbortSignal.timeout(Math.max(1000, Math.min(25000, end - Date.now()))), headers: { authorization: 'Bearer ' + c.key, 'content-type': 'application/json' },
    body: JSON.stringify({ model, temperature: 0.2, messages: [{ role: 'system', content: system }, { role: 'user', content: user }], ...(strict ? { response_format: { type: 'json_object' } } : {}) }) });
  let last;
  for (const model of c.models) for (const strict of [true, false]) {
    if (Date.now() > end) throw last || fail('timeout', 'The AI took too long.');
    let r; try { r = await call(model, strict); } catch (e) { throw fail('network: ' + e.message, 'The AI could not be reached.'); }
    if (r.ok) { const t = (await r.json()).choices?.[0]?.message?.content; if (t) { try { const s = t.slice(t.indexOf('{'), t.lastIndexOf('}') + 1); JSON.parse(s); return s; } catch { /* try again */ } } last = fail('unreadable answer from ' + model, 'The AI gave an unclear answer.'); continue; }
    last = fail(r.status + ' from ' + model + ': ' + (await r.text()).slice(0, 300), explain(r.status));
    if (r.status === 404) break;                       // model retired: try the next one
    if (r.status !== 400) throw last;                  // 400: once more without strict JSON, then the next model
  }
  throw last;
}

export const canTranscribe = () => { try { return conf().kind === 'groq'; } catch { return false; } };
export async function transcribe(buf, type) {
  const c = conf(); if (c.kind !== 'groq') throw fail('no speech model', 'Voice recording needs a Groq key. Type instead, or use your keyboard microphone.');
  const f = new FormData(); f.append('model', 'whisper-large-v3-turbo'); f.append('file', new Blob([buf], { type }), 'voice.' + (/mp4|m4a/.test(type) ? 'mp4' : /ogg/.test(type) ? 'ogg' : 'webm'));
  const r = await fetch(c.base + '/audio/transcriptions', { method: 'POST', signal: AbortSignal.timeout(30000), headers: { authorization: 'Bearer ' + c.key }, body: f });
  if (!r.ok) throw fail(r.status + ' ' + (await r.text()).slice(0, 200), explain(r.status));
  return (await r.json()).text?.trim() || '';
}
