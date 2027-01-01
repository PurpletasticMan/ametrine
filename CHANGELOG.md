# Changelog

## 0.7.4
- Fixed the crash when joining a world (and the stuck mouse): the unbound Reset timer key used a key number the new 26.4 input system doesn't accept.
- Drag in the Wardrobe to turn your player.
- Capes show on your player in the Wardrobe, and you can wear the ones you own (Wear / Take off).

## 0.7.3
- Backend: the one-time login id is now checked inside the database, so the account function needs no direct table access. If the database ever refuses something, the reason is shown instead of "Try again". Run backend/account.sql again and redeploy the account function.
- The player preview no longer depends on methods that 26.4 made private, so it builds again.

## 0.7.2
- Settings > Check connection walks through every step the Wardrobe needs and shows the first one that fails.

## 0.7.1
- The Wardrobe always says why it can't sign in, instead of only showing "--".
- Emote wheel on R: eight slots, "Edit wheel" changes them, "All emotes" opens the full list.
- Your player in the Wardrobe sits in the middle of its box.
- Items without a picture show the Ametrine shard.
- The icon and the shard are back to their gold and purple colours.
- Backend: codes that only give items that don't exist are no longer used up. The SQL and both functions were tested against a real database.

## 0.7.0
- The mod is now called Ametrine, the Store is now the Wardrobe.
- New Wardrobe layout: player preview, card grid with six rarities, search, sort, section list with icons.
- Purple Coins and Ametrine are real: buying and codes run on the account service, checked through the Minecraft login.
- Codes can give currency, cosmetics and emotes.
- Previews use their own copy of your player, an emote shown in a menu no longer plays on your character, and the title screen shows your skin too.
- Link your Discord account in the settings for the Discord Aura.
- Capes and the Ametrine Hat added to the Wardrobe.

## 0.6.0
- New Store layout: your player on the left, tabs and a card grid on the right, items grouped in sections, scrolling.
- Item pictures: drop a 32x32 png in assets/ametrine/textures/store/<id>.png, emotes get a tiny animated figure.
- Multiplayer: first tab is now Favourites, Featured looks like the normal server list and has Join / Add to Favourites.

## 0.5.0
- Emotes now play on your character in the world (R, pick one, F5 to see yourself, move to stop).
- The emote preview shows your own player model when you are in a world.
- Featured servers come from the featured_servers table in Supabase and can be joined from the tab.

## 0.4.1
- Emotes can be added straight from Blockbench exports, listed in emotes/index.json with their own speed and loop setting.
- New emotes: Dab, The Shuffle, Balloon Head.

## 0.4.0
- Store is connected to the Supabase project.
- Emote menu on R and an animated emote preview (also from the Store).

## 0.3.0
- The Store is the main screen: Cosmetics, Emotes and Redeem Code tabs, balances at the top, items with rarity and prices.
- Store items come from a Supabase table (see backend/), with a preview list until it is connected.
- The whole HUD, including the Ametrine label, is hidden until it is switched on in settings.

## 0.2.0
- Everything is off by default, turn things on in the new Ametrine settings screen.
- New Shop and Configuration buttons on the title screen and pause menu.
- Multiplayer screen tabs: Servers, Featured (list comes from featured.json) and Hosted (placeholder).
- New icon.

## 0.1.0
- First release of Ametrine by PurpletasticMan.
- Purple HUD: FPS, recording timer, WASD + space keystrokes, toasts.
- Streamer Mode: hides private messages, IP addresses and your own blocked words from chat.
- Clip markers: press a key while streaming or recording and get timestamps saved to `ametrine/clip-markers.txt`.
