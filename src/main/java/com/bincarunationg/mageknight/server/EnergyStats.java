package com.bincarunationg.mageknight.server;

import com.bincarunationg.mageknight.profile.PlayerProfile;
import com.bincarunationg.mageknight.rule.EnergyRules;

import net.minecraft.entity.player.PlayerEntity;

/** 服务端边界：把玩家实体转成 {@code PlayerStats} 后再调规则层。 */
public final class EnergyStats {
	private EnergyStats() {
	}

	public static int max(PlayerEntity player, PlayerProfile profile) {
		return EnergyRules.max(PlayerStatsAdapter.of(player), profile);
	}

	public static int slotCount(PlayerEntity player, PlayerProfile profile) {
		return EnergyRules.slotCount(PlayerStatsAdapter.of(player), profile);
	}

	public static int clampEnergy(PlayerEntity player, PlayerProfile profile, int value) {
		return EnergyRules.clampEnergy(PlayerStatsAdapter.of(player), profile, value);
	}

	public static boolean isSlotUsable(PlayerEntity player, PlayerProfile profile, int index) {
		return EnergyRules.isSlotUsable(PlayerStatsAdapter.of(player), profile, index);
	}
}
