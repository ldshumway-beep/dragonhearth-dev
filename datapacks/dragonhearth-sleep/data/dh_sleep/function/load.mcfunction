# Dragonhearth sleep timer
# A full night (~10900 ticks) takes 90 s with one sleeper. Each extra sleeper takes an equal share off:
#   time = 90 s * (players - sleepers) / (players - 1)
# When every overworld player is asleep, vanilla skips the night as normal.
# Sleepers see a "Morning in N seconds" countdown on the action bar.
# Only runs at night (day time 12000-23999) and stops exactly at 6:00 AM.
# Days and nights are three times as long (60-minute cycle); Dragonhearth Tweaks sets that through NeoForge.
scoreboard objectives add dh_sleep dummy
scoreboard players set #1000 dh_sleep 1000
scoreboard players set #10 dh_sleep 10
scoreboard players set #50 dh_sleep 50
scoreboard players set #24000 dh_sleep 24000
# 10900 ticks / (20 ticks/s * 90 s) = 6.056x speed, kept in thousandths
scoreboard players set #rate dh_sleep 6056
gamerule playersSleepingPercentage 100
