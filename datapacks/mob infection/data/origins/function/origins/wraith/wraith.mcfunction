execute if predicate origins:is_sneaking run function origins:origins/wraith/wraith_is_sneaking
execute unless predicate origins:is_sneaking if score @s wraith_cooldown matches 1.. run scoreboard players remove @s wraith_cooldown 1
execute unless predicate origins:is_sneaking if score @s wraith_cooldown matches 1.. run effect clear @s invisibility
execute unless predicate origins:is_sneaking if score @s wraith_cooldown matches 0 run effect clear @s hunger

execute if score @s wraith_cooldown matches 1..2 at @s run particle dust{color:[0.22,0.22,0.22],scale:3} ~ ~1 ~ 0.25 0.5 0.25 1 10 normal

scoreboard players add @s wraith_cooldown 0 

attribute @s minecraft:max_health base set 18
attribute @s minecraft:sneaking_speed base set 1 