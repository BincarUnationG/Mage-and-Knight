package com.bincarunationg.mageknight.ability.principle;

import com.bincarunationg.mageknight.MageKnightIds;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;


import net.minecraft.util.Identifier;

/**
 * 原理注册表。
 *
 * <p>原理是全项目共享的只读内容，与能力定义一样不进存档、不进同步包。</p>
 *
 * <p>TODO 内容表：按 {@code vision/设定集/02-知识与成长.md} 补齐 27 条
 * （元素 7 / 形态结构 10 / 概念 5 / 神秘 5）。补齐前本表为空，能力定义里的
 * {@code principles} 一律用空集合，不影响其他字段。</p>
 */
public final class Principles {
	private static final Map<Identifier, Principle> REGISTRY = new LinkedHashMap<>();

	private Principles() {
	}

	/** 注册一条原理；id 重复时保留先注册的并记一条警告。 */
	public static Principle register(String path, PrincipleCategory category) {
		Identifier id = MageKnightIds.id(path);
		Principle principle = new Principle(id, category);
		Principle previous = REGISTRY.putIfAbsent(id, principle);
		if (previous != null) {
			MageKnightIds.LOGGER.warn("Duplicate principle id {}; keeping the first registration", id);
			return previous;
		}
		return principle;
	}

	public static Optional<Principle> get(Identifier id) {
		return Optional.ofNullable(REGISTRY.get(id));
	}

	public static Collection<Principle> all() {
		return Collections.unmodifiableCollection(REGISTRY.values());
	}
}
