package com.bincarunationg.mageknight.ability.cast;

/**
 * 施法渠道：这个能力允许从哪些入口放出来。
 *
 * <p>对应设定集的三条法师渠道（法术位 / 咒语 / 手势）、骑士的肌肉记忆，
 * 以及物品与仪式两条外围入口。</p>
 */
public enum CastChannel {
	/** 法术位：选中槽位后按键。 */
	SLOT,
	/** 咒语：读出绑定文本。 */
	INCANTATION,
	/** 手势：按绑定按键序列。 */
	GESTURE,
	/** 肌肉记忆：骑士的武器动作。 */
	MUSCLE_MEMORY,
	/** 物品：法杖铭刻等。 */
	ITEM,
	/** 仪式：方块或界面布置。 */
	RITUAL
}
