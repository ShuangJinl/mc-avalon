package com.avalon.fx;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public final class AvalonFx {
	private AvalonFx() {
	}

	public static void join(ServerLevel level, ServerPlayer p) {
		burst(level, ParticleTypes.HAPPY_VILLAGER, p.position().add(0, 1, 0), 12, 0.35);
		sound(level, p.position(), SoundEvents.NOTE_BLOCK_PLING.value(), 0.7f, 1.3f);
	}

	public static void gameStart(ServerLevel level, Vec3 at) {
		burst(level, ParticleTypes.FIREWORK, at.add(0, 1, 0), 40, 0.8);
		sound(level, at, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.8f, 1.1f);
	}

	public static void ready(ServerLevel level, ServerPlayer p) {
		burst(level, ParticleTypes.END_ROD, p.position().add(0, 1.2, 0), 10, 0.25);
		sound(level, p.position(), SoundEvents.EXPERIENCE_ORB_PICKUP, 0.8f, 1.2f);
	}

	public static void evilMeet(ServerLevel level, Vec3 at) {
		burst(level, ParticleTypes.SMOKE, at.add(0, 1, 0), 30, 0.6);
		burst(level, ParticleTypes.SOUL, at.add(0, 1.2, 0), 16, 0.4);
		sound(level, at, SoundEvents.ILLUSIONER_CAST_SPELL, 0.7f, 0.8f);
	}

	/** Only visible/audible to that player — never use for identity-sensitive public cues. */
	public static void privateConfirm(ServerPlayer p) {
		privateBurst(p, ParticleTypes.WITCH, 10, 0.25);
		privateSound(p, SoundEvents.UI_BUTTON_CLICK.value(), 0.8f, 0.9f);
	}

	public static void privateReveal(ServerPlayer p) {
		privateBurst(p, ParticleTypes.ENCHANT, 18, 0.35);
		privateSound(p, SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 1.4f);
	}

	public static void privateRevealDone(ServerPlayer p) {
		privateSound(p, SoundEvents.BOOK_PAGE_TURN, 1.0f, 1.0f);
	}

	public static void privateAssassinCue(ServerPlayer p) {
		privateBurst(p, ParticleTypes.CRIT, 16, 0.3);
		privateSound(p, SoundEvents.TRIDENT_THROW.value(), 0.7f, 0.8f);
	}

	public static void leader(ServerLevel level, ServerPlayer p) {
		burst(level, ParticleTypes.TOTEM_OF_UNDYING, p.position().add(0, 1, 0), 18, 0.35);
		sound(level, p.position(), SoundEvents.PLAYER_LEVELUP, 0.55f, 1.6f);
	}

	public static void voteCast(ServerLevel level, ServerPlayer p, boolean approve) {
		burst(level, approve ? ParticleTypes.HAPPY_VILLAGER : ParticleTypes.ANGRY_VILLAGER,
			p.position().add(0, 1.2, 0), 10, 0.3);
		sound(level, p.position(),
			approve ? SoundEvents.VILLAGER_YES : SoundEvents.VILLAGER_NO, 0.9f, 1.0f);
	}

	public static void questSuccess(ServerLevel level, Vec3 at) {
		burst(level, ParticleTypes.HAPPY_VILLAGER, at.add(0, 1, 0), 35, 0.7);
		burst(level, ParticleTypes.FIREWORK, at.add(0, 1.5, 0), 20, 0.5);
		sound(level, at, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
	}

	public static void questFail(ServerLevel level, Vec3 at) {
		burst(level, ParticleTypes.LARGE_SMOKE, at.add(0, 1, 0), 30, 0.6);
		burst(level, ParticleTypes.FLAME, at.add(0, 1, 0), 20, 0.45);
		sound(level, at, SoundEvents.GENERIC_EXPLODE.value(), 0.55f, 1.4f);
	}

	public static void assassinatePublic(ServerLevel level, Vec3 at) {
		burst(level, ParticleTypes.CRIT, at.add(0, 1.2, 0), 40, 0.5);
		sound(level, at, SoundEvents.TRIDENT_THROW.value(), 0.9f, 0.7f);
	}

	public static void winGood(ServerLevel level, Vec3 at) {
		burst(level, ParticleTypes.FIREWORK, at.add(0, 1.5, 0), 50, 0.9);
		sound(level, at, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
	}

	public static void winEvil(ServerLevel level, Vec3 at) {
		burst(level, ParticleTypes.SOUL_FIRE_FLAME, at.add(0, 1.2, 0), 40, 0.7);
		sound(level, at, SoundEvents.WITHER_SPAWN, 0.35f, 1.5f);
	}

	private static void privateBurst(ServerPlayer p, ParticleOptions type, int count, double spread) {
		ServerLevel level = p.serverLevel();
		Vec3 at = p.position().add(0, 1.1, 0);
		level.sendParticles(p, type, false, at.x, at.y, at.z, count, spread, spread, spread, 0.02);
	}

	private static void privateSound(ServerPlayer p, SoundEvent sound, float vol, float pitch) {
		p.playNotifySound(sound, SoundSource.PLAYERS, vol, pitch);
	}

	private static void burst(ServerLevel level, ParticleOptions type, Vec3 at, int count, double spread) {
		level.sendParticles(type, at.x, at.y, at.z, count, spread, spread, spread, 0.02);
	}

	private static void sound(ServerLevel level, Vec3 pos, SoundEvent sound, float vol, float pitch) {
		level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, vol, pitch);
	}
}
