package com.bincarunationg.mageknight.net;

import java.util.ArrayList;
import java.util.List;

import com.bincarunationg.mageknight.profile.ClassType;
import com.bincarunationg.mageknight.profile.PlayerProfile;

import net.minecraft.network.PacketByteBuf;

/**
 * 一次同步的全部字段：线上格式的唯一定义。
 *
 * <p>写端 {@link ProfileSync#send} 与读端客户端接收器都只经过这里，
 * 加字段时只改本类与 {@link #WIRE_VERSION}，不会再出现两处字段表对不上的情况。</p>
 */
public record ProfileSnapshot(boolean hasClass, ClassType classType, int tier,
		int energy, int maxEnergy, int selectedSlot, int slotCount, int inspiration,
		String selectedAbilityId, int learnedCount, List<String> slots, List<String> learned, long exp) {

	/**
	 * 线上格式版本。
	 * <p>与 {@code PlayerProfile.DATA_VERSION}（存档格式）是两件事：这个只约束同一对客户端/服务端之间的包结构。</p>
	 * <p>v2 追加 {@link #selectedAbilityId} 与 {@link #learnedCount}；
	 * v3 追加 {@link #slots} 与 {@link #learned}；v4 追加 {@link #exp}。旧字段位置不变。</p>
	 */
	public static final int WIRE_VERSION = 4;

	/** 单个 id 在包里的最大长度。 */
	private static final int MAX_ID_LENGTH = 256;

	/** 一次最多读入多少条：16 个槽位 + 已学列表，给足余量但拒绝异常大的包。 */
	private static final int MAX_LIST_SIZE = PlayerProfile.SLOT_CAPACITY * 4;

	/** 无职业、全部归零的状态。断线清缓存时用。 */
	public static ProfileSnapshot empty() {
		return new ProfileSnapshot(false, ClassType.NONE, 9, 0, 0, 0, 0, 0, "", 0, List.of(), List.of(), 0L);
	}

	public void write(PacketByteBuf buf) {
		buf.writeVarInt(WIRE_VERSION);
		// v1 字段：位置固定，永远在前
		buf.writeBoolean(hasClass);
		buf.writeVarInt(classType.ordinal());
		buf.writeVarInt(tier);
		buf.writeVarInt(energy);
		buf.writeVarInt(maxEnergy);
		buf.writeVarInt(selectedSlot);
		buf.writeVarInt(slotCount);
		buf.writeVarInt(inspiration);
		// v2 字段
		buf.writeString(selectedAbilityId == null ? "" : selectedAbilityId);
		buf.writeVarInt(learnedCount);
		// v3 字段
		writeList(buf, slots);
		writeList(buf, learned);
		// v4 字段
		buf.writeVarLong(exp);
	}

	/**
	 * 从包里读出全部字段。
	 * <p>未知的职业序号按 {@link ClassType#NONE} 处理，坏包只表现为"没有职业"，不会越界崩溃。
	 * 旧版本的包没有末尾字段，按版本补默认值。</p>
	 */
	public static ProfileSnapshot read(PacketByteBuf buf) {
		int version = buf.readVarInt();
		boolean hasClass = buf.readBoolean();
		int ordinal = buf.readVarInt();

		ClassType[] values = ClassType.values();
		ClassType classType = (ordinal >= 0 && ordinal < values.length) ? values[ordinal] : ClassType.NONE;

		int tier = buf.readVarInt();
		int energy = buf.readVarInt();
		int maxEnergy = buf.readVarInt();
		int selectedSlot = buf.readVarInt();
		int slotCount = buf.readVarInt();
		int inspiration = buf.readVarInt();

		String selectedAbilityId = "";
		int learnedCount = 0;
		if (version >= 2) {
			selectedAbilityId = buf.readString(MAX_ID_LENGTH);
			learnedCount = buf.readVarInt();
		}

		List<String> slots = List.of();
		List<String> learned = List.of();
		if (version >= 3) {
			slots = readList(buf);
			learned = readList(buf);
		}

		long exp = 0L;
		if (version >= 4) {
			exp = buf.readVarLong();
		}
		// version > WIRE_VERSION：对端比本地新，多出来的字段读不到，忽略即可
		return new ProfileSnapshot(hasClass, classType, tier, energy, maxEnergy, selectedSlot, slotCount,
			inspiration, selectedAbilityId, learnedCount, slots, learned, exp);
	}

	private static void writeList(PacketByteBuf buf, List<String> values) {
		int size = (values == null) ? 0 : values.size();
		buf.writeVarInt(size);
		for (int i = 0; i < size; i++) {
			buf.writeString(values.get(i), MAX_ID_LENGTH);
		}
	}

	private static List<String> readList(PacketByteBuf buf) {
		int size = buf.readVarInt();
		if (size <= 0) {
			return List.of();
		}
		int count = Math.min(size, MAX_LIST_SIZE);
		List<String> values = new ArrayList<>(count);
		for (int i = 0; i < count; i++) {
			String value = buf.readString(MAX_ID_LENGTH);
			values.add(value == null ? "" : value);
		}
		return List.copyOf(values);
	}
}
