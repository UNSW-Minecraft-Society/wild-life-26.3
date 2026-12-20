execute at @r run spreadplayers ~ ~ 3 120 false @e[tag=wild_flowers]

schedule function flowersbloom:extra/flower_loop 1s

execute store result score flowers FlowerRNG run random value 1..182

#Wild Flowers Spawn
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 1..10 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:azure_bluet
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 11..20 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:red_tulip
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 21..30 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:orange_tulip
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 31..40 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:white_tulip
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 41..50 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:pink_tulip
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 51..60 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:oxeye_daisy
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 61..70 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:cornflower
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 71..80 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:lily_of_the_valley
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 81..90 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:torchflower
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 91..100 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:cactus_flower
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 101..110 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:wildflowers
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 111..120 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:sweet_berry_bush
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 121..130 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:poppy
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 131..140 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:dandelion
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 141..150 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:blue_orchid
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 151..160 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:allium
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 161..170 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:red_shrub
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 171..180 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:warped_roots

#rare spawns
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 181 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:bamboo_sapling
execute at @e[tag=wild_flowers] if score flowers FlowerRNG matches 182 if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:cherry_sapling


#Special Flowers Spawn
execute at @n[tag=flowers_blue_core] run spreadplayers ~ ~ 3 20 false @e[tag=flowers_blue_spreader1]
execute at @n[tag=flowers_blue_core] run spreadplayers ~ ~ 3 100 false @e[tag=blue_flowers]

execute at @e[tag=flowers_blue_spreader1] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:pitcher_plant
execute at @e[tag=flowers_blue_spreader1] if block ~ ~ ~ minecraft:pitcher_plant if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~1 ~ minecraft:pitcher_plant[half=upper]

execute at @n[tag=flowers_blue_spreader2] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:blue_orchid
execute at @n[tag=flowers_blue_spreader3] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:cornflower
execute at @n[tag=flowers_blue_spreader4] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:warped_roots

#Red Flowers Spawn
execute at @n[tag=flowers_red_core] run spreadplayers ~ ~ 3 20 false @e[tag=flowers_red_spreader1]
execute at @n[tag=flowers_red_core] run spreadplayers ~ ~ 3 100 false @e[tag=red_flowers]

execute at @e[tag=flowers_red_spreader1] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:rose_bush
execute at @e[tag=flowers_red_spreader1] if block ~ ~ ~ minecraft:rose_bush if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~1 ~ minecraft:rose_bush[half=upper]

execute at @n[tag=flowers_red_spreader2] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:red_tulip
execute at @n[tag=flowers_red_spreader3] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:poppy
execute at @n[tag=flowers_red_spreader4] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:crimson_roots


#Special Flowers Spawn
execute at @n[tag=flowers_black_core] run spreadplayers ~ ~ 3 20 false @e[tag=flowers_black_spreader1]
execute at @n[tag=flowers_black_core] run spreadplayers ~ ~ 3 45 false @e[tag=black_flowers]

execute at @e[tag=flowers_black_spreader1] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:closed_eyeblossom
execute at @n[tag=flowers_black_spreader2] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:open_eyeblossom
execute at @n[tag=flowers_black_spreader3] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:wither_rose
execute at @n[tag=flowers_black_spreader4] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:firefly_bush
execute at @n[tag=flowers_black_spreader5] if block ~ ~ ~ air if block ~ ~-1 ~ #minecraft:sniffer_diggable_block run setblock ~ ~ ~ minecraft:dead_bush


