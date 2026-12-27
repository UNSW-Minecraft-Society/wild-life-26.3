execute store result storage origins:temp player.id int 1 run scoreboard players get @s origins.player_id
tag @s remove blazeborn
tag @s remove enderian
tag @s remove spider
tag @s remove wraith
tag @s remove giant
effect clear @s

attribute @s minecraft:max_health base reset
attribute @s minecraft:scale base reset
attribute @s minecraft:movement_speed base reset
attribute @s minecraft:gravity base reset
attribute @s minecraft:block_interaction_range base reset
attribute @s minecraft:entity_interaction_range base reset
attribute @s minecraft:step_height base reset
attribute @s minecraft:submerged_mining_speed base reset
attribute @s minecraft:block_break_speed base reset
attribute @s minecraft:jump_strength modifier remove giant_jump
attribute @s minecraft:safe_fall_distance base reset
attribute @s minecraft:jump_strength base reset
attribute @s minecraft:attack_damage base reset
attribute @s minecraft:sneaking_speed base set 0.3

scoreboard players set @s wraith_cooldown 0