# Minecraft server ("Dragonhearth") — handoff summary

One-stop summary for continuing this work in the server-rack project. Written Dec 13 2026. Details live in the older docs (build-notes.md, build-notes-dec-2.md, modpack-plan.md, research/*) — copy them too if you want the full history.

## People
- Owner/admin: BlueLaVaaa (the user). Players (whitelisted): his wife, Buckatier, EVAunit003, Nuka_4. Small private group, max ~6.

## What it is
- Modpack "Dragonhearth": Minecraft 1.21.1, NeoForge 21.1.266, ~130 mods (dragons via Book of Dragons + Fauna Engine, Create, MineColonies, Alex's Caves, Cataclysm, Iron's Spells, Terralith, Distant Horizons, Xaero maps, FTB Quests, Bliss shader default…).
- Distributed with **packwiz** from the public GitHub repo `ldshumway-beep/dragonhearth-pack` (branch main). Players use **Prism Launcher**; the instance self-updates on every launch from `https://raw.githubusercontent.com/ldshumway-beep/dragonhearth-pack/main/pack.toml`. New players import `Modpack for Prism.zip` (H:\Servers\Minecraft\Friends Modpack). raw.githubusercontent caches ~5 min after a push.
- Current pack version **0.1.58**. Custom mod **Dragonhearth Tweaks 1.11.0** (jar committed in the repo's mods/): creeper crater limit, Champions hostile-only, Door Knight sun burn, dragon grudge reset + /dragonforgive, Explorer's Map (off by default), Petrichor rain-sound and lightning-box fixes, in-game config screen + Steam Deck preset, 3x day length via NeoForge day speed, /kit starter kit, Jade trap-block disguise, clear name tags.

## Where things are (since Dec 13 move)
- Server: `H:\Servers\Minecraft\Dragonhearth` (world `world-2`), started with `Start Server.bat` / `Start Server (auto-update).bat` (runs packwiz update first; won't start if the update fails). Portable Java 21 in `…\Dragonhearth\java\jdk-21.0.13+9-jre`. JVM 4–8 GB.
- Desktop launcher: `C:\Users\BlueL\OneDrive\Desktop\Start Dragonhearth Server.bat`.
- Backups: Simple Backups → `D:\Backups\Minecraft\Dragonhearth`, every 2 h, keep 10 / 25 GB; Distant Horizons sqlite excluded.
- Discord bot: `H:\Servers\Minecraft\ServerBot` (not set up yet; see below).
- Network: public IP 69.39.38.2 (dynamic), router forwards TCP 25565 + UDP 24454 (voice chat). RCON 25575 enabled locally, NOT forwarded. LAN 192.168.50.129.
- Current host PC: Ryzen 7 7700X, 32 GB RAM, RX 9070, Windows 11; the owner also games on it.

## Discord bot (built, not yet live)
- Custom Java 21 bot, no libraries (own Discord gateway, JSON, RCON). Config `bot-config.json` (token pasted by the owner — never share), channel `server-control`, role `Server Starter`.
- Today: one control message per server with ✅ start / 🛑 stop (stop only when empty), auto-stop after 15 min empty, detects manual starts, `/modvote add|remove` Discord polls. Tested offline only.
- Agreed plan: **one game server at a time**; switch to Discord buttons; Minecraft **join-to-wake that holds players on "Logging in…"** until the server is up (bot becomes a permanent proxy on 25565, real server on a private port); add other games (Valheim, Satisfactory, Rust…) via Steam server query / console commands / game APIs, with SteamCMD update scripts.
- Research (Dec 13): no ready-made tool covers this combo (WindowsGSM dated, WGS too new, AMP sleep mode unreliable with Forge, lazymc lobby breaks with FTB). Decision: keep the custom bot.

## How the work is done (for Claude)
- Pack edits: clone the repo, edit, run `reindex.py REPO VERSION` (rebuilds index.toml/pack.toml hash), commit, push. `.gitattributes` `* -text` — never convert line endings. Commit messages end with the session attribution lines.
- Mod metadata from Modrinth API / CurseForge (`api.curse.tools`) via the cloud browser; workspace can't reach those hosts directly.
- Tweaks is built with plain `javac --release 21` against staged NeoForge/MC jars. **Rule: never load a client class on the dedicated server** (1.2.0 crashed it); check server classes with `javap` for `net/minecraft/client`.
- Server-only configs (not in the pack) are edited on the PC via the device bridge: bookofdragons strangerReaction 0.35, champions hasty 0.04, DH bandwidth 250, MineColonies colony protection off, FTB Essentials kit off, server.properties RCON on, Simple Backups path/excludes.
- Source code for Tweaks, the bot and the pack tools lived in a chat workspace; see "Source backup" below.

## Source backup
- **Private repo `ldshumway-beep/dragonhearth-dev`** (branch `main`, the first commit; see `git log`, Dec 13 2026). Second copy: `dragonhearth-dev-source.zip` sent in the old chat.
- Contents:
  - `tweaks/` — Dragonhearth Tweaks 1.11.0 source + `build.sh` (exact javac classpath; rebuilds the shipped jar byte-identical; fails if a server-side class references `net/minecraft/client`).
  - `server-bot/` — Discord bot source, `build.sh`/`build.cmd`, `scripts/` (Install/Remove autostart, Start with window — H: paths), `README.txt`, `bot-config.example.json`, `test/` (fake Minecraft + RCON server, test driver). Built jar = installed jar.
  - `pw-tools/` — `reindex.py`, `make_packwiz.py`, `quests/` (quest book generator; regenerates the shipped book with no diff).
  - `datapacks/` — unpacked sleep, rarer-dragons and Charta-recipes datapacks + `make-zips.sh`.
  - `server/` — start scripts, desktop launcher, `user_jvm_args.txt`, `server.properties.example`, copies of the server-only configs.
  - `prism/` — the Prism instance inside `Modpack for Prism.zip`.
  - `legacy-mrpack-kit/` — old PowerShell build kit incl. the CurseForge download helper.
  - `docs/` — these project docs.
- No secrets in the repo: `bot-config.json` and `server.properties` are gitignored; the RCON password was searched for and is absent. The Discord token has never been created/pasted yet.

## Not written down elsewhere (Dec 13 review)
- **Difficulty is Normal, not Easy.** `server.properties` has `difficulty=normal` and `world-2/level.dat` says Normal. A dedicated server re-applies the server.properties difficulty at every start, so an in-game `/difficulty easy` doesn't stick. To make it Easy: set `difficulty=easy` in server.properties (not done — owner's call).
- Other server.properties values not in the notes: `allow-flight=true` (needed for dragons), `spawn-protection=0`, `enforce-whitelist=true`, `max-players=6`, view 10 / simulation 8.
- Tweaks' `neoforge.mods.toml` description text is stale (still mentions FTB sidebar centering, omits newer features). Cosmetic.
- Older copies of the bot scripts in the old chat workspace had C: paths; the repo has the current H: versions.
- Player reports handled in chat, no change needed: friend's "channel missing" errors (Chalk/Mortaar/xercapaint) = server hadn't been restarted after an update; slow tree farm = spruce needs a clear 2×2 and neighbouring saplings blocked growth; dyed chalk = craft chalk with a dye (JEI shows it); Champions "no matching archetype" log warnings = harmless.
- Still pending from older notes: Xaero cave-mode change (awaiting yes); confirm Bliss Unstable download via codeload works for everyone.
- Pack repo `dragonhearth-pack` is fully pushed (HEAD 953758d = 0.1.58). Installed bot in `H:\Servers\Minecraft\ServerBot` matches the latest source (jar and scripts identical); its `bot-config.json` still has the token placeholder.

## Open items
- Set up the bot (owner: Discord app, token, invite, channel, role, Install autostart.cmd), then build buttons + join-to-wake.
- Many features untested in game (see build-notes-dec-2.md).
- Proposed, not approved: Naturalist, Simple Hats, Straw Statues; Immersive Aircraft; Armourer's Workshop (wait for rack).
- When moving to the rack: copy `H:\Servers\Minecraft` (server + bot), update absolute paths (start scripts, bot config, startup shortcut, desktop launcher, Simple Backups outputPath), router forwards to the new machine's IP, re-check RAM (8 GB for this server alone).
