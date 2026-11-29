package com.avalon.item;

import com.avalon.AvalonMod;
import com.avalon.game.AvalonGame;
import com.avalon.game.AvalonGames;
import com.avalon.role.Role;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.Level;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public final class ModItems {
	private static final EnumMap<Role, Item> ROLE_ITEMS = new EnumMap<>(Role.class);
	private static final Map<Item, Role> ITEM_TO_ROLE = new HashMap<>();

	public static Item READY_TOKEN;
	public static Item EVIL_DONE;
	public static Item REVEAL_DONE;
	public static Item SPEECH_DONE;
	public static Item LEADER_BADGE;
	public static Item VOTE_APPROVE;
	public static Item VOTE_REJECT;
	public static Item QUEST_SUCCESS;
	public static Item QUEST_FAIL;
	public static Item ASSASSIN_BLADE;

	/** @deprecated kept so old worlds don't crash; not used in new games */
	@Deprecated
	public static Item IDENTITY_CARD;

	private ModItems() {
	}

	public static void register() {
		for (Role role : Role.values()) {
			Item item = Registry.register(
				BuiltInRegistries.ITEM,
				ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, "role_" + role.path()),
				new IdentityCardItem(roleProps(role))
			);
			ROLE_ITEMS.put(role, item);
			ITEM_TO_ROLE.put(item, role);
		}

		IDENTITY_CARD = Registry.register(
			BuiltInRegistries.ITEM,
			ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, "identity_card"),
			new IdentityCardItem(new Item.Properties().stacksTo(1))
		);

		READY_TOKEN = registerAction("ready_token", "就绪确认", ChatFormatting.GREEN,
			"看清座位后右键。", "全员就绪后进入夜视流程。",
			(g, p) -> g.ready(p));

		EVIL_DONE = registerAction("evil_done", "互认完毕", ChatFormatting.DARK_RED,
			"坏人互认结束后右键。", "在场坏人都确认后才会继续。",
			(g, p) -> g.evilDone(p));

		REVEAL_DONE = registerAction("reveal_done", "阅毕确认", ChatFormatting.AQUA,
			"看完夜视情报后右键。", "确认后进入下一环节。",
			(g, p) -> g.onRevealDone(p));

		SPEECH_DONE = registerAction("speech_done", "发言结束", ChatFormatting.GOLD,
			"队长发言结束后右键。", "进入提名界面。",
			(g, p) -> g.beginPropose(p));

		LEADER_BADGE = Registry.register(
			BuiltInRegistries.ITEM,
			ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, "leader_badge"),
			new LeaderBadgeItem(utilProps("队长徽章", ChatFormatting.GOLD,
				"当前队长持有。", "发言时右键可打开操作。"))
		);

		VOTE_APPROVE = Registry.register(
			BuiltInRegistries.ITEM,
			ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, "vote_approve"),
			new TeamVoteItem(true, utilProps("赞成票", ChatFormatting.GREEN,
				"同意这支队伍。", "右键投下赞成。"))
		);

		VOTE_REJECT = Registry.register(
			BuiltInRegistries.ITEM,
			ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, "vote_reject"),
			new TeamVoteItem(false, utilProps("反对票", ChatFormatting.RED,
				"否决这支队伍。", "右键投下反对。"))
		);

		QUEST_SUCCESS = Registry.register(
			BuiltInRegistries.ITEM,
			ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, "quest_success"),
			new QuestCardItem(true, utilProps("成功卡", ChatFormatting.AQUA,
				"任务出成功。", "好人只能出这一张。"))
		);

		QUEST_FAIL = Registry.register(
			BuiltInRegistries.ITEM,
			ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, "quest_fail"),
			new QuestCardItem(false, utilProps("失败卡", ChatFormatting.DARK_RED,
				"任务出失败。", "仅坏人持有。"))
		);

		ASSASSIN_BLADE = Registry.register(
			BuiltInRegistries.ITEM,
			ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, "assassin_blade"),
			new AssassinBladeItem(utilProps("刺客之刃", ChatFormatting.RED,
				"刺杀时右键。", "选中你认为是梅林的人。"))
		);

		Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, "main"),
			FabricItemGroup.builder()
				.title(Component.literal("阿瓦隆").withStyle(ChatFormatting.GOLD))
				.icon(() -> roleStack(Role.MERLIN))
				.displayItems((params, out) -> {
					for (Role role : Role.values()) {
						out.accept(roleStack(role));
					}
					out.accept(new ItemStack(READY_TOKEN));
					out.accept(new ItemStack(EVIL_DONE));
					out.accept(new ItemStack(REVEAL_DONE));
					out.accept(new ItemStack(SPEECH_DONE));
					out.accept(new ItemStack(LEADER_BADGE));
					out.accept(new ItemStack(VOTE_APPROVE));
					out.accept(new ItemStack(VOTE_REJECT));
					out.accept(new ItemStack(QUEST_SUCCESS));
					out.accept(new ItemStack(QUEST_FAIL));
					out.accept(new ItemStack(ASSASSIN_BLADE));
				})
				.build()
		);
	}

	private static Item.Properties roleProps(Role role) {
		return new Item.Properties()
			.stacksTo(1)
			.component(DataComponents.CUSTOM_NAME, role.coloredName())
			.component(DataComponents.LORE, new ItemLore(List.of(
				Component.literal(role.lore1()).withStyle(ChatFormatting.GRAY),
				Component.literal(role.lore2()).withStyle(ChatFormatting.DARK_GRAY),
				Component.literal(role.lore3()).withStyle(ChatFormatting.DARK_GRAY),
				Component.literal(role.isGood() ? "阵营 · 好人" : "阵营 · 坏人")
					.withStyle(role.isGood() ? ChatFormatting.GREEN : ChatFormatting.RED),
				Component.literal("右键可再看自己的身份").withStyle(ChatFormatting.DARK_PURPLE)
			)));
	}

	private static Item.Properties utilProps(String name, ChatFormatting color, String lore1, String lore2) {
		return new Item.Properties()
			.stacksTo(1)
			.component(DataComponents.CUSTOM_NAME, Component.literal(name).withStyle(color, ChatFormatting.BOLD))
			.component(DataComponents.LORE, new ItemLore(List.of(
				Component.literal(lore1).withStyle(ChatFormatting.GRAY),
				Component.literal(lore2).withStyle(ChatFormatting.DARK_GRAY)
			)));
	}

	private static Item registerAction(String path, String name, ChatFormatting color,
									   String lore1, String lore2, BiConsumer<AvalonGame, ServerPlayer> action) {
		Item item = new PhaseActionItem(utilProps(name, color, lore1, lore2), action);
		return Registry.register(
			BuiltInRegistries.ITEM,
			ResourceLocation.fromNamespaceAndPath(AvalonMod.MOD_ID, path),
			item
		);
	}

	public static ItemStack roleStack(Role role) {
		Item item = ROLE_ITEMS.get(role);
		if (item == null) {
			return ItemStack.EMPTY;
		}
		ItemStack stack = new ItemStack(item);
		stack.set(DataComponents.CUSTOM_NAME, role.coloredName());
		stack.set(DataComponents.LORE, new ItemLore(List.of(
			Component.literal(role.lore1()).withStyle(ChatFormatting.GRAY),
			Component.literal(role.lore2()).withStyle(ChatFormatting.DARK_GRAY),
			Component.literal(role.lore3()).withStyle(ChatFormatting.DARK_GRAY),
			Component.literal(role.isGood() ? "阵营 · 好人" : "阵营 · 坏人")
				.withStyle(role.isGood() ? ChatFormatting.GREEN : ChatFormatting.RED),
			Component.literal("右键可再看自己的身份").withStyle(ChatFormatting.DARK_PURPLE)
		)));
		return stack;
	}

	public static Item roleItem(Role role) {
		return ROLE_ITEMS.get(role);
	}

	public static Role roleOf(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return null;
		}
		return ITEM_TO_ROLE.get(stack.getItem());
	}

	public static boolean isRoleCard(ItemStack stack) {
		return roleOf(stack) != null || (!stack.isEmpty() && stack.is(IDENTITY_CARD));
	}

	public static boolean isAvalonTool(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return false;
		}
		Item i = stack.getItem();
		return isRoleCard(stack)
			|| i == READY_TOKEN || i == EVIL_DONE || i == REVEAL_DONE || i == SPEECH_DONE
			|| i == LEADER_BADGE || i == VOTE_APPROVE || i == VOTE_REJECT
			|| i == QUEST_SUCCESS || i == QUEST_FAIL || i == ASSASSIN_BLADE;
	}

	private static AvalonGame game() {
		return AvalonGames.current();
	}

	public static class PhaseActionItem extends Item {
		private final BiConsumer<AvalonGame, ServerPlayer> action;

		public PhaseActionItem(Properties properties, BiConsumer<AvalonGame, ServerPlayer> action) {
			super(properties);
			this.action = action;
		}

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (!level.isClientSide && player instanceof ServerPlayer sp) {
				AvalonGame g = game();
				if (g != null) {
					action.accept(g, sp);
				}
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}
	}

	public static class IdentityCardItem extends Item {
		public IdentityCardItem(Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (!level.isClientSide && player instanceof ServerPlayer sp) {
				AvalonGame g = game();
				if (g != null) {
					g.onIdentityCardUse(sp);
				}
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}
	}

	public static class LeaderBadgeItem extends Item {
		public LeaderBadgeItem(Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (!level.isClientSide && player instanceof ServerPlayer sp) {
				AvalonGame g = game();
				if (g != null) {
					g.onLeaderBadgeUse(sp);
				}
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}
	}

	public static class TeamVoteItem extends Item {
		private final boolean approve;

		public TeamVoteItem(boolean approve, Properties properties) {
			super(properties);
			this.approve = approve;
		}

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (!level.isClientSide && player instanceof ServerPlayer sp) {
				AvalonGame g = game();
				if (g != null) {
					g.castTeamVote(sp, approve);
				}
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}
	}

	public static class QuestCardItem extends Item {
		private final boolean success;

		public QuestCardItem(boolean success, Properties properties) {
			super(properties);
			this.success = success;
		}

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (!level.isClientSide && player instanceof ServerPlayer sp) {
				AvalonGame g = game();
				if (g != null) {
					g.castQuestVote(sp, success);
				}
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}
	}

	public static class AssassinBladeItem extends Item {
		public AssassinBladeItem(Properties properties) {
			super(properties);
		}

		@Override
		public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
			ItemStack stack = player.getItemInHand(hand);
			if (!level.isClientSide && player instanceof ServerPlayer sp) {
				AvalonGame g = game();
				if (g != null) {
					g.openAssassinateGui(sp);
				}
			}
			return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
		}
	}
}
