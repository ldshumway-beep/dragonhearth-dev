# Dragonhearth build notes (current: 0.1.33, Dec 7 2026)

Note: folder paths in this doc are from before the Dec 13 move; see build-notes-dec-2.md for the current locations.

Pack name: Dragonhearth. MC 1.21.1, NeoForge 21.1.266, Java 21 (portable Temurin on the server).

## Distribution (since Dec 3): packwiz + Prism Launcher auto-update
- **Pack source:** public GitHub repo **ldshumway-beep/dragonhearth-pack** (branch `main`).
  - Players download from `https://raw.githubusercontent.com/ldshumway-beep/dragonhearth-pack/main/pack.toml`.
  - The repo has `pack.toml`, `index.toml` (sha256 of every file), `mods/*.pw.toml`, `shaderpacks/*.pw.toml`, `resourcepacks/*.pw.toml`, `config/…`, `defaultconfigs/…`, and one real jar (`mods/dragonhearth_tweaks-1.3.0.jar`, served straight from the repo).
  - Every metafile is URL-based with a sha1 hash:
    - Modrinth CDN for Modrinth mods
    - GitHub releases for Petrichor and Cascades: Source
    - `mediafilez.forgecdn.net/files/{id/1000}/{id%1000}/{file}` for CurseForge mods
    - `codeload.github.com/X0nk/Bliss-Shader/zip/<commit>` for the Bliss Unstable shader (see Shaders)
  - CurseForge file IDs and sha1 hashes can be looked up through the cloud browser at `https://api.curse.tools/v1/cf/mods/<modId>/files?gameVersion=1.21.1&modLoaderType=6` (or `/v1/cf/mods/search?gameId=432&classId=6&slug=<slug>` to find a mod ID, and `/v1/cf/mods/<modId>/files/<fileId>` for one file). Modrinth: `https://api.modrinth.com/v2/project/<slug-or-id>/version?loaders=["neoforge"]&game_versions=["1.21.1"]` through the cloud browser. The workspace itself can't reach CurseForge, Modrinth, GitHub archive downloads or any Maven or Gradle host (403 from the proxy); plain `git clone` of public GitHub repos does work.
  - `side = "client"` for mods whose Modrinth server side is "unsupported".
  - `.gitattributes` is `* -text`, so files are stored byte-for-byte and the index hashes stay valid. Don't let git convert line endings.
  - Workspace tools:
    - `/mnt/user-data/outputs/pw-tools/make_packwiz.py` did the initial conversion.
    - `/mnt/user-data/outputs/pw-tools/reindex.py REPO VERSION` rebuilds index.toml, sets the pack.toml hash and version, and marks any files in its PRESERVE set (now includes `config/iris.properties`).
  - **Workflow:** edit files in the clone at `/home/claude/dragonhearth-pack`, run reindex, commit and push. Claude has push access through the Claude GitHub App.
  - raw.githubusercontent.com caches for about 5 minutes after a push. Tell the user to wait 5 minutes before restarting.
  - **preserve = true** = installed once, never overwritten if the file already exists. Used for `config/iris.properties` (default shader for new installs only).
  - Client configs shipped without preserve are reset to the pack's copy on every launch: currently `config/petrichor-client.toml`.
- **Clients:** Prism Launcher with `Downloads\Dragonhearth\Prism\Dragonhearth.zip`.
  - The instance has MC 1.21.1 + NeoForge 21.1.266 and 10 GB of memory.
  - `PreLaunchCommand="\"$INST_JAVA\" -jar packwiz-installer-bootstrap.jar <pack.toml URL>"`. The escaped quotes are needed because QSettings strips plain ones. The bootstrap jar is in `.minecraft`.
  - A failed update aborts the launch.
  - The zip also has `.minecraft/options.txt` with only a `resourcePacks` line, so new installs start with the map packs on.
  - Connected to the session: the instance's `.minecraft\config` and `.minecraft\shaderpacks`, Prism's `libraries` folder, the server folder, Downloads and both desktops.
  - **Computer use** works on the game window: grant `c:\users\bluel\appdata\roaming\prismlauncher\java\java-runtime-delta\bin\javaw.exe` (shows as "Javaw") plus "File Explorer" (click tier) to refocus. In-game menu coordinates at the 1456x819 frame: pause → Options (576,448) → Video Settings (502,366) → Shader Packs (130,462); shader list Apply (726,742), Done (1022,742).
- **Server:** `MinecraftServers\Dragonhearth\Start Server.bat`.
  - It runs `packwiz-installer-bootstrap.jar -g -s server <url>` before launching. If the update fails, it does **not** start the server.
  - **Desktop launcher:** the user's real desktop is `C:\Users\BlueL\OneDrive\Desktop`, not `C:\Users\BlueL\Desktop`. The launcher there is `Start Dragonhearth Server.bat`. Don't make shortcuts with pylnk3.
  - The old `START MC SERVER.lnk` on that desktop belongs to an unrelated Forge 1.20.1 server.
  - **World:** `level-name=world-2` (since Dec 4). `server.properties` uses CRLF line endings.
  - Reachability check: `https://api.mcsrvstat.us/3/69.39.38.2` through the cloud browser.

## Custom mod: Dragonhearth Tweaks (since 0.1.23; 1.3.0 since 0.1.33)
- `mods/dragonhearth_tweaks-1.3.0.jar`, mod id `dragonhearth_tweaks`. Source is in `/mnt/user-data/outputs/dragonhearth-tweaks/` (`src/`, `res/META-INF/neoforge.mods.toml`, MANIFEST.MF). Server-side settings are in `config/dragonhearth_tweaks-common.toml` (shipped by the pack, so edit it in the repo and keep every section in it).
- **Creeper craters:** `ExplosionEvent.Detonate`; for a `Creeper` source, drops affected blocks farther than `blockRadius` (2.0) from `explosion.center()`. Damage and knockback unchanged. Spherical cut-off → rounded bowls a bit smoother than vanilla (offered: ragged edge). Config `[creeper] enabled`, `blockRadius`.
- **Champions hostile-only (1.1.0):** Champions-Unofficial 21.1.1.7 lets any `Mob` become a champion. `ChampionsCompat` cancels `ChampionEvents.SPAWN` (`EventResult.interruptFalse()`) unless the mob is `Enemy` or category `MONSTER`. Only class-loaded when Champions is present (optional dependency). "No matching archetype" warnings still print. Config `[champions] hostileOnly = true`.
- **FTB sidebar centering (1.2.0, client only; removed in 1.6.1):** FTB Library only offers corners. `FtbSidebarCentering` (on `ScreenEvent.Render.Pre`) shifted the `SidebarGroupGuiButton` to the horizontal center.
- **Client detection (1.2.1 fix):** 1.2.0 crashed the dedicated server because `Class.forName("net.minecraft.client.Minecraft")` makes RuntimeDistCleaner throw. 1.2.1 reads `FMLEnvironment.dist` reflectively. **Rule: never load or probe a client class on the server. Check every server-side class with `javap -c` for `net/minecraft/client` before shipping.**
- **Sun burn (1.3.0):** Born in Chaos's Door Knight (`DoorKnightEntity extends Monster`, though tagged `minecraft:undead`) never burned. `SunBurn` listens to `EntityTickEvent.Post` and, for listed entity types, copies vanilla `Mob#isSunBurnTick` (day, light > 0.5 random check, not wet or in powder snow, sky visible at eye level); a helmet blocks it; otherwise `igniteForSeconds(8)`. Types are matched by `EntityType.getKey` string, cached per type. Config `[sunBurn] enabled = true`, `mobs = ["born_in_chaos_v1:door_knight", "born_in_chaos_v1:door_knight_not_despawn"]`.
- **How it's built:** plain `javac --release 21` against staged jars (no Gradle/Maven):
  - Client build classpath: Prism `libraries/net/neoforged/neoforge/21.1.266/neoforge-21.1.266-client.jar`, server folder `…/neoforge-21.1.266-universal.jar`, Prism `libraries/net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar` (Mojmap names), `bus-8.0.5.jar`, `fancymodloader/loader-4.0.45.jar`, `mods/champions-neoforge-21.1.1.7.jar`, `mods/architectury-13.0.12-neoforge.jar`.
  - Also compile the server-side classes against the server jars (`neoforge-21.1.266-server.jar`, `server-1.21.1-20240808.144430-srg.jar`) as a check.
  - Not staged: slf4j, `Dist`, DataFixerUpper (`com.mojang.serialization`), so avoid `BuiltInRegistries…getOptional` and loggers; use `System.err`.
  - Package with `jar --create`.
- Compiling isn't proof it loads. Not yet confirmed in game: creeper craters, Champions filter, Door Knight burning.

## Shaders
- **Default: Bliss Unstable, commit 96306a9** (`shaderpacks/bliss-unstable-96306a9.pw.toml`, file `Bliss_Unstable_96306a9_(Chocapic13_Shaders_edit).zip`, url `https://codeload.github.com/X0nk/Bliss-Shader/zip/96306a98d918ca991be8e1fef2713c8c8379e7ea`, sha1 `74b68192b7214c6bcb84dc95fe4f5312e5df8069`). The GitHub zip has a top-level folder; Iris handles that (Bliss's README says so). The hash was taken from a copy the user downloaded through the Claude browser pane to Downloads, because the workspace can't fetch GitHub archives.
- **Why:** with Bliss 2.1.2 + Distant Horizons 3.3.3, far LOD terrain showed through nearby blocks underwater as dark "pillars" that moved like distant scenery. Turning DH rendering off removed them. Not fixed by: DH Transparency (it's "API LOCK" — the shader controls it), Fade Nearby DH LODs, Bliss overdraw distance, Bliss SSR/LOD SSR/LOD AO, water specular reflections, Snell's Window. Complementary had no pillars, but the user wants Bliss. Bliss Unstable (many DH/water fixes since 2.1.2, including AMD LOD fixes; the user has an RX 9070) fixed it at the same spot.
- **License:** Bliss's LICENSE is now "© 2020 Chocapic13. All rights reserved." (since Jan 2026). Don't host copies or patched versions in our repo; link to the author's downloads only.
- `config/iris.properties` (preserve) selects Bliss Unstable for new installs only. Existing players pick it once in Shader Packs (message sent to the user to forward).
- Bliss 2.1.2 (Modrinth) and the other shaders stay in the pack.
- The user's own Bliss 2.1.2 settings were changed while testing: water specular reflections, water SSR and Snell's Window off.
- Earlier "frozen image" reports were this same DH issue.

## Quest book (FTB Quests, since 0.1.13)
- Generated, not hand-edited. Tools in `/mnt/user-data/outputs/pw-tools/quests/`: `content.py`, `descs2.py` (player-voice descriptions), `build.py <repo>` (FTB 2101 format v13), `snbt.py`, `validate.py`, `extract.py`, `advs.py`.
- **All quest text goes in a single file, `lang/en_us.snbt`.** FTB Quests 2101.1.39 shows "Unnamed" with the split ATM10 layout.
- **Description style:** casual player voice; `&6` items, `&c` bosses, `&a` places, `&d` dimensions; jokes fine; no lore; no formulaic "Bring X" tips (the user said terse tips "sound AI").
- No reusable quest book exists for our mods (ATM10 is All Rights Reserved; Open Quests bans AI content).
- Tasks are mostly advancement tasks. Rewards modest. 11 chapters, 228 quests.
- **To check:** Brewin' and Chewin' item IDs were checked against GitHub source, not the 4.5.0 jar.

## World, weather and server rules
- **FTB Essentials 2101.1.10:** `/back` cooldown 2700 s (45 min) via `defaultconfigs/ftbessentials-server.snbt`; other commands default.
- **Sleep datapack** `config/paxi/datapacks/dragonhearth-sleep.zip`: the first sleeper always gets a 90 s night; night time = 90 s × (players − sleepers) / (players − 1), overworld non-spectators; everyone asleep = vanilla instant skip. It speeds up time, it doesn't skip. Since 0.1.28 sleepers see an action-bar "☾ Morning in N seconds" countdown. Confirmed loaded on the server (`playersSleepingPercentage` = 100).
- **Dragons v3** (0.1.22): period 6000 ticks, roostless_cap 3, density_cap 1, per_extra_player 0; Sparse Structures roost factor 4. (Raised again in 0.1.43.)
- **Champions:** server config at defaults (spawnChance 0.1; tier 5 can drop netherite scrap and diamonds). Hostile-only via Dragonhearth Tweaks.
- **Weather:** Petrichor is the only weather mod. Rainbows off (0.1.29). Drip volume 0.35 (0.1.31). Other Petrichor settings at defaults. **Snow! Real Magic! 12.2.8 + Kiwi 15.8.9** (0.1.30), defaults (snow accumulation off).
  - The user dislikes seasons mods (unloaded chunks stay frozen and have to thaw when visited) → no Serene Seasons. Weather2/tornadoes rejected (replaces Petrichor, destroys builds, disconnect bug). Hoarfrost removed earlier for lag.
- **Xaero cave mode:** proposed minimap cave zoom 3 + world-map cave mode only in the Nether. **Awaiting the user's go-ahead; not changed yet.**
- **Corpse** at defaults (empty corpses despawn after 600 ticks, full never; anyone can open).
- **Claims:** none wanted.
- Difficulty Easy (set by the user, Dec 5).
- Server JVM `-Xms4G -Xmx8G`, G1. Server PC: Ryzen 7 7700X, 32 GB RAM, AMD RX 9070.

## Version history
- **0.1.1–0.1.22:** Iron's Lib; removed Chunky (crashed with DH); all files client-required; removed AmbientSounds/CreativeCore; first packwiz release (removed Hoarfrost; FallingTree, BetterF3, Champions-Unofficial, Simple Backups); Xaero's maps; Combat Roll keybind hint off; Exposure; Arcade Dreams; Charta, Just Poker, Little Dice; FTB Quests/Library/Teams, Polymorph, Crash Assistant, Comforts, Brewin' and Chewin'; quest book and fixes; Combat Roll HUD offset x 145; quest rewrite; FTB Essentials; sleep datapack; Dragons v3.
- **0.1.23**: Dragonhearth Tweaks 1.0.0 (creeper craters).
- **0.1.24**: Enough Folders 1.1.0 (client; CurseForge 1531784/9429496).
- **0.1.25**: Tweaks 1.1.0 (Champions hostile-only).
- **0.1.26**: Tweaks 1.2.0 (FTB bar centered) — **crashed the dedicated server**.
- **0.1.27**: Tweaks 1.2.1 (crash fix).
- **0.1.28**: sleep countdown on the action bar.
- **0.1.29**: Petrichor rainbows off (`config/petrichor-client.toml` now shipped).
- **0.1.30**: Snow! Real Magic! 12.2.8 + Kiwi 15.8.9 (Modrinth).
- **0.1.31**: Petrichor dripVolume 1.0 → 0.35.
- **0.1.32**: Bliss Unstable 96306a9 added and made the default for new installs.
- **0.1.33**: Tweaks 1.3.0 (Door Knight burns in daylight).

## Known issues and answers given
- **Boat passenger slowly turning:** vanilla bug MC-237679. Re-mount the boat.
- **Distant Horizons data on Xaero's maps:** not possible.
- **JEI bookmark groups:** Enough Folders added.
- **Iron by biome:** Terralith uses vanilla iron everywhere. Best iron is high in mountains (y 80–384, richest near y 232); 10 Terralith biomes lack the upper layer. Otherwise y ≈ 16, plus tuff iron veins at y -8 to -60.
- **Server log review (Dec 5):** no crashes; lag spikes only on fresh chunk generation; Polymorph's JEI transfer mixin fails (harmless); internet scanner turned away by the whitelist.

## Hosting
- LAN `192.168.50.129` (DHCP; reserve it). Public IP `69.39.38.2`; router forwards TCP 25565 and UDP 24454. Whitelist on, max 6 players.

## Open items (as of Dec 7)
- Xaero cave mode change: waiting for the user's yes.
- Loot rebalance (boss-gated top gear), Champions spawn rates, tall grass in some biomes, balance pass (Iron's Spells, Waystones XP, structure spacing, Music and Melody).
- Proposed, not approved: remove Repurposed Structures; add Undead Unleashed, Creeper Overhaul, Sophisticated Storage, Mc2Discord, Collapsible Groups; optionally Paragliders.
