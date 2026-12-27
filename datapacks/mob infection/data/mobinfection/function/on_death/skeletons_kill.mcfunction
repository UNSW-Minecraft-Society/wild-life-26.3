advancement revoke @s only mobinfection:skeleton_infection
function origins:reset_origin
tellraw @s [{bold:true,"text":"You are now a "}, {"text":"Skeleton", color:gray}, {"text":"!"}]
scoreboard players set @s og_team 0
tag @s add skeletons
schedule function mobinfection:init/skeleton_join 1 replace