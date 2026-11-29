execute unless score #b_state tgl matches 0 run return run tellraw @s [{"text":"本桌正在对局或结算，暂时不能更改报名。","color":"gray","bold":false}]
tag @s remove tgb
tag @s remove tgb_host
tag @s remove tgb_ready
scoreboard players set @s tgl_slot 0
tellraw @s [{"text":"已退出报名；本桌其他玩家不受影响。","color":"gray","bold":false}]
