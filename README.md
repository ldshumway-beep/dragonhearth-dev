# dragonhearth-dev

Private source backup for the Dragonhearth Minecraft server (MC 1.21.1, NeoForge 21.1.266) and its Discord bot.
Everything here was written for this project; the pack itself (what players download) lives in the **public** repo
`ldshumway-beep/dragonhearth-pack`.

**No secrets are in this repo.** The Discord bot token and the RCON password live only on the server PC
(`H:\Servers\Minecraft\ServerBot\bot-config.json` and `H:\Servers\Minecraft\Dragonhearth\server.properties`).
`.gitignore` blocks both file names. Use the `*.example` files as templates.

## Folders

| Folder | What it is |
|---|---|
| `tweaks/` | **Dragonhearth Tweaks** mod source (`src/`, `res/`, `MANIFEST.MF`) and `build.sh`. Current version 1.11.0 (shipped in pack 0.1.58). |
| `server-bot/` | **Discord server bot** (Java 21, no libraries): source, `MANIFEST.MF`, `build.sh`/`build.cmd`, the Windows scripts in `scripts/` (autostart install/remove, run-with-window), `README.txt` (owner setup guide), `bot-config.example.json`, and `test/` (fake Minecraft game + RCON server and a test driver). |
| `pw-tools/` | Pack tools for the packwiz repo: `reindex.py` (rebuild index.toml + pack.toml hash, set version, mark preserve files), `make_packwiz.py` (one-time conversion from the old kit), `quests/` (FTB Quests book generator: `content.py`, `descs2.py`, `build.py`, `validate.py`, …). |
| `datapacks/` | Unpacked sources of the three datapacks shipped in `config/paxi/datapacks/`: `dragonhearth-sleep`, `dragonhearth-rarer-dragons`, `dragonhearth-charta-recipes`. `make-zips.sh` zips them. |
| `server/` | Server start scripts (`Start Server.bat`, `Start Server (auto-update).bat`, the desktop launcher), `user_jvm_args.txt`, `server.properties.example` (RCON password replaced), `packwiz-installer-bootstrap.jar`, and `config/` = copies of the **server-only** configs that the pack does not ship (see below). |
| `prism/` | The Prism Launcher instance inside `Modpack for Prism.zip` (`instance.cfg`, `mmc-pack.json`, `.minecraft/options.txt`, bootstrap jar) and the friends' README. |
| `legacy-mrpack-kit/` | The pre-packwiz PowerShell build kit (Nov–Dec 2), including `Add-CurseForge-Mods.ps1`, the CurseForge download helper. Superseded; kept for reference. |
| `docs/` | Copies of the project docs: handoff, build notes, mod plan, research. |

## Building

Requirements: JDK 21 (`javac`, `jar`, `javap`). The server's portable Temurin is a JRE (no `javac`), so install a JDK 21 to build.

### Dragonhearth Tweaks
```
cd tweaks
LIBS="$APPDATA/PrismLauncher/libraries" SERVER=/h/Servers/Minecraft/Dragonhearth MODS=/h/Servers/Minecraft/Dragonhearth/mods ./build.sh
```
- Plain `javac --release 21` against the exact jars listed in `build.sh` (NeoForge 21.1.266 client + universal, the Mojmap client jar
  `client-1.21.1-20240808.144430-srg.jar`, bus 8.0.5, FML loader 4.0.45, brigadier/DFU/authlib/netty/joml from the server's `libraries/`,
  and the mods Champions 21.1.1.7, Architectury 13.0.12, Fauna Engine 1.2, Xaero minimap 26.6.0 + world map 1.47.0, Jade 15.10.6, Distant Horizons 3.3.3).
  Petrichor and Iris are only reached by reflection.
- Verified Dec 13 2026: this script rebuilds a jar **byte-identical** to the shipped `dragonhearth_tweaks-1.11.0.jar` (all classes and resources).
- Release: bump `version` in `res/META-INF/neoforge.mods.toml`, build, put the jar in the pack repo's `mods/` (delete the old jar), run
  `python3 pw-tools/reindex.py <pack repo> <new pack version>`, commit, push. Config for server-side features: the pack's `config/dragonhearth_tweaks-common.toml` (keep every section).

### ⚠ Rule: never load a client class on the dedicated server
Tweaks 1.2.0 crashed the dedicated server because a server-side code path touched `net.minecraft.client` (even `Class.forName` on a client class
makes NeoForge's RuntimeDistCleaner throw). Since then:
- Client-only classes are only registered behind `isClient()` in `DragonhearthTweaks` (reads `FMLEnvironment.dist` reflectively).
- Server-side classes (`DragonhearthTweaks ChampionsCompat SunBurn DayLength StarterKit DragonGrudge ExplorersMap`) must not reference
  `net/minecraft/client`. `build.sh` checks them with `javap -c` and fails the build if they do. Add any new server-side class to that list.
- Mod-specific code (Champions, Jade, Fauna Engine, Xaero, DH) is only class-loaded when that mod is present.

### Server bot
```
cd server-bot && ./build.sh        # or build.cmd on Windows
```
Produces `ServerBot.jar` (Main-Class `bot.ServerBot`). Verified Dec 13 2026: classes are identical to the installed
`H:\Servers\Minecraft\ServerBot\ServerBot.jar`. Install = copy the jar, `README.txt`, the three `scripts/*.cmd` and a filled-in
`bot-config.json` (from `bot-config.example.json`) into one folder; the scripts hard-code the Java path
`H:\Servers\Minecraft\Dragonhearth\java\jdk-21.0.13+9-jre` — update after a move and re-run `Install autostart.cmd`.
Test: run `python3 test/fake_mc.py` and compile/run `test/Test.java` against the built classes (uses the dummy password `secret`).

### Datapacks
`datapacks/make-zips.sh`, then copy the zip into the pack repo's `config/paxi/datapacks/`, reindex, push.
The sleep pack assumes Tweaks' 3× day length (it subtracts the game's own 1/3 tick per tick: `advance.mcfunction`, `- 333`).

### Quest book
`python3 pw-tools/quests/build.py <pack repo>` regenerates `config/ftbquests/quests/` (all text in `lang/en_us.snbt`). Verified Dec 13 2026:
regenerating produces no diff against the pack repo. Edit `content.py` / `descs2.py`, never the generated files.

## Server-only configs (not in the pack)
Copies as of Dec 13 2026 in `server/config/`. Live files are on the server in `config/`:
`bookofdragons-common.toml` strangerReaction 0.35 · `champions-server.toml` hasty speedBonus 0.04 · `DistantHorizons.toml` playerBandwidthLimit 250 ·
`minecolonies-server.toml` enablecolonyprotection false · `ftbessentials.snbt` kit disabled · `simplebackups-common.toml` (every 2 h, keep 10, 25 GB, output
`D:/Backups/Minecraft/Dragonhearth`, DH sqlite excluded) · `server.properties` (RCON on 25575, not port-forwarded; `broadcast-rcon-to-ops=false`).
