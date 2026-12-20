execute as @a[team=GreenLife] run scoreboard players add @s Points 1
execute as @a[scores={DeathTracker=1}] run team join RedLife @s
execute as @a[scores={DeathTracker=1}] run scoreboard players set @s DeathTracker 0
item fill entity @a armor.head with air

schedule function wildlife:testing/timeloop 1s