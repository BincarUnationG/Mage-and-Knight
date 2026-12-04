package com.bincarunationg.mageknight.ability.builder;

import com.bincarunationg.mageknight.MageKnightIds;

import com.bincarunationg.mageknight.ability.AbilityDefinition;
import com.bincarunationg.mageknight.ability.AbilityKind;
import com.bincarunationg.mageknight.ability.AbilityOrigin;
import com.bincarunationg.mageknight.ability.AbilityProgram;
import com.bincarunationg.mageknight.ability.Author;

import com.bincarunationg.mageknight.ability.cast.AbilityCost;
import com.bincarunationg.mageknight.ability.cast.AbilityTiming;
import com.bincarunationg.mageknight.ability.cast.Activation;
import com.bincarunationg.mageknight.ability.cast.CastChannel;
import com.bincarunationg.mageknight.ability.cast.CastSpec;
import com.bincarunationg.mageknight.ability.cast.Trigger;
import com.bincarunationg.mageknight.ability.principle.Principle;

import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.bincarunationg.mageknight.profile.ClassType;

import net.minecraft.util.Identifier;

/** 能力定义构造器：默认值偏向"瞬发、无消耗、无冷却、无门槛"。 */
public class AbilityBuilder {
	/** 标签命名空间。本类不 import 根类，避免包级循环。 */
	private static final String NAMESPACE = MageKnightIds.MOD_ID;

	private final Identifier id;
	private final AbilityKind kind;
	private final AbilityProgram program;
	private Activation activation = Activation.CAST;
	private Trigger trigger = Trigger.NONE;
	private AbilityOrigin origin = AbilityOrigin.BUILTIN;
	private Author author = Author.NONE;
	private ClassType owner = ClassType.NONE;
	private int minTier = AbilityDefinition.NO_TIER_LIMIT;
	private int principleMastery;
	private final Set<Principle> principles = new LinkedHashSet<>();
	private final Set<CastChannel> channels = EnumSet.noneOf(CastChannel.class);
	private CastSpec cast = CastSpec.INSTANT;
	private AbilityCost cost = AbilityCost.FREE;
	private AbilityTiming timing = AbilityTiming.NONE;
	private final Map<String, Double> params = new LinkedHashMap<>();
	private final Set<Identifier> tags = new LinkedHashSet<>();
	private Identifier icon;

	/** 供 {@code AbilityDefinition.builder(...)} 与本包的形态化构造器使用。 */
	public AbilityBuilder(Identifier id, AbilityKind kind, AbilityProgram program) {
		this.id = id;
		this.kind = kind;
		this.program = program;
	}

	public AbilityBuilder activation(Activation value) {
		this.activation = value;
		return this;
	}

	public AbilityBuilder trigger(Trigger value) {
		this.trigger = value;
		return this;
	}

	public AbilityBuilder origin(AbilityOrigin value) {
		this.origin = value;
		return this;
	}

	public AbilityBuilder author(Author value) {
		this.author = value;
		return this;
	}

	public AbilityBuilder owner(ClassType value) {
		this.owner = value;
		return this;
	}

	public AbilityBuilder minTier(int value) {
		this.minTier = value;
		return this;
	}

	public AbilityBuilder principleMastery(int value) {
		this.principleMastery = value;
		return this;
	}

	public AbilityBuilder principles(Principle... values) {
		Collections.addAll(this.principles, values);
		return this;
	}

	public AbilityBuilder channels(CastChannel... values) {
		Collections.addAll(this.channels, values);
		return this;
	}

	public AbilityBuilder cast(CastSpec value) {
		this.cast = value;
		return this;
	}

	public AbilityBuilder cost(AbilityCost value) {
		this.cost = value;
		return this;
	}

	public AbilityBuilder timing(AbilityTiming value) {
		this.timing = value;
		return this;
	}

	public AbilityBuilder param(String key, double value) {
		this.params.put(key, value);
		return this;
	}

	public AbilityBuilder params(Map<String, Double> values) {
		this.params.putAll(values);
		return this;
	}

	/** 加一个标签；传入路径，命名空间固定为本模组。 */
	public AbilityBuilder tag(String path) {
		this.tags.add(new Identifier(NAMESPACE, "tag/" + path));
		return this;
	}

	public AbilityBuilder tags(String... paths) {
		for (String path : paths) {
			tag(path);
		}
		return this;
	}

	public AbilityBuilder icon(Identifier value) {
		this.icon = value;
		return this;
	}

	public AbilityDefinition build() {
		return new AbilityDefinition(id, kind, activation, trigger, origin, author, owner, minTier,
			principleMastery, principles, channels, cast, cost, timing, program, params, tags, icon);
	}
}
