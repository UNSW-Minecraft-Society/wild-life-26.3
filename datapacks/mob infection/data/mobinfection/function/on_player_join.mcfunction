execute if entity @s[tag=!infect] run function mobinfection:init/random_team_join
execute if entity @s[tag=!infect] run scoreboard players set @s og_team 1
tag @s add infect
tellraw @s {"text":"☆ Welcome to Mob Infection ☆", bold:true}
tellraw @s [{"text":"☆ \s ☆ \s ☆"}]
tellraw @s [{"text":"☆ ", bold:true}, {"text": "Kill other players to convert them to your team and earn points.", bold:false}]
tellraw @s [{"text":"☆ \s ☆ \s ☆"}]
tellraw @s [{"text":"☆ ", bold:true}, {"text":"Gain more points the longer you are on your original team.", bold:false}]
tellraw @s [{"text":"☆ \s ☆ \s ☆"}]
tellraw @s [{"text":"☆ ", bold:true}, {"text":"The team with the largest number of players by the end of the session win XXX points.", bold:false}]
tellraw @s [{"text":"☆ \s ☆ \s ☆"}]
tellraw @s[team=endermen] [{"text":"You are an", italic:true, color:gray}, {"text":" Enderman", color:"dark_purple", bold:true, italic:true}, {"text":".", bold:false}]
tellraw @s[team=skeletons] [{"text":"You are a", italic:true, color:gray}, {"text":" Skeleton", color:"gray", bold:true}, {"text":".", bold:false}]
tellraw @s[team=creepers] [{"text":"You are a", italic:true, color:gray}, {"text":" Creeper", color:"green", bold:true}, {"text":".", bold:false}]
tellraw @s[team=zombies] [{"text":"You are a", italic:true, color:gray}, {"text":" Zombie", color:"dark_green", bold:true}, {"text":".", bold:false}]
tellraw @s[team=spiders] [{"text":"You are a", italic:true, color:gray}, {"text":" Spider", color:"dark_red", bold:true}, {"text":".", bold:false}]