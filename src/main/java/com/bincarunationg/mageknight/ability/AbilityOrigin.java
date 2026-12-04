package com.bincarunationg.mageknight.ability;

/**
 * 能力定义的来源。决定存档里怎么引用它、以及能否被玩家改写。
 */
public enum AbilityOrigin {
	/** 代码 / 内置注册表。 */
	BUILTIN,
	/** 数据包 JSON。 */
	DATAPACK,
	/** 玩家蓝图生成的动态能力，每玩家不同，不保证在全局注册表里。 */
	BLUEPRINT,
	/** 书籍里携带的副本快照，脱离原作者也存在。 */
	BOOK
}
