# Galaxy Client

A purple client mod for Minecraft (Fabric) made for streamers and content creators. By PurpletasticMan.

## What it does

- **Galaxy HUD** (H): FPS, a recording timer and WASD/space keystrokes in a purple panel.
- **Streamer Mode** (K): hides private messages, IP addresses and any words you list in the config, so they never show up on stream.
- **Clip markers** (J): saves a timestamp to `galaxyclient/clip-markers.txt` so you can find the good parts when editing.
- **Reset timer**: no default key, set one in Controls when you want the timer to start from zero.

Keys can be changed in Options > Controls > Key Binds.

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
