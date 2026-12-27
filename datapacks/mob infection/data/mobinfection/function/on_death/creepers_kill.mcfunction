advancement revoke @s only mobinfection:creeper_infection
function origins:reset_origin
tellraw @s [{bold:true,"text":"You are now a "}, {"text":"Blaze", color:gold}, {"text":"!"}]
scoreboard players set @s og_team 0
tag @s add creepers
schedule function mobinfection:init/creeper_join 1 replace