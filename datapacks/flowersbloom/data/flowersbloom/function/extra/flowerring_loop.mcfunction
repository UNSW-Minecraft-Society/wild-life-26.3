execute at @e[tag=flowerring] run particle minecraft:cherry_leaves ~ ~2 ~
execute as @e[tag=flowerring] at @s if entity @n[type=player,distance=..1] run wildlife points add @n[type=player] 100
execute as @e[tag=flowerring] at @s if entity @n[type=player,distance=..1] run kill @s

schedule function flowersbloom:extra/flowerring_loop 5t