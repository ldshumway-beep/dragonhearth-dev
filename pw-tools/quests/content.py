# Dragonhearth quest book content.
# Each quest: dict(k=key, t=title, s=subtitle, d=[desc lines], tasks=[...], rew=[...], dep=[keys], icon=item, big=bool)

def A(adv, title=None): return ("advancement", adv, title)
def I(item, n=1, title=None): return ("item", item, n, title)
def K(ent, n=1, title=None): return ("kill", ent, n, title)
def DIM(d, title=None): return ("dimension", d, title)
def ST(s, title=None): return ("structure", s, title)
def CHK(title=None): return ("checkmark", title)
def XP(n): return ("xp_levels", n)
def R(item, n=1): return ("item", item, n)

def Q(k, t, tasks, rew, dep=(), s=None, d=(), icon=None, big=False):
    return dict(k=k, t=t, tasks=list(tasks), rew=list(rew), dep=list(dep), s=s, d=list(d), icon=icon, big=big)

GROUPS = [("start", "Start Here"), ("skills", "Skills and Crafts"), ("adventure", "Adventure")]

CHAPTERS = []

def chapter(key, title, group, icon, quests, sub=None):
    CHAPTERS.append(dict(k=key, t=title, g=group, icon=icon, q=quests, sub=sub))

# ---------------------------------------------------------------- Minecraft
chapter("minecraft", "Minecraft", "start", "minecraft:grass_block", [
    Q("welcome", "Welcome to Dragonhearth", [CHK("Open the quest book")], [R("minecraft:bread", 8), XP(1)],
      s="Your goal board", big=True, icon="minecraft:writable_book",
      d=["This book is a list of goals. Finish one, claim the reward, pick the next.",
         "",
         "Each mod has its own chapter on the left. Do them in any order, together or alone.",
         "",
         "Rewards are a little help, never the best gear. The best gear comes from bosses."]),
    Q("wood", "Punch a Tree", [I("minecraft:crafting_table", 1)], [R("minecraft:apple", 4), XP(1)], ["welcome"],
      d=["Falling Tree is installed: break the bottom log with an axe and the whole tree comes down."]),
    Q("stone", "Stone Age", [A("minecraft:story/mine_stone")], [R("minecraft:torch", 16)], ["wood"]),
    Q("backpack", "Pack Your Bags", [I("sophisticatedbackpacks:backpack")], [R("sophisticatedbackpacks:upgrade_base", 2), XP(2)], ["wood"],
      d=["A backpack is the best early upgrade. Later, add a Pickup or Magnet upgrade so you stop running out of room."]),
    Q("bed", "Sweet Dreams", [A("minecraft:adventure/sleep_in_bed")], [R("minecraft:lantern", 4), XP(1)], ["wood"]),
    Q("iron", "Iron Age", [A("minecraft:story/smelt_iron")], [R("minecraft:iron_ingot", 6), XP(2)], ["stone"]),
    Q("armor", "Suit Up", [A("minecraft:story/obtain_armor")], [R("minecraft:shield"), XP(2)], ["iron"]),
    Q("waystone", "Waystones", [CHK("Find and activate a waystone")], [R("waystones:warp_dust", 8), XP(3)], ["iron"],
      d=["Waystones are scattered around the world, often in villages. Right-click one to remember it.",
         "",
         "Teleporting between waystones costs XP, so keep a few levels saved."]),
    Q("diamonds", "Diamonds!", [A("minecraft:story/mine_diamond")], [R("minecraft:diamond", 1), XP(3)], ["iron"]),
    Q("enchant", "Enchanter", [A("minecraft:story/enchant_item")], [R("minecraft:lapis_lazuli", 16), R("minecraft:book", 6), XP(2)], ["diamonds"]),
    Q("nether", "We Need to Go Deeper", [A("minecraft:story/enter_the_nether")], [R("minecraft:golden_carrot", 8), XP(3)], ["diamonds"],
      d=["Bring fire resistance and a stack of blocks. The Nether is full of new structures in this pack."]),
    Q("fortress", "A Terrible Fortress", [A("minecraft:nether/find_fortress")], [XP(3)], ["nether"]),
    Q("blaze", "Into Fire", [A("minecraft:nether/obtain_blaze_rod")], [R("minecraft:blaze_rod", 4), XP(2)], ["fortress"]),
    Q("potion", "Local Brewery", [A("minecraft:nether/brew_potion")], [R("minecraft:nether_wart", 16), XP(2)], ["blaze"]),
    Q("bastion", "Those Were the Days", [A("minecraft:nether/find_bastion")], [R("minecraft:gold_ingot", 8), XP(3)], ["nether"]),
    Q("debris", "Hidden in the Depths", [A("minecraft:nether/obtain_ancient_debris")], [XP(5)], ["nether"]),
    Q("netherite", "Cover Me in Debris", [A("minecraft:nether/netherite_armor")], [R("minecraft:netherite_upgrade_smithing_template", 1), XP(8)], ["debris"], big=True),
    Q("eye", "Eye Spy", [A("minecraft:story/follow_ender_eye")], [R("minecraft:ender_pearl", 4), XP(3)], ["blaze"]),
    Q("end", "The End?", [A("minecraft:story/enter_the_end")], [R("minecraft:golden_apple", 2)], ["eye"]),
    Q("dragon", "Free the End", [A("minecraft:end/kill_dragon")], [R("minecraft:diamond", 4), XP(10)], ["end"], big=True, icon="minecraft:dragon_head"),
    Q("elytra", "Sky's the Limit", [A("minecraft:end/elytra")], [R("minecraft:firework_rocket", 32), XP(5)], ["dragon"]),
    Q("wither", "Withering Heights", [A("minecraft:nether/summon_wither")], [R("minecraft:experience_bottle", 16), XP(8)], ["potion"]),
    Q("beacon", "Bring Home the Beacon", [A("minecraft:nether/create_beacon")], [R("minecraft:iron_block", 4), XP(5)], ["wither"]),
])

# ---------------------------------------------------------------- Create
chapter("create", "Create", "skills", "create:cogwheel", [
    Q("c_root", "Welcome to Create", [A("create:andesite_alloy")], [R("create:andesite_alloy", 16), XP(1)], big=True,
      s="Machines made of gears",
      d=["Create is about building machines that move. Andesite Alloy (andesite + iron nuggets) is the first thing you need.",
         "",
         "Press W in JEI over any Create item, or hold W while hovering an item, to read its built-in guide (Ponder)."]),
    Q("c_wrench", "Kitted Out", [A("create:wrench_goggles")], [R("create:shaft", 16), XP(1)], ["c_root"],
      d=["Goggles show how much stress your machines use. The wrench rotates and picks up Create blocks."]),
    Q("c_casing", "The Andesite Age", [A("create:andesite_casing")], [R("create:cogwheel", 8), XP(2)], ["c_root"]),
    Q("c_water", "Harnessed Hydraulics", [A("create:water_wheel")], [R("create:large_cogwheel", 4), XP(2)], ["c_casing"],
      d=["Water wheels are the easiest first power source. Put one in flowing water."]),
    Q("c_windmill", "A Mild Breeze", [A("create:windmill")], [XP(2)], ["c_water"]),
    Q("c_press", "Bonk!", [A("create:mechanical_press")], [R("create:iron_sheet", 8), XP(2)], ["c_water"]),
    Q("c_mixer", "Mixing It Up", [A("create:mechanical_mixer")], [XP(2)], ["c_press"]),
    Q("c_millstone", "Embrace the Grind", [A("create:millstone")], [R("create:crushed_raw_zinc", 8), XP(2)], ["c_water"]),
    Q("c_crusher", "Wheels of Destruction", [A("create:crushing_wheel")], [XP(4)], ["c_millstone"]),
    Q("c_belt", "Kelp Drive", [A("create:belt")], [XP(2)], ["c_casing"]),
    Q("c_fan", "Processing by Particle", [A("create:fan_processing")], [XP(2)], ["c_belt"],
      d=["Fans blowing through fire smelt items, through lava blast them, through water wash them."]),
    Q("c_burner", "Sentient Fireplace", [A("create:burner")], [XP(3)], ["c_mixer"]),
    Q("c_brass", "Real Alloys", [A("create:brass")], [R("create:brass_ingot", 8), XP(3)], ["c_burner"], big=True),
    Q("c_brass_casing", "The Brass Age", [A("create:brass_casing")], [XP(3)], ["c_brass"]),
    Q("c_quartz", "Supercharged", [A("create:rose_quartz")], [R("create:electron_tube", 4), XP(2)], ["c_brass"]),
    Q("c_mechanism", "Complex Curiosities", [A("create:precision_mechanism")], [R("create:precision_mechanism", 2), XP(4)], ["c_brass_casing"]),
    Q("c_arm", "Busy Hands", [A("create:mechanical_arm")], [XP(3)], ["c_mechanism"]),
    Q("c_deployer", "Artificial Intelligence", [A("create:deployer")], [XP(3)], ["c_mechanism"]),
    Q("c_drill", "Moving with Purpose", [A("create:contraption_actors")], [XP(3)], ["c_belt"],
      d=["Glue blocks to a Mechanical Bearing or Piston, add drills or harvesters, and you have a moving farm or tunnel bore."]),
    Q("c_steam", "The Powerhouse", [A("create:steam_engine")], [R("create:fluid_tank", 4), XP(5)], ["c_brass"], big=True),
    Q("c_train", "All Aboard!", [A("create:train")], [R("create:track", 64), XP(8)], ["c_steam"], big=True,
      d=["Trains need Sturdy Sheets for casings, tracks, a station, and a seat. Build two stations and a schedule for automatic travel."]),
    Q("c_backtank", "Pressure to Go", [A("create:backtank")], [XP(3)], ["c_steam"]),
    Q("c_packager", "Post Production", [A("create:packager")], [R("create:cardboard", 16), XP(4)], ["c_mechanism"]),
    Q("c_food", "Balanced Diet", [A("create:foods")], [R("create:builders_tea", 4), XP(3)], ["c_mixer"]),
])

# ---------------------------------------------------------------- Kitchen
chapter("kitchen", "The Kitchen", "skills", "farmersdelight:cooking_pot", [
    Q("k_root", "A World of Flavor", [A("farmersdelight:main/root")], [R("farmersdelight:tomato_seeds", 4), R("farmersdelight:cabbage_seeds", 4)], big=True,
      s="Farmer's Delight, Hands-On Delight and Brewin' and Chewin'",
      d=["Cooking here is hands-on: you chop, stir and plate food yourself.",
         "",
         "Good meals give long-lasting buffs like Comfort and Nourishment. Bring some on every adventure."]),
    Q("k_knife", "Hunt and Gather", [A("farmersdelight:main/craft_knife")], [R("farmersdelight:rope", 16), XP(1)], ["k_root"]),
    Q("k_board", "Watch Your Fingers", [A("farmersdelight:main/use_cutting_board")], [XP(1)], ["k_knife"]),
    Q("k_seeds", "Crops of the Wild", [A("farmersdelight:main/get_fd_seed")], [R("farmersdelight:rice", 4), XP(1)], ["k_root"],
      d=["Wild cabbages, tomatoes, onions and rice grow around the world. Break them for seeds."]),
    Q("k_rice", "Dipping Your Roots", [A("farmersdelight:main/plant_rice")], [XP(1)], ["k_seeds"]),
    Q("k_tomato", "Tall-mato", [A("farmersdelight:main/harvest_ropelogged_tomato")], [XP(1)], ["k_seeds"]),
    Q("k_straw", "Grasping at Straws", [A("farmersdelight:main/harvest_straw")], [R("farmersdelight:canvas", 4)], ["k_knife"]),
    Q("k_compost", "Advanced Composting", [A("farmersdelight:main/place_organic_compost")], [R("minecraft:bone_meal", 16), XP(1)], ["k_straw"]),
    Q("k_soil", "Plant Food", [A("farmersdelight:main/get_rich_soil")], [R("farmersdelight:rich_soil", 8), XP(2)], ["k_compost"]),
    Q("k_pot", "Dinner's Served!", [A("farmersdelight:main/place_cooking_pot")], [R("farmersdelight:tomato_sauce", 2), XP(2)], ["k_board"], big=True),
    Q("k_skillet", "Sizzling Hot!", [A("farmersdelight:main/place_skillet")], [XP(1)], ["k_pot"]),
    Q("k_stove", "Proper Kitchen", [I("farmersdelight:stove")], [R("minecraft:charcoal", 16), XP(1)], ["k_pot"]),
    Q("k_stew", "Something Hearty", [I("farmersdelight:beef_stew")], [XP(2)], ["k_pot"]),
    Q("k_nourish", "Nourishing!", [A("farmersdelight:main/eat_nourishing_food")], [XP(2)], ["k_stew"]),
    Q("k_feast", "A Glorious Feast", [A("farmersdelight:main/place_feast")], [R("minecraft:cake"), XP(3)], ["k_nourish"],
      d=["Feasts like Roast Chicken or Shepherd's Pie are placed down and shared. Great for game night."]),
    Q("k_keg", "Bring Out the Keg", [I("brewinandchewin:keg")], [R("minecraft:glass_bottle", 8), XP(2)], ["k_pot"],
      d=["The Keg ferments drinks and ages cheese. It works slowly, so set it up and come back later."]),
    Q("k_mead", "Sweet Mead", [I("brewinandchewin:mead")], [XP(2)], ["k_keg"]),
    Q("k_cheese", "Say Cheese", [I("brewinandchewin:flaxen_cheese_wheel")], [XP(3)], ["k_keg"]),
    Q("k_pizza", "Pizza Night", [I("brewinandchewin:pizza")], [XP(3)], ["k_cheese"]),
    Q("k_crops", "Crop Rotation", [A("farmersdelight:main/plant_all_crops")], [R("farmersdelight:organic_compost", 4), XP(4)], ["k_soil"]),
    Q("k_master", "Master Chef", [A("farmersdelight:main/master_chef")], [R("farmersdelight:diamond_knife"), XP(10)], ["k_feast", "k_crops"], big=True,
      d=["Eat one of every meal. A long one, best done together over many sessions."]),
])

# ---------------------------------------------------------------- Dragons
chapter("dragons", "Dragons", "adventure", "bookofdragons:book_of_dragons", [
    Q("d_book", "The Book of Dragons", [A("bookofdragons:root")], [R("minecraft:cod", 16), XP(2)], big=True,
      s="Find, train and fly",
      d=["Trade with a Hooligan to get the Book of Dragons. It fills in as you learn about each species.",
         "",
         "Dragons are rare in Dragonhearth. Finding one is an event."]),
    Q("d_hooligan", "Meet the Hooligans", [A("bookofdragons:meet_hooligan")], [R("minecraft:emerald", 4), XP(1)], ["d_book"]),
    Q("d_trail", "Trail Tracker", [A("bookofdragons:trail_tracker")], [XP(2)], ["d_book"],
      d=["Roosts are where dragons live. Roost maps from Hooligans point the way."]),
    Q("d_roost", "Roost Discoverer", [A("bookofdragons:roost_discoverer")], [R("minecraft:golden_apple"), XP(3)], ["d_trail"]),
    Q("d_see", "We Have Dragons", [A("bookofdragons:we_have_dragons")], [XP(3)], ["d_trail"]),
    Q("d_fact", "Everything We Know Is Wrong", [A("bookofdragons:everything_we_know")], [XP(1)], ["d_see"]),
    Q("d_species", "Kill on Sight", [A("bookofdragons:kill_on_sight")], [XP(3)], ["d_fact"]),
    Q("d_class", "Strike, Fear, Mystery", [A("bookofdragons:class_collector")], [XP(5)], ["d_see"]),
    Q("d_gift", "I Could've Sworn You Had Teeth", [A("bookofdragons:sworn_you_had_teeth")], [XP(3)], ["d_see"],
      d=["Wild dragons ask for something. Look at what they want and offer it calmly."]),
    Q("d_tame", "Dragon Tamer", [A("bookofdragons:dragon_tamer")], [R("minecraft:saddle"), XP(5)], ["d_gift"], big=True),
    Q("d_ride", "Dragon Rider", [A("bookofdragons:dragon_rider")], [XP(3)], ["d_gift"]),
    Q("d_fly", "Nice and Slow", [A("bookofdragons:nice_and_slow")], [XP(3)], ["d_ride"]),
    Q("d_breath", "Not So Fireproof", [A("bookofdragons:not_so_fireproof")], [XP(3)], ["d_fly"]),
    Q("d_dodge", "Position Four", [A("bookofdragons:position_four")], [XP(3)], ["d_fly"]),
    Q("d_bind", "I Alone Control the Dragons", [A("bookofdragons:i_alone_control")], [XP(3)], ["d_tame"]),
    Q("d_bond", "True Bond", [A("bookofdragons:true_bond")], [XP(5)], ["d_tame"]),
    Q("d_fury", "Lightning and Death", [A("bookofdragons:lightning_and_death")], [R("minecraft:diamond", 3), XP(10)], ["d_bond"], big=True,
      d=["Tame a Night Fury. Good luck: they are the rarest of all."]),
    Q("d_scales", "Scale Collector", [A("bookofdragons:scale_collector")], [XP(5)], ["d_trail"]),
    Q("d_plush", "A Friend to Hug", [A("bookofdragons:first_plush")], [XP(1)], ["d_book"]),
    Q("d_plushes", "Dragon Plush Hoarder", [A("bookofdragons:plush_collector")], [XP(5)], ["d_plush"]),
    Q("d_all", "The Soul of a Dragon", [A("bookofdragons:soul_of_a_dragon")], [R("minecraft:enchanted_golden_apple"), XP(20)], ["d_fury"], big=True),
    Q("d_master", "Dragon Master", [A("bookofdragons:dragon_master")], [R("minecraft:netherite_scrap", 2), XP(15)], ["d_species"], big=True),
])

# ---------------------------------------------------------------- Colony
chapter("colony", "The Colony", "skills", "minecolonies:blockhuttownhall", [
    Q("m_root", "Start a Colony", [A("minecolonies:minecolonies/root")], [R("minecolonies:supplycampdeployer"), XP(1)], big=True,
      s="MineColonies",
      d=["Craft a Supply Camp (or Supply Ship) and place it. It gives you a chest of starter materials and the Build Tool.",
         "",
         "Your colonists build, farm and mine for you. Feed them and fulfil their requests."]),
    Q("m_townhall", "Start Your Colony", [A("minecolonies:minecolonies/place_townhall")], [XP(2)], ["m_root"]),
    Q("m_builder", "The Builder Begins", [A("minecolonies:minecolonies/start_builder")], [R("minecraft:oak_log", 32), XP(2)], ["m_townhall"]),
    Q("m_request", "Fulfillment Comes Cheap", [A("minecolonies:minecolonies/fulfill_request")], [XP(1)], ["m_builder"]),
    Q("m_builder_hut", "First Hut", [A("minecolonies:minecolonies/build_builder")], [R("minecraft:cobblestone", 64), XP(2)], ["m_builder"]),
    Q("m_tavern", "Any Shelter Will Do", [A("minecolonies:minecolonies/build_tavern")], [XP(2)], ["m_builder_hut"]),
    Q("m_food", "Another Mouth to Feed", [A("minecolonies:minecolonies/citizen_eat_food_first")], [R("minecraft:bread", 16)], ["m_builder_hut"]),
    Q("m_farm", "Have a Field Day", [A("minecolonies:production/build_farmer")], [R("minecraft:wheat_seeds", 16), XP(2)], ["m_food"]),
    Q("m_lumber", "Chop Chop", [A("minecolonies:production/build_lumberjack")], [XP(2)], ["m_builder_hut"]),
    Q("m_mine", "Build the Mine", [A("minecolonies:production/build_miner")], [XP(2)], ["m_builder_hut"]),
    Q("m_cook", "Feeding the Masses", [A("minecolonies:production/build_cook")], [XP(3)], ["m_farm"]),
    Q("m_guard", "Defence Is the Best Defence", [A("minecolonies:minecolonies/build_guard_tower")], [R("minecraft:iron_sword", 2), XP(2)], ["m_builder_hut"]),
    Q("m_courier", "Special Delivery", [A("minecolonies:production/build_delivery_person")], [XP(2)], ["m_lumber"]),
    Q("m_warehouse", "Central Storage", [A("minecolonies:production/build_warehouse")], [R("minecraft:chest", 8), XP(3)], ["m_courier"]),
    Q("m_level", "Level Up!", [A("minecolonies:minecolonies/build_builder_2")], [XP(3)], ["m_builder_hut"]),
    Q("m_pop5", "Hometown", [A("minecolonies:minecolonies/colony_population_5")], [R("minecraft:emerald", 8), XP(3)], ["m_tavern"]),
    Q("m_pop10", "Settlement", [A("minecolonies:minecolonies/colony_population_10")], [R("minecraft:diamond", 2), XP(5)], ["m_pop5"], big=True),
    Q("m_library", "Higher Learning", [A("minecolonies:production/build_library")], [R("minecraft:book", 16), XP(3)], ["m_pop10"]),
    Q("m_smeltery", "Smelts Good", [A("minecolonies:production/build_smeltery")], [XP(3)], ["m_mine"]),
    Q("m_barracks", "Take Arms!", [A("minecolonies:military/build_barracks")], [XP(4)], ["m_guard", "m_pop10"]),
    Q("m_pop25", "Hamlet", [A("minecolonies:minecolonies/colony_population_25")], [R("minecraft:diamond", 4), XP(8)], ["m_pop10"], big=True),
    Q("m_th5", "The Masterpiece Centerpiece", [A("minecolonies:minecolonies/build_town_hall_5")], [R("minecraft:emerald_block", 2), XP(10)], ["m_pop25"]),
    Q("m_pop50", "Village", [A("minecolonies:minecolonies/colony_population_50")], [R("minecraft:netherite_scrap", 2), XP(15)], ["m_pop25"], big=True),
])

# ---------------------------------------------------------------- Magic
chapter("magic", "Magic", "skills", "irons_spellbooks:gold_spell_book", [
    Q("s_root", "There's More Than Meets the Eye", [A("irons_spellbooks:irons_spellbooks/root")], [R("irons_spellbooks:arcane_essence", 4), XP(1)], big=True,
      s="Iron's Spells 'n Spellbooks",
      d=["Spells come on scrolls. Put scrolls into a spell book at an Inscription Table, then cast with the spell keys.",
         "",
         "Wizards' towers and priests in villages sell scrolls and ink. Wizards do not like it when you loot their chests."]),
    Q("s_table", "Quaint Scribe", [A("irons_spellbooks:irons_spellbooks/make_inscription_table")], [XP(2)], ["s_root"]),
    Q("s_book", "Magery", [A("irons_spellbooks:irons_spellbooks/spell_book_equip")], [R("irons_spellbooks:common_ink", 4), XP(2)], ["s_table"]),
    Q("s_ink", "Tools of the Trade", [A("irons_spellbooks:irons_spellbooks/ink_root")], [XP(1)], ["s_root"]),
    Q("s_forge", "New Age Librarian", [A("irons_spellbooks:irons_spellbooks/make_scroll_forge")], [R("irons_spellbooks:uncommon_ink", 2), XP(3)], ["s_ink"]),
    Q("s_anvil", "It's Purple!", [A("irons_spellbooks:irons_spellbooks/make_arcane_anvil")], [XP(3)], ["s_book"]),
    Q("s_staff", "No Longer Short-Staffed", [A("irons_spellbooks:irons_spellbooks/staff_root")], [XP(2)], ["s_book"]),
    Q("s_gold", "Getting the Hang of It", [A("irons_spellbooks:irons_spellbooks/spell_book_gold")], [XP(3)], ["s_book"]),
    Q("s_iron", "Knowledge Unchained", [A("irons_spellbooks:irons_spellbooks/spell_book_iron")], [XP(4)], ["s_gold"]),
    Q("s_diamond", "Master Enchanter", [A("irons_spellbooks:irons_spellbooks/spell_book_diamond")], [XP(6)], ["s_iron"]),
    Q("s_compass", "And So a Quest Begins", [A("irons_spellbooks:irons_spellbooks/make_wayward_compass")], [XP(2)], ["s_forge"]),
    Q("s_catacombs", "Dungeon Delving", [A("irons_spellbooks:irons_spellbooks/enter_catacombs")], [R("minecraft:golden_apple", 2), XP(4)], ["s_compass"]),
    Q("s_deadking", "Necronomicon", [A("irons_spellbooks:irons_spellbooks/spell_book_dead_king")], [R("minecraft:diamond", 3), XP(10)], ["s_catacombs"], big=True,
      d=["The Dead King waits at the bottom of the Catacombs. Bring friends."]),
    Q("s_evoker", "Grimoire of Evokation", [A("irons_spellbooks:irons_spellbooks/spell_book_evoker")], [XP(5)], ["s_staff"]),
    Q("s_legendary", "Premium!", [A("irons_spellbooks:irons_spellbooks/ink_legendary")], [XP(8)], ["s_forge"]),
    Q("s_codex", "Ancient Knowledge", [A("irons_spellbooks:irons_spellbooks/spell_book_netherite")], [XP(10)], ["s_diamond"], big=True),
])

# ---------------------------------------------------------------- Bosses
chapter("bosses", "Bosses", "adventure", "minecraft:wither_skeleton_skull", [
    Q("b_intro", "Boss Hunting", [CHK("Read this")], [R("minecraft:golden_apple", 2)], big=True,
      s="Where the best loot lives",
      d=["Every boss here drops gear you can't craft. That is where the best weapons and armor come from.",
         "",
         "Most bosses are much easier with friends. Bring food, potions and a backup set of gear."]),
    # Mowzie's
    Q("b_ferrous", "Just a Flesh Wound", [A("mowziesmobs:kill_ferrous_wroughtnaut")], [R("minecraft:iron_block", 2), XP(5)], ["b_intro"],
      d=["The Ferrous Wroughtnaut sleeps in a small underground chamber. Hit it in the back when it gets its axe stuck."]),
    Q("b_frostmaw", "Rude Awakening", [A("mowziesmobs:kill_frostmaw")], [XP(6)], ["b_ferrous"]),
    Q("b_umvuthi", "Praise the Sun", [A("mowziesmobs:kill_umvuthi")], [XP(8)], ["b_frostmaw"]),
    Q("b_sculptor", "You Must Believe", [A("mowziesmobs:sculptor_challenge")], [XP(8)], ["b_frostmaw"]),
    # Dungeons and Taverns minibosses
    Q("b_spider", "Detoxing the Toxic Lair", [A("nova_structures:adventure/kill_cave_spider_boss")], [XP(4)], ["b_intro"]),
    Q("b_breeze", "Freezing Breeze", [A("nova_structures:adventure/kill_breeze_boss")], [XP(4)], ["b_spider"]),
    Q("b_guardian", "Abysmally Ancient", [A("nova_structures:adventure/kill_guardian_boss")], [XP(5)], ["b_spider"]),
    Q("b_dnt_all", "Dungeon Master", [A("nova_structures:adventure/kill_all_minibosses")], [R("minecraft:diamond", 3), XP(10)], ["b_breeze", "b_guardian"], big=True),
    # Born in Chaos
    Q("b_bic_lord", "Last Night", [A("born_in_chaos_v1:pumpkin_lord")], [XP(6)], ["b_intro"],
      d=["Lord Pumpkinhead rides out on dark nights. Listen for the laughter."]),
    Q("b_bic_krampus", "Wrong Santa", [A("born_in_chaos_v1:wrong_santa")], [XP(6)], ["b_bic_lord"]),
    Q("b_bic_lifestealer", "Horror Under the Mantle", [A("born_in_chaos_v1:horror_underthe_mantle")], [XP(6)], ["b_bic_lord"]),
    # Block Factory's
    Q("b_bfb_yeti", "Lost in the Snow", [A("block_factorys_bosses:kill_yeti")], [XP(6)], ["b_intro"]),
    Q("b_bfb_sandworm", "The Beast Below", [A("block_factorys_bosses:kill_sandworm")], [XP(6)], ["b_bfb_yeti"]),
    Q("b_bfb_kraken", "Terror of the Depths", [A("block_factorys_bosses:kill_kraken")], [XP(8)], ["b_bfb_yeti"]),
    Q("b_bfb_knight", "Back Into Hell!", [A("block_factorys_bosses:kill_underworld_knight")], [XP(8)], ["b_bfb_sandworm"]),
    Q("b_bfb_dragon", "Dragon Slayer", [A("block_factorys_bosses:kill_dragon")], [R("minecraft:netherite_scrap", 1), XP(10)], ["b_bfb_knight"], big=True),
    # BOMD
    Q("b_lich", "Night Vanquisher", [A("bosses_of_mass_destruction:adventure/night_lich_defeat")], [XP(8)], ["b_intro"]),
    Q("b_blossom", "Extreme Weeding", [A("bosses_of_mass_destruction:adventure/void_blossom_defeat")], [XP(8)], ["b_lich"]),
    Q("b_gauntlet", "Through the Gauntlet", [A("bosses_of_mass_destruction:nether/gauntlet_defeat")], [XP(10)], ["b_lich"]),
    Q("b_obsidilith", "Obsidian Obliterator", [A("bosses_of_mass_destruction:end/obsidilith_defeat")], [R("minecraft:netherite_scrap", 1), XP(12)], ["b_gauntlet"], big=True),
    # Cataclysm
    Q("b_cat_golem", "Palette Swap", [A("cataclysm:kill_ender_golem")], [XP(5)], ["b_intro"]),
    Q("b_cat_monstrosity", "The Broken Nether's Warmachine", [A("cataclysm:kill_monstrosity")], [XP(10)], ["b_cat_golem"]),
    Q("b_cat_guardian", "Wasn't That a Shulker?", [A("cataclysm:kill_ender_guardian")], [XP(10)], ["b_cat_golem"]),
    Q("b_cat_ignis", "The Extinguished Fire", [A("cataclysm:kill_ignis")], [XP(12)], ["b_cat_monstrosity"]),
    Q("b_cat_harbinger", "The Thing of Ancient Civilization", [A("cataclysm:kill_harbinger")], [XP(12)], ["b_cat_guardian"]),
    Q("b_cat_leviathan", "A Multidimensional Predator", [A("cataclysm:kill_leviathan")], [XP(12)], ["b_cat_guardian"]),
    Q("b_cat_remnant", "Death Finds a Way", [A("cataclysm:kill_remnant")], [XP(10)], ["b_cat_golem"]),
    Q("b_cat_maledictus", "Crusade Against Curse", [A("cataclysm:kill_maledictus")], [XP(12)], ["b_cat_remnant"]),
    Q("b_cat_scylla", "The Calm After the Storm", [A("cataclysm:kill_scylla")], [XP(12)], ["b_cat_leviathan"]),
    Q("b_cat_all", "The Cataclysmfarer", [A("cataclysm:kill_all_bosses")], [R("minecraft:netherite_ingot"), XP(30)],
      ["b_cat_ignis", "b_cat_harbinger", "b_cat_maledictus", "b_cat_scylla"], big=True),
])

# ---------------------------------------------------------------- Exploration
chapter("explore", "Exploration", "adventure", "minecraft:filled_map", [
    Q("e_intro", "Pack a Map", [I("minecraft:map")], [R("minecraft:compass"), R("minecraft:spyglass")], big=True,
      s="The world is big. Go see it.",
      d=["Dragonhearth's world is full of villages, taverns, dungeons and ruins. Each find here pays a little reward.",
         "",
         "Lootr is installed, so every player gets their own loot from every chest. No need to race."]),
    Q("e_tavern", "Safe Haven", [A("nova_structures:adventure/find_tavern")], [R("minecraft:emerald", 6), XP(2)], ["e_intro"],
      d=["Taverns sell maps to more adventures."]),
    Q("e_tavern_quest", "Call for Adventure", [A("nova_structures:adventure/tavern_quest")], [XP(3)], ["e_tavern"]),
    Q("e_shrine", "A Major Trial of Strength", [A("nova_structures:adventure/find_shrine")], [XP(3)], ["e_intro"]),
    Q("e_swamp", "Bewitched", [A("nova_structures:adventure/find_swamp_village")], [XP(2)], ["e_intro"]),
    Q("e_hideout", "Hide and Seek", [A("nova_structures:adventure/loot_illager_hideout")], [XP(3)], ["e_shrine"]),
    Q("e_manor", "Mind Your Manors", [A("nova_structures:adventure/find_illager_manor")], [XP(3)], ["e_hideout"]),
    Q("e_mansion", "Deep in the Dark Woodland", [A("nova_structures:adventure/find_illager_mansion")], [XP(4)], ["e_manor"]),
    Q("e_illagers", "The Ill Manored", [A("nova_structures:adventure/find_all_illager_structures")], [R("minecraft:totem_of_undying"), XP(8)], ["e_mansion"], big=True),
    Q("e_citadel", "Frozen Remnants", [A("nova_structures:adventure/find_lone_citadel")], [XP(3)], ["e_shrine"]),
    Q("e_trident", "Breathtaking", [A("nova_structures:adventure/find_trident_trial_monument")], [XP(4)], ["e_swamp"]),
    Q("e_cat_factory", "Out-of-Place", [A("cataclysm:find_ancient_factory")], [XP(3)], ["e_intro"]),
    Q("e_cat_pyramid", "Desert Pyramid Revamped", [A("cataclysm:find_cursed_pyramid")], [XP(3)], ["e_cat_factory"]),
    Q("e_cat_city", "Sunken in the Sea", [A("cataclysm:find_sunken_city")], [XP(4)], ["e_cat_factory"]),
    Q("e_cat_prison", "Jail of Cold", [A("cataclysm:find_frosted_prison")], [XP(4)], ["e_cat_factory"]),
    Q("e_cat_acropolis", "Why in the Sky?", [A("cataclysm:find_acropolis")], [XP(4)], ["e_cat_city"]),
    Q("e_nether_hamlet", "The Learned Piglins", [A("nova_structures:nether/find_hamlet")], [XP(3)], ["e_intro"]),
    Q("e_nether_keep", "Concrete Halls", [A("nova_structures:nether/find_keep")], [XP(3)], ["e_nether_hamlet"]),
    Q("e_nether_port", "Port o' Magma", [A("nova_structures:nether/find_port")], [XP(3)], ["e_nether_hamlet"]),
    Q("e_cat_arena", "A Massive Arena", [A("cataclysm:find_burning_arena")], [XP(4)], ["e_nether_keep"]),
    Q("e_cat_forge", "Where the Monstrous Be Forged", [A("cataclysm:find_soul_black_smith")], [XP(4)], ["e_nether_keep"]),
    Q("e_end_castle", "Spied Eye", [A("nova_structures:end/find_end_castle")], [XP(5)], ["e_intro"]),
    Q("e_end_ship", "In Transit", [A("nova_structures:end/find_end_ship")], [XP(4)], ["e_end_castle"]),
    Q("e_cat_citadel", "Another Stronghold?!", [A("cataclysm:find_ruined_citadel")], [XP(4)], ["e_end_castle"]),
])

# ---------------------------------------------------------------- Twilight Forest
chapter("twilight", "Twilight Forest", "adventure", "twilightforest:twilight_portal_miniature_structure", [
    Q("t_enter", "Into the Twilight", [A("twilightforest:root")], [R("twilightforest:torchberries", 8), XP(3)], big=True,
      s="A forest of bosses",
      d=["Make a 2x2 pool of water ringed with flowers, then throw in a diamond to open the portal.",
         "",
         "The Twilight Forest is a chain of bosses. Each one unlocks the next area. Follow this chapter in order."]),
    Q("t_hunter", "The Silence of the Forest", [A("twilightforest:twilight_hunter")], [XP(1)], ["t_enter"]),
    Q("t_hill", "The Boots Are Mine!", [A("twilightforest:hill1")], [XP(2)], ["t_enter"]),
    Q("t_naga", "Time to Even the Scales", [A("twilightforest:progress_naga")], [R("twilightforest:naga_scale", 4), XP(5)], ["t_enter"], big=True),
    Q("t_naga_armor", "Naga Armorer", [A("twilightforest:naga_armors")], [XP(3)], ["t_naga"]),
    Q("t_lich", "Bring Out Your Dead", [A("twilightforest:progress_lich")], [XP(6)], ["t_naga"], big=True),
    Q("t_magic_map", "I Can See Forever", [A("twilightforest:magic_map")], [XP(2)], ["t_lich"]),
    Q("t_minoshroom", "Mighty Stroganoff", [A("twilightforest:progress_labyrinth")], [XP(6)], ["t_lich"], big=True),
    Q("t_hydra", "Hydra Slayer", [A("twilightforest:progress_hydra")], [R("minecraft:diamond", 2), XP(8)], ["t_minoshroom"], big=True),
    Q("t_knights", "Carminite Acclimation", [A("twilightforest:progress_knights")], [XP(6)], ["t_hydra"]),
    Q("t_urghast", "Tears of Fire", [A("twilightforest:progress_ur_ghast")], [XP(8)], ["t_knights"], big=True),
    Q("t_yeti", "Alpha Fur", [A("twilightforest:progress_yeti")], [XP(6)], ["t_lich"]),
    Q("t_snowqueen", "Clear Skies", [A("twilightforest:progress_glacier")], [XP(8)], ["t_yeti"], big=True),
    Q("t_troll", "I Wish for More Burning", [A("twilightforest:progress_troll")], [XP(6)], ["t_urghast", "t_snowqueen"]),
    Q("t_trophy", "Trophied Champion", [A("twilightforest:progress_trophy_pedestal")], [R("minecraft:netherite_scrap", 2), XP(10)], ["t_troll"], big=True),
    Q("t_uncraft", "A Step Too Far", [A("twilightforest:uncraft_uncrafting_table")], [XP(2)], ["t_enter"]),
])

# ---------------------------------------------------------------- Aether
chapter("aether", "The Aether", "adventure", "aether:aether_portal_frame", [
    Q("a_enter", "Hostile Paradise", [A("aether:enter_aether")], [R("minecraft:feather", 8), XP(3)], big=True,
      s="Islands in the sky",
      d=["Build a frame of glowstone and light it with a water bucket. Don't fall off the edge."]),
    Q("a_zanite", "Exotic Hardware", [A("aether:zanite")], [XP(2)], ["a_enter"]),
    Q("a_altar", "Do You Believe in Magic?", [A("aether:craft_altar")], [R("aether:ambrosium_shard", 8), XP(2)], ["a_zanite"]),
    Q("a_aercloud", "To Infinity and Beyond!", [A("aether:blue_aercloud")], [XP(1)], ["a_enter"]),
    Q("a_moa_egg", "Don't Count Your Moas", [A("aether:obtain_egg")], [XP(2)], ["a_enter"]),
    Q("a_incubate", "Until They Hatch!", [A("aether:incubate_moa")], [XP(3)], ["a_moa_egg"]),
    Q("a_bronze", "Like a Bossaru!", [A("aether:bronze_dungeon")], [XP(6)], ["a_altar"], big=True),
    Q("a_silver", "Dethroned", [A("aether:silver_dungeon")], [XP(8)], ["a_bronze"], big=True),
    Q("a_gold", "Extinguished", [A("aether:gold_dungeon")], [R("minecraft:diamond", 3), XP(10)], ["a_silver"], big=True),
    Q("a_gravitite", "Pink Is the New Blue", [A("aether:enchanted_gravitite")], [XP(4)], ["a_altar"]),
    Q("a_gravitite_armor", "Defying Gravity", [A("aether:gravitite_armor")], [XP(6)], ["a_gravitite"]),
    Q("a_sleep", "A Well Earned Rest", [A("aether:aether_sleep")], [XP(1)], ["a_enter"]),
])

# ---------------------------------------------------------------- Alex's Caves
chapter("caves", "Alex's Caves", "adventure", "alexscaves:cave_map", [
    Q("ac_root", "There Is a Secret World", [A("alexscaves:alexscaves/root")], [XP(1)], big=True,
      s="Six hidden cave biomes",
      d=["Rare, huge cave biomes hide deep underground. Cartographers sell Cave Biome Maps that point to them."]),
    Q("ac_map", "The Journey Begins", [A("alexscaves:alexscaves/cave_map")], [XP(2)], ["ac_root"]),
    Q("ac_magnetic", "Opposites Attract", [A("alexscaves:alexscaves/discover_magnetic_caves")], [XP(4)], ["ac_map"]),
    Q("ac_primordial", "The Cave That Time Forgot", [A("alexscaves:alexscaves/discover_primordial_caves")], [XP(4)], ["ac_map"]),
    Q("ac_toxic", "Radiation Vibe", [A("alexscaves:alexscaves/discover_toxic_caves")], [XP(4)], ["ac_map"]),
    Q("ac_abyss", "Beyond the Sea", [A("alexscaves:alexscaves/discover_abyssal_chasm")], [XP(4)], ["ac_map"]),
    Q("ac_forlorn", "Forlornliest Day of My Life", [A("alexscaves:alexscaves/discover_forlorn_hollows")], [XP(4)], ["ac_map"]),
    Q("ac_candy", "Pure Imagination", [A("alexscaves:alexscaves/discover_candy_cavity")], [XP(4)], ["ac_map"]),
    Q("ac_magnetron", "Magnetron No More", [A("alexscaves:alexscaves/defeat_magnetron")], [XP(8)], ["ac_magnetic"]),
    Q("ac_dino", "Life Finds a Way", [A("alexscaves:alexscaves/discover_dinosaur")], [XP(2)], ["ac_primordial"]),
    Q("ac_tame_raptor", "Clever Girl", [A("alexscaves:alexscaves/tame_vallumraptor")], [XP(4)], ["ac_dino"]),
    Q("ac_luxtructo", "The End... of the Beginning", [A("alexscaves:alexscaves/defeat_luxtructosaurus")], [R("minecraft:diamond", 3), XP(12)], ["ac_dino"], big=True),
    Q("ac_sub", "Captain Nemo", [A("alexscaves:alexscaves/ride_submarine")], [XP(4)], ["ac_abyss"]),
    Q("ac_forsaken", "Demonslayer", [A("alexscaves:alexscaves/defeat_forsaken")], [R("minecraft:diamond", 3), XP(12)], ["ac_forlorn"], big=True),
    Q("ac_tremorzilla", "King of Monsters", [A("alexscaves:alexscaves/tame_tremorzilla")], [XP(15)], ["ac_toxic"], big=True),
    Q("ac_candicorn", "Rainbows and Candicorns", [A("alexscaves:alexscaves/tame_candicorn")], [XP(4)], ["ac_candy"]),
])


# Player-voice descriptions (descs2) replace every quest's text.
from descs2 import D as _D
for _ch in CHAPTERS:
    for _q in _ch["q"]:
        if _q["k"] in _D:
            _lines = []
            for _p in _D[_q["k"]]:
                if _lines:
                    _lines.append("")
                _lines.append(_p)
            _q["d"] = _lines
