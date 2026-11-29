package com.avalon.mixin;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Inventory.class)
public abstract class InventoryMixin {
 @Shadow @Final public Player player;
 @Inject(method="dropAll",at=@At("HEAD"),cancellable=true)
 private void protectInventory(CallbackInfo ci) {if(player.getTags().contains("minigame_avalon")){((Inventory)(Object)this).clearContent();ci.cancel();}}
}
