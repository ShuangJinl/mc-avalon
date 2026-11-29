package com.avalon.room;

import com.avalon.AvalonMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class RoomRegistry {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static RoomRegistry INSTANCE = new RoomRegistry();

	private final Map<Integer, BlockPos> seats = new HashMap<>();
	private BlockPos evilMeet;

	public static RoomRegistry get() {
		return INSTANCE;
	}

	public static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve(AvalonMod.MOD_ID).resolve("rooms.json");
	}

	public BlockPos seat(int number) {
		return seats.get(number);
	}

	public BlockPos evilMeet() {
		return evilMeet;
	}

	public void setSeat(int number, BlockPos pos) {
		seats.put(number, pos.immutable());
		save();
	}

	public void setEvilMeet(BlockPos pos) {
		evilMeet = pos.immutable();
		save();
	}

	public static void load() {
		INSTANCE = new RoomRegistry();
		Path path = file();
		if (!Files.exists(path)) {
			INSTANCE.save();
			return;
		}
		try (Reader reader = Files.newBufferedReader(path)) {
			JsonObject root = GSON.fromJson(reader, JsonObject.class);
			if (root == null) {
				return;
			}
			if (root.has("seats")) {
				JsonObject seatsObj = root.getAsJsonObject("seats");
				for (Map.Entry<String, JsonElement> e : seatsObj.entrySet()) {
					JsonObject p = e.getValue().getAsJsonObject();
					INSTANCE.seats.put(Integer.parseInt(e.getKey()),
						new BlockPos(p.get("x").getAsInt(), p.get("y").getAsInt(), p.get("z").getAsInt()));
				}
			}
			if (root.has("evilMeet")) {
				JsonObject p = root.getAsJsonObject("evilMeet");
				INSTANCE.evilMeet = new BlockPos(p.get("x").getAsInt(), p.get("y").getAsInt(), p.get("z").getAsInt());
			}
		} catch (Exception e) {
			AvalonMod.LOGGER.error("Failed to load rooms.json", e);
		}
	}

	public void save() {
		try {
			Files.createDirectories(file().getParent());
			JsonObject root = new JsonObject();
			JsonObject seatsObj = new JsonObject();
			for (Map.Entry<Integer, BlockPos> e : seats.entrySet()) {
				JsonObject p = new JsonObject();
				p.addProperty("x", e.getValue().getX());
				p.addProperty("y", e.getValue().getY());
				p.addProperty("z", e.getValue().getZ());
				seatsObj.add(String.valueOf(e.getKey()), p);
			}
			root.add("seats", seatsObj);
			if (evilMeet != null) {
				JsonObject p = new JsonObject();
				p.addProperty("x", evilMeet.getX());
				p.addProperty("y", evilMeet.getY());
				p.addProperty("z", evilMeet.getZ());
				root.add("evilMeet", p);
			}
			try (Writer writer = Files.newBufferedWriter(file())) {
				GSON.toJson(root, writer);
			}
		} catch (IOException e) {
			AvalonMod.LOGGER.error("Failed to save rooms.json", e);
		}
	}
}
