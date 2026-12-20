execute as @s store result score @s teams_id run random value 0..4
scoreboard players operation @s teams_id %= $no_of_teams teams_id

execute if entity @s[scores={teams_id=0}] run team join endermen
execute if entity @s[scores={teams_id=1}] run team join skeletons
execute if entity @s[scores={teams_id=2}] run team join creepers
execute if entity @s[scores={teams_id=3}] run team join zombies
execute if entity @s[scores={teams_id=4}] run team join spiders