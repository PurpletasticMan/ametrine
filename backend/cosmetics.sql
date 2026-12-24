-- Your capes and the Ametrine Hat as Wardrobe items. Run it after account.sql.
-- The prices and rarities are only a first guess, change them in the Table Editor any time.
-- Items marked unobtainable can't be bought, they can only come from a code (or you handing them out).
insert into public.store_items (id, name, kind, section, description, price, currency, rarity, badge, sort) values
  ('ametrine_cape',       'Ametrine Cape',        'cosmetic', 'Capes', 'The Ametrine shard on a deep purple cape.',        40,  'ametrine',     'legendary',    'NEW', 20),
  ('nebula_cape',         'Nebula Cape',          'cosmetic', 'Capes', 'A bright star in a purple nebula.',                20,  'ametrine',     'mystical',     'NEW', 21),
  ('demon_cape_blue',     'Demon Cape (Blue)',    'cosmetic', 'Capes', 'Glowing blue wings.',                              400, 'purple_coins', 'rare',         'NEW', 22),
  ('demon_cape_red',      'Demon Cape (Red)',     'cosmetic', 'Capes', 'Dark red wings.',                                  400, 'purple_coins', 'rare',         'NEW', 23),
  ('ripped_cape',         'Ripped Cape',          'cosmetic', 'Capes', 'Torn and well worn.',                              300, 'purple_coins', 'rare',         'NEW', 24),
  ('grass_block_cape',    'Grass Block Cape',     'cosmetic', 'Capes', 'A piece of the overworld.',                        100, 'purple_coins', 'common',       'NEW', 25),
  ('cow_cape',            'Cow Cape',             'cosmetic', 'Capes', 'Moo.',                                             100, 'purple_coins', 'common',       'NEW', 26),
  ('mooshroom_cape',      'Mooshroom Cape',       'cosmetic', 'Capes', 'A red mooshroom.',                                 150, 'purple_coins', 'uncommon',     'NEW', 27),
  ('peppermint_swirl_cape','Peppermint Swirl Cape','cosmetic','Capes', 'A swirl of peppermint.',                           250, 'purple_coins', 'uncommon',     'NEW', 28),
  ('red_present_cape',    'Red Present Cape',     'cosmetic', 'Capes', 'Wrapped up with a green ribbon.',                  250, 'purple_coins', 'uncommon',     'NEW', 29),
  ('bug_finder_cape',     'Bug Finder Cape',      'cosmetic', 'Capes', 'For people who find bugs in Ametrine.',            0,   'purple_coins', 'unobtainable', '',    30),
  ('cherry_blossom_cape', 'Cherry Blossom Cape',  'cosmetic', 'Capes', 'Obtainable on Minecraft 1.20. Play with Ametrine.', 0,  'purple_coins', 'unobtainable', '',    31),
  ('discord_aura',       'Discord Aura',         'cosmetic', 'Auras', 'Link your Discord account to get this aura.',      0,   'purple_coins', 'unobtainable', '',    50),
  ('ametrine_hat',        'Ametrine Hat',         'cosmetic', 'Hats',  'An Ametrine crystal on your head.',                30,  'ametrine',     'legendary',    'NEW', 40)
on conflict (id) do nothing;
