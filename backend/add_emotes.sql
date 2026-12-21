-- Adds your three Blockbench emotes to the store.
-- The ids must match the ids in emotes/index.json in the mod.
-- The prices are placeholders, change them here or in the Table Editor.
insert into public.store_items (id, name, kind, description, price, currency, rarity, sort) values
  ('dab',          'Dab',          'emote', 'The classic.',                         75,  'purple_coins', 'common', 7),
  ('the_shuffle',  'The Shuffle',  'emote', 'Bounce your arms to the beat.',        100, 'purple_coins', 'common', 8),
  ('balloon_head', 'Balloon Head', 'emote', 'Your head inflates like a balloon.',   150, 'purple_coins', 'rare',   9)
on conflict (id) do nothing;
