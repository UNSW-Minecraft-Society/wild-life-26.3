execute as @s store result score @s teams_id run random value 0..4
scoreboard players operation @s teams_id %= $no_of_teams teams_id

execute if entity @s[scores={teams_id=0}] run tag @s add endermen
execute if entity @s[scores={teams_id=0}] as @s run function mobinfection:init/enderman_join
execute if entity @s[scores={teams_id=1}] run tag @s add skeletons
execute if entity @s[scores={teams_id=1}] as @s run function mobinfection:init/skeleton_join
execute if entity @s[scores={teams_id=2}] run tag @s add creepers
execute if entity @s[scores={teams_id=2}] as @s run function mobinfection:init/creeper_join
execute if entity @s[scores={teams_id=3}] run tag @s add zombies
execute if entity @s[scores={teams_id=3}] as @s run function mobinfection:init/zombie_join
execute if entity @s[scores={teams_id=4}] run tag @s add spiders
execute if entity @s[scores={teams_id=4}] as @s run function mobinfection:init/spider_join