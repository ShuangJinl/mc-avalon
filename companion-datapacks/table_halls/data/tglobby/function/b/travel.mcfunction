execute unless entity @s[tag=tgb] run return run tellraw @s [{"text":"请先到报名台","color":"gray","bold":false},{"text":"加入席位","color":"aqua","bold":false},{"text":"。","color":"gray","bold":false}]
execute unless score #b_state tgl matches 0 run return run tellraw @s [{"text":"本桌正在对局或结算，暂时不能更改报名。","color":"gray","bold":false}]
tag @s add tgb_ready
execute if score @s tgl_slot matches 1 run tp @s 55.500 0 47.500 facing 55.5 1 53.5
execute if score @s tgl_slot matches 2 run tp @s 59.027 0 48.646 facing 55.5 1 53.5
execute if score @s tgl_slot matches 3 run tp @s 61.206 0 51.646 facing 55.5 1 53.5
execute if score @s tgl_slot matches 4 run tp @s 61.206 0 55.354 facing 55.5 1 53.5
execute if score @s tgl_slot matches 5 run tp @s 59.027 0 58.354 facing 55.5 1 53.5
execute if score @s tgl_slot matches 6 run tp @s 55.500 0 59.500 facing 55.5 1 53.5
execute if score @s tgl_slot matches 7 run tp @s 51.973 0 58.354 facing 55.5 1 53.5
execute if score @s tgl_slot matches 8 run tp @s 49.794 0 55.354 facing 55.5 1 53.5
execute if score @s tgl_slot matches 9 run tp @s 49.794 0 51.646 facing 55.5 1 53.5
execute if score @s tgl_slot matches 10 run tp @s 51.973 0 48.646 facing 55.5 1 53.5
tellraw @s [{"text":"已抵达","color":"gray","bold":false},{"text":"游戏场地","color":"aqua","bold":false},{"text":"，这一步不会发牌或分配身份。","color":"gray","bold":false}]
tellraw @s [{"text":"〔正式开局 · 房主〕","color":"gold","clickEvent":{"action":"run_command","value":"/trigger tgl_action set 24"},"hoverEvent":{"action":"show_text","contents":{"text":"点击选择；不需要管理员权限","color":"gray","bold":false}}},{"text":"  ","color":"gray","bold":false},{"text":"〔回大厅〕","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger tgl_action set 2"},"hoverEvent":{"action":"show_text","contents":{"text":"点击选择；不需要管理员权限","color":"gray","bold":false}}},{"text":"  ","color":"gray","bold":false},{"text":"〔玩法〕","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger tgl_action set 201"},"hoverEvent":{"action":"show_text","contents":{"text":"点击选择；不需要管理员权限","color":"gray","bold":false}}}]
