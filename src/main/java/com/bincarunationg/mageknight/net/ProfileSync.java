package com.bincarunationg.mageknight.net;

import com.bincarunationg.mageknight.server.EnergyStats;

import com.bincarunationg.mageknight.MageKnightIds;

import java.util.ArrayList;
import java.util.List;

import com.bincarunationg.mageknight.profile.PlayerProfile;
import com.bincarunationg.mageknight.profile.Profiles;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

/**
 * 玩家数据同步。
 * <p>线上格式见 {@link ProfileSnapshot}：字段顺序只在那里定义一次。</p>
 */
public final class ProfileSync {
	/** 通道标识：{@code mage-and-knight:profile_sync}。 */
	public static final Identifier CHANNEL = new Identifier(MageKnightIds.MOD_ID, "profile_sync");

	private ProfileSync() {
	}

	/** 同步的注册 */
	public static void register() {
		ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> send(handler.player));
	}

	/** 把当前玩家的数据全量发给他的客户端。 */
	public static void send(ServerPlayerEntity player) {
		PacketByteBuf buf = PacketByteBufs.create();
		snapshot(player, Profiles.of(player)).write(buf);
		ServerPlayNetworking.send(player, CHANNEL, buf);
	}

	/** 把数据容器转成一份待发送的快照（派生值在这里一次算完）。 */
	private static ProfileSnapshot snapshot(ServerPlayerEntity player, PlayerProfile profile) {
		List<String> slots = new ArrayList<>(PlayerProfile.SLOT_CAPACITY);
		for (int i = 0; i < PlayerProfile.SLOT_CAPACITY; i++) {
			slots.add(profile.slotAbility(i));
		}
		return new ProfileSnapshot(
			profile.hasClass(),
			profile.classType(),
			profile.tier(),
			profile.energy(),
			EnergyStats.max(player, profile),
			profile.selectedSlot(),
			EnergyStats.slotCount(player, profile),
			profile.inspiration(),
			profile.selectedAbility(),
			profile.learned().size(),
			List.copyOf(slots),
			List.copyOf(profile.learned()),
			profile.exp());
	}
}
