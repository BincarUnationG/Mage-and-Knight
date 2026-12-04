package com.bincarunationg.mageknight.command.tier;

import com.bincarunationg.mageknight.server.EnergyStats;

import com.bincarunationg.mageknight.net.ProfileSync;
import com.bincarunationg.mageknight.profile.ClassType;
import com.bincarunationg.mageknight.profile.PlayerProfile;
import com.bincarunationg.mageknight.profile.Profiles;
import com.bincarunationg.mageknight.rule.TierUtil;
import com.bincarunationg.mageknight.server.ProfileService;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

/** `/tier` 的数值子命令：set / class / exp / energy / sync。 */
final class TierValuesCommand {
	/** 把本组的子命令挂到 `/tier` 上。 */
	void attach(LiteralArgumentBuilder<ServerCommandSource> root) {
		root.then(CommandManager.literal("set")
			.then(CommandManager.argument("value",
					IntegerArgumentType.integer(PlayerProfile.TIER_MIN, PlayerProfile.TIER_MAX))
				.executes(ctx -> setTier(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "value")))));
		root.then(CommandManager.literal("class")
			.then(CommandManager.literal("mage")
				.executes(ctx -> setClass(ctx.getSource(), ClassType.MAGE)))
			.then(CommandManager.literal("knight")
				.executes(ctx -> setClass(ctx.getSource(), ClassType.KNIGHT)))
			.then(CommandManager.literal("none")
				.executes(ctx -> setClass(ctx.getSource(), ClassType.NONE))));
		root.then(CommandManager.literal("exp")
			.then(CommandManager.literal("add")
				.then(CommandManager.argument("amount", IntegerArgumentType.integer(1))
					.executes(ctx -> addExp(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "amount"))))));
		root.then(CommandManager.literal("energy")
			.then(CommandManager.literal("set")
				.then(CommandManager.argument("value", IntegerArgumentType.integer(0, 100000))
					.executes(ctx -> setEnergy(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "value"))))));
		root.then(CommandManager.literal("sync")
			.executes(ctx -> sync(ctx.getSource())));
	}

	/** `/tier` 无参：一行职业/位阶/经验，一行能量/灵感/槽位，一行当前能力。 */
	int show(ServerCommandSource source) {
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}

		PlayerProfile profile = Profiles.of(player);
		if (!profile.hasClass()) {
			source.sendFeedback(() -> Text.translatable("mk.cmd.tier.noclass"), false);
			return 1;
		}

		Text head = Text.translatable(
			"mk.cmd.tier.line",
			Text.translatable(profile.classType().translationKey()),
			profile.tier(),
			Text.translatable(TierUtil.realmOf(profile).translationKey()),
			profile.exp());
		source.sendFeedback(() -> head, false);

		Text energyLine = Text.translatable(
			"mk.cmd.tier.energy",
			profile.energy(),
			EnergyStats.max(player, profile),
			profile.inspiration(),
			profile.selectedSlot() + 1,
			EnergyStats.slotCount(player, profile));
		source.sendFeedback(() -> energyLine, false);

		Text selected = TierCommandSupport.abilityText(profile.selectedAbility());
		source.sendFeedback(
			() -> Text.translatable("mk.cmd.tier.selected_ability", selected, profile.learned().size()), false);
		return 1;
	}

	private static int setTier(ServerCommandSource source, int value) {
		if (!TierCommandSupport.requirePermission(source)) {
			return 0;
		}
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}

		ProfileService.mutate(player, profile -> profile.setTier(value));
		source.sendFeedback(() -> Text.translatable("mk.cmd.tier.set", Profiles.of(player).tier()), true);
		return 1;
	}

	private static int setClass(ServerCommandSource source, ClassType type) {
		if (!TierCommandSupport.requirePermission(source)) {
			return 0;
		}
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}

		ProfileService.mutate(player, profile -> profile.setClass(type));
		source.sendFeedback(
			() -> Text.translatable("mk.cmd.tier.class", Text.translatable(type.translationKey())), true);
		return 1;
	}

	private static int addExp(ServerCommandSource source, int amount) {
		if (!TierCommandSupport.requirePermission(source)) {
			return 0;
		}
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}

		ProfileService.mutate(player, profile -> profile.addExp(amount));
		source.sendFeedback(() -> Text.translatable("mk.cmd.tier.exp", amount, Profiles.of(player).exp()), true);
		return 1;
	}

	private static int setEnergy(ServerCommandSource source, int value) {
		if (!TierCommandSupport.requirePermission(source)) {
			return 0;
		}
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}

		ProfileService.mutate(player, profile -> profile.setEnergy(value));
		source.sendFeedback(() -> Text.translatable("mk.cmd.tier.energy_set", Profiles.of(player).energy()), true);
		return 1;
	}

	private static int sync(ServerCommandSource source) {
		if (!TierCommandSupport.requirePermission(source)) {
			return 0;
		}
		ServerPlayerEntity player = TierCommandSupport.requirePlayer(source);
		if (player == null) {
			return 0;
		}

		ProfileSync.send(player);
		source.sendFeedback(() -> Text.translatable("mk.cmd.tier.sync"), false);
		return 1;
	}
}
