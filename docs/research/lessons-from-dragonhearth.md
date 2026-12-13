# Lessons learned building Dragonhearth

*First-hand findings from building and running the pack, Nov–Dec 2026. Each entry: what happened → what we do now.*

## Installing and distributing
- **Modrinth "side" metadata can be wrong for packs.** lithostitched is marked client-unsupported, but Terralith needs it on the client too → the pack marks **every** file `client: required`.
- **Not every dependency is declared.** Iron's Spells didn't list Iron's Lib, so the server crashed → after adding a mod, boot the server once and read the first "requires" error.
- **CurseForge-only mods can't be bundled when their license forbids redistribution** (Twilight Forest's 1.21.1 assets are All Rights Reserved) → players run a helper script that downloads them from CurseForge's file servers.
- **Old instances linger.** A crash came from a stale `Dragonhearth-0.1.2` instance → always delete the old instance before importing, and check the profile name in the crash report.
- **Square brackets in filenames break PowerShell** (`born_in_chaos_[Neoforge]…`) → use `-LiteralPath` and `[IO.File]::Copy`.

## World generation and performance
- **Chunky + Distant Horizons crashed the server** (DH calls into Chunky during spawn generation) → no Chunky; use DH's own pre-generator or test Chunksmith.
- **Paxi works** for loading a datapack globally (Cascades: Source and our dragon-spawn override) — `config/paxi/datapacks/` on the server.
- **Visual weather mods can be heavy.** Hoarfrost's simulated snow lagged in snowy biomes → removed. Petrichor, from the same author, is on watch.

## Feel and balance
- **Random ambience can feel wrong.** AmbientSounds' crows played without a visible source and broke immersion → removed. Rule: keep sounds that come from something you can see.
- **Dragon density:** Book of Dragons (Fauna Engine) spawns are controlled by `data/bookofdragons/spawn_settings.json`, which is read through the resource manager, so a datapack can override it. We set the caps to about 25% and the spawn period to 4×.
- **Players need tools to report problems.** The vanilla F3 screen was unreadable → added BetterF3. Jade identifies which mod a mob or block comes from.

## Hosting
- **Firewall + router + whitelist.** Windows listed the network as *Public*. The router had no forwarding rule at first ("No data!"). Friends got `getsockopt` until TCP 25565 (and UDP 24454 for voice) was forwarded to the host's LAN IP.
- **Whitelist commands** go in the server console without a `/`.

## Open questions / to do
- Identify the "jukebox on its back" mob (ask for a Jade readout).
- Decide on the enemy additions (Champions, Undead Unleashed, Creeper Overhaul, Opposing Force).
- Grass height in some biomes: need the biome ID and block from BetterF3/Jade.
- Balance pass: Iron's Spells, boss loot through GLMs, Waystones XP, structure spacing, Music and Melody track curation.
- Add a backup mod and a `defaultconfigs/` folder so balance survives a new world.
