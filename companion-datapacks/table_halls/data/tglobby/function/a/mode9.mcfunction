execute unless entity @s[tag=tga] run return run tellraw @s [{"text":"请先到报名台","color":"gray","bold":false},{"text":"加入席位","color":"aqua","bold":false},{"text":"。","color":"gray","bold":false}]
execute unless entity @s[tag=tga_host] run return run tellraw @s [{"text":"此操作由","color":"gray","bold":false},{"text":"房主","color":"aqua","bold":false},{"text":"发起；第一位报名者自动成为房主。","color":"gray","bold":false}]
execute unless score #a_state tgl matches 0 run return run tellraw @s [{"text":"本桌正在对局或结算，暂时不能更改报名。","color":"gray","bold":false}]
scoreboard players set #a_count tgl 0
execute as @a[tag=tga] run scoreboard players add #a_count tgl 1
execute if score #a_count tgl matches 10.. run return run tellraw @s [{"text":"报名人数超过所选模式，请先有人退出。","color":"gray","bold":false}]
scoreboard players set #a_mode tgl 9
tellraw @s [{"text":"已选择","color":"gray","bold":false},{"text":"9人模式","color":"aqua","bold":false},{"text":"；阵营会在正式开局时秘密分配。","color":"gray","bold":false}]
