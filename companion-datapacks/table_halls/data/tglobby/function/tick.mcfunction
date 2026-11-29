scoreboard players add @a tgl_leave 0
execute as @a unless score @s tgl_seen = @s tgl_leave run function tglobby:reconnect
scoreboard players enable @a tgl_action
scoreboard players remove @a[scores={tgl_confirm=1..}] tgl_confirm 1
execute as @a[scores={tgl_action=1}] at @s run function tglobby:a/home
execute as @a[scores={tgl_action=2}] at @s run function tglobby:b/home
execute as @a[scores={tgl_action=11}] at @s run function tglobby:a/join
execute as @a[scores={tgl_action=12}] at @s run function tglobby:a/leave
execute as @a[scores={tgl_action=13}] at @s run function tglobby:a/travel
execute as @a[scores={tgl_action=14}] at @s run function tglobby:a/start
execute as @a[scores={tgl_action=15}] at @s run function tglobby:a/abort
execute as @a[scores={tgl_action=16}] at @s run function tglobby:a/reopen
execute as @a[scores={tgl_action=18}] at @s run function tglobby:a/mode8
execute as @a[scores={tgl_action=19}] at @s run function tglobby:a/mode9
execute as @a[scores={tgl_action=21}] at @s run function tglobby:b/join
execute as @a[scores={tgl_action=22}] at @s run function tglobby:b/leave
execute as @a[scores={tgl_action=23}] at @s run function tglobby:b/travel
execute as @a[scores={tgl_action=24}] at @s run function tglobby:b/start
execute as @a[scores={tgl_action=25}] at @s run function tglobby:b/abort
execute as @a[scores={tgl_action=26}] at @s run function tglobby:b/reopen
execute as @a[scores={tgl_action=101}] at @s run function tglobby:guide/a/1
execute as @a[scores={tgl_action=201}] at @s run function tglobby:guide/b/1
execute as @a[scores={tgl_action=102}] at @s run function tglobby:guide/a/2
execute as @a[scores={tgl_action=202}] at @s run function tglobby:guide/b/2
execute as @a[scores={tgl_action=103}] at @s run function tglobby:guide/a/3
execute as @a[scores={tgl_action=203}] at @s run function tglobby:guide/b/3
execute as @a[scores={tgl_action=104}] at @s run function tglobby:guide/a/4
execute as @a[scores={tgl_action=204}] at @s run function tglobby:guide/b/4
execute as @a[scores={tgl_action=105}] at @s run function tglobby:guide/a/5
execute as @a[scores={tgl_action=205}] at @s run function tglobby:guide/b/5
scoreboard players set @a[scores={tgl_action=1..}] tgl_action 0
execute unless entity @a[tag=tga_host,tag=tga] run tag @a[tag=tga,limit=1] add tga_host
execute if score #a_state tgl matches 1 unless entity @a[tag=minigame_busy] unless entity @a[tag=tga] run scoreboard players set #a_state tgl 0
execute unless entity @a[tag=tgb_host,tag=tgb] run tag @a[tag=tgb,limit=1] add tgb_host
execute if score #b_state tgl matches 1 unless entity @a[tag=minigame_busy] unless entity @a[tag=tgb] run scoreboard players set #b_state tgl 0
scoreboard players add #clock tgl 1
execute if score #clock tgl matches 20.. run function tglobby:second
