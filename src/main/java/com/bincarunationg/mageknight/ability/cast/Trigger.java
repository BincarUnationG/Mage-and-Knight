package com.bincarunationg.mageknight.ability.cast;

/**
 * 事件触发源，只在 {@link Activation#TRIGGERED} 时生效。
 */
public enum Trigger {
	/** 未使用。 */
	NONE,
	/** 自己命中别人之后。 */
	ON_HIT,
	/** 自己被命中之后。 */
	ON_TAKE_HIT,
	/** 自己击杀之后。 */
	ON_KILL,
	/** 每个 tick。 */
	ON_TICK,
	/** 装备 / 卸下时。 */
	ON_EQUIP,
	/** 学会时一次性结算。 */
	ON_LEARN
}
