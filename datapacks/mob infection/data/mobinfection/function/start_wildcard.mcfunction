function mobinfection:init/init_players
function mobinfection:award_points_ongoing
schedule function mobinfection:init/create_teams 1s append
schedule function mobinfection:init/team_id_loop 1.5s append
schedule function mobinfection:init/assign_teams 2s append
schedule function mobinfection:msg/welcome_msg 3s append
schedule function mobinfection:init/give_abilities 3s append
scoreboard players set infection_start gamestate 1