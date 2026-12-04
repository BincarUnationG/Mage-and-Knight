package com.bincarunationg.mageknight.ability.cast;

import net.minecraft.util.Identifier;

/**
 * 一项物品消耗。
 *
 * @param item  物品 id
 * @param count 数量，至少 1
 */
public record ItemCost(Identifier item, int count) {
	public ItemCost {
		count = Math.max(1, count);
	}
}
