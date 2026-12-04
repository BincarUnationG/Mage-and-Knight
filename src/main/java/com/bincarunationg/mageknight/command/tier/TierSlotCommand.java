package com.bincarunationg.mageknight.command.tier;

import com.bincarunationg.mageknight.server.EnergyStats;

import com.bincarunationg.mageknight.profile.PlayerProfile;
import com.bincarunationg.mageknight.profile.Profiles;
import com.bincarunationg.mageknight.server.ProfileService;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** `/tier` 的槽位子命令：slots / learn / forget / slot / select。 */
final class TierSlotCommand {
	/** 把本组的子命令挂到 `/tier` 上。 */
	void attach(LiteralArgumentBuilder<ServerCommandSource> root) {
		root.then(CommandManager.literal("slots")
			.executes(ctx -> slots(ctx.getSource())));
		root.then(CommandManager.literal("learn")
			.then(CommandManager.argument("ability", IdentifierArgumentType.identifier())
				.executes(ctx -> learn(ctx.getSource(), IdentifierArgumentType.getIdentifier(ctx, "ability")))));
		root.then(CommandManager.literal("forget")
			.then(CommandManager.argument("ability", IdentifierArgumentType.identifier())
				.executes(ctx -> forget(ctx.getSource(), IdentifierArgumentType.getIdentifier(ctx, "ability")))));
		root.then(CommandManager.literal("slot")
			.then(CommandManager.argument("index",
					IntegerArgumentType.integer(1, PlayerProfile.SLOT_CAPACITY))
				.then(CommandManager.literal("none")
					.executes(ctx -> setSlot(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "index"), null)))
				.then(CommandManager.argument("ability", IdentifierArgumentType.identifier())
					.executes(ctx -> setSlot(ctx.getSource(),
						IntegerArgumentType.getInteger(ctx, "index"),
						IdentifierArgumentType.getIdentifier(ctx, "ability"))))));
		root.then(CommandManager.literal("select")
			.then(CommandManager.argument("index",
					IntegerArgumentType.integer(1, PlayerProfile.SLOT_CAPACITY))
				.executes(ctx -> select(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "index")))));
	}

	/** 逐个打印 16 个槽位：▶ 选中、× 未解锁、· 可用但未选中。 */
	private static int slots(ServerCommandSource source) {
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}

		PlayerProfile profile = Profiles.of(player);
		int usable = EnergyStats.slotCount(player, profile);

		source.sendFeedback(() -> Text.translatable(
			"mk.cmd.tier.slots_header", usable, PlayerProfile.SLOT_CAPACITY, profile.selectedSlot() + 1), false);

		for (int i = 0; i < PlayerProfile.SLOT_CAPACITY; i++) {
			int index = i;
			Text mark;
			if (i == profile.selectedSlot()) {
				mark = Text.literal("▶");
			} else if (i >= usable) {
				mark = Text.literal("×");
			} else {
				mark = Text.literal("·");
			}
			Text content = TierCommandSupport.abilityText(profile.slotAbility(i));
			source.sendFeedback(() -> Text.translatable("mk.cmd.tier.slot_entry", mark, index + 1, content), false);
		}

		if (usable < PlayerProfile.SLOT_CAPACITY) {
			source.sendFeedback(() -> Text.translatable("mk.cmd.tier.slot_locked_note"), false);
		}
		return 1;
	}

	private static int learn(ServerCommandSource source, Identifier id) {
		if (!TierCommandSupport.requirePermission(source)) {
			return 0;
		}
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}
		if (!TierCommandSupport.validateAbility(source, player, id, false)) {
			return 0;
		}

		ProfileService.mutate(player, profile -> profile.learn(id.toString()));

		source.sendFeedback(() -> Text.translatable(
			"mk.cmd.tier.learn", TierCommandSupport.abilityText(id.toString()),
			Profiles.of(player).learned().size()), true);
		return 1;
	}

	private static int forget(ServerCommandSource source, Identifier id) {
		if (!TierCommandSupport.requirePermission(source)) {
			return 0;
		}
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}
		if (!TierCommandSupport.validateAbility(source, player, id, false)) {
			return 0;
		}

		PlayerProfile profile = Profiles.of(player);
		if (!profile.isLearned(id.toString())) {
			source.sendError(Text.translatable("mk.cmd.tier.not_learned",
				TierCommandSupport.abilityText(id.toString())));
			return 0;
		}

		ProfileService.mutate(player, p -> p.forget(id.toString()));

		source.sendFeedback(() -> Text.translatable(
			"mk.cmd.tier.forget", TierCommandSupport.abilityText(id.toString()),
			Profiles.of(player).learned().size()), true);
		return 1;
	}

	private static int setSlot(ServerCommandSource source, int slotNumber, Identifier id) {
		if (!TierCommandSupport.requirePermission(source)) {
			return 0;
		}
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}

		PlayerProfile profile = Profiles.of(player);
		int index = slotNumber - 1;
		if (index < 0 || index >= PlayerProfile.SLOT_CAPACITY) {
			source.sendError(Text.translatable("mk.cmd.tier.slot_out_of_range", 1, PlayerProfile.SLOT_CAPACITY));
			return 0;
		}
		int usable = EnergyStats.slotCount(player, profile);
		if (index >= usable) {
			source.sendError(Text.translatable("mk.cmd.tier.slot_locked", slotNumber, usable));
			return 0;
		}

		// id == null 表示显式清空（/tier slot <n> none）
		if (id == null) {
			ProfileService.mutate(player, p -> p.clearSlot(index));
			source.sendFeedback(() -> Text.translatable("mk.cmd.tier.slot_cleared", slotNumber), true);
			return 1;
		}

		if (!TierCommandSupport.validateAbility(source, player, id, true)) {
			return 0;
		}

		ProfileService.mutate(player, p -> p.setSlot(index, id.toString()));
		source.sendFeedback(() -> Text.translatable(
			"mk.cmd.tier.slot_set", slotNumber, TierCommandSupport.abilityText(id.toString())), true);
		return 1;
	}

	private static int select(ServerCommandSource source, int slotNumber) {
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}

		PlayerProfile profile = Profiles.of(player);
		int index = slotNumber - 1;
		int usable = EnergyStats.slotCount(player, profile);
		if (index < 0 || index >= usable) {
			source.sendError(Text.translatable("mk.cmd.tier.slot_locked", slotNumber, usable));
			return 0;
		}

		ProfileService.mutate(player, p -> p.selectSlot(index));
		source.sendFeedback(() -> Text.translatable(
			"mk.cmd.tier.select", Profiles.of(player).selectedSlot() + 1), true);
		return 1;
	}
}
