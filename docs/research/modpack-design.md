# Modpack design: what makes a pack good

*Research notes, December 3 2026. Sources are at the bottom. "For Dragonhearth" lines apply each idea to our pack.*

## 1. Start from the experience you want
- Decide the pack's **type** before you choose mods. The common types are:
  - **Challenge:** explicit goals, often a way to "beat" the pack.
  - **Progression:** content locked in stages.
  - **Skyblock:** a progression variant that starts on a small floating island.
  - **Survival:** harsh, with needs like thirst and temperature.
  - **Vanilla+:** additions that feel like part of the base game.
  - **Kitchen sink:** lots of mods, and players choose what to use.
- Kitchen sink suits servers. Challenge and Progression suit single-player.
- Strict progression is easy to bypass in multiplayer, because friends can hand you items from a later stage.
- Pick the mods you love most, and let them choose the Minecraft version and loader. Lock the version and loader after that, and don't try to maintain two loaders.
- **For Dragonhearth:** we're "adventure Vanilla+ with depth." The world and combat are the stars, so tech and magic should support adventure rather than replace it. Progression gates should be soft, because friends share items. Make the *rewards* earned (bosses, elites, dungeons) rather than hard-locking recipes.

## 2. Cohesion
- **One of each system.** Use one recipe viewer, one storage system, one terrain generator, one minimap and one difficulty philosophy. Duplicate systems confuse players.
- **Unify materials.** When several mods add the same ingot or ore, use Almost Unified so there's one copper, one tin, and so on, and hide the duplicates in JEI.
- **Clean up near-duplicates in kitchen-sink packs.** Watch for flowers or trees where one type is clearly better, and for three versions of the same ore.
- **Teach the rules in-game.** Use a guide book (Patchouli) or a light quest book (FTB Quests and its alternatives). Quests should explain mechanics and point to the next goal. "Collect 10 wood" quests add nothing.
- **For Dragonhearth:** we have JEI, Xaero's maps and a single terrain stack (Terralith + Cascades: Source). There are no ore duplicates yet. If Create addons start adding metals, add Almost Unified. A small quest book could replace a wiki: "find a roost," "found a colony," "beat your first boss." That would guide new players without adding lore.

## 3. Progression
- A common three-stage shape:
  - **Early:** hand tools, limited ore access, basic storage and food.
  - **Mid:** machines or mid-tier magic, automation, the Nether, better storage.
  - **Late:** high-tier power or rituals, flight, bosses, prestige crafts.
- Hold back flight and chunk loaders until mid or late game.
- Gate global teleport to mid game so exploration still matters.
- Give players clear goals (a boss rush, a megabase, a dimension), and tie loot and quest rewards to that curve.
- **For Dragonhearth:**
  - Waystones should cost XP and be found or earned. Their config can require activation before use.
  - Top gear should come from bosses (Cataclysm, Mowzie's, Bosses'Rise, BOMD) through loot-table changes.
  - Dragons are a mid-game "earned mount." Taming already needs several steps.
  - Iron's Spells needs tuning so magic doesn't skip the curve.

## 4. Worldgen
- Use only one terrain mod, avoid stacking redundant structure mods, and limit how often structures spawn.
- **Lock worldgen before "1.0."** Changing it later only affects new chunks. Big changes mean a new world, or new content placed in a separate dimension.
- **For Dragonhearth:**
  - We stack many structure mods (YUNG's, IDAS, Dungeons Arise, Towns & Towers, Repurposed Structures, Dungeons & Taverns, Much More Dungeons). Sparse Structures is the spacing control.
  - Do a structure-density pass, then freeze worldgen before the "real" world starts. Our test world can be thrown away.

## 5. Combat, mobs and difficulty
- **Choose one difficulty philosophy:** vanilla-like, challenging, or souls-like. Mixing them feels incoherent.
- Tune spawn caps and how far mobs notice players.
- Curate mob drops so they don't outclass crafted gear.
- If difficulty scales over time, explain it early in a book or quest.
- **For Dragonhearth:** the user wants "fun and rewarding," with mobs that behave differently rather than just walk at you. That's the *challenging* lane, not souls-like.
  - Elite mobs (Champions) are the strongest single lever, because every mob can become a puzzle.
  - Boss loot is the reward.
  - Keep damage numbers moderate so casual players aren't punished.

## 6. Multiplayer quality of life
- Useful additions:
  - a way to keep items on death (graves or Corpse)
  - waypoints and a shared map
  - claims or anti-grief only if strangers join
  - per-player chunk-loader limits
  - a short spawn-protection window
- **For Dragonhearth:** we have Corpse, Xaero's maps and voice chat. With a whitelisted friends group, claims are unnecessary.

## 7. Release plan used by successful packs
1. Choose the version and loader.
2. Test a performance baseline with only optimization mods.
3. Add the top ~10 content mods.
4. Add the rest **in waves, testing after each wave**.
5. Unify materials and write the guides.
6. Run a ~1-week "0.9" beta with friends.
7. Finalize configs and release 1.0 with a changelog and a backup plan.
8. Update on a steady schedule.

Use semantic versioning: a **major** bump means a worldgen or progression break, and a **minor** bump means safe additions. Put breaking changes at the top of the changelog.

**For Dragonhearth:** we're in the "0.x beta with friends" phase now, which is the right place to be making changes. The pack should become 1.0 once worldgen and the balance pass are frozen, and the long-term world should start then.

## Sources
- ggservers: *How To Make Your Mixed Minecraft Modpack Cohesive, Balanced, and Built To Last* — https://ggservers.com/blog/how-to-make-your-mixed-minecraft-modpack-cohesive-balanced-and-built-to-last/
- SynfulChaot: *Building a Modpack, pt. 1* — https://SynfulChaot.github.io/posts/building-a-modpack-pt.1
- CurseForge Author Workshop, *Designing Your Modpack* (Vazkii; video only) — https://blog.curseforge.com/author-workshop-designing-your-modpack/
