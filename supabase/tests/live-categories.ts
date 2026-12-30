// Sends one fictional [TEST] entry per category to the live database, five every ten minutes to stay inside the spam limit.
// Needs testing mode. Run: rork env run -- bun supabase/tests/live-categories.ts
const url = process.env.EXPO_PUBLIC_SUPABASE_URL!, apikey = process.env.EXPO_PUBLIC_SUPABASE_ANON_KEY!;
const text = (what: string) => ({ description: `Made-up ${what} text for testing only.` });
const entries: Record<string, object> = {
  listing: { name: "[TEST] Listing", ...text("listing"), details: { listing_category: "TRIBAL_COMMUNITY" } },
  organization: { name: "[TEST] Organization", country: "Testland", ...text("organization") },
  site: { name: "[TEST] Site", country: "Testland", ...text("site") },
  event: { title: "[TEST] Event", country: "Testland", ...text("event"), details: { starts_on: "2027-03-01", ends_on: "2027-03-02" } },
  healthcare: { name: "[TEST] Clinic", country: "Testland", sources: ["https://example.org"], details: { classification: "tribal", eligibility: "public", services: "Made-up services" } },
  practitioner: { name: "[TEST] Practitioner", ...text("practitioner") },
  elder: { name: "[TEST] Elder", ...text("elder"), details: { relationship: "Made-up connection" } },
  education: { name: "[TEST] School", ...text("school"), details: { program: "Made-up program" } },
  publication: { title: "[TEST] Book", ...text("book"), details: { published: "Made-up press, 2020" } },
  language: { title: "[TEST] Resource", ...text("language") },
  correction: { title: "[TEST] Correction", ...text("correction") },
  removal: { title: "[TEST] Removal", ...text("removal"), details: { relationship: "Made-up connection" } },
  inaccurate: { title: "[TEST] Inaccurate", ...text("report") },
  inappropriate: { title: "[TEST] Inappropriate", ...text("concern") },
  general: { title: "[TEST] General", ...text("question") },
};
let sent = 0;
for (const [category, entry] of Object.entries(entries)) {
  if (sent && sent % 5 === 0) await new Promise((done) => setTimeout(done, 620_000));
  const payload = { category, client_key: crypto.randomUUID(), language: sent % 2 ? "es" : "en", consent: true, ...entry };
  const r = await fetch(`${url}/rest/v1/rpc/submit_contribution`, { method: "POST", headers: { apikey, "Content-Type": "application/json" }, body: JSON.stringify({ payload }) });
  console.log(category, r.status, await r.text());
  sent++;
}
