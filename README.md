# Galaxy Client

A purple client mod for Minecraft (Fabric) made for streamers and content creators. By PurpletasticMan.

## What it does

- Nothing is shown on screen until you turn it on in the Configuration screen, including the Galaxy label.
- **Galaxy HUD** (H): FPS, a recording timer and WASD/space keystrokes in a purple panel. H switches them all on or off.
- **Streamer Mode** (K): hides private messages, IP addresses and any words you list in the config, so they never show up on stream.
- **Emotes** (R): opens the emote menu. Click an emote to play it on your character (F5 to see yourself, move to stop), or Preview to watch it first.
- **Clip markers** (J): saves a timestamp to `galaxyclient/clip-markers.txt` so you can find the good parts when editing.
- **Reset timer**: no default key, set one in Controls when you want the timer to start from zero.

Keys can be changed in Options > Controls > Key Binds.

## Store

The Store (button on the title screen and pause menu) has Cosmetics, Emotes and Redeem Code tabs.
Items are read from Supabase, see `backend/README.md` for the setup. Until `Backend.java` is filled in it shows a small preview list.

## Store items

Items live in the `store_items` table in Supabase (`section` groups them under a heading, `badge` shows a small tag like NEW).
Run `backend/store_sections.sql` once to add those two columns.
A card picture is optional: put a 32x32 png at `src/main/resources/assets/galaxyclient/textures/store/<item id>.png`.

## Menus

- The title screen and pause menu get a Store button and a Configuration button next to the other small icons.
- The multiplayer screen has three tabs: Servers (the normal list), Featured and Hosted.
- **Featured** reads the `featured_servers` table in Supabase, so only the project owner can change it. Click a server to join, or use Copy IP. Add servers in Supabase: Table Editor > `featured_servers` > Insert row (name, address, description, promoted, sort). Lower `sort` shows first, `promoted` adds the [Promoted] tag.
- **Hosted** is a placeholder until there is a relay for worlds hosted from players' PCs.

## Config

`config/galaxyclient.json` shows up after the first launch. Put words in `blockedWords` and any chat message containing one is hidden while Streamer Mode is on.

## Building

You need Java 25.

    ./gradlew build

The jar ends up in `build/libs/`. GitHub Actions builds it on every push too, grab it from the Actions tab.

## Releasing

Bump `mod_version` in `gradle.properties`, add notes to `CHANGELOG.md`, then push a tag:

    git tag v0.1.0
    git push origin v0.1.0

That makes a GitHub Release with the jar. For Modrinth and CurseForge, add the secrets `MODRINTH_TOKEN` and `CURSEFORGE_TOKEN` and the variables `MODRINTH_ID` and `CURSEFORGE_ID` in the repo's Actions settings.

MIT license.
