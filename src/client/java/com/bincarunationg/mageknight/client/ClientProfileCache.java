package com.bincarunationg.mageknight.client;

import java.util.List;

import com.bincarunationg.mageknight.net.ProfileSnapshot;
import com.bincarunationg.mageknight.profile.ClassType;
import com.bincarunationg.mageknight.profile.PlayerProfile;

/**
 * 客户端侧的数值缓存。
 *
 * <p>它<b>只是服务端数据的镜像</b>，不是权威。客户端任何判定都不许读它做决定</p>
 */
public final class ClientProfileCache {
	private static boolean hasClass;
	private static ClassType classType = ClassType.NONE;
	private static int tier = 9;
	private static int energy;
	private static int maxEnergy;
	private static int selectedSlot;
	private static int slotCount;
	private static int inspiration;
	private static String selectedAbilityId = "";
	private static int learnedCount;
	private static long exp;
	/** 槽位内容：下标 = 槽位号，空串 = 空槽。长度可能短于 {@link PlayerProfile#SLOT_CAPACITY}。 */
	private static List<String> slots = List.of();
	/** 已学能力 id，顺序与服务端一致。 */
	private static List<String> learned = List.of();

	private ClientProfileCache() {
	}

	/** 由网络接收器{@link ClientProfileReceiver}在客户端线程调用。 */
	public static void update(ProfileSnapshot snapshot) {
		ClientProfileCache.hasClass = snapshot.hasClass();
		ClientProfileCache.classType = snapshot.classType();
		ClientProfileCache.tier = snapshot.tier();
		ClientProfileCache.energy = snapshot.energy();
		ClientProfileCache.maxEnergy = snapshot.maxEnergy();
		ClientProfileCache.selectedSlot = snapshot.selectedSlot();
		ClientProfileCache.slotCount = snapshot.slotCount();
		ClientProfileCache.inspiration = snapshot.inspiration();
		ClientProfileCache.selectedAbilityId = snapshot.selectedAbilityId();
		ClientProfileCache.learnedCount = snapshot.learnedCount();
		ClientProfileCache.exp = snapshot.exp();
		ClientProfileCache.slots = snapshot.slots();
		ClientProfileCache.learned = snapshot.learned();
	}

	/** 断开连接时清空，避免把上一个存档的数据带入到下一个世界。 */
	public static void clear() {
		update(ProfileSnapshot.empty());
	}

	public static boolean hasClass() {
		return hasClass;
	}

	public static ClassType classType() {
		return classType;
	}

	public static int tier() {
		return tier;
	}

	public static int energy() {
		return energy;
	}

	public static int maxEnergy() {
		return maxEnergy;
	}

	public static int selectedSlot() {
		return selectedSlot;
	}

	public static int slotCount() {
		return slotCount;
	}

	public static int inspiration() {
		return inspiration;
	}

	/** 当前选中槽位的能力 id；空槽或未同步到内容时为空串。 */
	public static String selectedAbilityId() {
		return selectedAbilityId;
	}

	/** 已学能力数量，只用于界面提示。 */
	public static int learnedCount() {
		return learnedCount;
	}

	/** 累计经验，界面展示用。 */
	public static long exp() {
		return exp;
	}

	/** 取指定槽位的能力 id；越界或空槽返回空串。 */
	public static String slotAbility(int index) {
		if (index < 0 || index >= slots.size()) {
			return "";
		}
		return slots.get(index);
	}

	/** 槽位内容只读视图。 */
	public static List<String> slots() {
		return slots;
	}

	/** 已学能力 id 只读视图。 */
	public static List<String> learned() {
		return learned;
	}
}
