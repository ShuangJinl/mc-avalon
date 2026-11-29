execute as @a[tag=tgb,tag=!minigame_busy] run tp @s 264.5 81 216.5 180 0
tellraw @a[tag=tgb] [{"text":"本桌已结束，欢迎重新报名。","color":"gray","bold":false}]
tag @a remove tgb
tag @a remove tgb_host
tag @a remove tgb_ready
scoreboard players set #b_state tgl 0
