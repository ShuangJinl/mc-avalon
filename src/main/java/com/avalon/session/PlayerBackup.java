package com.avalon.session;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;
import java.nio.file.*;
import java.io.IOException;
public final class PlayerBackup {
 private static Path path(ServerPlayer p) { return p.server.getWorldPath(LevelResource.ROOT).resolve("avalon_recovery").resolve(p.getUUID()+".dat"); }
 public static boolean capture(ServerPlayer p) {
  try {
   Path f=path(p); if(Files.exists(f)) return false;
   if(p.getTags().contains("minigame_busy")) throw new IllegalStateException("Player already in a minigame");
   p.closeContainer();
   CompoundTag t=new CompoundTag();
   t.put("inventory",p.getInventory().save(new ListTag()));
   t.putInt("mode",p.gameMode.getGameModeForPlayer().getId());
   t.putString("dimension",p.serverLevel().dimension().location().toString());
   t.putDouble("x",p.getX());t.putDouble("y",p.getY());t.putDouble("z",p.getZ());
   t.putFloat("yaw",p.getYRot());t.putFloat("pitch",p.getXRot());
   t.putFloat("health",p.getHealth());t.putInt("food",p.getFoodData().getFoodLevel());t.putFloat("saturation",p.getFoodData().getSaturationLevel());
   Files.createDirectories(f.getParent());
   Path tmp=f.resolveSibling(f.getFileName()+".tmp");
   NbtIo.writeCompressed(t,tmp);
   Files.move(tmp,f,StandardCopyOption.REPLACE_EXISTING);
   p.addTag("minigame_busy");p.addTag("minigame_avalon");
   return true;
  } catch(IOException e) { throw new IllegalStateException("Cannot save player inventory",e); }
 }
 public static boolean restore(ServerPlayer p) {
  Path f=path(p); if(!Files.exists(f) || !p.isAlive()) return false;
  try {
   CompoundTag t=NbtIo.readCompressed(f,NbtAccounter.unlimitedHeap());
   p.closeContainer();p.getInventory().clearContent();
   p.getInventory().load(t.getList("inventory",10));
   p.setGameMode(GameType.byId(t.getInt("mode")));
   if(t.contains("dimension")) {
    var dim=p.server.getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,net.minecraft.resources.ResourceLocation.parse(t.getString("dimension"))));
    if(dim!=null)p.teleportTo(dim,t.getDouble("x"),t.getDouble("y"),t.getDouble("z"),t.getFloat("yaw"),t.getFloat("pitch"));
    p.setHealth(Math.max(1,Math.min(p.getMaxHealth(),t.getFloat("health"))));p.getFoodData().setFoodLevel(t.getInt("food"));p.getFoodData().setSaturation(t.getFloat("saturation"));p.clearFire();p.fallDistance=0;
   }
   p.containerMenu.broadcastChanges();
   p.removeTag("minigame_busy");p.removeTag("minigame_avalon");
   p.server.getPlayerList().saveAll();
   Files.delete(f);return true;
  } catch(IOException e) { throw new IllegalStateException("Cannot restore player inventory",e); }
 }
}
