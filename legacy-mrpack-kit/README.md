# Dragonhearth — test build 0.1.5

Minecraft 1.21.1 · NeoForge 21.1.266 · ~130 mods

## You (host) — first time setup
1. Install the **Modrinth App** (modrinth.com/app) if you don't have it.
2. Double-click **`Build Pack and Server.bat`**. It takes a few minutes and:
   - builds `output\Dragonhearth-0.1.5.mrpack` (the file you give friends)
   - builds the server in `C:\Users\<you>\MinecraftServers\Dragonhearth` with its own Java 21. Your installed Java isn't touched.
   - asks you once to accept the Minecraft EULA.
   - To put the server somewhere else, for example on your D: drive, run this in PowerShell from this folder:
     `.\Build-Pack-And-Server.ps1 -ServerDir "D:\MinecraftServers\Dragonhearth"`
3. Import the pack for yourself, the same way your friends do (below).
4. Start the server: double-click **`Start Server.bat`** in the server folder. The first start takes a few minutes.
5. In the server window, add players: `whitelist add YourName` (repeat for each friend).

## Friends (and you) — playing
1. Install the **Modrinth App**. In the app: **+ (Create instance) → Import → choose `Dragonhearth-0.1.5.mrpack`**.
2. Double-click **`Add CurseForge Mods.bat`**, which sits next to the .mrpack. It adds MineColonies, Twilight Forest and a few addons straight from CurseForge. Those mods aren't on Modrinth, and Twilight Forest's license doesn't allow putting it inside the pack.
3. Give the game memory: instance → **Settings → Java and memory → 10 GB** (8 GB is fine on 16 GB PCs).
4. Launch, then Multiplayer → add the server address.

## Connecting from outside your house
The easiest option is **Tailscale** (free). You and each friend install it and sign in. You invite them to your tailnet, then they join using your PC's Tailscale IP (looks like `100.x.y.z`). No router setup needed.
The alternative is to port-forward TCP 25565 on your router to this PC, and friends use your public IP.
Simple Voice Chat also needs **UDP 24454** if you port-forward. With Tailscale it just works.

## Recommended settings
**Shaders:** Video Settings → Shader Packs. The pack ships Complementary Reimagined, Complementary Unbound, BSL, Photon, Bliss, MakeUp Ultra Fast and I Like Vanilla. On an RTX 3060 at 1440p, start with **Complementary Reimagined → Medium**. Use MakeUp Ultra Fast on weaker PCs.

**Distant Horizons**, for the best performance (open it with the DH button in Video Settings, or the keybind):
- Quality preset: **Medium**
- CPU load: **Low impact**, so world generation doesn't stutter while you play
- LOD render distance: **128 chunks** (256 if FPS stays high)
- Keep normal Render Distance at **12**. DH draws everything past that.
- With shaders on, use a shader that supports DH. Complementary, Bliss and I Like Vanilla all do.

**Server:** there is no pre-generation tool for now. Chunky crashed the server when combined with Distant Horizons, so it was removed. The world simply generates as you explore.

## Test checklist for this build
1. **Terrain:** make a single-player test world and fly around (creative, `/gamemode creative`). You should see Cascades-style cliffs, overhangs and floating chunks, with Terralith biomes. If the terrain looks like plain Terralith, run `/datapack list` and look for `cascades-source` in the enabled list, then tell me what it says.
2. `/locate structure` and tab through the list. YUNG's, IDAS, Towns and Towers and the dungeon mods should all show up.
3. Find dragons (Book of Dragons), cook on a Farmer's Delight cooking pot (Hands-On Delight), and place a MineColonies Town Hall.
4. Any crash: send me the newest file in the instance's `crash-reports` folder, or `logs/latest.log`.

## Changing the pack later
The mod lists are plain text files: `modrinth-mods.txt`, `github-files.txt` and `curseforge-mods.txt`. Edit them and run the build again. Bump `$PackVersion` in `Build-Pack-And-Server.ps1` so the Modrinth App sees it as an update.
