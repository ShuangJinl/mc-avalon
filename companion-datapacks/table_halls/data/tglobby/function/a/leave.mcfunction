execute unless score #a_state tgl matches 0 run return run tellraw @s [{"text":"本桌正在对局或结算，暂时不能更改报名。","color":"gray","bold":false}]
tag @s remove tga
tag @s remove tga_host
tag @s remove tga_ready
scoreboard players set @s tgl_slot 0
tellraw @s [{"text":"已退出报名；本桌其他玩家不受影响。","color":"gray","bold":false}]
