# 模组在 avalon 的 start 阶段自动调用。仅在此自定义场景；不要在回调中再次 start/end。
scoreboard players add #avalon mg_round 1
function tglobby:a/on_start
