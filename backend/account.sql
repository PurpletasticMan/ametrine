-- Ametrine accounts, buying and codes. Run this once in the Supabase SQL editor
-- (it is safe to run again). Run schema.sql first if you haven't.

create extension if not exists pgcrypto with schema extensions;

-- ---------------------------------------------------------------------
-- 1. second currency is called Ametrine now, more kinds, new rarities
-- ---------------------------------------------------------------------
do $$
declare c record;
begin
  for c in
    select conrelid::regclass::text as tbl, conname
    from pg_constraint
    where contype = 'c'
      and conrelid in ('public.store_items'::regclass, 'public.codes'::regclass)
      and (pg_get_constraintdef(oid) ilike '%currency%'
        or pg_get_constraintdef(oid) ilike '%rarity%'
        or pg_get_constraintdef(oid) ilike '%kind%'
        or (conrelid = 'public.codes'::regclass and pg_get_constraintdef(oid) ilike '%amount%'))
  loop
    execute format('alter table %s drop constraint %I', c.tbl, c.conname);
  end loop;
end $$;

update public.store_items set currency = 'ametrine' where currency = 'amethyst';
update public.codes       set currency = 'ametrine' where currency = 'amethyst';
update public.store_items set rarity   = 'mystical' where rarity = 'epic';

alter table public.store_items add constraint store_items_currency_check check (currency in ('purple_coins', 'ametrine'));
alter table public.store_items add constraint store_items_kind_check     check (kind in ('cosmetic', 'emote', 'outfit', 'skin'));
alter table public.store_items add constraint store_items_rarity_check   check (rarity in ('common', 'uncommon', 'rare', 'legendary', 'mystical', 'unobtainable'));

do $$
begin
  if exists (select 1 from information_schema.columns
             where table_schema = 'public' and table_name = 'players' and column_name = 'amethyst') then
    alter table public.players rename column amethyst to ametrine;
  end if;
end $$;

-- a code can give currency, items (cosmetics / emotes), or both
alter table public.codes alter column currency drop not null;
alter table public.codes add column if not exists item_ids text[] not null default '{}';
alter table public.codes add constraint codes_currency_check check (currency is null or currency in ('purple_coins', 'ametrine'));
alter table public.codes add constraint codes_amount_check   check (amount >= 0);
alter table public.codes add constraint codes_gives_something check (amount > 0 or cardinality(item_ids) > 0);

-- every login check uses a fresh id, this remembers the used ones so nobody can replay them
create table if not exists public.auth_nonces (
  nonce      text primary key,
  created_at timestamptz not null default now()
);
alter table public.auth_nonces enable row level security;

-- Discord: a short code the player gets in the game, typed into the Discord bot
create table if not exists public.discord_links (
  uuid         uuid primary key references public.players (uuid) on delete cascade,
  discord_id   text not null unique,
  discord_name text not null,
  linked_at    timestamptz not null default now()
);
create table if not exists public.link_codes (
  code       text primary key,
  uuid       uuid not null references public.players (uuid) on delete cascade,
  expires_at timestamptz not null
);
alter table public.discord_links enable row level security;
alter table public.link_codes    enable row level security;

-- ---------------------------------------------------------------------
-- 2. what the game can do, only the edge function may call these
-- ---------------------------------------------------------------------
create or replace function public.ametrine_account(p_uuid uuid, p_name text)
returns jsonb language plpgsql security definer set search_path = public, extensions as $$
declare
  pl public.players;
  items jsonb;
begin
  insert into public.players (uuid, username) values (p_uuid, p_name)
    on conflict (uuid) do update set username = excluded.username
    returning * into pl;
  select coalesce(jsonb_agg(item_id), '[]'::jsonb) into items from public.owned_items where uuid = p_uuid;
  return jsonb_build_object('purple_coins', pl.purple_coins, 'ametrine', pl.ametrine, 'owned', items,
    'discord', (select discord_name from public.discord_links where uuid = p_uuid));
end $$;

create or replace function public.ametrine_redeem(p_uuid uuid, p_name text, p_code text)
returns jsonb language plpgsql security definer set search_path = public, extensions as $$
declare
  h text;
  c public.codes;
  given text[] := '{}';
  names text;
begin
  perform public.ametrine_account(p_uuid, p_name);
  h := encode(digest(upper(trim(p_code)), 'sha256'), 'hex');

  select * into c from public.codes where code_hash = h for update;
  if not found or not c.active then
    return jsonb_build_object('ok', false, 'error', 'That code isn''t valid.');
  end if;
  if c.expires_at is not null and c.expires_at < now() then
    return jsonb_build_object('ok', false, 'error', 'That code has expired.');
  end if;
  if c.uses >= c.max_uses then
    return jsonb_build_object('ok', false, 'error', 'That code has been used up.');
  end if;
  if exists (select 1 from public.redemptions where uuid = p_uuid and code_hash = h) then
    return jsonb_build_object('ok', false, 'error', 'You already used that code.');
  end if;

  insert into public.redemptions (uuid, code_hash) values (p_uuid, h);
  update public.codes set uses = uses + 1 where code_hash = h;

  if c.amount > 0 and c.currency = 'purple_coins' then
    update public.players set purple_coins = purple_coins + c.amount where uuid = p_uuid;
    given := given || (c.amount || ' Purple Coins');
  elsif c.amount > 0 and c.currency = 'ametrine' then
    update public.players set ametrine = ametrine + c.amount where uuid = p_uuid;
    given := given || (c.amount || ' Ametrine');
  end if;

  insert into public.owned_items (uuid, item_id)
    select p_uuid, i.id from public.store_items i where i.id = any (c.item_ids)
    on conflict do nothing;
  select string_agg(name, ', ' order by name) into names from public.store_items where id = any (c.item_ids);
  if names is not null then
    given := given || names;
  end if;

  return jsonb_build_object('ok', true, 'message', 'You got ' || array_to_string(given, ', ') || '!');
end $$;

create or replace function public.ametrine_buy(p_uuid uuid, p_name text, p_item text)
returns jsonb language plpgsql security definer set search_path = public, extensions as $$
declare
  it public.store_items;
  pl public.players;
begin
  perform public.ametrine_account(p_uuid, p_name);

  select * into it from public.store_items where id = p_item and active;
  if not found then
    return jsonb_build_object('ok', false, 'error', 'That isn''t for sale.');
  end if;
  if it.rarity = 'unobtainable' then
    return jsonb_build_object('ok', false, 'error', 'That one can''t be bought.');
  end if;
  if exists (select 1 from public.owned_items where uuid = p_uuid and item_id = p_item) then
    return jsonb_build_object('ok', false, 'error', 'You already own that.');
  end if;

  select * into pl from public.players where uuid = p_uuid for update;
  if it.currency = 'purple_coins' then
    if pl.purple_coins < it.price then
      return jsonb_build_object('ok', false, 'error', 'Not enough Purple Coins.');
    end if;
    update public.players set purple_coins = purple_coins - it.price where uuid = p_uuid;
  else
    if pl.ametrine < it.price then
      return jsonb_build_object('ok', false, 'error', 'Not enough Ametrine.');
    end if;
    update public.players set ametrine = ametrine - it.price where uuid = p_uuid;
  end if;

  insert into public.owned_items (uuid, item_id) values (p_uuid, p_item);
  return jsonb_build_object('ok', true, 'message', 'You got ' || it.name || '!');
end $$;

-- starts a Discord link: the game shows this code, the player types /link <code> in Discord
create or replace function public.ametrine_link_start(p_uuid uuid, p_name text)
returns jsonb language plpgsql security definer set search_path = public, extensions as $$
declare
  c text;
  tries int := 0;
begin
  perform public.ametrine_account(p_uuid, p_name);
  if exists (select 1 from public.discord_links where uuid = p_uuid) then
    return jsonb_build_object('ok', false, 'error', 'Your Discord is already linked.');
  end if;
  delete from public.link_codes where uuid = p_uuid or expires_at < now();
  loop
    c := lpad(floor(random() * 1000000)::int::text, 6, '0');
    begin
      insert into public.link_codes (code, uuid, expires_at) values (c, p_uuid, now() + interval '5 minutes');
      exit;
    exception when unique_violation then
      tries := tries + 1;
      if tries > 10 then
        raise;
      end if;
    end;
  end loop;
  return jsonb_build_object('ok', true, 'code', c, 'seconds', 300);
end $$;

-- called by the Discord bot (through the discord-link function) when someone types /link <code>
create or replace function public.ametrine_link_finish(p_code text, p_discord_id text, p_discord_name text)
returns jsonb language plpgsql security definer set search_path = public, extensions as $$
declare
  l public.link_codes;
begin
  select * into l from public.link_codes where code = trim(p_code) and expires_at > now() for update;
  if not found then
    return jsonb_build_object('ok', false, 'error', 'That code is wrong or has run out. Press Link Discord in the game for a new one.');
  end if;
  if exists (select 1 from public.discord_links where discord_id = p_discord_id and uuid <> l.uuid) then
    return jsonb_build_object('ok', false, 'error', 'That Discord account is already linked to another Minecraft account.');
  end if;

  insert into public.discord_links (uuid, discord_id, discord_name)
    values (l.uuid, p_discord_id, left(p_discord_name, 40))
    on conflict (uuid) do update
      set discord_id = excluded.discord_id, discord_name = excluded.discord_name, linked_at = now();
  delete from public.link_codes where code = l.code;

  -- the reward
  insert into public.owned_items (uuid, item_id)
    select l.uuid, i.id from public.store_items i where i.id = 'discord_aura'
    on conflict do nothing;

  return jsonb_build_object('ok', true, 'message', 'Linked! Your Discord Aura is waiting in the Wardrobe.');
end $$;

create or replace function public.ametrine_unlink(p_uuid uuid, p_name text)
returns jsonb language plpgsql security definer set search_path = public, extensions as $$
begin
  perform public.ametrine_account(p_uuid, p_name);
  delete from public.discord_links where uuid = p_uuid;
  delete from public.owned_items where uuid = p_uuid and item_id = 'discord_aura';
  return jsonb_build_object('ok', true, 'message', 'Discord unlinked.');
end $$;

revoke all on function public.ametrine_account(uuid, text) from public, anon, authenticated;
revoke all on function public.ametrine_redeem(uuid, text, text) from public, anon, authenticated;
revoke all on function public.ametrine_buy(uuid, text, text) from public, anon, authenticated;
revoke all on function public.ametrine_link_start(uuid, text) from public, anon, authenticated;
revoke all on function public.ametrine_link_finish(text, text, text) from public, anon, authenticated;
revoke all on function public.ametrine_unlink(uuid, text) from public, anon, authenticated;
grant execute on function public.ametrine_link_start(uuid, text) to service_role;
grant execute on function public.ametrine_link_finish(text, text, text) to service_role;
grant execute on function public.ametrine_unlink(uuid, text) to service_role;
grant execute on function public.ametrine_account(uuid, text) to service_role;
grant execute on function public.ametrine_redeem(uuid, text, text) to service_role;
grant execute on function public.ametrine_buy(uuid, text, text) to service_role;

-- ---------------------------------------------------------------------
-- 3. managing codes (run these yourself in the SQL editor, the game can't)
-- ---------------------------------------------------------------------
drop function if exists public.add_code(text, text, integer, integer, timestamptz, text);

create or replace function public.add_code(
  p_code     text,
  p_currency text default null,
  p_amount   integer default 0,
  p_max_uses integer default 1,
  p_expires  timestamptz default null,
  p_note     text default '',
  p_items    text[] default '{}'
) returns void
language sql security definer set search_path = public, extensions as $$
  insert into public.codes (code_hash, currency, amount, max_uses, expires_at, note, item_ids)
  values (encode(digest(upper(trim(p_code)), 'sha256'), 'hex'), nullif(p_currency, ''), p_amount,
          p_max_uses, p_expires, p_note, coalesce(p_items, '{}'))
  on conflict (code_hash) do update
    set currency = excluded.currency,
        amount = excluded.amount,
        max_uses = excluded.max_uses,
        expires_at = excluded.expires_at,
        note = excluded.note,
        item_ids = excluded.item_ids,
        active = true;
$$;

revoke all on function public.add_code(text, text, integer, integer, timestamptz, text, text[]) from public, anon, authenticated;

-- Examples, run one at a time:
--   coins:            select add_code('LAUNCH', 'purple_coins', 500, 100, null, 'launch giveaway');
--   ametrine:         select add_code('SHARDS', 'ametrine', 5, 1, now() + interval '7 days', 'stream giveaway');
--   an emote:         select add_code('DAB-DAY', p_items => array['dab'], p_max_uses => 50, p_note => 'dab giveaway');
--   a cape and coins: select add_code('WELCOME', 'purple_coins', 200, 1000, null, 'welcome', array['cow_cape']);
--   remove a code:    select remove_code('LAUNCH');
--   see your codes:   select note, currency, amount, item_ids, uses, max_uses, expires_at, active from public.codes;
