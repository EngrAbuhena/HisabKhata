import { createClient } from "https://esm.sh/@supabase/supabase-js@2";

Deno.serve(async (req: Request) => {
  if (req.method !== "POST") {
    return new Response(JSON.stringify({ error: "Method not allowed" }), { status: 405 });
  }

  const authHeader = req.headers.get("Authorization") ?? "";
  const token = authHeader.replace(/^Bearer\s+/i, "").trim();
  if (!token) {
    return new Response(JSON.stringify({ error: "Missing authorization" }), { status: 401 });
  }

  const url = Deno.env.get("SUPABASE_URL")!;
  const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!;
  const adminClient = createClient(url, serviceKey, { auth: { persistSession: false } });

  const { data: callerData, error: callerErr } = await adminClient.auth.getUser(token);
  if (callerErr || !callerData.user) {
    return new Response(JSON.stringify({ error: "Invalid token" }), { status: 401 });
  }

  const { data: callerProfile } = await adminClient
    .from("profiles")
    .select("role, status")
    .eq("user_id", callerData.user.id)
    .single();

  if (!callerProfile || callerProfile.status !== "active" || !["superadmin", "admin"].includes(callerProfile.role)) {
    return new Response(JSON.stringify({ error: "Forbidden" }), { status: 403 });
  }

  const body = await req.json().catch(() => ({}));
  const email = String(body.email ?? "").trim().toLowerCase();
  const password = String(body.password ?? "");
  const displayName = String(body.display_name ?? "").trim();
  const requestedRole = String(body.role ?? "user").trim().toLowerCase();

  if (!email.includes("@") || password.length < 6) {
    return new Response(JSON.stringify({ error: "Valid email and password (min 6 chars) required" }), { status: 400 });
  }

  const finalRole = callerProfile.role === "superadmin" && requestedRole === "admin" ? "admin" : "user";

  const { data: created, error: createErr } = await adminClient.auth.admin.createUser({
    email,
    password,
    email_confirm: true,
    user_metadata: displayName ? { display_name: displayName } : undefined,
  });

  if (createErr || !created.user) {
    return new Response(JSON.stringify({ error: createErr?.message ?? "Failed to create user" }), { status: 400 });
  }

  await adminClient
    .from("profiles")
    .update({
      role: finalRole,
      status: "active",
      display_name: displayName || null,
    })
    .eq("user_id", created.user.id);

  return new Response(
    JSON.stringify({ user_id: created.user.id, email, role: finalRole }),
    { status: 200, headers: { "Content-Type": "application/json" } }
  );
});
