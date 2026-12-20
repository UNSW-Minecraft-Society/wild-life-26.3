execute if entity @s[tag=blazeborn,nbt=!{SelectedItem:{}}] if predicate origins:is_sneaking if score @s blazeborn_cooldown matches ..1 at @s run function origins:origins/blazeborn/blazeborn_interaction

execute if score @s blazeborn_cooldown matches 1.. run scoreboard players remove @s blazeborn_cooldown 1

execute at @s run function origins:origins/blazeborn/shoot_3

execute at @s unless predicate origins:has_rain_protection positioned ~ ~1 ~ if predicate origins:can_see_sky if predicate origins:is_raining unless biome ~ ~ ~ #origins:rainless_biomes if dimension minecraft:overworld run function origins:origins/blazeborn/blazeborn_damage
execute at @s if predicate origins:waterlogged_no_offset unless predicate origins:in_boat run function origins:origins/blazeborn/blazeborn_damage

effect give @s minecraft:fire_resistance infinite 0 true
effect clear @s minecraft:poison
effect clear @s minecraft:hunger