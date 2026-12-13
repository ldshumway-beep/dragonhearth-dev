# Dragonhearth build notes, part 2 (0.1.34 – 0.1.58, Dec 8–13 2026)

Continues `build-notes.md` (which stops at 0.1.33). Current pack: **0.1.58**, Dragonhearth Tweaks **1.11.0**.

## Folder locations (moved Dec 13 2026, overrides older paths in build-notes.md)
- Server: `H:\Servers\Minecraft\Dragonhearth` (world `world-2`; old `world` deleted). Java: `H:\Servers\Minecraft\Dragonhearth\java\jdk-21.0.13+9-jre`.
- Discord bot: `H:\Servers\Minecraft\ServerBot`. Prism installer zip: `H:\Servers\Minecraft\Friends Modpack\Modpack for Prism.zip`.
- Backups: `D:\Backups\Minecraft\Dragonhearth\world-2` (Simple Backups `outputPath = "D:/Backups/Minecraft/Dragonhearth"`; Distant Horizons sqlite excluded from backups, ~9.5 GB → ~1.3 GB each).
- Desktop launcher `C:\Users\BlueL\OneDrive\Desktop\Start Dragonhearth Server.bat` → `cd /d H:\Servers\Minecraft\Dragonhearth` + `call "Start Server.bat"`.
- `C:\Users\BlueL\MinecraftServers` no longer exists. Session folder access granted to `H:\Servers` and `D:\Backups`.
- `C:\Users\BlueL\OneDrive\Desktop\Minecraft Server` is an unrelated old Forge 1.20 server.

## Version history
- 0.1.34–0.1.36: (see git log) misc.
- 0.1.37–0.1.39: Tweaks 1.4.x: Night Fury grudge reset on player death for wild dragons; `/dragonforgive [players]` (op).
- 0.1.40–0.1.42: Explorer's Map (treasure-map biome layer for unexplored chunks on Xaero minimap/world map). Experimental, **off by default**, toggle in the in-game config.
- 0.1.43: dragon spawns: tiny dragons (terrible terror) weight x3; spawn caps raised.
- 0.1.44: Tweaks 1.5.3 Petrichor rain-sound catch-up.
- 0.1.45: day-length datapack (superseded by 0.1.52).
- 0.1.46: Tweaks 1.6.0 in-game config screen + Steam Deck performance preset.
- 0.1.47: Tide (fishing).
- 0.1.48: Joy of Painting.
- 0.1.49: Tweaks 1.6.1 removes FTB sidebar centering (broke dragging icons); Friends&Foes 5.0.7, Chalk 2.0.4, Chalk: Chars.
- 0.1.50: Tweaks 1.7.0 Jade disguises trap blocks (Born in Chaos infected diamond ore, TF fake diamond/gold, vanilla infested stone) outside creative.
- 0.1.51: datapack `dragonhearth-charta-recipes.zip` restores Charta's missing recipes (card table, game chair, bar stool, bar shelf, iron lead).
- 0.1.52: Tweaks 1.8.0 day length via NeoForge `Level#setDayTimePerTick` (config `[dayLength] multiplier = 3.0` → 60-min days); sleep datapack no longer rewinds the clock (advance uses `tot - 333`).
- 0.1.53: Tweaks 1.9.0 `/kit` starter kit (stone sword, leather armor, 16 bread, 8 cooked beef), 20 min real-time cooldown, `/kit reset` (op). FTB Essentials' own kit command disabled in server `config/ftbessentials.snbt`.
- 0.1.54: Tweaks 1.10.0 clear, full-bright name tags (no dark box) for Bliss.
- 0.1.55–0.1.56: `servers.dat` preloaded (preserve) with Dragonhearth 69.39.38.2.
- 0.1.57: Tweaks 1.11.0 hides Petrichor's lightning sky box when Iris shaders are on (drew as a glowing cube).
- 0.1.58: Too Fast (server only) — no "moved too quickly" rubber-banding on fast dragons.

## Server-only changes (not in the pack)
- `bookofdragons-common.toml` strangerReaction 0.35; `champions-server.toml` hasty speedBonus 0.04; `DistantHorizons.toml` playerBandwidthLimit 250.
- `minecolonies-server.toml` `enablecolonyprotection = false` (no colony claims).
- `server.properties`: `enable-rcon=true`, rcon password (also in the bot config), `broadcast-rcon-to-ops=false`. RCON port 25575 is **not** forwarded on the router.
- `simplebackups-common.toml`: DH sqlite files in `ignored_files`; output on D: (see above).

## Discord server bot (Dec 13)
- Folder `H:\Servers\Minecraft\ServerBot` (source in workspace `/mnt/user-data/outputs/server-bot/src/bot/`). Plain Java 21, no libraries: own JSON, RCON and gateway client (java.net.http WebSocket). Runs on the server's portable Temurin JRE (`javaw`), autostart via a Startup-folder shortcut (`Install autostart.cmd`; re-run it after any move), single-instance lock `bot.lock`, log `bot.log`, state `bot-state.json`.
- `bot-config.json`: token (user pastes it), `controlChannel` "server-control", `starterRole` "Server Starter", `modVote` (24 h, needs role), `servers[]` (id, name, directory, startCommand, gamePort, rconPort/password, stopCommands, idleMinutes 15, startTimeoutMinutes 15, note). More games = more entries.
- Behaviour: one control message per server; ✅ starts (runs `cmd /c call "Start Server (auto-update).bat"` with stdin from NUL so the `pause` lines don't hang; console → `console-<id>.log`), 🛑 stops only when 0 players. Status by game-port check + RCON `list`; auto-stop after 15 min empty; detects manual starts. `/modvote add|remove mod:… [link] [why]` posts a native Discord poll.
- Intents GUILDS + GUILD_MESSAGE_REACTIONS (no privileged intents). Bot perms: View Channels, Send Messages, Manage Messages, Read Message History, Add Reactions, Send Polls; scopes bot + applications.commands.
- Tested offline against a fake RCON/game server (start → online → stop cycle). **Not yet tested against Discord.**
- PC must be on and signed in (screen saver is fine). Suggested Windows auto sign-in after updates.
