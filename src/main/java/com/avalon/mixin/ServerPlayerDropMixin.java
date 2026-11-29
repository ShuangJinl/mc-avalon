package com.avalon.mixin;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerDropMixin {
 @Inject(method="drop(Z)Z",at=@At("HEAD"),cancellable=true)
 private void noDrop(boolean all,CallbackInfoReturnable<Boolean> ci){if(((ServerPlayer)(Object)this).getTags().contains("minigame_avalon"))ci.setReturnValue(false);}
}
