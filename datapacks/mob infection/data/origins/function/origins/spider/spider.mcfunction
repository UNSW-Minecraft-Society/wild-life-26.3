attribute @s minecraft:max_health base set 14
effect clear @s minecraft:poison
effect give @s minecraft:weaving infinite 0 true
execute if predicate origins:is_sneaking run function origins:origins/spider/spider_climb_check
