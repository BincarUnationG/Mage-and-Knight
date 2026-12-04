package com.bincarunationg.mageknight.ability.cast;

import java.util.List;

/**
 * 能力消耗模型。
 *
 * <p>一次施放的消耗分散在三处：初始能量、灵感、持续扣能量（引导 / 光环），
 * 外加可选的物品消耗。全部字段为 0 时表示免费。</p>
 *
 * @param energy              施放时立即扣除的能量
 * @param inspiration         施放时立即扣除的灵感
 * @param drainEnergy         每 {@code drainIntervalTicks} 扣除的能量（持续型）
 * @param drainIntervalTicks  持续扣能量的间隔，至少 1 tick
 * @param items               施放时立即消耗的物品
 */
public record AbilityCost(int energy, int inspiration, int drainEnergy, int drainIntervalTicks, List<ItemCost> items) {
	/** 零消耗。 */
	public static final AbilityCost FREE = new AbilityCost(0, 0, 0, 20, List.of());

	public AbilityCost {
		energy = Math.max(0, energy);
		inspiration = Math.max(0, inspiration);
		drainEnergy = Math.max(0, drainEnergy);
		drainIntervalTicks = Math.max(1, drainIntervalTicks);
		items = List.copyOf(items);
	}

	/** 只有初始能量消耗。 */
	public static AbilityCost energy(int energy) {
		return new AbilityCost(energy, 0, 0, 20, List.of());
	}

	/** 一次施放同时扣能量与灵感。 */
	public static AbilityCost of(int energy, int inspiration) {
		return new AbilityCost(energy, inspiration, 0, 20, List.of());
	}

	/** 加上持续扣能量。 */
	public AbilityCost withDrain(int drainEnergy, int intervalTicks) {
		return new AbilityCost(energy, inspiration, drainEnergy, intervalTicks, items);
	}

	/** 加上物品消耗。 */
	public AbilityCost withItems(ItemCost... costs) {
		return new AbilityCost(energy, inspiration, drainEnergy, drainIntervalTicks, List.of(costs));
	}

	/** 是否需要持续扣能量。 */
	public boolean hasDrain() {
		return drainEnergy > 0;
	}

	/** 是否没有任何消耗。 */
	public boolean isEmpty() {
		return energy == 0 && inspiration == 0 && drainEnergy == 0 && items.isEmpty();
	}
}
