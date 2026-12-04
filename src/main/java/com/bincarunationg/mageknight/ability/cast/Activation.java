package com.bincarunationg.mageknight.ability.cast;

import com.bincarunationg.mageknight.ability.AbilityKind;

/**
 * 激活方式：决定这个能力"怎么被启动"，以及管线要走哪条执行路径。
 *
 * <p>与 {@link AbilityKind}（法术 / 武艺）正交：法术可以是引导，武艺也可以是开关。</p>
 */
public enum Activation {
	/** 一次性施放：读条或瞬发，结束后进入冷却。 */
	CAST,
	/** 引导：按住持续生效，期间按 {@link AbilityCost#drainIntervalTicks()} 周期扣能量。 */
	CHANNEL,
	/** 开关：再按一次关闭，关闭前持续生效。 */
	TOGGLE,
	/** 光环：激活期间对范围内持续生效，离开范围或关闭即失效。 */
	AURA,
	/** 事件触发：由 {@link Trigger} 指定的事件唤醒。 */
	TRIGGERED,
	/** 常驻被动：没有施法动作，效果随持有者存在。 */
	PASSIVE,
	/** 仪式：由方块或界面布置并结算，不走槽位与快捷施法。 */
	RITUAL
}
