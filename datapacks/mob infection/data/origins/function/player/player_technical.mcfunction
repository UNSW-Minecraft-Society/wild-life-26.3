scoreboard players add @s blazeborn_cooldown 0
scoreboard players add @s wraith_cooldown 0
execute if entity @s[scores={time_died=100..}] run scoreboard players set @s time_died 10
clear @s[tag=!enderian] ender_pearl[custom_name={"color":"light_purple","italic":false,"text":"Enderian Pearl"},enchantments={"minecraft:vanishing_curse":1},tooltip_display={hidden_components:["enchantments"]}] 1