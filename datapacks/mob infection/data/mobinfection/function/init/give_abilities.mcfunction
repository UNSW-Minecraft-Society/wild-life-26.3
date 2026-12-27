schedule function mobinfection:abilities/enderman 2 append
schedule function mobinfection:abilities/skeleton 2 append
schedule function mobinfection:abilities/creeper 2 append
schedule function mobinfection:abilities/zombie 2 append
schedule function mobinfection:abilities/spider 2 append

execute as @a[team=endermen] run function origins:choose_origin/origins/enderian
execute as @a[team=skeletons] run function origins:choose_origin/origins/wraith
execute as @a[team=creepers] run function origins:choose_origin/origins/blazeborn
execute as @a[team=spiders] run function origins:choose_origin/origins/spider
execute as @a[team=zombies] run function origins:choose_origin/origins/giant
