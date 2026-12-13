# total speed (thousandths of a tick per tick) = 6056 * (n - 1) / (n - k)
scoreboard players operation #tot dh_sleep = #n dh_sleep
scoreboard players remove #tot dh_sleep 1
scoreboard players operation #tot dh_sleep *= #rate dh_sleep
scoreboard players operation #d dh_sleep = #n dh_sleep
scoreboard players operation #d dh_sleep -= #k dh_sleep
scoreboard players operation #tot dh_sleep /= #d dh_sleep
# the game itself already adds 1/3 of a tick (3x day length, see Dragonhearth Tweaks), so we add the rest
scoreboard players operation #r dh_sleep = #tot dh_sleep
scoreboard players remove #r dh_sleep 333
scoreboard players operation #acc dh_sleep += #r dh_sleep
scoreboard players operation #t dh_sleep = #acc dh_sleep
scoreboard players operation #t dh_sleep /= #1000 dh_sleep
scoreboard players operation #acc dh_sleep %= #1000 dh_sleep
# never go past sunrise (day time 24000 = 6:00 AM), even if players stay in bed during rain or a storm
scoreboard players set #left dh_sleep 24000
scoreboard players operation #left dh_sleep -= #dt dh_sleep
execute if score #t dh_sleep > #left dh_sleep run scoreboard players operation #t dh_sleep = #left dh_sleep
execute if score #t dh_sleep matches 1.. store result storage dh_sleep:tmp t int 1 run scoreboard players get #t dh_sleep
execute if score #t dh_sleep matches 1.. run function dh_sleep:time_add with storage dh_sleep:tmp
# countdown on the action bar, refreshed every 10 ticks
scoreboard players add #clk dh_sleep 1
scoreboard players operation #c dh_sleep = #clk dh_sleep
scoreboard players operation #c dh_sleep %= #10 dh_sleep
execute if score #c dh_sleep matches 0 run function dh_sleep:show
