# Seconds until sleepers wake. In clear weather players wake at day time 23460.
execute store result score #dt dh_sleep run time query daytime
execute if score #dt dh_sleep matches ..11999 run return 0
scoreboard players set #rem dh_sleep 23460
scoreboard players operation #rem dh_sleep -= #dt dh_sleep
execute if score #rem dh_sleep matches ..0 run return 0
# seconds = rem / (tot / 1000 * 20) = rem * 50 / tot, rounded up
scoreboard players operation #s dh_sleep = #rem dh_sleep
scoreboard players operation #s dh_sleep *= #50 dh_sleep
scoreboard players operation #s dh_sleep += #tot dh_sleep
scoreboard players remove #s dh_sleep 1
scoreboard players operation #s dh_sleep /= #tot dh_sleep
execute as @a[gamemode=!spectator] at @s if dimension minecraft:overworld if data entity @s SleepingX run title @s actionbar [{"text":"☾ Morning in ","color":"gold"},{"score":{"name":"#s","objective":"dh_sleep"},"color":"yellow"},{"text":" seconds","color":"gold"}]
