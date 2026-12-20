execute as @a store result score @s flowers if items entity limbo_carlossey container.* #minecraft:flowers

execute as @a[scores={flowers=0}] run attribute @s minecraft:movement_speed base set 0.1
execute as @a[scores={flowers=1..64}] run attribute @s minecraft:movement_speed base set 0.2
execute as @a[scores={flowers=65..128}] run attribute @s minecraft:movement_speed base set 0.3
execute as @a[scores={flowers=129..192}] run attribute @s minecraft:movement_speed base set 0.4
execute as @a[scores={flowers=193..256}] run attribute @s minecraft:movement_speed base set 0.5
execute as @a[scores={flowers=257..320}] run attribute @s minecraft:movement_speed base set 0.6
execute as @a[scores={flowers=321..384}] run attribute @s minecraft:movement_speed base set 0.7
execute as @a[scores={flowers=385..448}] run attribute @s minecraft:movement_speed base set 0.8
execute as @a[scores={flowers=449..512}] run attribute @s minecraft:movement_speed base set 0.9
execute as @a[scores={flowers=513..576}] run attribute @s minecraft:movement_speed base set 1.0
execute as @a[scores={flowers=577..640}] run attribute @s minecraft:movement_speed base set 1.1
execute as @a[scores={flowers=641..704}] run attribute @s minecraft:movement_speed base set 1.2
execute as @a[scores={flowers=705..768}] run attribute @s minecraft:movement_speed base set 1.3
execute as @a[scores={flowers=767..832}] run attribute @s minecraft:movement_speed base set 1.4
execute as @a[scores={flowers=833..896}] run attribute @s minecraft:movement_speed base set 1.5
execute as @a[scores={flowers=897..960}] run attribute @s minecraft:movement_speed base set 1.6
execute as @a[scores={flowers=961..1024}] run attribute @s minecraft:movement_speed base set 1.7


schedule function flowersbloom:extra/flowercount 1s