scoreboard players set #clock tgl 0
scoreboard players set #a_count tgl 0
execute as @a[tag=tga] run scoreboard players add #a_count tgl 1
scoreboard players set #b_count tgl 0
execute as @a[tag=tgb] run scoreboard players add #b_count tgl 1
execute positioned 202 81 202 run title @a[distance=..26,tag=!minigame_busy] actionbar [{"text":"阿瓦隆  ·  报名 ","color":"gold","bold":false},{"score":{"name":"#a_count","objective":"tgl"},"color":"aqua"},{"text":" 人  │  踩台操作 · 聊天中可翻阅玩法","color":"gray","bold":false}]
execute positioned 264 81 202 run title @a[distance=..26,tag=!minigame_busy] actionbar [{"text":"炸弹猫  ·  报名 ","color":"gold","bold":false},{"score":{"name":"#b_count","objective":"tgl"},"color":"aqua"},{"text":" 人  │  踩台操作 · 聊天中可翻阅玩法","color":"gray","bold":false}]
