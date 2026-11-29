package com.avalon.client;

import com.avalon.client.gui.AssassinateScreen;
import com.avalon.client.gui.ProposeScreen;
import com.avalon.client.gui.QuestVoteScreen;
import com.avalon.client.gui.RevealScreen;
import com.avalon.client.gui.SpeechScreen;
import com.avalon.client.gui.TeamVoteScreen;
import com.avalon.network.AvalonNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;

public final class AvalonClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(AvalonNetworking.OpenRevealPayload.TYPE, (payload, context) ->
			context.client().execute(() ->
				Minecraft.getInstance().setScreen(new RevealScreen(payload.role(), payload.hint(), payload.names()))));

		ClientPlayNetworking.registerGlobalReceiver(AvalonNetworking.OpenSpeechPayload.TYPE, (payload, context) ->
			context.client().execute(() -> Minecraft.getInstance().setScreen(new SpeechScreen())));

		ClientPlayNetworking.registerGlobalReceiver(AvalonNetworking.OpenProposePayload.TYPE, (payload, context) ->
			context.client().execute(() ->
				Minecraft.getInstance().setScreen(new ProposeScreen(payload.need(), payload.candidates()))));

		ClientPlayNetworking.registerGlobalReceiver(AvalonNetworking.OpenTeamVotePayload.TYPE, (payload, context) ->
			context.client().execute(() ->
				Minecraft.getInstance().setScreen(new TeamVoteScreen(payload.teamSummary()))));

		ClientPlayNetworking.registerGlobalReceiver(AvalonNetworking.OpenQuestVotePayload.TYPE, (payload, context) ->
			context.client().execute(() ->
				Minecraft.getInstance().setScreen(new QuestVoteScreen(payload.canFail()))));

		ClientPlayNetworking.registerGlobalReceiver(AvalonNetworking.OpenAssassinatePayload.TYPE, (payload, context) ->
			context.client().execute(() ->
				Minecraft.getInstance().setScreen(new AssassinateScreen(payload.candidates()))));
	}
}
