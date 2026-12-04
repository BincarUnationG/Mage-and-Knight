package com.bincarunationg.mageknight.rule;

import com.bincarunationg.mageknight.profile.ClassType;
import com.bincarunationg.mageknight.profile.PlayerProfile;

/**
 * 位阶数值表
 * <p>索引约定：数组下标 = 位阶编号。</p>
 */
public final class TierTable {
	/** 能量上限表。*/
	private static final int[] ENERGY_CAP = {
		800, // 0 阶
		600, // 1 阶
		450, // 2 阶
		350, // 3 阶
		280, // 4 阶
		220, // 5 阶
		180, // 6 阶
		150, // 7 阶
		120, // 8 阶
		100  // 9 阶
	};

	/** 法师的「法术位」基础数量（面板与指令里对骑士不叫这个名字）。*/
	private static final int[] MAGE_SLOTS = {6, 6, 5, 5, 4, 4, 3, 3, 2, 1};

	/** 骑士的「反射位」基础数量（内部沿用肌肉记忆的说法）。*/
	private static final int[] KNIGHT_SLOTS = {5, 5, 4, 4, 3, 3, 2, 2, 1, 0};

	/**
	 * 从该阶升到下一阶所需的经验（熟练度）上限，满了才有资格进阶。
	 * <p>下标 = 当前阶；0 阶已是顶点，上限为 0。跨境界的两步（5→4、3→2）刻意更陡。</p>
	 */
	private static final long[] EXP_CAP = {
		0L,      // 0 阶：已到顶
		12000L,  // 1 → 0
		9000L,   // 2 → 1
		6500L,   // 3 → 2（进阶传说 → 神话）
		4500L,   // 4 → 3
		3000L,   // 5 → 4（进凡尘 → 传说）
		2000L,   // 6 → 5
		1400L,   // 7 → 6
		1000L,   // 8 → 7
		700L     // 9 → 8
	};

	private TierTable() {
	}

	/** 能量上限。无职业返回 0。 */
	public static int energyCap(ClassType type, int tier) {
		if (type == null || type == ClassType.NONE) {
			return 0;
		}
		return ENERGY_CAP[clampTier(tier)];
	}

	/**
	 * 基础槽位数量
	 * <p>实际槽位数量见 {@code rule.EnergyRules#slotCount}</p>
	 */
	public static int slotCount(ClassType type, int tier) {
		if (type == null || type == ClassType.NONE) {
			return 0;
		}
		int[] table = (type == ClassType.MAGE) ? MAGE_SLOTS : KNIGHT_SLOTS;
		return table[clampTier(tier)];
	}

	/**
	 * 该阶升到下一阶所需的经验上限；0 阶（顶点）返回 0，表示不再需要经验。
	 * <p>经验本身不自动升阶，攒满后还要靠仪式或物品触发进阶。</p>
	 */
	public static long expCap(int tier) {
		return EXP_CAP[clampTier(tier)];
	}

	/** 把位阶夹回合法区间；每次写入或读到旧值后都应该调用一次。 */
	private static int clampTier(int tier) {
		return Math.max(PlayerProfile.TIER_MIN, Math.min(PlayerProfile.TIER_MAX, tier));
	}
}
