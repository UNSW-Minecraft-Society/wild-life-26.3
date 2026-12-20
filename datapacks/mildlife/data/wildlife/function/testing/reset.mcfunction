scoreboard objectives remove DeathTracker
scoreboard objectives remove Points
team remove GreenLife 
team remove RedLife 

scoreboard objectives add Points dummy Points
scoreboard objectives add DeathTracker deathCount "Death Tracker"

team add GreenLife "Green Players"
team add RedLife "Red Players"

team modify GreenLife friendlyFire false
team modify GreenLife color green
team modify RedLife color red

team modify GreenLife prefix "[G] "
team modify RedLife prefix "[R] "

scoreboard objectives setdisplay sidebar Points

gamerule keep_inventory true

team join GreenLife @a