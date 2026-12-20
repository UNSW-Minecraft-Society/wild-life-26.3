execute as @r run summon marker ~ ~ ~ {Tags:["flowerring","unspread"]}

spreadplayers ~ ~ 50 50 true @e[tag=unspread]

tag @e[tag=flowerring] remove unspread

schedule function flowersbloom:extra/flowerring_spread 60s