// Called by the Discord bot when someone types /link <code>, deployed as "discord-link".
// Only the bot can call it: it has to send the shared secret (LINK_SECRET) with the request.

import { createClient } from "npm:@supabase/supabase-js@2";

const db = createClient(
  Deno.env.get("SUPABASE_URL")!,
  Deno.env.get("SB_SECRET_KEY") ?? Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!,
  { auth: { persistSession: false } },
);

const reply = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });

Deno.serve(async (req) => {
  if (req.method !== "POST") return reply({ ok: false, error: "POST only." }, 405);

  // the header is better, the query string is there in case the bot can't send headers
  const secret = Deno.env.get("LINK_SECRET");
  const sent = req.headers.get("x-link-secret") ?? new URL(req.url).searchParams.get("secret");
  if (!secret || sent !== secret) return reply({ ok: false, error: "Not allowed." }, 401);

  let body: Record<string, unknown>;
  try {
    body = await req.json();
  } catch {
    return reply({ ok: false, error: "Bad request." }, 400);
  }

  const code = String(body.code ?? "").trim();
  const discordId = String(body.discord_id ?? "").trim();
  const discordName = String(body.discord_name ?? "").trim().slice(0, 40);
  if (!/^\d{6}$/.test(code) || !/^\d{5,25}$/.test(discordId) || !discordName) {
    return reply({ ok: false, error: "Send the 6 digit code from the game." }, 400);
  }

  const { data, error } = await db.rpc("ametrine_link_finish", {
    p_code: code,
    p_discord_id: discordId,
    p_discord_name: discordName,
  });
  if (error) return reply({ ok: false, error: "Something went wrong, try again." }, 500);
  return reply(data);
});
