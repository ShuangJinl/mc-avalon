package com.avalon.network;

import com.avalon.AvalonMod;
import com.avalon.game.AvalonGame;
import com.avalon.game.AvalonGames;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public final class AvalonNetworking {
	private AvalonNetworking() {
	}

	public static void registerPayloadTypes() {
		PayloadTypeRegistry.playS2C().register(OpenRevealPayload.TYPE, OpenRevealPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenSpeechPayload.TYPE, OpenSpeechPayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenProposePayload.TYPE, OpenProposePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenTeamVotePayload.TYPE, OpenTeamVotePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenQuestVotePayload.TYPE, OpenQuestVotePayload.CODEC);
		PayloadTypeRegistry.playS2C().register(OpenAssassinatePayload.TYPE, OpenAssassinatePayload.CODEC);

		PayloadTypeRegistry.playC2S().register(RevealDonePayload.TYPE, RevealDonePayload.CODEC);
		PayloadTypeRegistry.playC2S().register(SpeechDonePayload.TYPE, SpeechDonePayload.CODEC);
		PayloadTypeRegistry.playC2S().register(ProposePayload.TYPE, ProposePayload.CODEC);
		PayloadTypeRegistry.playC2S().register(TeamVotePayload.TYPE, TeamVotePayload.CODEC);
		PayloadTypeRegistry.playC2S().register(QuestVotePayload.TYPE, QuestVotePayload.CODEC);
		PayloadTypeRegistry.playC2S().register(AssassinatePayload.TYPE, AssassinatePayload.CODEC);
	}

	public static void registerServer() {
		ServerPlayNetworking.registerGlobalReceiver(RevealDonePayload.TYPE, (payload, context) -> {
			AvalonGame game = AvalonGames.current();
			if (game != null) {
				game.onRevealDone(context.player());
			}
		});
		ServerPlayNetworking.registerGlobalReceiver(SpeechDonePayload.TYPE, (payload, context) -> {
			AvalonGame game = AvalonGames.current();
			if (game != null) {
				game.beginPropose(context.player());
			}
		});
		ServerPlayNetworking.registerGlobalReceiver(ProposePayload.TYPE, (payload, context) -> {
			AvalonGame game = AvalonGames.current();
			if (game != null) {
				game.submitProposal(context.player(), payload.names());
			}
		});
		ServerPlayNetworking.registerGlobalReceiver(TeamVotePayload.TYPE, (payload, context) -> {
			AvalonGame game = AvalonGames.current();
			if (game != null) {
				game.castTeamVote(context.player(), payload.approve());
			}
		});
		ServerPlayNetworking.registerGlobalReceiver(QuestVotePayload.TYPE, (payload, context) -> {
			AvalonGame game = AvalonGames.current();
			if (game != null) {
				game.castQuestVote(context.player(), payload.success());
			}
		});
		ServerPlayNetworking.registerGlobalReceiver(AssassinatePayload.TYPE, (payload, context) -> {
			AvalonGame game = AvalonGames.current();
			if (game != null) {
				game.assassinate(context.player(), payload.target());
			}
		});
	}

	public static void openReveal(ServerPlayer player, String role, String hint, List<String> names) {
		ServerPlayNetworking.send(player, new OpenRevealPayload(role, hint, List.copyOf(names)));
	}

	public static void openSpeech(ServerPlayer player) {
		ServerPlayNetworking.send(player, new OpenSpeechPayload());
	}

	public static void openPropose(ServerPlayer player, int need, List<String> candidates) {
		ServerPlayNetworking.send(player, new OpenProposePayload(need, List.copyOf(candidates)));
	}

	public static void openTeamVote(ServerPlayer player, String teamSummary) {
		ServerPlayNetworking.send(player, new OpenTeamVotePayload(teamSummary));
	}

	public static void openQuestVote(ServerPlayer player, boolean canFail) {
		ServerPlayNetworking.send(player, new OpenQuestVotePayload(canFail));
	}

	public static void openAssassinate(ServerPlayer player, List<String> candidates) {
		ServerPlayNetworking.send(player, new OpenAssassinatePayload(List.copyOf(candidates)));
	}

	private static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, path);
	}

	public record OpenRevealPayload(String role, String hint, List<String> names) implements CustomPacketPayload {
		public static final Type<OpenRevealPayload> TYPE = new Type<>(id("open_reveal"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenRevealPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, OpenRevealPayload::role,
			ByteBufCodecs.STRING_UTF8, OpenRevealPayload::hint,
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), OpenRevealPayload::names,
			OpenRevealPayload::new
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record OpenSpeechPayload() implements CustomPacketPayload {
		public static final Type<OpenSpeechPayload> TYPE = new Type<>(id("open_speech"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenSpeechPayload> CODEC =
			StreamCodec.unit(new OpenSpeechPayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record OpenProposePayload(int need, List<String> candidates) implements CustomPacketPayload {
		public static final Type<OpenProposePayload> TYPE = new Type<>(id("open_propose"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenProposePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, OpenProposePayload::need,
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), OpenProposePayload::candidates,
			OpenProposePayload::new
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record OpenTeamVotePayload(String teamSummary) implements CustomPacketPayload {
		public static final Type<OpenTeamVotePayload> TYPE = new Type<>(id("open_team_vote"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenTeamVotePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, OpenTeamVotePayload::teamSummary,
			OpenTeamVotePayload::new
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record OpenQuestVotePayload(boolean canFail) implements CustomPacketPayload {
		public static final Type<OpenQuestVotePayload> TYPE = new Type<>(id("open_quest_vote"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenQuestVotePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL, OpenQuestVotePayload::canFail,
			OpenQuestVotePayload::new
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record OpenAssassinatePayload(List<String> candidates) implements CustomPacketPayload {
		public static final Type<OpenAssassinatePayload> TYPE = new Type<>(id("open_assassinate"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenAssassinatePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), OpenAssassinatePayload::candidates,
			OpenAssassinatePayload::new
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record RevealDonePayload() implements CustomPacketPayload {
		public static final Type<RevealDonePayload> TYPE = new Type<>(id("reveal_done"));
		public static final StreamCodec<RegistryFriendlyByteBuf, RevealDonePayload> CODEC =
			StreamCodec.unit(new RevealDonePayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record SpeechDonePayload() implements CustomPacketPayload {
		public static final Type<SpeechDonePayload> TYPE = new Type<>(id("speech_done"));
		public static final StreamCodec<RegistryFriendlyByteBuf, SpeechDonePayload> CODEC =
			StreamCodec.unit(new SpeechDonePayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record ProposePayload(List<String> names) implements CustomPacketPayload {
		public static final Type<ProposePayload> TYPE = new Type<>(id("propose"));
		public static final StreamCodec<RegistryFriendlyByteBuf, ProposePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ProposePayload::names,
			ProposePayload::new
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record TeamVotePayload(boolean approve) implements CustomPacketPayload {
		public static final Type<TeamVotePayload> TYPE = new Type<>(id("team_vote"));
		public static final StreamCodec<RegistryFriendlyByteBuf, TeamVotePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL, TeamVotePayload::approve,
			TeamVotePayload::new
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record QuestVotePayload(boolean success) implements CustomPacketPayload {
		public static final Type<QuestVotePayload> TYPE = new Type<>(id("quest_vote"));
		public static final StreamCodec<RegistryFriendlyByteBuf, QuestVotePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL, QuestVotePayload::success,
			QuestVotePayload::new
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record AssassinatePayload(String target) implements CustomPacketPayload {
		public static final Type<AssassinatePayload> TYPE = new Type<>(id("assassinate"));
		public static final StreamCodec<RegistryFriendlyByteBuf, AssassinatePayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, AssassinatePayload::target,
			AssassinatePayload::new
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
