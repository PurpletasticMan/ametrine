// Ametrine account service, deployed as the edge function "account".
// Every request proves which Minecraft account is asking by asking Mojang's session
// server, then calls the database functions from account.sql.

import { createClient } from "npm:@supabase/supabase-js@2";

const db = createClient(
  Deno.env.get("SUPABASE_URL")!,
  Deno.env.get("SB_SECRET_KEY") ?? Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!,
  { auth: { persistSession: false } },
);

const reply = (body: unknown, status = 200) =>
  new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });

const dashed = (id: string) => id.replace(/^(.{8})(.{4})(.{4})(.{4})(.{12})$/, "$1-$2-$3-$4-$5");

Deno.serve(async (req) => {
  if (req.method !== "POST") return reply({ ok: false, error: "POST only." }, 405);

  let body: Record<string, unknown>;
  try {
    body = await req.json();
  } catch {
    return reply({ ok: false, error: "Bad request." }, 400);
  }

  const action = String(body.action ?? "");
  const username = String(body.username ?? "");
  const serverId = String(body.serverId ?? "");
  if (!/^[0-9a-f]{32}$/.test(serverId) || !/^[A-Za-z0-9_]{1,16}$/.test(username)) {
    return reply({ ok: false, error: "Bad request." }, 400);
  }

  // the first 12 characters are the time the game made the id
  const madeAt = parseInt(serverId.slice(0, 12), 16);
  if (Math.abs(Date.now() - madeAt) > 120_000) {
    return reply({ ok: false, error: "Your clock looks wrong, check the date and time." }, 400);
  }

  // an id only works once
  const used = await db.from("auth_nonces").insert({ nonce: serverId });
  if (used.error) return reply({ ok: false, error: "Try again." }, 409);
  await db.from("auth_nonces").delete().lt("created_at", new Date(Date.now() - 600_000).toISOString());

  const check = await fetch(
    `https://sessionserver.mojang.com/session/minecraft/hasJoined?username=${encodeURIComponent(username)}&serverId=${serverId}`,
  );
  if (check.status !== 200) {
    return reply({ ok: false, error: "Minecraft couldn't confirm your login. Restart the game and try again." }, 401);
  }
  const profile = await check.json();
  const uuid = dashed(String(profile.id));
  const name = String(profile.name);

  let result: Record<string, unknown> = { ok: true };

  if (action === "redeem") {
    const code = String(body.code ?? "").slice(0, 64);
    const { data, error } = await db.rpc("ametrine_redeem", { p_uuid: uuid, p_name: name, p_code: code });
    if (error) return reply({ ok: false, error: "Something went wrong redeeming that." }, 500);
    result = data;
  } else if (action === "buy") {
    const item = String(body.item ?? "").slice(0, 64);
    const { data, error } = await db.rpc("ametrine_buy", { p_uuid: uuid, p_name: name, p_item: item });
    if (error) return reply({ ok: false, error: "Something went wrong with that purchase." }, 500);
    result = data;
  } else if (action === "link_start") {
    const { data, error } = await db.rpc("ametrine_link_start", { p_uuid: uuid, p_name: name });
    if (error) return reply({ ok: false, error: "Couldn't start the Discord link." }, 500);
    result = data;
  } else if (action === "unlink") {
    const { data, error } = await db.rpc("ametrine_unlink", { p_uuid: uuid, p_name: name });
    if (error) return reply({ ok: false, error: "Couldn't unlink Discord." }, 500);
    result = data;
  } else if (action !== "account") {
    return reply({ ok: false, error: "Unknown request." }, 400);
  }

  const account = await db.rpc("ametrine_account", { p_uuid: uuid, p_name: name });
  if (account.error) return reply({ ok: false, error: "Couldn't load your account." }, 500);

  return reply({ ...result, account: account.data });
});
