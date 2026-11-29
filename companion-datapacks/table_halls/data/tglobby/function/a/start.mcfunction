execute unless entity @s[tag=tga] run return run tellraw @s [{"text":"请先到报名台","color":"gray","bold":false},{"text":"加入席位","color":"aqua","bold":false},{"text":"。","color":"gray","bold":false}]
execute unless entity @s[tag=tga_host] run return run tellraw @s [{"text":"此操作由","color":"gray","bold":false},{"text":"房主","color":"aqua","bold":false},{"text":"发起；第一位报名者自动成为房主。","color":"gray","bold":false}]
execute unless score #a_state tgl matches 0 run return run tellraw @s [{"text":"本桌正在对局或结算，暂时不能更改报名。","color":"gray","bold":false}]
scoreboard players set #a_count tgl 0
execute as @a[tag=tga] run scoreboard players add #a_count tgl 1
execute unless score #a_count tgl = #a_mode tgl run return run tellraw @s [{"text":"人数还未达到当前8/9人模式要求。","color":"red","bold":false}]
execute if entity @a[tag=tga,tag=!tga_ready] run return run tellraw @s [{"text":"请让每位报名玩家先踩","color":"gray","bold":false},{"text":"前往场地","color":"aqua","bold":false},{"text":"，完成到场登记。","color":"gray","bold":false}]
execute if entity @a[tag=tga,tag=minigame_busy] run return run tellraw @s [{"text":"有报名玩家正在其他游戏中。","color":"red","bold":false}]
execute if entity @a[tag=tga,gamemode=spectator] run return run tellraw @s [{"text":"有报名玩家处于旁观模式。","color":"red","bold":false}]
execute if score #a_mode tgl matches 8 run avalon create 8
execute if score #a_mode tgl matches 9 run avalon create 9
scoreboard players set #joined tgl 0
execute as @a[tag=tga] store success score @s tgl run avalon join
execute as @a[tag=tga,scores={tgl=1}] run scoreboard players add #joined tgl 1
execute unless score #joined tgl = #a_count tgl run return run tellraw @s [{"text":"入座未全部成功，请用安全中止清理后重试。","color":"red","bold":false}]
tp @a[tag=tga] 202.5 81 216.5 180 0
scoreboard players set #started tgl 0
execute store success score #started tgl run avalon start
execute unless score #started tgl matches 1 run return run tellraw @s [{"text":"模组未能开局，请检查场地配置与玩家状态。","color":"red","bold":false}]
