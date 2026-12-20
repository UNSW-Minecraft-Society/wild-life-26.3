# assign id for each player
# modulo by 5 and assign each number a mob

execute as @a[tag=infect] run scoreboard players operation @s teams_id %= $no_of_teams teams_id
execute as @a[scores={teams_id=0}] run team join endermen
execute as @a[scores={teams_id=1}] run team join skeletons
execute as @a[scores={teams_id=2}] run team join creepers
execute as @a[scores={teams_id=3}] run team join zombies
execute as @a[scores={teams_id=4}] run team join spiders