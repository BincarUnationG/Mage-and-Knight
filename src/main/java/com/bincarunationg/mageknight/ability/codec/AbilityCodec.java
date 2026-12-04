package com.bincarunationg.mageknight.ability.codec;

import com.bincarunationg.mageknight.ability.AbilityDefinition;
import com.bincarunationg.mageknight.ability.AbilityKind;
import com.bincarunationg.mageknight.ability.AbilityOrigin;
import com.bincarunationg.mageknight.ability.AbilityProgram;
import com.bincarunationg.mageknight.ability.Author;
import com.bincarunationg.mageknight.ability.NativeProgram;

import com.bincarunationg.mageknight.ability.cast.AbilityCost;
import com.bincarunationg.mageknight.ability.cast.AbilityTiming;
import com.bincarunationg.mageknight.ability.cast.Activation;
import com.bincarunationg.mageknight.ability.cast.CastChannel;
import com.bincarunationg.mageknight.ability.cast.CastSpec;
import com.bincarunationg.mageknight.ability.cast.ItemCost;
import com.bincarunationg.mageknight.ability.cast.TargetType;
import com.bincarunationg.mageknight.ability.cast.Trigger;
import com.bincarunationg.mageknight.ability.principle.Principle;
import com.bincarunationg.mageknight.ability.principle.PrincipleCategory;
import com.bincarunationg.mageknight.ability.principle.Principles;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.bincarunationg.mageknight.profile.ClassType;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 能力定义的 NBT 编解码：书籍快照与蓝图库都用这套格式。
 *
 * <p>加字段时 {@link #FORMAT_VERSION} +1，并在 {@link #fromNbt} 里给旧版本补默认值。</p>
 */
public final class AbilityCodec {
	/** 定义序列化格式版本。 */
	public static final int FORMAT_VERSION = 1;

	private static final Logger LOGGER = LoggerFactory.getLogger(AbilityCodec.class);

	private AbilityCodec() {
	}

	/** 整份定义写入 NBT。 */
	public static NbtCompound toNbt(AbilityDefinition definition) {
		NbtCompound nbt = new NbtCompound();
		nbt.putInt("mk_ability_ver", FORMAT_VERSION);
		nbt.putString("id", definition.id().toString());
		nbt.putString("kind", definition.kind().name());
		nbt.putString("activation", definition.activation().name());
		nbt.putString("trigger", definition.trigger().name());
		nbt.putString("origin", definition.origin().name());

		NbtCompound authorNbt = new NbtCompound();
		authorNbt.putString("uuid", definition.author().id().toString());
		authorNbt.putString("name", definition.author().name());
		nbt.put("author", authorNbt);

		nbt.putString("owner", definition.owner().name());
		nbt.putInt("min_tier", definition.minTier());
		nbt.putInt("principle_mastery", definition.principleMastery());

		NbtList principlesNbt = new NbtList();
		for (Principle principle : definition.principles()) {
			principlesNbt.add(NbtString.of(principle.id().toString()));
		}
		nbt.put("principles", principlesNbt);

		NbtList channelsNbt = new NbtList();
		for (CastChannel channel : definition.channels()) {
			channelsNbt.add(NbtString.of(channel.name()));
		}
		nbt.put("channels", channelsNbt);

		NbtCompound castNbt = new NbtCompound();
		castNbt.putInt("time", definition.cast().castTimeTicks());
		castNbt.putBoolean("interruptible", definition.cast().interruptible());
		castNbt.putBoolean("sight", definition.cast().requireSight());
		castNbt.putString("target", definition.cast().target().name());
		castNbt.putDouble("range", definition.cast().range());
		nbt.put("cast", castNbt);

		NbtCompound costNbt = new NbtCompound();
		costNbt.putInt("energy", definition.cost().energy());
		costNbt.putInt("inspiration", definition.cost().inspiration());
		costNbt.putInt("drain", definition.cost().drainEnergy());
		costNbt.putInt("drain_interval", definition.cost().drainIntervalTicks());
		NbtList itemsNbt = new NbtList();
		for (ItemCost item : definition.cost().items()) {
			NbtCompound itemNbt = new NbtCompound();
			itemNbt.putString("item", item.item().toString());
			itemNbt.putInt("count", item.count());
			itemsNbt.add(itemNbt);
		}
		costNbt.put("items", itemsNbt);
		nbt.put("cost", costNbt);

		NbtCompound timingNbt = new NbtCompound();
		timingNbt.putInt("cooldown", definition.timing().cooldownTicks());
		timingNbt.putString("group", definition.timing().cooldownGroup());
		timingNbt.putInt("charges", definition.timing().charges());
		timingNbt.putInt("recharge", definition.timing().rechargeTicks());
		nbt.put("timing", timingNbt);

		NbtCompound programNbt = new NbtCompound();
		if (definition.program() instanceof NativeProgram nativeProgram) {
			programNbt.putString("type", "native");
			Identifier implId = nativeProgram.implId();
			programNbt.putString("impl", implId == null ? "" : implId.toString());
		}
		nbt.put("program", programNbt);

		NbtCompound paramsNbt = new NbtCompound();
		definition.params().forEach(paramsNbt::putDouble);
		nbt.put("params", paramsNbt);

		NbtList tagsNbt = new NbtList();
		for (Identifier tag : definition.tags()) {
			tagsNbt.add(NbtString.of(tag.toString()));
		}
		nbt.put("tags", tagsNbt);

		if (definition.icon() != null) {
			nbt.putString("icon", definition.icon().toString());
		}
		return nbt;
	}

	/** 从 NBT 读回定义；id 缺失或无法解析时抛 IllegalArgumentException。 */
	public static AbilityDefinition fromNbt(NbtCompound nbt) {
		int version = nbt.contains("mk_ability_ver", NbtElement.INT_TYPE) ? nbt.getInt("mk_ability_ver") : 0;
		if (version > FORMAT_VERSION) {
			LOGGER.warn("Ability definition format {} is newer than supported {}; unknown fields are ignored",
				version, FORMAT_VERSION);
		}

		Identifier id = Identifier.tryParse(nbt.getString("id"));
		if (id == null) {
			throw new IllegalArgumentException("ability definition without a valid id");
		}

		Set<CastChannel> channels = java.util.EnumSet.noneOf(CastChannel.class);
		for (String raw : readStrings(nbt, "channels")) {
			CastChannel channel = enumOrNull(raw, CastChannel.class);
			if (channel != null) {
				channels.add(channel);
			}
		}

		NbtCompound castNbt = nbt.getCompound("cast");
		CastSpec cast = new CastSpec(
			castNbt.getInt("time"),
			castNbt.getBoolean("interruptible"),
			!castNbt.contains("sight") || castNbt.getBoolean("sight"),
			enumOr(castNbt.getString("target"), TargetType.class, TargetType.NONE),
			castNbt.getDouble("range"));

		NbtCompound costNbt = nbt.getCompound("cost");
		List<ItemCost> items = new ArrayList<>();
		NbtList itemsNbt = costNbt.getList("items", NbtElement.COMPOUND_TYPE);
		for (int i = 0; i < itemsNbt.size(); i++) {
			NbtCompound itemNbt = itemsNbt.getCompound(i);
			Identifier itemId = Identifier.tryParse(itemNbt.getString("item"));
			if (itemId != null) {
				items.add(new ItemCost(itemId, itemNbt.getInt("count")));
			}
		}
		AbilityCost cost = new AbilityCost(
			costNbt.getInt("energy"),
			costNbt.getInt("inspiration"),
			costNbt.getInt("drain"),
			costNbt.contains("drain_interval") ? costNbt.getInt("drain_interval") : 20,
			items);

		NbtCompound timingNbt = nbt.getCompound("timing");
		AbilityTiming timing = new AbilityTiming(
			timingNbt.getInt("cooldown"),
			timingNbt.getString("group"),
			timingNbt.getInt("charges"),
			timingNbt.contains("recharge") ? timingNbt.getInt("recharge") : 1);

		NbtCompound programNbt = nbt.getCompound("program");
		Identifier implId = Identifier.tryParse(programNbt.getString("impl"));
		AbilityProgram program = new NativeProgram(implId);
		if (!"native".equals(programNbt.getString("type"))) {
			LOGGER.warn("Unknown ability program type '{}' for {}; falling back to native",
				programNbt.getString("type"), id);
		}

		NbtCompound authorNbt = nbt.getCompound("author");
		Author author = Author.NONE;
		UUID authorId = parseUuid(authorNbt.getString("uuid"));
		if (authorId != null) {
			author = Author.of(authorId, authorNbt.getString("name"));
		}

		Set<Principle> principles = new LinkedHashSet<>();
		for (String raw : readStrings(nbt, "principles")) {
			Identifier principleId = Identifier.tryParse(raw);
			if (principleId != null) {
				principles.add(Principles.get(principleId).orElse(new Principle(principleId, PrincipleCategory.MYSTERY)));
			}
		}

		Map<String, Double> params = new LinkedHashMap<>();
		NbtCompound paramsNbt = nbt.getCompound("params");
		for (String key : paramsNbt.getKeys()) {
			params.put(key, paramsNbt.getDouble(key));
		}

		Identifier icon = nbt.contains("icon", NbtElement.STRING_TYPE) ? Identifier.tryParse(nbt.getString("icon")) : null;

		return new AbilityDefinition(
			id,
			enumOr(nbt.getString("kind"), AbilityKind.class, AbilityKind.SPELL),
			enumOr(nbt.getString("activation"), Activation.class, Activation.CAST),
			enumOr(nbt.getString("trigger"), Trigger.class, Trigger.NONE),
			enumOr(nbt.getString("origin"), AbilityOrigin.class, AbilityOrigin.BUILTIN),
			author,
			enumOr(nbt.getString("owner"), ClassType.class, ClassType.NONE),
			nbt.getInt("min_tier"),
			nbt.getInt("principle_mastery"),
			principles,
			channels,
			cast,
			cost,
			timing,
			program,
			params,
			readIdentifiers(nbt, "tags"),
			icon);
	}

	private static List<String> readStrings(NbtCompound nbt, String key) {
		NbtList list = nbt.getList(key, NbtElement.STRING_TYPE);
		List<String> values = new ArrayList<>(list.size());
		for (int i = 0; i < list.size(); i++) {
			values.add(list.getString(i));
		}
		return values;
	}

	private static Set<Identifier> readIdentifiers(NbtCompound nbt, String key) {
		Set<Identifier> values = new LinkedHashSet<>();
		for (String raw : readStrings(nbt, key)) {
			Identifier value = Identifier.tryParse(raw);
			if (value != null) {
				values.add(value);
			}
		}
		return values;
	}

	private static <E extends Enum<E>> E enumOr(String raw, Class<E> type, E fallback) {
		E value = enumOrNull(raw, type);
		return (value == null) ? fallback : value;
	}

	private static <E extends Enum<E>> E enumOrNull(String raw, Class<E> type) {
		if (raw == null || raw.isEmpty()) {
			return null;
		}
		for (E candidate : type.getEnumConstants()) {
			if (candidate.name().equals(raw)) {
				return candidate;
			}
		}
		return null;
	}

	private static UUID parseUuid(String raw) {
		if (raw == null || raw.isEmpty()) {
			return null;
		}
		try {
			return UUID.fromString(raw);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
