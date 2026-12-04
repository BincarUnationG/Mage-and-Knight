package com.bincarunationg.mageknight.command.tier;

import com.bincarunationg.mageknight.ability.Abilities;
import com.bincarunationg.mageknight.ability.AbilityDefinition;
import com.bincarunationg.mageknight.profile.PlayerProfile;
import com.bincarunationg.mageknight.profile.Profiles;

import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** `/tier` 两个子命令组共用的小工具：权限、取玩家、能力名校验与显示。 */
public final class TierCommandSupport {
	/** 需要的最低权限等级。 */
	public static final int REQUIRED_PERMISSION = 2;

	private TierCommandSupport() {
	}

	public static boolean requirePermission(ServerCommandSource source) {
		if (source.hasPermissionLevel(REQUIRED_PERMISSION)) {
			return true;
		}
		source.sendError(Text.translatable("mk.cmd.tier.no_permission", REQUIRED_PERMISSION));
		return false;
	}

	public static ServerPlayerEntity requirePlayer(ServerCommandSource source) {
		ServerPlayerEntity player = source.getPlayer();
		if (player == null) {
			source.sendError(Text.translatable("mk.cmd.tier.only_player"));
		}
		return player;
	}

	/**
	 * 校验能力存在、职业匹配、位阶够、是否已学。
	 *
	 * @param requireLearned 进槽时必须已学；学习时传 false
	 */
	public static boolean validateAbility(ServerCommandSource source, ServerPlayerEntity player,
			Identifier id, boolean requireLearned) {
		AbilityDefinition definition = Abilities.get(id).orElse(null);
		if (definition == null) {
			source.sendError(Text.translatable("mk.cmd.tier.unknown_ability", id.toString()));
			return false;
		}

		PlayerProfile profile = Profiles.of(player);
		if (!definition.availableTo(profile.classType())) {
			source.sendError(Text.translatable(
				"mk.cmd.tier.wrong_class", abilityText(id.toString()),
				Text.translatable(definition.owner().translationKey())));
			return false;
		}

		if (!definition.tierAllowed(profile.tier())) {
			source.sendError(Text.translatable(
				"mk.cmd.tier.tier_too_low", abilityText(id.toString()), definition.minTier()));
			return false;
		}

		if (requireLearned && !profile.isLearned(id.toString())) {
			source.sendError(Text.translatable("mk.cmd.tier.not_learned", abilityText(id.toString())));
			return false;
		}

		return true;
	}

	/** 能力 id 转显示文本；空串给「空」，已注册给译名，未注册给原始 id。 */
	public static Text abilityText(String abilityId) {
		if (abilityId == null || abilityId.isEmpty()) {
			return Text.translatable("mk.cmd.tier.none");
		}
		Identifier id = Identifier.tryParse(abilityId);
		if (id != null) {
			AbilityDefinition definition = Abilities.get(id).orElse(null);
			if (definition != null) {
				return Text.translatable(definition.translationKey());
			}
		}
		return Text.literal(abilityId);
	}
}
