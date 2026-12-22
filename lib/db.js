// Postgres storage. Every change is also kept in `ops`, which is only ever added to, so old values can be recovered.
import pg from 'pg';
import '../public/agent.js';
const { merge } = globalThis.HabitAgent;
let pool, setup;

const SCHEMA = `
create table if not exists docs (id text primary key, data jsonb not null, rev bigint not null, updated_at timestamptz not null default now());
create index if not exists docs_rev on docs (rev);
create sequence if not exists doc_rev;
create table if not exists ops (op text primary key, doc text not null, patch jsonb not null, source text not null, at timestamptz not null default now());
create table if not exists asks (id text primary key, text text not null, day text not null, reply jsonb, at timestamptz not null default now());
create table if not exists login_failures (at timestamptz not null default now());`;
const LOCK = 'select pg_advisory_xact_lock(20270101)';

async function tx(fn) {
  const c = await pool.connect();
  try { await c.query('begin'); await c.query(LOCK); const r = await fn(c); await c.query('commit'); return r; }
  catch (e) { await c.query('rollback').catch(() => {}); throw e; } finally { c.release(); }
}
export function ready() {
  const url = process.env.DATABASE_URL || process.env.POSTGRES_URL;
  if (!url) return Promise.reject(Object.assign(new Error('no DATABASE_URL'), { setup: 'No database is connected yet. Add DATABASE_URL in your hosting settings, then redeploy.' }));
  if (!pool) { pool = new pg.Pool({ connectionString: url, max: 3, idleTimeoutMillis: 10000, connectionTimeoutMillis: 10000 }); pool.on('error', e => console.error('db idle error:', e.message)); }
  return setup ??= tx(c => c.query(SCHEMA)).catch(e => { setup = null; throw e; });
}
export async function all() { await ready(); return Object.fromEntries((await pool.query('select id, data from docs')).rows.map(r => [r.id, r.data])); }
export async function changes(since) {
  await ready(); const { rows } = await pool.query('select id, data, rev from docs where rev > $1 order by rev', [since]);
  return { rev: rows.length ? +rows.at(-1).rev : since, docs: rows.map(r => ({ id: r.id, data: r.data })) };
}
// One lock around all writes keeps rev in commit order; an op id seen before is skipped, so resending is harmless.
export async function apply(ops, source) {
  if (!ops.length) return; await ready();
  await tx(async c => {
    for (const { op, id, patch } of ops) {
      const clean = JSON.stringify(patch).replaceAll('\\u0000', '');
      const fresh = await c.query('insert into ops (op, doc, patch, source) values ($1,$2,$3,$4) on conflict do nothing', [op, id, clean, source]);
      if (!fresh.rowCount) continue;
      const cur = await c.query('select data from docs where id = $1', [id]);
      await c.query(`insert into docs (id, data, rev) values ($1,$2,nextval('doc_rev')) on conflict (id) do update set data = excluded.data, rev = excluded.rev, updated_at = now()`, [id, JSON.stringify(merge(cur.rows[0]?.data || {}, JSON.parse(clean)))]);
    }
  });
}
// null: go ahead. Otherwise the same request is running or already answered.
export async function openAsk(id, text, day) {
  await ready(); const t = text.replaceAll('\u0000', '');
  const r = await pool.query(`insert into asks (id, text, day) values ($1,$2,$3) on conflict (id) do update set at = now() where asks.reply is null and asks.at < now() - interval '90 seconds' returning id`, [id, t, day]);
  return r.rowCount ? null : (await pool.query('select reply from asks where id = $1', [id])).rows[0];
}
export const closeAsk = (id, reply) => pool.query('update asks set reply = $2 where id = $1', [id, JSON.stringify(reply)]);
export async function recentFailures() { await ready(); return +(await pool.query(`select count(*) from login_failures where at > now() - interval '15 minutes'`)).rows[0].count; }
export const noteFailure = () => pool.query('insert into login_failures default values');
export const close = () => pool?.end();
