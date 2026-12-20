advancement revoke @s only mobinfection:zombie_infection
function origins:reset_origin
tellraw @s [{bold:true,"text":"You are now a "}, {"text":"Zombie", color:dark_green}, {"text":"!"}]
scoreboard players set @s og_team 0
tag @s add zombies
schedule function mobinfection:init/zombie_join 1 replace