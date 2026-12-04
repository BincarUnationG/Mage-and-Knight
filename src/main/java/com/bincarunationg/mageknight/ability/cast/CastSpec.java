package com.bincarunationg.mageknight.ability.cast;

/**
 * 施法规格：读条、可打断性、是否需要视线、目标与射程。
 *
 * <p>效果本身的尺寸（伤害、半径、持续时间）不放这里，放 {@code params}：</p>
 *
 * @param castTimeTicks 读条时间；0 表示瞬发
 * @param interruptible 读条期间是否可被打断（骑士起手 0.5~1.5 秒要读）
 * @param requireSight  是否需要视线（射线系法术需要，增益不需要）
 * @param target        目标类型
 * @param range         有效射程（格），0 表示不限制
 */
public record CastSpec(int castTimeTicks, boolean interruptible, boolean requireSight,
		TargetType target, double range) {
	/** 瞬发、无目标。 */
	public static final CastSpec INSTANT = new CastSpec(0, false, true, TargetType.SELF, 0);

	public CastSpec {
		castTimeTicks = Math.max(0, castTimeTicks);
		range = Math.max(0, range);
	}

	/** 瞬发，指定目标与射程。 */
	public static CastSpec instant(TargetType target, double range) {
		return new CastSpec(0, false, true, target, range);
	}

	/** 读条，指定目标与射程。 */
	public static CastSpec cast(int castTimeTicks, boolean interruptible, TargetType target, double range) {
		return new CastSpec(castTimeTicks, interruptible, true, target, range);
	}

	/** 是否瞬发。 */
	public boolean isInstant() {
		return castTimeTicks <= 0;
	}
}
