advancement revoke @s only origins:spider_hit
execute as @e[type=!#origins:targets,distance=..5,nbt=!{HurtTime:0s}] at @s run fill ~ ~ ~ ~ ~ ~ cobweb replace #minecraft:air
advancement grant @s only origins:origins/spider_cobweb