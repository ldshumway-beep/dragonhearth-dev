# Modpack technical handbook (NeoForge 1.21.1)

*Research notes, December 3 2026. Practical reference for building, configuring, running and debugging the pack. Sources are at the bottom.*

## 1. The .mrpack format (Modrinth)
- A ZIP file containing `modrinth.index.json`. The index fields are:
  - `formatVersion` (1)
  - `game` ("minecraft")
  - `versionId`
  - `name`
  - `summary` (optional)
  - `files`
  - `dependencies`
- Each entry in `files` has:
  - `path`, relative to the instance; no `..` and no absolute paths
  - `hashes`, with both **sha1 and sha512** required
  - `env`
  - `downloads`, as HTTPS URLs
  - `fileSize`
- `env` has a `client` and a `server` key, each set to `required`, `optional` or `unsupported`. An `unsupported` file must not be installed on that side.
  - ⚠ The Modrinth App uses `env.client` to decide what goes on the client. Our 0.1.2 bug: lithostitched is marked client "unsupported" on Modrinth but is still required by Terralith, so it got skipped.
- Modrinth uploads only accept download URLs from `cdn.modrinth.com`, `github.com`, `raw.githubusercontent.com` and `gitlab.com`.
- `dependencies` keys: `minecraft`, `forge`, `neoforge`, `fabric-loader`, `quilt-loader`.
- Override folders:
  - `overrides/` is copied into the instance first.
  - `server-overrides/` or `client-overrides/` is then layered on top for that side.
  - This is how a pack ships configs, datapacks and options.
- Servers can install a .mrpack with **mrpack-install** or **packwiz-installer**.

## 2. Managing the pack as source: packwiz
- packwiz stores each mod as a small TOML metadata file instead of a jar. The whole pack can then live in Git, and changes show up as readable diffs.
- Main commands:
  - `packwiz init`
  - `packwiz modrinth add <slug>`
  - `packwiz refresh`, after hand-editing configs or scripts
  - `packwiz modrinth export`, which builds a .mrpack
  - `packwiz serve`, which serves the pack locally for testing
- It also supports CurseForge sources and CF exports.
- Servers can auto-update from a hosted `pack.toml` with packwiz-installer.
- **Compared with our kit:** our PowerShell build does much of the same job: pinned version IDs, hashing, and .mrpack export. Switching to packwiz would give us Git history and automatic side detection. It wouldn't solve the CurseForge-only mods (MineColonies and Twilight Forest), which still need our helper script. *(We did switch to packwiz on Dec 3.)*

## 3. Where configs live (NeoForge)
| Type | Loaded on | Location | Synced to clients? |
|---|---|---|---|
| STARTUP | both | `config/` | no; read at registration |
| CLIENT | client only | `config/` | no |
| COMMON | both | `config/` (`-common` suffix) | no |
| SERVER | server | `<world>/serverconfig/` (`-server` suffix) | **yes** |

- SERVER configs live **inside each world**. A new world gets fresh defaults unless the pack ships `defaultconfigs/`, which NeoForge copies into new worlds' `serverconfig` folders.
- Server configs can only be edited from the in-game config screen in single-player. On a dedicated server, edit the file instead.
- Helper mods exist for packs:
  - **Config Manager** ships defaults in `config/modpack_defaults` without overwriting players' own tweaks.
  - **Unified Server Config Path** moves serverconfig to one global folder.
- **Rule for Dragonhearth:** put every balance change for server-type configs in `defaultconfigs/` *and* in the live world's `serverconfig`. Client-feel defaults (DH quality, sound volumes) go in `overrides/config`.

## 4. Changing game data without code
- **Datapacks** can override any JSON a mod ships: recipes, loot tables, tags, worldgen, and data-driven settings like Book of Dragons' `spawn_settings.json`.
  - A datapack file at the same path wins over the mod's file.
  - We load ours globally with **Paxi** from `config/paxi/datapacks/`.
- **Global Loot Modifiers (GLM)** add to a loot table instead of replacing it.
  - Full loot-table replacements conflict ("last one wins").
  - GLMs stack like tags, so several mods and packs can modify the same table.
  - The modifier list must live at `data/neoforge/loot_modifiers/global_loot_modifiers.json`.
  - The `neoforge:loot_table_id` condition targets a single table.
  - The built-in `neoforge:add_table` rolls an extra table into the results.
  - Keep `"replace": false` unless you really want to wipe other modifiers.
- **KubeJS** (current NeoForge 1.21.1 build: 2101.7.x) handles anything JSON can't do easily:
  - removing or adding recipes and recipe types from mods like Create
  - tags
  - loot
  - world events
- Visual helpers for KubeJS:
  - **KubeJS Recipe Editor** builds recipes in-game from JEI and exports scripts.
  - **KubeJS Studio** generates recipe, tag and loot scripts, including Create 6 recipe types.
- **For Dragonhearth:**
  - Use datapacks and GLMs first.
  - Add KubeJS only once we need recipe gating, such as making top-tier Create parts or spellbooks need boss drops.

## 5. Performance
- Build and test the **optimization baseline before content**. Our NeoForge baseline:
  - Sodium (NeoForge build) and Iris
  - Lithium and FerriteCore
  - ModernFix
  - ImmediatelyFast
  - Entity Culling and More Culling
  - Spark, for profiling
- Server: keep view and simulation distances conservative. One host suggests 8/6. We use 10/8.
- **Memory:** about 8–10 GB for heavy packs on the client. Size the server to mod weight and player count. More heap is not automatically better.
- **Garbage collector (Java 21):**
  - **G1GC with Aikar-style flags** is still the safe default for most servers.
  - The flags are tuned for Minecraft's pattern of many short-lived objects.
  - Aikar's flags date from the Java 8 era, and parts of them are now built into the JVM or obsolete.
  - **Generational ZGC** (stable since Java 21) mainly helps large heaps of 12–16+ GB.
  - ZGC can cost client FPS, so don't use it on clients.
  - Never set two collectors: G1 flags plus ZGC crashes at startup ("Multiple garbage collectors selected").
- **For Dragonhearth:**
  - The server runs 8 GB with G1, which is fine for 5 players.
  - If the server ever goes above about 12 GB, try generational ZGC: `-XX:+UseZGC -XX:+ZGenerational`, without the G1 flags.

## 6. Distant Horizons and pre-generation
- **Don't use Chunky with Distant Horizons** (we crashed with it in 0.1.2).
  - DH's own LOD pre-generator is on by default.
  - DH stores only LODs, so it uses less disk.
  - DH generates LODs faster than Chunky followed by DH conversion.
  - Chunky plus DH can leave "swiss-cheese" holes in the distant terrain.
- DH 2.3+ supports dedicated servers: the server generates LODs and sends them to players.
- **Chunksmith** is a newer Chunky-derived pre-generator. It builds DH/voxy LODs in the same pass and serves them to clients.
  - It supports NeoForge and throttles itself against server tick health.
  - It's worth testing if we want the world pregenerated.
  - It's a young project, so test on a copy of the world first.

## 7. Backups
- Industry baseline:
  - daily incremental backups
  - a weekly full backup, keeping at least two
  - a monthly **test restore**
  - a backup before every pack update
- Mod options on NeoForge 1.21.1:
  - **FTB Backups 3** (current line, 21.1.x): scheduled and command-triggered backups with in-game progress.
  - **Simple Backups** (MelanX): scheduled.
- Both are server-side.
- **For Dragonhearth:** Simple Backups is now in use (see build notes).

## 8. Debugging crashes
1. **Save the logs before relaunching**, because `latest.log` is overwritten. The files are:
   - `crash-reports/*.txt`, for a full crash
   - `logs/latest.log`, when the game runs but misbehaves
   - `logs/debug.log`, if present
2. **Read the first error, not the last.** Useful search terms:
   - "Mod loading issue", "requires … or above", "not installed"
   - `Caused by: org.spongepowered.asm.mixin`: a mixin crash. Search for `.mixins.json` to find the mod.
   - A mod in state **E** in the mod list errored during loading.
3. **Missing dependency** → add it. This was our irons_lib case. Wrong side → check `env`. This was our lithostitched case.
4. **No clear culprit** → **binary search.** On a *copy* of the instance, disable half the optional mods, launch, and repeat on the half that still crashes.
5. Never report a mod version as "latest." Give exact versions.
6. **Crash Assistant** is a mod packs can include. It shows players a friendly crash screen, uploads the logs with one click, and tracks mod-list changes since the last good launch.

## 9. Testing before a release
- Start from a **fresh instance** with no cache.
- Create a new world, cross several biomes, visit the Nether and End, and craft through each progression stage.
- Run spawn tests.
- Do a 1–2 hour **server soak test** with friends.
- Batch updates (weekly or every two weeks) instead of same-day hotfixes.
- Test on a staging copy of the server before touching the live world.

## Sources
- Modrinth, *The Modrinth modpack format (.mrpack)* — https://docs.modrinth.com/modpacks/format
- packwiz docs — https://packwiz.infra.link/ ; Modrinth export: https://deploy-preview-53--packwiz.netlify.app/tutorials/hosting/modrinth
- NeoForge docs, *Configuration* — https://docs.neoforged.net/docs/1.21.1/misc/config
- NeoForge docs, *Global Loot Modifiers* — https://docs.neoforged.net/docs/1.21.1/resources/server/loottables/glm
- Config Manager — https://www.curseforge.com/minecraft/mc-mods/configmanager
- KubeJS (NeoForge 2101.7.2) — https://www.curseforge.com/minecraft/mc-mods/kubejs/files/8012065 ; KubeJS Studio — https://www.curseforge.com/minecraft/mc-mods/kubejs-studio ; KubeJS Recipe Editor — https://www.curseforge.com/minecraft/mc-mods/kubejs-recipe-editor
- ggservers cohesion guide (performance, testing, server ops) — https://ggservers.com/blog/how-to-make-your-mixed-minecraft-modpack-cohesive-balanced-and-built-to-last/
- brucethemoose, *Minecraft Performance Flags Benchmarks* — https://github.com/brucethemoose/Minecraft-Performance-Flags-Benchmarks
- MeowIce flags (on Aikar's age) — https://github.com/MeowIce/meowice-flags
- mineguard, *ZGC vs G1GC on Java 21* — https://mineguard.pro/en/blog/zgc-vs-g1gc-minecraft-java-21-benchmark
- switchbladegaming, *JVM arguments* — https://www.switchbladegaming.com/minecraft/jvm-arguments/
- KBVE PR (dual-GC crash) — https://github.com/KBVE/kbve/pull/9895
- Answer Overflow, DH + Chunky — https://www.answeroverflow.com/m/1375597986825896047 ; Distant Horizons 2.3.0 notes — https://modrinth.com/mod/distanthorizons/version/2.3.0-b-1.21.1 ; Chunksmith — https://modrinth.com/project/chunksmith
- FTB Backups 3 — https://www.curseforge.com/minecraft/mc-mods/ftb-backups-3 ; Simple Backups — https://modrinth.com/mod/simple-backups
- Modrinth support, *Debugging Minecraft crashes* — https://support.modrinth.com/en/articles/8792916-debugging-minecraft-crashes ; IcedFox crash-log guide — https://www.icedfoxstudios.com/tutorials/minecraft-java-mod-crash-log-guide-2026/ ; Crash Assistant — https://modrinth.com/mod/ix1qq8Ux
