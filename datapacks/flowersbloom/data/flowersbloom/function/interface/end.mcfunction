# ends game, run after this event has finished
# remove side effects on players and other event specific things, otherwise feel free to leave this empty

tellraw @a {"text": "Festival Nights has ended", "color": "gold"}

scoreboard players set started FestivalNights 0

kill @e[tag=firework_loop]
kill @e[tag=firework_loop2]