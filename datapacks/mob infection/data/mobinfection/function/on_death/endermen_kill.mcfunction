advancement revoke @s only mobinfection:enderman_infection
function origins:reset_origin
tellraw @s [{bold:true,"text":"You are now an "}, {"text":"Enderman", color:dark_purple}, {"text":"!"}]
scoreboard players set @s og_team 0
tag @s add endermen
schedule function mobinfection:init/enderman_join 1 replace