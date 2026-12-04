package com.bincarunationg.mageknight.profile;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class PlayerProfile {
	/** 数据版本。v3 起加入槽位内容与已学能力。*/
	public static final int DATA_VERSION = 3;

	/** 位阶的默认值。*/
	public static final int TIER_DEFAULT = 9;
	public static final int TIER_MIN = 0;
	public static final int TIER_MAX = 9;

	/** 基础槽位数；实际可用数量见 {@code EnergyRules#slotCount}。 */
	public static final int BASE_SLOT_COUNT = 6;

	/** 预置槽位数组的容量。0+1+1+2+2+3+3+4+4 */
	public static final int SLOT_CAPACITY = 16;

	// ─ NBT 键名 ─
	private static final String KEY_VERSION = "mk_ver";
	private static final String KEY_CLASS = "mk_class";
	private static final String KEY_TIER = "mk_tier";
	private static final String KEY_EXP = "mk_exp";
	private static final String KEY_ENERGY = "mk_energy";
	private static final String KEY_INSPIRATION = "mk_inspiration";
	private static final String KEY_SELECTED_SLOT = "mk_selected_slot";
	private static final String KEY_SLOTS = "mk_slots";
	private static final String KEY_LEARNED = "mk_learned";
	private static final String KEY_INCANTATIONS = "mk_incantations";
	private static final String KEY_GESTURES = "mk_gestures";

	private static final Logger LOGGER = LoggerFactory.getLogger(PlayerProfile.class);

	private ClassType classType = ClassType.NONE;
	private int tier = TIER_DEFAULT;
	private long exp;
	private int energy;
	private int inspiration;
	private int selectedSlot;

	/** 槽位内容：下标 = 槽位号，{@code ""} = 空。长度恒定，与位阶无关。 */
	private final String[] slots = new String[SLOT_CAPACITY];

	/** 已学会的能力 id。 */
	private final Set<String> learned = new LinkedHashSet<>();

	/** 能力 id → 咒语文本（法师渠道）。 */
	private final Map<String, String> incantations = new LinkedHashMap<>();

	/** 能力 id → 手势按键序列（法师渠道）。 */
	private final Map<String, List<String>> gestures = new LinkedHashMap<>();

	public PlayerProfile() {
		clearSlots();
	}

	// ─ 读取操作 ─

	public ClassType classType() {
		return classType;
	}

	/** 是否已获得职业。无职业时 {@link #tier()} 没有意义。 */
	public boolean hasClass() {
		return classType != ClassType.NONE;
	}

	public int tier() {
		return tier;
	}

	public long exp() {
		return exp;
	}

	/** 当前能量值。上限见 {@code EnergyRules.max}。 */
	public int energy() {
		return energy;
	}

	public int inspiration() {
		return inspiration;
	}

	public int selectedSlot() {
		return selectedSlot;
	}

	/** 当前选中槽位里的能力 id；空槽返回空串。 */
	public String selectedAbility() {
		return slotAbility(selectedSlot);
	}

	// ─ 槽位内容 ─

	/** 取指定槽位的能力 id；越界或空槽返回空串。 */
	public String slotAbility(int index) {
		if (index < 0 || index >= SLOT_CAPACITY) {
			return "";
		}
		return slots[index];
	}

	/** 写入槽位内容；{@code null}/空白视为清空。下标越界静默忽略。 */
	public void setSlot(int index, String abilityId) {
		if (index < 0 || index >= SLOT_CAPACITY) {
			return;
		}
		slots[index] = normalizeId(abilityId);
	}

	public void clearSlot(int index) {
		setSlot(index, "");
	}

	/** 清空全部槽位。 */
	public void clearSlots() {
		for (int i = 0; i < SLOT_CAPACITY; i++) {
			slots[i] = "";
		}
	}

	// ─ 已学能力 ─

	public boolean isLearned(String abilityId) {
		return learned.contains(normalizeId(abilityId));
	}

	/** 学会一个能力；空 id 忽略。 */
	public void learn(String abilityId) {
		String id = normalizeId(abilityId);
		if (!id.isEmpty()) {
			learned.add(id);
		}
	}

	/** 忘掉一个能力；对应槽位与绑定一并清掉，避免留下悬空引用。 */
	public void forget(String abilityId) {
		String id = normalizeId(abilityId);
		if (id.isEmpty()) {
			return;
		}
		learned.remove(id);
		incantations.remove(id);
		gestures.remove(id);
		for (int i = 0; i < SLOT_CAPACITY; i++) {
			if (slots[i].equals(id)) {
				slots[i] = "";
			}
		}
	}

	/** 已学会的能力 id（只读视图）。 */
	public Set<String> learned() {
		return Collections.unmodifiableSet(learned);
	}

	// ─ 咒语 / 手势 ─

	public String incantation(String abilityId) {
		return incantations.getOrDefault(normalizeId(abilityId), "");
	}

	public void setIncantation(String abilityId, String text) {
		String id = normalizeId(abilityId);
		if (id.isEmpty()) {
			return;
		}
		String value = (text == null) ? "" : text.trim();
		if (value.isEmpty()) {
			incantations.remove(id);
		} else {
			incantations.put(id, value);
		}
	}

	public List<String> gesture(String abilityId) {
		return List.copyOf(gestures.getOrDefault(normalizeId(abilityId), List.of()));
	}

	public void setGesture(String abilityId, List<String> keys) {
		String id = normalizeId(abilityId);
		if (id.isEmpty()) {
			return;
		}
		if (keys == null || keys.isEmpty()) {
			gestures.remove(id);
			return;
		}
		gestures.put(id, List.copyOf(keys));
	}

	// ─ 写入操作 ─

	public void setClass(ClassType type) {
		this.classType = (type == null) ? ClassType.NONE : type;
	}

	/** 位阶变化时清空熟练度；合法性与夹取由服务端入口负责。 */
	public void setTier(int value) {
		int next = clampTier(value);
		if (next != this.tier) {
			this.exp = 0L;
		}
		this.tier = next;
	}

	public void addExp(long amount) {
		if (amount <= 0) {
			return;
		}
		this.exp += amount;
	}

	/** 经验写入；上限由 {@code ProfileService} 归一化时按位阶夹取。 */
	public void setExp(long value) {
		this.exp = Math.max(0L, value);
	}

	/** 能量设置；下限固定为 0。上限见 {@code EnergyRules.max}  */
	public void setEnergy(int value) {
		this.energy = Math.max(0, value);
	}

	/** 消耗能量。不足时不扣、返回 false。*/
	public boolean spendEnergy(int amount) {
		if (amount <= 0) {
			return true;
		}
		if (this.energy < amount) {
			return false;
		}
		this.energy -= amount;
		return true;
	}

	public void addEnergy(int amount) {
		this.energy = Math.max(0, this.energy + amount);
	}

	public void setInspiration(int value) {
		this.inspiration = Math.max(0, value);
	}

	public void addInspiration(int amount) {
		this.inspiration = Math.max(0, this.inspiration + amount);
	}

	public void selectSlot(int index) {
		this.selectedSlot = Math.max(0, Math.min(SLOT_CAPACITY - 1, index));
	}

	// ─ 序列化 ─

	/** 全部字段的唯一写入入口。 */
	public NbtCompound toNbt() {
		NbtCompound nbt = new NbtCompound();
		nbt.putInt(KEY_VERSION, DATA_VERSION);
		nbt.putString(KEY_CLASS, classType.name());
		nbt.putInt(KEY_TIER, tier);
		nbt.putLong(KEY_EXP, exp);
		nbt.putInt(KEY_ENERGY, energy);
		nbt.putInt(KEY_INSPIRATION, inspiration);
		nbt.putInt(KEY_SELECTED_SLOT, selectedSlot);

		NbtList slotList = new NbtList();
		for (String slot : slots) {
			slotList.add(NbtString.of(slot));
		}
		nbt.put(KEY_SLOTS, slotList);

		NbtList learnedList = new NbtList();
		for (String id : learned) {
			learnedList.add(NbtString.of(id));
		}
		nbt.put(KEY_LEARNED, learnedList);

		NbtCompound incantationNbt = new NbtCompound();
		incantations.forEach(incantationNbt::putString);
		nbt.put(KEY_INCANTATIONS, incantationNbt);

		NbtCompound gestureNbt = new NbtCompound();
		gestures.forEach((id, keys) -> {
			NbtList keyList = new NbtList();
			for (String key : keys) {
				keyList.add(NbtString.of(key));
			}
			gestureNbt.put(id, keyList);
		});
		nbt.put(KEY_GESTURES, gestureNbt);

		return nbt;
	}

	/** 唯一读取入口；比 {@link #DATA_VERSION} 新的存档只警告，不认识的字段丢弃。 */
	public void fromNbt(NbtCompound nbt) {
		int version = nbt.contains(KEY_VERSION, NbtElement.INT_TYPE) ? nbt.getInt(KEY_VERSION) : 1;
		if (version > DATA_VERSION) {
			LOGGER.warn("Player profile data version {} is newer than supported {}; unknown fields are ignored",
				version, DATA_VERSION);
		}

		if (nbt.contains(KEY_CLASS, NbtElement.STRING_TYPE)) {
			String raw = nbt.getString(KEY_CLASS);
			try {
				classType = ClassType.valueOf(raw);
			} catch (IllegalArgumentException e) {
				classType = ClassType.NONE;
			}
		}

		tier = nbt.contains(KEY_TIER) ? clampTier(nbt.getInt(KEY_TIER)) : TIER_DEFAULT;
		exp = nbt.contains(KEY_EXP) ? nbt.getLong(KEY_EXP) : 0L;
		energy = nbt.contains(KEY_ENERGY) ? Math.max(0, nbt.getInt(KEY_ENERGY)) : 0;
		inspiration = nbt.contains(KEY_INSPIRATION) ? Math.max(0, nbt.getInt(KEY_INSPIRATION)) : 0;
		selectedSlot = nbt.contains(KEY_SELECTED_SLOT)
			? Math.max(0, Math.min(SLOT_CAPACITY - 1, nbt.getInt(KEY_SELECTED_SLOT)))
			: 0;

		readSlots(nbt);
		readLearned(nbt);
		readIncantations(nbt);
		readGestures(nbt);
	}

	/** 重生 / 换维度时，把旧对象的数据搬到新对象上。 */
	public void copyFrom(PlayerProfile other) {
		if (other == null) {
			return;
		}
		this.classType = other.classType;
		this.tier = other.tier;
		this.exp = other.exp;
		this.energy = other.energy;
		this.inspiration = other.inspiration;
		this.selectedSlot = other.selectedSlot;

		System.arraycopy(other.slots, 0, this.slots, 0, SLOT_CAPACITY);
		this.learned.clear();
		this.learned.addAll(other.learned);
		this.incantations.clear();
		this.incantations.putAll(other.incantations);
		this.gestures.clear();
		other.gestures.forEach((id, keys) -> this.gestures.put(id, List.copyOf(keys)));
	}

	// ─ 内部 ─

	private void readSlots(NbtCompound nbt) {
		clearSlots();
		if (!nbt.contains(KEY_SLOTS, NbtElement.LIST_TYPE)) {
			return;
		}
		NbtList list = nbt.getList(KEY_SLOTS, NbtElement.STRING_TYPE);
		int size = Math.min(list.size(), SLOT_CAPACITY);
		for (int i = 0; i < size; i++) {
			slots[i] = normalizeId(list.getString(i));
		}
	}

	private void readLearned(NbtCompound nbt) {
		learned.clear();
		if (!nbt.contains(KEY_LEARNED, NbtElement.LIST_TYPE)) {
			return;
		}
		NbtList list = nbt.getList(KEY_LEARNED, NbtElement.STRING_TYPE);
		for (int i = 0; i < list.size(); i++) {
			String id = normalizeId(list.getString(i));
			if (!id.isEmpty()) {
				learned.add(id);
			}
		}
	}

	private void readIncantations(NbtCompound nbt) {
		incantations.clear();
		if (!nbt.contains(KEY_INCANTATIONS, NbtElement.COMPOUND_TYPE)) {
			return;
		}
		NbtCompound compound = nbt.getCompound(KEY_INCANTATIONS);
		for (String id : compound.getKeys()) {
			String text = compound.getString(id);
			if (!text.isEmpty()) {
				incantations.put(id, text);
			}
		}
	}

	private void readGestures(NbtCompound nbt) {
		gestures.clear();
		if (!nbt.contains(KEY_GESTURES, NbtElement.COMPOUND_TYPE)) {
			return;
		}
		NbtCompound compound = nbt.getCompound(KEY_GESTURES);
		for (String id : compound.getKeys()) {
			NbtList list = compound.getList(id, NbtElement.STRING_TYPE);
			List<String> keys = new ArrayList<>(list.size());
			for (int i = 0; i < list.size(); i++) {
				keys.add(list.getString(i));
			}
			if (!keys.isEmpty()) {
				gestures.put(id, List.copyOf(keys));
			}
		}
	}

	private static String normalizeId(String id) {
		return (id == null) ? "" : id.trim();
	}

	/** 把位阶夹回合法区间；每次写入或读到旧值后都应该调用一次。 */
	private static int clampTier(int value) {
		return Math.max(TIER_MIN, Math.min(TIER_MAX, value));
	}
}
