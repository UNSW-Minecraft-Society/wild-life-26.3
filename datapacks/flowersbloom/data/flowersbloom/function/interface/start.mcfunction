# starts wildcard, runs after initialise
# be sure to switch your flag for whether game has started

tellraw @a {"text": "Flowers Bloom has started", "color": "gold"}

scoreboard players set started FlowersBloom 1

function wildlife:general/showtitle

summon marker ~ ~ ~ {Tags:["wild_flowers"]}
summon marker ~ ~ ~ {Tags:["wild_flowers"]}
summon marker ~ ~ ~ {Tags:["wild_flowers"]}
summon marker ~ ~ ~ {Tags:["wild_flowers"]}
summon marker ~ ~ ~ {Tags:["wild_flowers"]}
summon marker ~ ~ ~ {Tags:["wild_flowers"]}
summon marker ~ ~ ~ {Tags:["wild_flowers"]}
summon marker ~ ~ ~ {Tags:["wild_flowers"]}
summon marker ~ ~ ~ {Tags:["wild_flowers"]}
summon marker ~ ~ ~ {Tags:["wild_flowers"]}


summon marker ~ ~ ~ {Tags:["flowers_blue_core","flower_core"]}
summon marker ~ ~ ~ {Tags:["flowers_blue_spreader1"]}
summon marker ~ ~ ~ {Tags:["flowers_blue_spreader2","blue_flowers"]}
summon marker ~ ~ ~ {Tags:["flowers_blue_spreader3","blue_flowers"]}
summon marker ~ ~ ~ {Tags:["flowers_blue_spreader4","blue_flowers"]}


summon marker ~ ~ ~ {Tags:["flowers_red_core","flower_core"]}
summon marker ~ ~ ~ {Tags:["flowers_red_spreader1"]}
summon marker ~ ~ ~ {Tags:["flowers_red_spreader2","red_flowers"]}
summon marker ~ ~ ~ {Tags:["flowers_red_spreader3","red_flowers"]}
summon marker ~ ~ ~ {Tags:["flowers_red_spreader4","red_flowers"]}

summon marker ~ ~ ~ {Tags:["flowers_black_core","flower_core"]}
summon marker ~ ~ ~ {Tags:["flowers_black_spreader1"]}
summon marker ~ ~ ~ {Tags:["flowers_black_spreader2","black_flowers"]}
summon marker ~ ~ ~ {Tags:["flowers_black_spreader3","black_flowers"]}
summon marker ~ ~ ~ {Tags:["flowers_black_spreader4","black_flowers"]}
summon marker ~ ~ ~ {Tags:["flowers_black_spreader5","black_flowers"]}


spreadplayers ~ ~ 50 250 false @e[tag=flower_core]

schedule function flowersbloom:extra/flower_loop 1s
schedule function flowersbloom:extra/flowercount 1s
schedule function flowersbloom:extra/flowerring_loop 1s
schedule function flowersbloom:extra/flowerring_spread 1s