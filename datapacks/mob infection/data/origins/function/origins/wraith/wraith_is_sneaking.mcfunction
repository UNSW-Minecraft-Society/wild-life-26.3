scoreboard players add @s wraith_cooldown 1
effect give @s invisibility 1 0 true
effect give @s hunger 10 35 true
execute if predicate origins:is_sneaking if score @s wraith_cooldown matches 400.. at @s run particle dust{color:[0.22,0.22,0.22],scale:3} ~ ~1 ~ 0.1 0.5 0.1 1 3 normal
execute if predicate origins:is_sneaking if score @s wraith_cooldown matches 400.. run advancement grant @s only origins:origins/wraith_show
advancement grant @s only origins:origins/wraith_use