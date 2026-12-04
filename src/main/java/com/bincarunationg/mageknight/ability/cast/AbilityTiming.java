package com.bincarunationg.mageknight.ability.cast;

/**
 * 冷却模型。
 *
 * <p>两种冷却并存：按法术独立冷却（{@code cooldownTicks}），
 * 以及按组共享冷却（{@code cooldownGroup}，例如"所有火系共用一套冷却"）。</p>
 *
 * <p>充能型（例如 3 发火球、逐发恢复）用 {@code charges} 表示：
 * 有充能时，每次施放消耗一发，{@code rechargeTicks} 内恢复一发，
 * {@code cooldownTicks} 作为"全部打空后的锁定时间"。</p>
 *
 * @param cooldownTicks 冷却时长，0 表示无冷却
 * @param cooldownGroup 共享冷却组，空串表示独立冷却
 * @param charges       充能数，0 表示不使用充能
 * @param rechargeTicks 单发充能恢复时间，至少 1 tick
 */
public record AbilityTiming(int cooldownTicks, String cooldownGroup, int charges, int rechargeTicks) {
	/** 无冷却、无充能。 */
	public static final AbilityTiming NONE = new AbilityTiming(0, "", 0, 1);

	public AbilityTiming {
		cooldownTicks = Math.max(0, cooldownTicks);
		cooldownGroup = (cooldownGroup == null) ? "" : cooldownGroup.trim();
		charges = Math.max(0, charges);
		rechargeTicks = Math.max(1, rechargeTicks);
	}

	/** 只有独立冷却。 */
	public static AbilityTiming of(int cooldownTicks) {
		return new AbilityTiming(cooldownTicks, "", 0, 1);
	}

	/** 带共享冷却组。 */
	public static AbilityTiming grouped(int cooldownTicks, String group) {
		return new AbilityTiming(cooldownTicks, group, 0, 1);
	}

	/** 充能型。 */
	public static AbilityTiming charged(int charges, int rechargeTicks) {
		return new AbilityTiming(0, "", charges, rechargeTicks);
	}

	/** 是否属于某个共享冷却组。 */
	public boolean isGrouped() {
		return !cooldownGroup.isEmpty();
	}

	/** 是否使用充能。 */
	public boolean hasCharges() {
		return charges > 0;
	}
}
