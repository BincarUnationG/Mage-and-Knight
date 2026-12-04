package com.bincarunationg.mageknight.rule;

import com.bincarunationg.mageknight.profile.PlayerProfile;

/** 能量相关的派生逻辑；只吃 {@link PlayerStats}，不碰 Minecraft 实体。 */
public final class EnergyRules {
	private EnergyRules() {
	}

	/**
	 * 能量上限：位阶基础值 + 装备/状态加成。
	 *
	 * <p>TODO 第三批：位阶基础值之外的加成从 {@code stats} 与装备读取，这里目前只返回基础值。</p>
	 */
	public static int max(PlayerStats stats, PlayerProfile profile) {
		if (!profile.hasClass()) {
			return 0;
		}
		return TierTable.energyCap(profile.classType(), profile.tier());
	}

	/**
	 * 当前可用槽位数量：位阶基础值 + 加成，且不超过 {@link PlayerProfile#SLOT_CAPACITY}。
	 *
	 * <p>TODO 第三批：法杖/法典铭刻、副职业、凡尘上限突破从这里叠加。</p>
	 */
	public static int slotCount(PlayerStats stats, PlayerProfile profile) {
		int base = TierTable.slotCount(profile.classType(), profile.tier());
		int bonus = 0;
		return Math.min(base + bonus, PlayerProfile.SLOT_CAPACITY);
	}

	/** 把能量夹回合法区间；每次写入或读到旧值后都应该调用一次。 */
	public static int clampEnergy(PlayerStats stats, PlayerProfile profile, int value) {
		return Math.max(0, Math.min(max(stats, profile), value));
	}

	/** 判断槽位是否在当前位阶允许的范围内。 */
	public static boolean isSlotUsable(PlayerStats stats, PlayerProfile profile, int index) {
		return index >= 0 && index < slotCount(stats, profile);
	}
}
