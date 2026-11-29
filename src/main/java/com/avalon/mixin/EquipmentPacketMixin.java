package com.avalon.mixin;
import com.mojang.datafixers.util.Pair;
import java.util.*;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.core.registries.BuiltInRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(ClientboundSetEquipmentPacket.class)
public abstract class EquipmentPacketMixin {
 @ModifyVariable(method="<init>(ILjava/util/List;)V",at=@At("HEAD"),argsOnly=true)
 private static List<Pair<EquipmentSlot,ItemStack>> hideCards(List<Pair<EquipmentSlot,ItemStack>> slots){
  List<Pair<EquipmentSlot,ItemStack>> copy=new ArrayList<>();
  for(var pair:slots){ItemStack item=pair.getSecond();boolean hidden=BuiltInRegistries.ITEM.getKey(item.getItem()).getNamespace().equals("avalon");copy.add(Pair.of(pair.getFirst(),hidden?new ItemStack(Items.PAPER):item));}return copy;
 }
}
