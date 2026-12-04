package com.bincarunationg.mageknight.server;

import java.util.function.Consumer;

import com.bincarunationg.mageknight.net.ProfileSync;
import com.bincarunationg.mageknight.profile.PlayerProfile;
import com.bincarunationg.mageknight.profile.Profiles;
import com.bincarunationg.mageknight.rule.EnergyRules;
import com.bincarunationg.mageknight.rule.TierTable;

import net.minecraft.server.network.ServerPlayerEntity;

/**
 * 服务端玩家数据的唯一写入口：改完 → 归一化 → 同步。
 *
 * <p>任何会改动 {@link PlayerProfile} 的代码都应该走 {@link #mutate}，
 * 这样"改完必须夹回合法区间、必须重发同步包"这两条不变量只需要维护一处。</p>
 */
public final class ProfileService {
	private ProfileService() {
	}

	/**
	 * 修改玩家数据并同步。
	 *
	 * @param player 目标玩家
	 * @param change 在数据容器上做的修改
	 */
	public static void mutate(ServerPlayerEntity player, Consumer<PlayerProfile> change) {
		PlayerProfile profile = Profiles.of(player);
		change.accept(profile);
		normalize(player, profile);
		ProfileSync.send(player);
	}

	/**
	 * 任何修改后都必须满足的不变量。
	 * <p>能量夹在上限内；经验夹在"当前位阶的熟练度上限"内；选中槽位夹在"当前位阶真正可用的槽位"内——
	 * 后者与容器容量 {@code SLOT_CAPACITY} 不是一回事（法师 9 阶只有 1 个法术位）。</p>
	 */
	private static void normalize(ServerPlayerEntity player, PlayerProfile profile) {
		profile.setEnergy(EnergyStats.clampEnergy(player, profile, profile.energy()));
		profile.setExp(Math.min(profile.exp(), Math.max(0L, TierTable.expCap(profile.tier()))));

		int usable = EnergyStats.slotCount(player, profile);
		profile.selectSlot(Math.min(profile.selectedSlot(), Math.max(0, usable - 1)));
	}
}
