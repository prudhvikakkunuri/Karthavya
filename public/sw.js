// Keeps the app opening without internet. Your data is never cached here; app.js looks after that.
const C = 'habit-v12', SHELL = ['/', '/agent.js', '/app.js', '/login.html', '/manifest.webmanifest', '/icon-192.png'];
self.addEventListener('install', e => e.waitUntil(caches.open(C).then(c => c.addAll(SHELL)).then(() => self.skipWaiting())));
self.addEventListener('activate', e => e.waitUntil(caches.keys().then(k => Promise.all(k.filter(x => x !== C).map(x => caches.delete(x)))).then(() => self.clients.claim())));
self.addEventListener('fetch', e => {
  const u = new URL(e.request.url), font = /(^|\.)fonts\.(googleapis|gstatic)\.com$/.test(u.hostname);
  if (e.request.method !== 'GET' || (u.origin !== location.origin && !font) || u.pathname.startsWith('/api/')) return;
  const key = e.request.mode === 'navigate' && u.pathname === '/' ? '/' : e.request;
  const net = () => fetch(e.request).then(r => { if (r.ok) { const c = r.clone(); e.waitUntil(caches.open(C).then(x => x.put(key, c))); } return r; });
  e.respondWith(font ? caches.match(key).then(r => r || net()) : net().catch(() => caches.match(key).then(r => r || Response.error())));
});
