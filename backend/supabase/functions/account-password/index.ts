// No remote imports: native fetch avoids dependency resolution at Edge startup.
const reply = (status: number, body: object) => new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json", "Cache-Control": "no-store" } });
Deno.serve(async (req: Request) => {
  if (req.method !== "POST") return reply(405, { error: "POST required" });
  const url = Deno.env.get("SUPABASE_URL")!;
  const key = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
  const token = (req.headers.get("Authorization") ?? "").replace(/^Bearer\s+/i, "").trim();
  if (!token) return reply(401, { error: "Sign in again" });
  async function api(path: string, method = "GET", body?: unknown, bearer = key): Promise<any> {
    const r = await fetch(url + path, { method, headers: { apikey: key, Authorization: `Bearer ${bearer}`, "Content-Type": "application/json" }, body: body === undefined ? undefined : JSON.stringify(body) });
    if (!r.ok) throw new Error("Request failed");
    return r.status === 204 ? null : await r.json();
  }
  try {
    let user: any;
    try { user = await api("/auth/v1/user", "GET", undefined, token); }
    catch (_) { return reply(401, { error: "Sign in again" }); }
    const profiles = await api(`/rest/v1/profiles?user_id=eq.${encodeURIComponent(user.id)}&select=role,status`);
    const profile = profiles[0];
    if (profile?.status !== "active") return reply(403, { error: "Account disabled" });
    const body = await req.json();
    const action = body.action ?? "create";
    if (action === "status") return reply(200, { required: user.app_metadata?.must_change_password === true });
    const password = String(body.password ?? "");
    if (password.length < 8 || password.length > 128) return reply(400, { error: "Password must contain 8 to 128 characters" });
    if (action === "change") {
      const current = String(body.current_password ?? "");
      if (!current || password === current) return reply(400, { error: "Choose a different password" });
      let verified: any;
      try { verified = await api("/auth/v1/token?grant_type=password", "POST", { email: user.email, password: current }); }
      catch (_) { return reply(400, { error: "Current temporary password is incorrect" }); }
      if (verified.user?.id !== user.id) return reply(403, { error: "Account mismatch" });
      await fetch(url + "/auth/v1/logout?scope=local", { method: "POST", headers: { apikey: key, Authorization: `Bearer ${verified.access_token}` } });
      await api(`/auth/v1/admin/users/${user.id}`, "PUT", { password, app_metadata: { ...user.app_metadata, must_change_password: false } });
      return reply(200, { required: false });
    }
    if (profile.role !== "superadmin" || user.app_metadata?.must_change_password === true) return reply(403, { error: "Superadmin access required" });
    if (action === "reset") {
      const targetId = String(body.user_id ?? "");
      if (!/^[0-9a-f-]{36}$/i.test(targetId)) return reply(400, { error: "Invalid user" });
      const targets = await api(`/rest/v1/profiles?user_id=eq.${targetId}&select=role`);
      if (!targets[0] || targets[0].role === "superadmin" || targetId === user.id) return reply(403, { error: "Cannot reset this account" });
      const existing = await api(`/auth/v1/admin/users/${targetId}`);
      await api(`/auth/v1/admin/users/${targetId}`, "PUT", { password, app_metadata: { ...existing.app_metadata, must_change_password: true } });
      return reply(200, { ok: true });
    }
    if (action !== "create") return reply(400, { error: "Unknown action" });
    const email = String(body.email ?? "").trim().toLowerCase();
    if (!email.includes("@")) return reply(400, { error: "Valid email required" });
    const created = await api("/auth/v1/admin/users", "POST", { email, password, email_confirm: true, app_metadata: { must_change_password: true }, user_metadata: { display_name: String(body.display_name ?? "").trim() } });
    try {
      await api(`/rest/v1/profiles?user_id=eq.${created.id}`, "PATCH", { role: body.role === "admin" ? "admin" : "user" });
    } catch (_) {
      await api(`/auth/v1/admin/users/${created.id}`, "DELETE");
      return reply(500, { error: "Profile setup failed" });
    }
    return reply(200, { user_id: created.id });
  } catch (_) { return reply(400, { error: "Account request failed; check connection, email and password requirements" }); }
});
