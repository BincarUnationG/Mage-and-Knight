package com.bincarunationg.mageknight.ability;

import com.bincarunationg.mageknight.MageKnightIds;

import com.bincarunationg.mageknight.ability.builder.AbilityProblems;
import com.bincarunationg.mageknight.ability.cast.AbilityCost;
import com.bincarunationg.mageknight.ability.cast.AbilityTiming;
import com.bincarunationg.mageknight.ability.cast.CastChannel;
import com.bincarunationg.mageknight.ability.cast.CastSpec;
import com.bincarunationg.mageknight.ability.cast.TargetType;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import com.bincarunationg.mageknight.profile.ClassType;

import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 能力注册表：内置定义与运行时（蓝图 / 书籍）定义的统一查询入口。
 *
 * <p>当前阶段是硬编码表：先让"定义 → 学习 → 进槽"这条链路能跑，
 * 等内容表齐全后再换成 datagen 出 JSON + 运行时解析（见
 * {@code vision/docs/design/能力与战斗系统设计.md} §三）。</p>
 *
 * <p>本包不 import 根类 {@code MageAndKnight}：根类已经依赖本包，
 * 反向再依赖会形成包级循环（架构检查会报）。</p>
 */
public final class Abilities {
	private static final Logger LOGGER = LoggerFactory.getLogger(Abilities.class);

	/** 与 {@code MageKnightIds.MOD_ID} 同源；走常量类，不再回头 import 主入口。 */
	private static final String NAMESPACE = MageKnightIds.MOD_ID;

	private static final Map<Identifier, AbilityDefinition> REGISTRY = new LinkedHashMap<>();

	private static boolean initialized;

	private Abilities() {
	}

	/** 注册预置能力。必须在指令与网络注册之前调用。 */
	public static void init() {
		if (initialized) {
			return;
		}
		initialized = true;

		// 两个验证用的占位能力：只登记定义与元数据，效果留到施法管线那一步。
		register(AbilityDefinition.builder(id("fireball"), AbilityKind.SPELL, new NativeProgram(id("fireball")))
			.owner(ClassType.MAGE)
			.minTier(5)
			.channels(CastChannel.SLOT, CastChannel.INCANTATION, CastChannel.GESTURE)
			.cast(new CastSpec(10, true, true, TargetType.ENTITY, 48.0))
			.cost(AbilityCost.energy(12))
			.timing(AbilityTiming.of(20))
			.params(Map.of("damage", 6.0, "radius", 3.0))
			.tags("fire", "projectile")
			.build());

		register(AbilityDefinition.builder(id("shield_bash"), AbilityKind.MARTIAL, new NativeProgram(id("shield_bash")))
			.owner(ClassType.KNIGHT)
			.minTier(5)
			.channels(CastChannel.SLOT, CastChannel.MUSCLE_MEMORY)
			.cast(new CastSpec(10, true, false, TargetType.ENTITY, 3.0))
			.cost(AbilityCost.energy(8))
			.timing(AbilityTiming.of(30))
			.params(Map.of("damage", 4.0, "knockback", 0.5))
			.tags("physical", "melee")
			.build());

		for (AbilityDefinition definition : REGISTRY.values()) {
			for (String problem : AbilityProblems.of(definition)) {
				LOGGER.warn("Ability {} self-check: {}", definition.id(), problem);
			}
		}

		LOGGER.info("Ability registry initialised with {} entries", REGISTRY.size());
	}

	/** 登记一个能力；id 重复时保留先注册的并记一条警告。 */
	public static void register(AbilityDefinition definition) {
		AbilityDefinition previous = REGISTRY.putIfAbsent(definition.id(), definition);
		if (previous != null) {
			LOGGER.warn("Duplicate ability id {}; keeping the first registration", definition.id());
		}
	}

	/** 运行时注册（蓝图 / 书籍）。同名覆盖内置定义，会记一条警告。 */
	public static void registerRuntime(AbilityDefinition definition) {
		AbilityDefinition previous = REGISTRY.put(definition.id(), definition);
		if (previous != null) {
			LOGGER.warn("Ability {} was replaced by a runtime definition", definition.id());
		}
	}

	public static Optional<AbilityDefinition> get(Identifier id) {
		return Optional.ofNullable(REGISTRY.get(id));
	}

	/**
	 * 按字符串 id 查定义，找不到或 id 不合法时返回 {@code null}。
	 *
	 * <p>给只拿到字符串的界面/存档读回用；业务逻辑应当用 {@link #get(Identifier)}。</p>
	 */
	public static AbilityDefinition find(String id) {
		Identifier parsed = Identifier.tryParse(id);
		return parsed == null ? null : REGISTRY.get(parsed);
	}

	public static boolean exists(Identifier id) {
		return REGISTRY.containsKey(id);
	}

	public static Collection<AbilityDefinition> all() {
		return Collections.unmodifiableCollection(REGISTRY.values());
	}

	private static Identifier id(String path) {
		return new Identifier(NAMESPACE, path);
	}
}
