advancement revoke @s only mobinfection:spider_infection
function origins:reset_origin
tellraw @s [{bold:true,"text":"You are now a "}, {"text":"Spider", color:dark_red}, {"text":"!"}]
scoreboard players set @s og_team 0
tag @s add spiders
schedule function mobinfection:init/spider_join 1 replace