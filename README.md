# Ametrine

A client mod for streamers, content creators and just normal people!

Nothing shows on your screen until you switch it on, so it stays out of the way of your recordings.

## What it does

**Streamer Mode (K)**
Hides things you don't want on stream: private messages, IP addresses, and any words you list yourself. A small counter can show how many messages were hidden.

**Clip markers (J)**
Press a key while you stream or record and the time is saved to `ametrine/clip-markers.txt`. When you edit later you can jump straight to the good parts.

**Ametrine HUD (H)**
FPS, a recording timer and WASD/space keystrokes in a purple panel. Every part is off by default and switched on one by one in the settings.

**Emotes (R)**
Open the emote wheel, pick one and your character plays it. Edit the wheel to put your favourites in its eight slots. Move or jump to stop. Press F5 to see yourself from outside. Every emote has a preview that shows your own player. Included: Wave, Bounce, Thumbs Up, Galaxy Spin, Star Pose, Dab, The Shuffle and Balloon Head.

**Wardrobe**
A wardrobe screen with Outfits, Skins, Emotes and Cosmetics, items grouped into sections, search and sort, and your own player on the left that you can turn by dragging. Capes you own can be worn. Buy things with Purple Coins and Ametrine, or redeem a code. Find it in the new buttons on the title screen and the pause menu.

**Discord**
Link your Discord account in the settings and get the Discord Aura.

**Multiplayer tabs**
- Favourites: your normal server list.
- Featured: a list of servers picked by me. Select one and press Join, or add it to your Favourites.
- Hosted: placeholder for now.

## Coming later
- Cosmetics shown on your player
- Other players seeing your emotes
- Hosted worlds

## Settings
Click the gear button on the title screen or pause menu. Blocked words for Streamer Mode go in `config/ametrine.json`. All keys can be changed under Options > Controls.

**A LOT PLANNED FOR THIS MOD!**

## Building

You need Java 25.

    ./gradlew build

The jar ends up in `build/libs/`. GitHub Actions builds it on every push too, grab it from the Actions tab.

## Backend

The Wardrobe, codes and Discord linking run on Supabase, see `backend/README.md`.

## Releasing

Bump `mod_version` in `gradle.properties`, add notes to `CHANGELOG.md`, then push a tag:

    git tag v0.7.0
    git push origin v0.7.0

That makes a GitHub Release with the jar. For Modrinth and CurseForge, add the secrets `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN` and the variables `MODRINTH_ID` and `CURSEFORGE_ID` in the repo's Actions settings.

MIT license. Made by PurpletasticMan.
