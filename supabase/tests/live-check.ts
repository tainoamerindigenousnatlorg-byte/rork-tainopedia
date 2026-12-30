// Checks the live database as an anonymous visitor, with fictional [TEST] entries. Run: rork env run -- bun supabase/tests/live-check.ts
const url = process.env.EXPO_PUBLIC_SUPABASE_URL!, apikey = process.env.EXPO_PUBLIC_SUPABASE_ANON_KEY!;
const call = async (path: string, init: RequestInit = {}) => {
  const r = await fetch(`${url}${path}`, { ...init, headers: { apikey, "Content-Type": "application/json", ...(init.headers ?? {}) } });
  return `${r.status} ${(await r.text()).slice(0, 160)}`;
};
const send = (body: object, headers = {}) => call("/rest/v1/rpc/submit_contribution", { method: "POST", body: JSON.stringify({ payload: body }), headers });
const base = () => ({ category: "general", client_key: crypto.randomUUID(), language: "en", consent: true, title: "[TEST] Fictional entry " + crypto.randomUUID().slice(0, 8), description: "Made-up text for testing." });
const one = base();
console.log("valid      ", await send(one, { "x-forwarded-for": "198.51.100.1" }));
console.log("retry      ", await send(one, { "x-forwarded-for": "198.51.100.2" }));
console.log("duplicate  ", await send({ ...one, client_key: crypto.randomUUID() }));
console.log("valid es   ", await send({ ...base(), language: "es", category: "healthcare", name: "[TEST] Clínica ficticia", title: undefined, country: "País ficticio", sources: ["https://example.org"], details: { classification: "tribal", eligibility: "public", services: "Consultas" } }));
console.log("bad email  ", await send({ ...base(), email: "x" }));
console.log("set status ", await send({ ...base(), status: "approved" }));
console.log("not a test ", await send({ ...base(), title: "Unmarked" }));
for (const t of ["submissions", "submission_history", "intake_settings", "platform_admins", "submission_attempts"]) console.log("read", t, await call(`/rest/v1/${t}?select=*`));
console.log("mode       ", await call("/rest/v1/rpc/intake_mode", { method: "POST", body: "{}" }));
console.log("sign up    ", await call("/auth/v1/signup", { method: "POST", body: JSON.stringify({ email: "test@example.org", password: crypto.randomUUID() }) }));
console.log("missing    ", await send({ ...base(), description: undefined }));
console.log("no consent ", await send({ ...base(), consent: false }));
console.log("SSN        ", await send({ ...base(), description: "123-45-6789" }));
console.log("history    ", await call("/rest/v1/community_permissions?select=*"));
console.log("change     ", await call("/rest/v1/submissions?status=eq.pending_review", { method: "PATCH", body: '{"status":"approved"}' }));
console.log("delete     ", await call("/rest/v1/submissions?status=eq.pending_review", { method: "DELETE" }));
