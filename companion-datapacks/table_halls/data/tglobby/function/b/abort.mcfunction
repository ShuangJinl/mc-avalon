execute unless entity @s[tag=tgb] run return run tellraw @s [{"text":"请先到报名台","color":"gray","bold":false},{"text":"加入席位","color":"aqua","bold":false},{"text":"。","color":"gray","bold":false}]
execute unless entity @s[tag=tgb_host] run return run tellraw @s [{"text":"此操作由","color":"gray","bold":false},{"text":"房主","color":"aqua","bold":false},{"text":"发起；第一位报名者自动成为房主。","color":"gray","bold":false}]
execute unless score @s tgl_confirm matches 1.. run return run function tglobby:confirm
scoreboard players set @s tgl_confirm 0
bombcat abort
function tglobby:b/on_end
