package com.avalon.session;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.ResourceLocation;
public final class MatchHooks {
 public static void run(MinecraftServer server,String event) {
  server.getFunctions().get(ResourceLocation.fromNamespaceAndPath("mapgames","avalon/"+event))
   .ifPresent(f->server.getFunctions().execute(f,server.createCommandSourceStack().withPermission(2).withSuppressedOutput()));
 }
}
