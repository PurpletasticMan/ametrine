# Ametrine backend (Supabase)

One time setup, in this order:

1. **schema.sql** in the SQL editor (the tables).
2. **account.sql** in the SQL editor (accounts, buying, codes, the new currency name).
3. **cosmetics.sql** in the SQL editor (your capes and the hat, optional).
4. **The account function**: Edge Functions > Deploy a new function > Via Editor. Name it `account`,
   paste `functions/account/index.ts`, switch **Verify JWT off** for it (the login is checked through
   Mojang instead), and deploy.
5. **Discord linking** (optional): deploy `functions/discord-link/index.ts` as a second function called
   `discord-link`, also with **Verify JWT off**. Then Edge Functions > Secrets > add `LINK_SECRET` with a long
   random string only you know.
6. Put the project URL and the publishable key (`sb_publishable_...`) in `Backend.java`.
   Never put a secret key there, or anywhere in this repo.

## Items
Table Editor > `store_items`. Columns that matter:
- `kind`: cosmetic, emote, outfit or skin (decides which section of the Wardrobe it is in)
- `section`: the heading it sits under
- `rarity`: common, uncommon, rare, legendary, mystical, unobtainable (unobtainable can't be bought)
- `currency`: purple_coins or ametrine, `price` 0 shows FREE
- `badge`: small tag on the card, for example NEW
- `sort`: lower shows first

## Codes
A code can give Purple Coins, Ametrine, items, or any mix. Add, change and remove them in the SQL editor
(the examples are at the bottom of account.sql). Codes are saved hashed, so keep your own list.

## Featured servers
Table Editor > `featured_servers`. `promoted` adds the Promoted tag, lower `sort` shows first.

## Discord link with BotGhost
The player presses **Link Discord** in the Ametrine settings and gets a 6 digit code. They type `/link <code>`
in your Discord server. Your bot then calls the `discord-link` function:

- Make a custom command `link` with one required text option for the code.
- Add an HTTP request action (BotGhost may call it "API request"):
  - method POST, URL `https://<your project>.supabase.co/functions/v1/discord-link`
  - header `x-link-secret` = the same string you saved as `LINK_SECRET`
    (if the action can't send headers, add `?secret=<that string>` to the URL instead)
  - header `Content-Type` = `application/json`
  - body `{"code": "<the code option>", "discord_id": "<the user's id>", "discord_name": "<the user's name>"}`
    using BotGhost's variable picker for the three values
- Reply to the user in Discord, for example "Check Minecraft!".

The code is tied to the Minecraft account that asked for it, so nobody can link to someone else's account.
Linking gives the item `discord_aura` (run cosmetics.sql so it exists) and unlinking takes it away again.
