package com.avalon.mixin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Player.class)
public abstract class PlayerDropMixin {
 @Inject(method="drop(Lnet/minecraft/world/item/ItemStack;ZZ)Lnet/minecraft/world/entity/item/ItemEntity;",at=@At("HEAD"),cancellable=true)
 private void noDrop(ItemStack stack,boolean random,boolean trace,CallbackInfoReturnable<ItemEntity> ci){if(((Player)(Object)this).getTags().contains("minigame_avalon"))ci.setReturnValue(null);}
}
