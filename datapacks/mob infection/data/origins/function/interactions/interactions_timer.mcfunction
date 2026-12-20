execute as @e[tag=originsdp.interaction] if score @s interactions_timer matches 2.. run kill @s
execute as @e[tag=originsdp.interaction] run scoreboard players add @s interactions_timer 1