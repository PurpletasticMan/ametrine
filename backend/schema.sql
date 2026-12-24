-- Ametrine store, run this once in the Supabase SQL editor.
-- Everyone can read the shop items and featured servers. Nothing else is
-- readable or writable from the game: no policies means no access.

create extension if not exists pgcrypto with schema extensions;

create table public.store_items (
  id          text primary key,
  name        text not null,
  kind        text not null check (kind in ('cosmetic', 'emote')),
  description text not null default '',
  price       integer not null check (price >= 0),
  currency    text not null check (currency in ('purple_coins', 'amethyst')),
  rarity      text not null default 'common' check (rarity in ('common', 'rare', 'epic', 'legendary')),
  sort        integer not null default 0,
  active      boolean not null default true,
  section     text not null default 'General',
  badge       text not null default ''
);

create table public.featured_servers (
  id          bigint generated always as identity primary key,
  name        text not null,
  address     text not null,
  description text not null default '',
  promoted    boolean not null default false,
  sort        integer not null default 0
);

create table public.players (
  uuid         uuid primary key,
  username     text not null,
  purple_coins integer not null default 0 check (purple_coins >= 0),
  amethyst     integer not null default 0 check (amethyst >= 0),
  created_at   timestamptz not null default now()
);

create table public.owned_items (
  uuid        uuid not null references public.players (uuid),
  item_id     text not null references public.store_items (id),
  acquired_at timestamptz not null default now(),
  primary key (uuid, item_id)
);

-- Codes are stored as a SHA-256 hash, so a leaked table doesn't leak the codes.
create table public.codes (
  code_hash  text primary key,
  currency   text not null check (currency in ('purple_coins', 'amethyst')),
  amount     integer not null check (amount > 0),
  max_uses   integer not null default 1 check (max_uses > 0),
  uses       integer not null default 0,
  expires_at timestamptz,
  active     boolean not null default true,
  note       text not null default '',
  created_at timestamptz not null default now()
);

create table public.redemptions (
  uuid        uuid not null references public.players (uuid),
  code_hash   text not null references public.codes (code_hash) on delete cascade,
  redeemed_at timestamptz not null default now(),
  primary key (uuid, code_hash)
);

alter table public.store_items      enable row level security;
alter table public.featured_servers enable row level security;
alter table public.players          enable row level security;
alter table public.owned_items      enable row level security;
alter table public.codes            enable row level security;
alter table public.redemptions      enable row level security;

create policy "anyone can read active store items"
  on public.store_items for select using (active);
create policy "anyone can read featured servers"
  on public.featured_servers for select using (true);

grant usage on schema public to anon, authenticated;
grant select on public.store_items to anon, authenticated;
grant select on public.featured_servers to anon, authenticated;

-- ---------------------------------------------------------------------
-- Code management. These only work from the SQL editor (your account),
-- the game and the public API are not allowed to call them.
-- ---------------------------------------------------------------------

-- add a code, or change an existing one (same code = overwrite)
create or replace function public.add_code(
  p_code     text,
  p_currency text,
  p_amount   integer,
  p_max_uses integer default 1,
  p_expires  timestamptz default null,
  p_note     text default ''
) returns void
language sql security definer set search_path = public, extensions as $$
  insert into public.codes (code_hash, currency, amount, max_uses, expires_at, note)
  values (encode(digest(upper(trim(p_code)), 'sha256'), 'hex'), p_currency, p_amount, p_max_uses, p_expires, p_note)
  on conflict (code_hash) do update
    set currency = excluded.currency,
        amount = excluded.amount,
        max_uses = excluded.max_uses,
        expires_at = excluded.expires_at,
        note = excluded.note,
        active = true;
$$;

-- delete a code
create or replace function public.remove_code(p_code text) returns void
language sql security definer set search_path = public, extensions as $$
  delete from public.codes
  where code_hash = encode(digest(upper(trim(p_code)), 'sha256'), 'hex');
$$;

revoke all on function public.add_code(text, text, integer, integer, timestamptz, text) from public, anon, authenticated;
revoke all on function public.remove_code(text) from public, anon, authenticated;

-- a few starter items, change or delete them in the Table Editor
insert into public.store_items (id, name, kind, description, price, currency, rarity, sort) values
  ('purple_halo',  'Purple Halo', 'cosmetic', 'A soft glowing ring above your head.',  100, 'purple_coins', 'common',    1),
  ('galaxy_cape',  'Galaxy Cape', 'cosmetic', 'A cape with a slow moving star field.', 300, 'purple_coins', 'rare',      2),
  ('star_wings',   'Star Wings',  'cosmetic', 'Crystal wings that sparkle.',            25, 'amethyst',     'epic',      3),
  ('thumbs_up',    'Thumbs Up',   'emote',    'A quick thumbs up.',                     50, 'purple_coins', 'common',    4),
  ('galaxy_spin',  'Galaxy Spin', 'emote',    'Spin with a trail of stars.',           150, 'purple_coins', 'rare',      5),
  ('star_pose',    'Star Pose',   'emote',    'Strike a pose in a burst of light.',     10, 'amethyst',     'legendary', 6);

-- Examples (run them one at a time in the SQL editor):
--   select add_code('GALAXY2026', 'purple_coins', 500, 100, null, 'launch giveaway');
--   select add_code('RARE-DROP', 'amethyst', 5, 1, now() + interval '7 days', 'stream giveaway');
--   select remove_code('GALAXY2026');
--   select note, currency, amount, uses, max_uses, expires_at, active from public.codes;
