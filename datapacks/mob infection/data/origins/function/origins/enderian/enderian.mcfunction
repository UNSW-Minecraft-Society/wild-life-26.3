execute if entity @s[scores={use_ender_pearl=1..}] run function origins:origins/enderian/enderian_teleport

execute at @s unless predicate origins:has_rain_protection positioned ~ ~1.5 ~ if predicate origins:can_see_sky if predicate origins:is_raining unless biome ~ ~ ~ #origins:rainless_biomes if dimension minecraft:overworld run function origins:origins/enderian/enderian_damage

execute at @s if predicate origins:waterlogged_no_offset unless predicate origins:in_boat run function origins:origins/enderian/enderian_damage

execute at @s if entity @e[distance=..10,predicate=origins:wearing_pumpkin] run effect give @s blindness 3 1 true

execute as @s if score @s has_pearl matches 2.. run clear @s ender_pearl[custom_data~{"origins":{"id":"enderian_pearl"}}] 1
execute as @s run execute store result score @s has_pearl run clear @s ender_pearl[custom_data~{"origins":{"id":"enderian_pearl"}}] 0

execute if score @s time_died matches 1.. if score @s time_died matches ..1 run give @s ender_pearl[custom_name={"color":"light_purple","italic":false,"text":"Enderian Pearl"},enchantments={"minecraft:vanishing_curse":1},tooltip_display={hidden_components:["enchantments"]},max_stack_size=1,custom_data={origins:{id:"enderian_pearl"}}] 1


attribute @s minecraft:scale base set 1.5
attribute @s minecraft:max_health base set 30
attribute @s minecraft:block_interaction_range base set 5
attribute @s minecraft:entity_interaction_range base set 3.5