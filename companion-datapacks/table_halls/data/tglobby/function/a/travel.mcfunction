execute unless entity @s[tag=tga] run return run tellraw @s [{"text":"请先到报名台","color":"gray","bold":false},{"text":"加入席位","color":"aqua","bold":false},{"text":"。","color":"gray","bold":false}]
execute unless score #a_state tgl matches 0 run return run tellraw @s [{"text":"本桌正在对局或结算，暂时不能更改报名。","color":"gray","bold":false}]
tag @s add tga_ready
execute if score @s tgl_slot matches 1 run tp @s 940.500 121 1033.500 facing 939.5 122 1002.5
execute if score @s tgl_slot matches 2 run tp @s 960.500 121 1026.500 facing 939.5 122 1002.5
execute if score @s tgl_slot matches 3 run tp @s 963.500 121 1000.500 facing 939.5 122 1002.5
execute if score @s tgl_slot matches 4 run tp @s 952.500 121 979.500 facing 939.5 122 1002.5
execute if score @s tgl_slot matches 5 run tp @s 926.500 121 979.500 facing 939.5 122 1002.5
execute if score @s tgl_slot matches 6 run tp @s 914.500 121 1000.500 facing 939.5 122 1002.5
execute if score @s tgl_slot matches 7 run tp @s 920.500 121 1023.500 facing 939.5 122 1002.5
execute if score @s tgl_slot matches 8 run tp @s 957.500 120 1013.500 facing 939.5 122 1002.5
execute if score @s tgl_slot matches 9 run tp @s 949.500 121 1033.500 facing 939.5 122 1002.5
tellraw @s [{"text":"已抵达","color":"gray","bold":false},{"text":"游戏场地","color":"aqua","bold":false},{"text":"，这一步不会发牌或分配身份。","color":"gray","bold":false}]
tellraw @s [{"text":"〔正式开局 · 房主〕","color":"gold","clickEvent":{"action":"run_command","value":"/trigger tgl_action set 14"},"hoverEvent":{"action":"show_text","contents":{"text":"点击选择；不需要管理员权限","color":"gray","bold":false}}},{"text":"  ","color":"gray","bold":false},{"text":"〔回大厅〕","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger tgl_action set 1"},"hoverEvent":{"action":"show_text","contents":{"text":"点击选择；不需要管理员权限","color":"gray","bold":false}}},{"text":"  ","color":"gray","bold":false},{"text":"〔玩法〕","color":"aqua","clickEvent":{"action":"run_command","value":"/trigger tgl_action set 101"},"hoverEvent":{"action":"show_text","contents":{"text":"点击选择；不需要管理员权限","color":"gray","bold":false}}}]
