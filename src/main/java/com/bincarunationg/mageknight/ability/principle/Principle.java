package com.bincarunationg.mageknight.ability.principle;

import net.minecraft.util.Identifier;

/**
 * 一条原理。
 *
 * @param id       注册标识，形如 {@code mage-and-knight:flame}
 * @param category 所属类别
 */
public record Principle(Identifier id, PrincipleCategory category) {
	/** 语言文件键：{@code mk.principle.<path>}。 */
	public String translationKey() {
		return "mk.principle." + id.getPath();
	}
}
