execute unless score #b_state tgl matches 0 run return run tellraw @s [{"text":"本桌正在对局或结算，暂时不能更改报名。","color":"gray","bold":false}]
execute if entity @s[tag=minigame_busy] run return run tellraw @s [{"text":"你正在另一场游戏中，请先完成或退出。","color":"red","bold":false}]
execute if entity @s[gamemode=spectator] run return run tellraw @s [{"text":"旁观模式不能报名，请先恢复正常模式。","color":"gray","bold":false}]
execute if entity @s[tag=tgb] run return run tellraw @s [{"text":"你已经在本桌报名，可以前往场地。","color":"gray","bold":false}]
scoreboard players set #b_count tgl 0
execute as @a[tag=tgb] run scoreboard players add #b_count tgl 1
execute if score #b_count tgl matches 10.. run return run tellraw @s [{"text":"报名席位已满。","color":"gray","bold":false}]
execute if entity @s[tag=tga] run return run tellraw @s [{"text":"你已报名另一桌，请先在另一桌","color":"gray","bold":false},{"text":"退出报名","color":"aqua","bold":false},{"text":"。","color":"gray","bold":false}]
scoreboard players set @s tgl_slot 0
execute if score @s tgl_slot matches 0 unless entity @a[tag=tgb,scores={tgl_slot=1}] run scoreboard players set @s tgl_slot 1
execute if score @s tgl_slot matches 0 unless entity @a[tag=tgb,scores={tgl_slot=2}] run scoreboard players set @s tgl_slot 2
execute if score @s tgl_slot matches 0 unless entity @a[tag=tgb,scores={tgl_slot=3}] run scoreboard players set @s tgl_slot 3
execute if score @s tgl_slot matches 0 unless entity @a[tag=tgb,scores={tgl_slot=4}] run scoreboard players set @s tgl_slot 4
execute if score @s tgl_slot matches 0 unless entity @a[tag=tgb,scores={tgl_slot=5}] run scoreboard players set @s tgl_slot 5
execute if score @s tgl_slot matches 0 unless entity @a[tag=tgb,scores={tgl_slot=6}] run scoreboard players set @s tgl_slot 6
execute if score @s tgl_slot matches 0 unless entity @a[tag=tgb,scores={tgl_slot=7}] run scoreboard players set @s tgl_slot 7
execute if score @s tgl_slot matches 0 unless entity @a[tag=tgb,scores={tgl_slot=8}] run scoreboard players set @s tgl_slot 8
execute if score @s tgl_slot matches 0 unless entity @a[tag=tgb,scores={tgl_slot=9}] run scoreboard players set @s tgl_slot 9
execute if score @s tgl_slot matches 0 unless entity @a[tag=tgb,scores={tgl_slot=10}] run scoreboard players set @s tgl_slot 10
tag @s add tgb
tag @s remove tgb_ready
execute unless entity @a[tag=tgb_host] run tag @s add tgb_host
tellraw @s [{"text":"已加入","color":"gray","bold":false},{"text":"报名席位","color":"aqua","bold":false},{"text":"。这里的席位不代表游戏阵营。","color":"gray","bold":false}]
function tglobby:guide/b/1
