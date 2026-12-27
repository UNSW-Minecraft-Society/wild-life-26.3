execute as @a unless score @s events.on_join = @s events.on_join run function #events:on_first_join
execute as @a if score @s events.on_join matches 1.. run function #events:on_join
