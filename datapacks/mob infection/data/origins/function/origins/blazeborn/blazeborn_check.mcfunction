advancement revoke @s only origins:right_click_blazeborn
execute if entity @s[tag=blazeborn] if score @s blazeborn_cooldown matches ..1 run scoreboard players set @s blazeborn_cooldown 120