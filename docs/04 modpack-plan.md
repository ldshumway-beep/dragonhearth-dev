# Modpack plan (v7, Nov 15 2026) — original agreed mod list

Note: this is the original plan from before the pack was built. Some items changed later (see the build notes).

## Platform & hosting
- Minecraft 1.21.1 + NeoForge 21.1.x (Java 21), distributed as a Modrinth pack (.mrpack); non-Modrinth mods bundled where license allows (e.g. Hands-On Delight, MIT)
- Server on user's PC: Ryzen 7 7700X, 32 GB DDR5, RTX 3060, NVMe SSDs, Windows 11, 1440p 165 Hz main monitor
- 2 regular players, max ~5
- RAM plan: server ~8 GB, game client ~10 GB, rest for Windows/Discord. Server + world on the 970 EVO Plus 2 TB.

## Must-haves
- Book of Dragons + FAUNA Engine + AzureLib
- Hands-On Delight + Diegesis + Farmer's Delight

## World generation
- Cascades: Source (terrain) + biome layer to test: Terralith first, else Biomes O' Plenty / Regions Unexplored
- Alex's Caves (unofficial 1.21.1 port — test stability)
- The Aether (floating-island dimension), Twilight Forest (dimension)
- Ember's Floating Islands (maybe — test whether redundant with Cascades)
- Weather: Petrichor (rain/storms) + Hoarfrost (snow/blizzards)

## Structures, dungeons, puzzles
- YUNG's suite (Better Dungeons, Mineshafts, Strongholds, Desert Temples, Jungle Temples, Ocean Monuments, Nether Fortresses, Witch Huts, End Island, Bridges)
- IDAS (needs Create, Quark, Supplementaries, Integrated API)
- When Dungeons Arise (+ No Cool Enchantments) — or swap for Integrated Dungeons Arise (Create-integrated version; the two shouldn't be combined)
- Integrated Cataclysm (Create-integrated Cataclysm structures) — optional
- Dimensional Dungeons (puzzle dungeon dimension)
- Much More Dungeons, Dungeons and Taverns, Towns and Towers, Repurposed Structures
- Sparse Structures (spacing)

## Building & decoration
- Supplementaries + Amendments (same team) + Supplementaries Squared
- Macaw's set: Roofs, Bridges, Fences & Walls, Windows, Doors, Trapdoors, Stairs, Paths & Pavings, Lights & Lamps, Furniture (+ AddonsLib)
- Macaw's compat addons: Macaw's Quark (Quark comes in with IDAS); Macaw's BOP compat if BOP is chosen
- Handcrafted (250+ furniture pieces, needs Resourceful Lib)
- Another Furniture (vanilla-style; curtains, shelves, planters; Create compat)
- Create Deco (industrial blocks in Create materials)
- Quark (already required by IDAS) — also adds lots of building blocks
- Skipped: Decocraft (huge, off-style), Let's Do Furniture/EmbellishCraft (overlap)

## Music & sound (added v7)
User goal: new music should be indistinguishable from the official soundtrack — no music just for the sake of it.
- Music and Melody (community album of location-specific songs + vanilla music rebalance + fixes; every event toggleable). Plan: listen through and disable any tracks/events that don't pass the "is this official?" test.
- AmbientSounds (biome ambience; supports modded biomes)
- Sound Physics Remastered (reverb/muffling; works with Simple Voice Chat) — 1.21.1 NeoForge build is alpha, test
- Wanted but unavailable: Music Expansion – Volume Gamma (22 C418-style songs) — Fabric-only on 1.21.1; revisit if a NeoForge build appears
- Note: bosses (Bosses'Rise, Aether, etc.) already bring their own boss music

## Colony / NPCs
- MineColonies + Structurize/BlockUI/Domum Ornamentum/MultiPiston
- Addons: Compatibility addon for MineColonies, Minecolonies Questline, War N Taxes, Caravans, a style pack or two, MineColonies Mages, CreateColonies (Create ↔ MineColonies)
- Dropped: MCA Reborn, Talking Colonists, Illager Invasion

## Create
- Create (core) — tech/automation; needed by IDAS

## Bosses & combat
- L_Ender's Cataclysm, Bosses'Rise, Mowzie's Mobs, Born in Chaos + Cataclysm of Chaos, Bosses of Mass Destruction, Twilight Forest & Aether bosses
- Combat: Better Combat + Combat Roll (chosen for user; + Cataclysm & BetterCombat compat)
- Iron's Spells 'n Spellbooks — balance pass in configs (rarer high-tier scrolls/books, mana & cooldowns tuned so magic doesn't outclass melee)
- Pufferfish's Skills + skill tree
- Loot balance pass so top gear comes from bosses, not chests
- Skip: Ice and Fire, Epic Fight

## Shaders (Iris) — RTX 3060 @ 1440p
- Default: Complementary Reimagined (Medium/High)
- Alternatives: BSL, Complementary Unbound, Photon, Bliss (heavier with DH), MakeUp Ultra Fast / I Like Vanilla (max FPS), Pocky Shaders

## Performance
Sodium, Iris, Lithium, ModernFix, FerriteCore, ImmediatelyFast, Entity Culling, More Culling, Distant Horizons (+ Turbo); server: Chunky pre-gen, spark profiler

## Quality of life
JEI, Jade, Xaero's Minimap + World Map, AppleSkin, Mouse Tweaks, Sophisticated Backpacks, Lootr, Waystones, Simple Voice Chat, Corpse
- Waystones config: keep craftable; teleporting costs a small amount of XP that scales with distance, capped low (user: "a tad bit of xp")

## Dropped / decided against
Tectonic, Hydrological, Stratospherical Expansion, Larion, MCA Reborn, Talking Colonists, Illager Invasion, custom lore/quests, lore mods

## Next steps (at the time)
1. Verify every mod version on Modrinth for 1.21.1 NeoForge; resolve dependencies
2. Build the .mrpack + server folder
3. Test worlds: Cascades: Source + Terralith vs + BOP/RU
4. Config/balance pass (spells, loot, structure spacing, waystone XP cost, music track curation)
5. Server setup on user's PC (launch script, RAM flags, how friends connect)
