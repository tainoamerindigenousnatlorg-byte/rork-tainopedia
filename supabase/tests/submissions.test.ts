import { join } from "node:path";
import { readFileSync } from "node:fs";
import { beforeAll, expect, test } from "bun:test";
import { createTestDatabase } from "./rls-harness";

const ADMIN = "00000000-0000-4000-8000-00000000000a";
const OTHER = "00000000-0000-4000-8000-00000000000b";
let db: Awaited<ReturnType<typeof createTestDatabase>>;
const rows = (r: any): any[] => (Array.isArray(r) ? r : r.rows);
const base = () => ({ category: "general", client_key: crypto.randomUUID(), language: "en", consent: true, title: "[TEST] Fictional " + crypto.randomUUID(), description: "A made-up message." });
const send = async (q: any, body: object) => rows(await q("select public.submit_contribution($1::jsonb) as r", [JSON.stringify(body)]))[0].r;
const anon = (body: object) => db.as("anon", (q: any) => send(q, body));
const admin = { userId: ADMIN, claims: { aal: "aal2" } };
const mode = (m: string) => db.admin("update public.intake_settings set mode = $1", [m]);
let seeded: any;

beforeAll(async () => {
  db = await createTestDatabase({ auth: "supabase" });
  await db.admin("insert into auth.users (id) values ($1), ($2)", [ADMIN, OTHER]);
  await db.admin("insert into public.platform_admins (user_id, role) values ($1, 'owner')", [ADMIN]);
  await db.admin("update public.intake_settings set mode = 'closed'");
  expect((await anon(base())).code).toBe("closed");
  await mode("open");
  await db.admin("select public.submit_contribution($1::jsonb)", [JSON.stringify(base())]);
  seeded = rows(await db.admin("select * from public.submissions"))[0];
}, 60000);

test("a valid submission is stored as pending with its own reference", async () => {
  await db.as("anon", async (q: any) => {
    const a = await send(q, base()), b = await send(q, base());
    expect(a.ok && b.ok).toBe(true);
    expect(a.reference).toMatch(/^TP-[0-9A-F]{5}-[0-9A-F]{5}$/);
    expect(a.reference).not.toBe(b.reference);
    await q("reset role");
    const saved = rows(await q("select status, consent from public.submissions where reference = $1", [a.reference]));
    expect(saved).toEqual([{ status: "pending_review", consent: true }]);
  });
});

test("all 15 categories accept their fields and refuse a missing required one", async () => {
  const all: Record<string, any> = { title: "[TEST] T", name: "[TEST] N", description: "Made up", country: "Fictionland", sources: ["https://example.org/a"] };
  const extra: Record<string, string> = { listing_category: "ARTISAN", starts_on: "2027-03-01", classification: "tribal", eligibility: "public", services: "Checkups", relationship: "Self" };
  const kinds = rows(await db.admin("select code, required from public.submission_categories"));
  expect(kinds.length).toBe(15);
  for (const { code, required } of kinds) {
    const body: any = { ...base(), category: code, ...all, details: extra };
    expect((await anon(body)).ok).toBe(true);
    for (const field of required) {
      const copy = structuredClone(body);
      delete copy[field]; delete copy.details[field];
      expect(await anon(copy)).toEqual({ ok: false, code: "required", field });
    }
  }
});

test("invalid input is refused with a plain code", async () => {
  const cases: [object, string][] = [
    [{ consent: false }, "consent"], [{ category: "nope" }, "invalid"], [{ email: "bad" }, "invalid"], [{ phone: "12" }, "invalid"],
    [{ website: "javascript:alert(1)" }, "invalid"], [{ sources: ["nope"] }, "invalid"], [{ title: "x".repeat(161) }, "too_long"],
    [{ description: "x".repeat(4001) }, "too_long"], [{ language: "xx" }, "invalid"], [{ client_key: "1" }, "invalid"],
    [{ details: { starts_on: "2027-02-31" } }, "invalid"], [{ details: { starts_on: "2027-03-02", ends_on: "2027-03-01" } }, "invalid"],
    [{ details: { classification: "other" } }, "invalid"], [{ details: { diagnosis: "x" } }, "invalid"], [{ title: 5 }, "invalid"],
    [{ description: "ID 123-45-6789" }, "sensitive"], [{ description: "At 18.29512, -66.78123" }, "sensitive"],
    [{ description: "http://a.co http://b.co http://c.co http://d.co" }, "links"],
  ];
  for (const [change, code] of cases) expect([change, (await anon({ ...base(), ...change })).code]).toEqual([change, code]);
});

test("administrative fields cannot be supplied", async () => {
  for (const change of [{ status: "approved" }, { admin_notes: "x" }, { assigned_to: ADMIN }, { reference: "TP-1" }, { id: ADMIN }, { reviewed_at: "2026-01-01" }, { is_test: false }])
    expect((await anon({ ...base(), ...change })).code).toBe("invalid");
});

test("duplicates are refused, and a retry gets the same reference", async () => {
  await db.as("anon", async (q: any) => {
    const body = base();
    const first = await send(q, body);
    expect(await send(q, body)).toEqual(first);
    expect((await send(q, { ...body, client_key: crypto.randomUUID(), title: body.title.toUpperCase() + " " })).code).toBe("duplicate");
  });
});

test("the sixth submission within ten minutes is refused, per visitor", async () => {
  await db.as("anon", async (q: any) => {
    await q(`select set_config('request.headers', '{"cf-connecting-ip":"203.0.113.5"}', true)`);
    for (let i = 0; i < 5; i++) expect((await send(q, base())).ok).toBe(true);
    expect((await send(q, base())).code).toBe("rate_limited");
    await q(`select set_config('request.headers', '{"cf-connecting-ip":"203.0.113.6"}', true)`);
    expect((await send(q, base())).ok).toBe(true);
  });
});

test("protected topics are flagged for the reviewer", async () => {
  await db.as("anon", async (q: any) => {
    const sent = await send(q, { ...base(), description: "Please remove my DNA results and my passport." });
    await q("reset role");
    expect(rows(await q("select sensitivity_flags from public.submissions where reference = $1", [sent.reference]))[0].sensitivity_flags.sort()).toEqual(["dna", "identity_documents"]);
  });
});

const tables = ["submissions", "submission_history", "submission_attempts", "submission_categories", "intake_settings", "platform_admins", "community_permissions"];
test("visitors cannot read or change any table", async () => {
  for (const t of tables) for (const sql of [`select * from public.${t}`, `delete from public.${t}`])
    await expect(db.as("anon", (q: any) => q(sql))).rejects.toThrow(/permission denied/);
  for (const sql of ["update public.submissions set status = 'approved'", `insert into public.platform_admins (user_id) values ('${OTHER}')`, "update public.intake_settings set mode = 'closed'"])
    await expect(db.as("anon", (q: any) => q(sql))).rejects.toThrow(/permission denied/);
});

test("signed-in people who are not administrators, or lack a second factor, see and change nothing", async () => {
  for (const who of [{ userId: OTHER, claims: { aal: "aal2" } }, { userId: ADMIN, claims: { aal: "aal1" } }]) {
    expect(rows(await db.as(who, (q: any) => q("select id from public.submissions")))).toEqual([]);
    expect(rows(await db.as(who, (q: any) => q("update public.submissions set status = 'approved' returning id")))).toEqual([]);
    await expect(db.as(who, (q: any) => q(`insert into public.platform_admins (user_id) values ('${OTHER}')`))).rejects.toThrow(/permission denied/);
  }
});

test("an administrator reviews with a recorded history, but cannot delete or forge it", async () => {
  await db.as(admin, async (q: any) => {
    const done = rows(await q("update public.submissions set status = 'approved', admin_notes = 'ok' where id = $1 returning status, reviewed_at, resolved_at", [seeded.id]))[0];
    expect(done.status).toBe("approved");
    expect(done.reviewed_at && done.resolved_at).toBeTruthy();
    const log = rows(await q("select changed_by, from_status, to_status from public.submission_history where submission_id = $1 order by id", [seeded.id]));
    expect(log).toEqual([{ changed_by: null, from_status: null, to_status: "pending_review" }, { changed_by: ADMIN, from_status: "pending_review", to_status: "approved" }]);
  });
  await expect(db.as(admin, (q: any) => q("update public.submissions set status = 'rejected'"))).rejects.toThrow(/reason is required/);
  for (const sql of ["delete from public.submissions", "delete from public.submission_history", "update public.submissions set reference = 'x'", "update public.submissions set consent = true"])
    await expect(db.as(admin, (q: any) => q(sql))).rejects.toThrow(/permission denied/);
});

test("testing mode takes only entries marked [TEST]", async () => {
  await mode("testing");
  expect((await anon(base())).ok).toBe(true);
  expect((await anon({ ...base(), title: "Real one" })).code).toBe("closed");
  await mode("open");
});

test("the app's form matches the database for every category", async () => {
  const kotlin = readFileSync(join(import.meta.dir, "../../android-tainopedia/app/src/main/java/app/rork/d609zls1lwp1q8x7tivy3/data/Submissions.kt"), "utf8");
  const keys = new Map([...kotlin.matchAll(/^    ([A-Z_]+)\("([a-z_]+)", LText\([^\n]*FormSection\./gm)].map((m) => [m[1], m[2]]));
  const types = kotlin.slice(kotlin.indexOf("enum class SubmissionType"));
  const app = [...types.matchAll(/"([a-z]+)", LText\([^\n]*?setOf\(([A-Z_, ]+)\)/g)].map((m) => [m[1], m[2].split(", ").map((k) => keys.get(k)).sort()] as const);
  const rows = await db.admin<{ code: string; required: string[] }>("select code, required from public.submission_categories");
  expect(Object.fromEntries(app)).toEqual(Object.fromEntries(rows.map((r) => [r.code, [...r.required].sort()])));
});

test("visitors can ask whether collection is open, and nothing else about it", async () => {
  await db.as("anon", async (q) => expect((await q<{ m: string }>("select public.intake_mode() m"))[0].m).toMatch(/^(closed|testing|open)$/));
});
