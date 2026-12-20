advancement revoke @s only mobinfection:creeper_infection
tellraw @s [{bold:true,"text":"You are now a "}, {"text":"Creeper", color:green}, {"text":"!"}]
scoreboard players set @s og_team 0
tag @s add creepers
schedule function mobinfection:init/creeper_join 1 replace