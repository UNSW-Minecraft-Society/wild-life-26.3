title @a times 0s 1s 0s
scoreboard objectives add wildcardtitles dummy "Titles"
scoreboard players add WildCard wildcardtitles 1

execute at @a run particle dust_color_transition{from_color:[0.77,0.15,0.15],to_color:[0.21,0.81,0.28],scale:1} ~ ~3 ~ 2 2 2 0 10 force
execute at @a run particle dust_color_transition{from_color:[0.7,0.15,0.77],to_color:[0.8,0.81,0.21],scale:1} ~ ~3 ~ 2 2 2 0 10 force
execute at @a run particle dust_color_transition{from_color:[0.15,0.68,0.77],to_color:[0.81,0.53,0.21],scale:1} ~ ~3 ~ 2 2 2 0 10 force

execute if score WildCard wildcardtitles matches 1 as @a run playsound minecraft:item.goat_horn.sound.5 player

execute if score WildCard wildcardtitles matches 20 as @a run playsound minecraft:ambient.cave player


execute if score WildCard wildcardtitles matches 1 run title @a title "§eW"
execute if score WildCard wildcardtitles matches 2 run title @a title "§bW§ei"
execute if score WildCard wildcardtitles matches 3 run title @a title "§cW§bi§el"
execute if score WildCard wildcardtitles matches 4 run title @a title "§aW§ci§bl§ed"
execute if score WildCard wildcardtitles matches 5 run title @a title "§9W§ai§cl§bd§ec"
execute if score WildCard wildcardtitles matches 6 run title @a title "§dW§9i§al§cd§bc§ea"
execute if score WildCard wildcardtitles matches 7 run title @a title "§6W§di§9l§ad§cc§ba§er"
execute if score WildCard wildcardtitles matches 8 run title @a title "§2W§6i§dl§9d§ac§ca§br§ed"
execute if score WildCard wildcardtitles matches 9 run title @a title "§bW§2i§6l§dd§9c§aa§cr§bd §eA"
execute if score WildCard wildcardtitles matches 10 run title @a title "§4W§bi§2l§6d§dc§9a§ar§cd §bA§ec"
execute if score WildCard wildcardtitles matches 11 run title @a title "§3W§4i§bl§2d§6c§da§9r§ad §cA§bc§et"
execute if score WildCard wildcardtitles matches 12 run title @a title "§1W§3i§4l§bd§2c§6a§dr§9d §aA§cc§bt§ei"
execute if score WildCard wildcardtitles matches 13 run title @a title "§eW§1i§3l§4d§bc§2a§6r§dd §9A§ac§ct§bi§ev"
execute if score WildCard wildcardtitles matches 14 run title @a title "§aW§ei§1l§3d§4c§ba§2r§6d §dA§9c§at§ci§bv§ea"
execute if score WildCard wildcardtitles matches 15 run title @a title "§5W§ai§el§1d§3c§4a§br§2d §6A§dc§9t§ai§cv§ba§et"
execute if score WildCard wildcardtitles matches 16 run title @a title "§9W§5i§al§ed§1c§3a§4r§bd §2A§6c§dt§9i§av§ca§bt§ee"
execute if score WildCard wildcardtitles matches 17 run title @a title "§eW§9i§5l§ad§ec§1a§3r§4d §bA§2c§6t§di§9v§aa§ct§be§ed"
execute if score WildCard wildcardtitles matches 18 run title @a title "§6W§ei§9l§5d§ac§ea§1r§3d §4A§bc§2t§6i§dv§9a§at§ce§bd§e!"
execute if score WildCard wildcardtitles matches 19 run title @a title "§eW§9i§al§dd§bc§aa§1r§3d §4A§bc§2t§6i§dv§9a§at§ce§3d§e!"
execute if score WildCard wildcardtitles matches 20 run title @a title "§6W§ei§9l§5d§ac§ba§1r§4d §4A§5c§2t§4i§dv§6a§at§ce§ed§b!"
execute if score WildCard wildcardtitles matches 21 run title @a title "§6W§ei§9l§5d§ac§ca§1r§3d §4A§bc§2t§6i§dv§9a§6t§3e§bd§e!"


schedule function wildlife:general/showtitle 5t
execute if score WildCard wildcardtitles matches 21 run schedule clear wildlife:general/showtitle
execute if score WildCard wildcardtitles matches 21 run scoreboard players set WildCard wildcardtitles 0
