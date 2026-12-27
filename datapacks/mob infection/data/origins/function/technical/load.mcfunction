############################
#     Origins Datapack     #
#    - FlamingTaco113 -    #
############################

scoreboard objectives add time_died minecraft.custom:minecraft.time_since_death
scoreboard objectives add has_spawn_point dummy
scoreboard objectives add origins.player_id dummy

function origins:interactions/interactions_load

function origins:origins/enderian/enderian_load
function origins:origins/wraith/wraith_load
function origins:origins/blazeborn/blazeborn_load