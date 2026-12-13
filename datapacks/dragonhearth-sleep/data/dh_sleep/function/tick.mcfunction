scoreboard players set #n dh_sleep 0
scoreboard players set #k dh_sleep 0
execute as @a[gamemode=!spectator] at @s if dimension minecraft:overworld run scoreboard players add #n dh_sleep 1
execute as @a[gamemode=!spectator] at @s if dimension minecraft:overworld if data entity @s SleepingX run scoreboard players add #k dh_sleep 1
# only fast-forward at night (day time 12000-23999); never during the day (hammock naps, daytime storms)
execute store result score #dt dh_sleep run time query daytime
scoreboard players set #fast dh_sleep 0
execute if score #dt dh_sleep matches 12000..23999 if score #k dh_sleep matches 1.. if score #k dh_sleep < #n dh_sleep run scoreboard players set #fast dh_sleep 1
execute if score #fast dh_sleep matches 1 run function dh_sleep:advance
# Day length itself (3x) is set by Dragonhearth Tweaks through NeoForge's day speed, not here.
