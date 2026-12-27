clear @s ender_pearl[custom_data~{"origins":{"id":"enderian_pearl"}}]
give @s ender_pearl[custom_name={"color":"light_purple","italic":false,"text":"Enderian Pearl"},enchantments={"minecraft:vanishing_curse":1},tooltip_display={hidden_components:["enchantments"]},max_stack_size=1,custom_data={origins:{id:"enderian_pearl"}}] 1
advancement grant @s only origins:origins/enderian_use_pearl
scoreboard players set @s use_ender_pearl 0
effect give @s regeneration 3 2 true