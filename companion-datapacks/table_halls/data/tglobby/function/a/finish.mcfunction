execute as @a[tag=tga,tag=!minigame_busy] run tp @s 202.5 81 216.5 180 0
tellraw @a[tag=tga] [{"text":"本桌已结束，欢迎重新报名。","color":"gray","bold":false}]
tag @a remove tga
tag @a remove tga_host
tag @a remove tga_ready
scoreboard players set #a_state tgl 0
