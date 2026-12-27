execute as @a[scores={og_team=1}] run function mobinfection:give_points
execute if score infection_start gamestate matches 1 run schedule function mobinfection:award_points_ongoing 180s