// Gives the page its storage: a copy on this device first, then your own database. Nothing waits for the network.
(() => {
  const { merge } = globalThis.HabitAgent, BASE = 'habit:base', OP = 'habit:op:', ASK = 'habit:ask:';
  const read = (k, d) => { try { return JSON.parse(localStorage.getItem(k)) ?? d; } catch { return d; } };
  const uid = () => Date.now().toString(36).padStart(9, '0') + '-' + Math.random().toString(36).slice(2, 9);
  let base = read(BASE, null), last = null, hooks = null, running = null, again = false, state = '', seq = 0, memory = [];
  // each waiting change has its own key, so two open tabs never overwrite each other's queue
  const queue = p => { const L = []; try { for (let i = 0; i < localStorage.length; i++) { const k = localStorage.key(i); if (k.startsWith(p)) L.push(k); } } catch { /* storage off */ } return L.sort().map(k => ({ key: k, ...read(k, {}) })); };
  const ops = () => [...queue(OP), ...memory];
  const view = () => { const d = { ...(base?.docs || {}) }; for (const o of ops()) if (o.id) d[o.id] = merge(d[o.id] || {}, o.patch); return d; };
  const emit = () => { if (last && base) { const d = view(); last({ docs: Object.keys(d).map(id => ({ id, exists: true, data: () => d[id] })), metadata: { fromCache: false } }); } };
  const say = t => { state = t; hooks?.status(t); };
  const show = m => Object.assign(new Error(m), { show: m });

  async function api(path, opt = {}) {
    let r; try { r = await fetch('/api/' + path, { credentials: 'same-origin', cache: 'no-store', signal: AbortSignal.timeout(opt.ms || 20000), ...opt }); } catch { throw Object.assign(new Error('offline'), { offline: true }); }
    if (r.status === 401) { location.replace('/login.html'); throw new Error('signed out'); }
    const b = await r.json().catch(() => ({}));
    if (!r.ok) throw Object.assign(show(b.error || 'The server had a problem.'), { status: r.status });
    return b;
  }
  const post = (path, body, ms) => api(path, { method: 'POST', headers: { 'content-type': 'application/json' }, body: JSON.stringify(body), ms });

  async function pass() {
    for (;;) {
      const L = ops().slice(0, 200); if (!L.length) break;
      await post('patch', { ops: L.map(({ op, id, patch }) => ({ op, id, patch })) });
      const got = await api('docs?since=' + (base?.rev || 0)); take(got);   // fetch before dropping, so the screen never flickers back
      L.forEach(o => { if (o.key) localStorage.removeItem(o.key); }); memory = memory.filter(m => !L.includes(m));
    }
    for (const a of queue(ASK)) { await post('agent', { rid: a.rid, text: a.text, today: a.today }, 60000); localStorage.removeItem(a.key); }
    take(await api('docs?since=' + (base?.rev || 0)));
  }
  function take(got) {
    const saved = read(BASE, null); if (saved && (!base || saved.rev > base.rev)) base = saved;
    const docs = { ...(base?.docs || {}) }; for (const d of got.docs) docs[d.id] = d.data;
    base = { rev: Math.max(base?.rev || 0, got.rev), docs }; try { localStorage.setItem(BASE, JSON.stringify(base)); } catch { /* works without a local copy */ }
  }
  function sync() {
    if (running) { again = true; return running; }
    return running = (async () => {
      try { do { again = false; await pass(); } while (again); say(''); }
      catch (e) { const n = ops().length + queue(ASK).length; say(n ? (e.offline ? 'Offline, ' : 'Not sent yet, ') + n + ' saved on this device' : e.offline ? 'Offline' : e.show ? e.show : ''); }
      finally { running = null; emit(); }
    })();
  }
  function change(id, patch) {
    const o = { op: 'c' + uid(), id, patch };
    try { localStorage.setItem(OP + o.op + (seq++).toString(36).padStart(5, '0'), JSON.stringify(o)); } catch { memory.push(o); }
    emit(); clearTimeout(change.t); change.t = setTimeout(sync, 250);
  }

  const coll = {
    doc: id => ({ get: async () => ({ exists: id in view() }), set: async p => change(id, p), update: async p => change(id, p) }),
    onSnapshot(next) { last = next; setTimeout(emit); sync(); return () => { last = null; }; }
  };
  window.claude = { use: async n => n === 'db' ? { collection: () => coll } : n === 'user' ? { id: async () => 'me' } : null };

  // --- voice: the Android app's own recogniser, then the browser's, then a recording sent to Groq
  const SR = window.SpeechRecognition || window.webkitSpeechRecognition; let conf = read('habit:conf', {});
  api('config').then(c => { conf = c; try { localStorage.setItem('habit:conf', JSON.stringify(c)); } catch { /* fine */ } }).catch(() => {});
  const canRecord = () => conf.transcribe && !!window.MediaRecorder && !!navigator.mediaDevices?.getUserMedia;
  function record({ text, end }) {
    let rec, stream, off = false, t; const h = { stop() { off = true; clearTimeout(t); if (rec?.state === 'recording') rec.stop(); } };
    (async () => {
      try { stream = await navigator.mediaDevices.getUserMedia({ audio: true }); } catch { return end('The microphone is blocked. Allow it for this site, or type instead.'); }
      const bits = []; rec = new MediaRecorder(stream); rec.ondataavailable = e => bits.push(e.data);
      rec.onstop = async () => { stream.getTracks().forEach(x => x.stop()); text('Turning your voice into text...');
        try { const type = (rec.mimeType || 'audio/webm').split(';')[0], r = await api('transcribe', { method: 'POST', headers: { 'content-type': type }, body: new Blob(bits, { type }), ms: 40000 }); text(r.text); end(r.text ? '' : 'I did not hear anything.'); }
        catch (e) { text(''); end(e.show || 'You are offline. Type it instead and it will be kept.'); } };
      rec.start(); t = setTimeout(() => h.stop(), 90000); if (off) h.stop();
    })();
    return h;
  }
  function recognise({ text, end }) {
    const r = new SR(); let all = '', err = ''; r.lang = navigator.language; r.interimResults = true;
    r.onresult = e => { all = Array.from(e.results, x => x[0].transcript).join(' ').replace(/\s+/g, ' ').trim(); text(all); };
    r.onerror = e => { err = e.error; };
    r.onend = () => { if (all) return end(''); if (err === 'network' || err === 'service-not-allowed' || err === 'language-not-supported') { api.noSR = true; return end(canRecord() ? 'Voice needs one more tap: press the microphone again.' : 'Voice is not available in this browser. Type instead.'); } end(err === 'not-allowed' ? 'The microphone is blocked. Allow it for this site, or type instead.' : 'I did not hear anything.'); };
    r.start(); return { stop: () => r.stop() };
  }
  window.HabitApp = {
    started(h) { hooks = h; h.status(state); if (new URLSearchParams(location.search).has('voice')) { history.replaceState(null, '', location.pathname + location.hash); h.talk(); } },
    quote: async d => { const q = await api('quote?d=' + d, { ms: 30000 }); if (q.fresh) await sync(); },
    canListen: () => !!window.HabitAndroid || (!!SR && !api.noSR) || canRecord(),
    listen(cb) {
      if (window.HabitAndroid) { window.onHabitVoice = t => { cb.text(t); cb.end(t ? '' : 'I did not hear anything.'); }; window.HabitAndroid.listen(); return { stop() {} }; }
      return SR && !api.noSR ? recognise(cb) : record(cb);
    },
    async agent(text, rid, today) {
      try { await sync(); const r = await post('agent', { rid, text, today }, 60000); await sync(); return r; }
      catch (e) {
        if (!e.offline) throw e;
        try { localStorage.setItem(ASK + uid(), JSON.stringify({ rid, text, today })); } catch { throw show('You are offline and this device is not letting me save. Keep your text and try again.'); }
        say('Offline, 1 or more saved on this device'); return { reply: 'You are offline. I kept this and will do it as soon as you reconnect.' };
      }
    }
  };
  addEventListener('online', sync); addEventListener('visibilitychange', () => { if (document.visibilityState === 'visible') sync(); });
  addEventListener('storage', e => { if (e.key === BASE || e.key?.startsWith(OP)) { const s = read(BASE, null); if (s && s.rev > (base?.rev || 0)) base = s; emit(); } });
  setInterval(() => { if (document.visibilityState === 'visible') sync(); }, 30000);
  if ('serviceWorker' in navigator) navigator.serviceWorker.register('/sw.js').catch(() => {});
  navigator.storage?.persist?.().catch(() => {});
})();
