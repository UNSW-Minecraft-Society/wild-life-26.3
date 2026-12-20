team add endermen
team add skeletons
team add creepers
team add zombies
team add spiders

team modify endermen color dark_purple
team modify creepers color green
team modify skeletons color gray
team modify spiders color dark_red
team modify zombies color dark_green

scoreboard objectives add teams_id dummy
scoreboard players set @a[tag=infect] teams_id -1
scoreboard players set $current_id teams_id -1
scoreboard players set $no_of_teams teams_id 5