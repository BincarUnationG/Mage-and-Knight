package com.bincarunationg.mageknight.ability;

import com.bincarunationg.mageknight.ability.builder.AbilityBuilder;
import com.bincarunationg.mageknight.ability.builder.AbilityShapes;
import com.bincarunationg.mageknight.ability.cast.AbilityCost;
import com.bincarunationg.mageknight.ability.cast.AbilityTiming;
import com.bincarunationg.mageknight.ability.cast.Activation;
import com.bincarunationg.mageknight.ability.cast.CastChannel;
import com.bincarunationg.mageknight.ability.cast.CastSpec;
import com.bincarunationg.mageknight.ability.cast.Trigger;
import com.bincarunationg.mageknight.ability.codec.AbilityCodec;
import com.bincarunationg.mageknight.ability.principle.Principle;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import com.bincarunationg.mageknight.profile.ClassType;
import com.bincarunationg.mageknight.profile.PlayerProfile;

import net.minecraft.util.Identifier;

/**
 * 能力定义：管线需要知道的全部事实（准入、启动方式、消耗、冷却、程序）。
 *
 * <p>效果尺寸进 {@code params}，结构进 {@link AbilityProgram}。序列化见 {@link AbilityCodec}，
 * 构造见 {@link AbilityBuilder} 与 {@link AbilityShapes}。</p>
 */
public record AbilityDefinition(
		Identifier id,
		AbilityKind kind,
		Activation activation,
		Trigger trigger,
		AbilityOrigin origin,
		Author author,
		ClassType owner,
		int minTier,
		int principleMastery,
		Set<Principle> principles,
		Set<CastChannel> channels,
		CastSpec cast,
		AbilityCost cost,
		AbilityTiming timing,
		AbilityProgram program,
		Map<String, Double> params,
		Set<Identifier> tags,
		Identifier icon
) {
	/** 位阶不设门槛（位阶编号 9 = 起步）。 */
	public static final int NO_TIER_LIMIT = PlayerProfile.TIER_MAX;

	public AbilityDefinition {
		if (id == null) {
			throw new IllegalArgumentException("ability id is required");
		}
		if (program == null) {
			throw new IllegalArgumentException("ability program is required: " + id);
		}
		kind = (kind == null) ? AbilityKind.SPELL : kind;
		activation = (activation == null) ? Activation.CAST : activation;
		trigger = (trigger == null) ? Trigger.NONE : trigger;
		origin = (origin == null) ? AbilityOrigin.BUILTIN : origin;
		author = (author == null) ? Author.NONE : author;
		owner = (owner == null) ? ClassType.NONE : owner;
		minTier = clampTier(minTier);
		principleMastery = Math.max(0, principleMastery);
		principles = Set.copyOf(principles);
		channels = channels.isEmpty() ? Set.of() : Collections.unmodifiableSet(EnumSet.copyOf(channels));
		cast = (cast == null) ? CastSpec.INSTANT : cast;
		cost = (cost == null) ? AbilityCost.FREE : cost;
		timing = (timing == null) ? AbilityTiming.NONE : timing;
		params = Map.copyOf(params);
		tags = Set.copyOf(tags);
	}

	/** 新建一个定义构造器：只有 id、类别、程序是必填的，其余取默认值。 */
	public static AbilityBuilder builder(Identifier id, AbilityKind kind, AbilityProgram program) {
		return new AbilityBuilder(id, kind, program);
	}

	/** 显示名语言键：{@code mk.ability.<path>}。 */
	public String translationKey() {
		return "mk.ability." + id.getPath();
	}

	/** 该职业是否可用；{@link ClassType#NONE} 表示不限。 */
	public boolean availableTo(ClassType type) {
		return owner == ClassType.NONE || owner == type;
	}

	/** 位阶编号越小越强（0 = 神话，9 = 起步），所以"需要 N 阶"即 {@code tier <= N}。 */
	public boolean tierAllowed(int tier) {
		return tier <= minTier;
	}

	/** 这个能力是否允许从指定渠道放出。 */
	public boolean canCastByChannel(CastChannel channel) {
		return channels.contains(channel);
	}

	/** 是否是不需要主动施放的形态（常驻被动 / 事件触发）。 */
	public boolean isPassive() {
		return activation == Activation.PASSIVE || activation == Activation.TRIGGERED;
	}

	/** 是否需要在槽位里挂一个法术位。 */
	public boolean usesSlot() {
		return channels.contains(CastChannel.SLOT);
	}

	private static int clampTier(int value) {
		return Math.max(PlayerProfile.TIER_MIN, Math.min(NO_TIER_LIMIT, value));
	}
}
