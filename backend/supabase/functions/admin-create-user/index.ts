// Legacy create-user endpoint delegates to the v1.7.1 server-side authorization flow.
Deno.serve(async (req: Request) => {
  if (req.method !== "POST") return new Response("POST required", { status: 405 });
  const body = await req.json().catch(() => ({}));
  return fetch(`${Deno.env.get("SUPABASE_URL")}/functions/v1/account-password`, {
    method: "POST",
    headers: { "Authorization": req.headers.get("Authorization") ?? "", "Content-Type": "application/json" },
    body: JSON.stringify({ ...body, action: "create" })
  });
});
