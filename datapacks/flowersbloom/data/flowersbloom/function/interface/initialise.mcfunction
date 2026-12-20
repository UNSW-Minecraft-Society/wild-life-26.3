# setup scoreboard, teams, and other important things that your datapacks needs to work
# do not run anything from here, the plugin will automatically do this

# for testing use your terminate function, then run this, then start

tellraw @a {"text": "Flowers Bloom has initialised", "color": "gold"}


scoreboard players set FlowersBloom example 0
scoreboard objectives add FlowerRNG dummy
scoreboard objectives add flowers dummy "Flowers Held"

