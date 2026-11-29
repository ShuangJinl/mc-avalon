scoreboard objectives add tgl dummy
scoreboard objectives add tgl_action trigger
scoreboard objectives add tgl_slot dummy
scoreboard objectives add tgl_confirm dummy
scoreboard objectives add tgl_leave minecraft.custom:minecraft.leave_game
scoreboard objectives add tgl_seen dummy
scoreboard players add #a_state tgl 0
scoreboard players add #b_state tgl 0
execute unless score #a_mode tgl matches 8..9 run scoreboard players set #a_mode tgl 8
forceload add 182 182 284 224
forceload add 949 1033
