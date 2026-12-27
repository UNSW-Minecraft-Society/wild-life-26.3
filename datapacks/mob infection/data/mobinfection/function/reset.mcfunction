team remove endermen
team remove creepers
team remove skeletons
team remove spiders
team remove zombies

tag @a remove infect
tag @a remove creepers
tag @a remove endermen
tag @a remove skeletons
tag @a remove zombies
tag @a remove spiders

execute as @a run function origins:reset_origin

scoreboard objectives remove events.on_join
scoreboard objectives remove teams_id
scoreboard objectives remove og_team
scoreboard objectives remove gamestate
schedule clear mobinfection:award_points_ongoing
schedule clear mobinfection:init/create_teams
schedule clear mobinfection:init/team_id_loop
schedule clear mobinfection:init/assign_teams
schedule clear mobinfection:msg/team_msg
schedule clear mobinfection:abilities/creeper
schedule clear mobinfection:abilities/enderman
schedule clear mobinfection:abilities/skeleton
schedule clear mobinfection:abilities/spider
schedule clear mobinfection:abilities/zombie
schedule clear mobinfection:init/spider_join
schedule clear mobinfection:init/skeleton_join
schedule clear mobinfection:init/creeper_join
schedule clear mobinfection:init/enderman_join
schedule clear mobinfection:init/zombie_join