package com.bincarunationg.mageknight.profile;

/**
 * 职业。
 * NONE 表示无职业——没有位阶，面板不显示任何东西，
 * 但境界仍是凡。
 */
public enum ClassType {
	/** 无职业（普通人）。 */
	NONE("mk.class.none"),
	/** 魔法师。 */
	MAGE("mk.class.mage"),
	/** 骑士。 */
	KNIGHT("mk.class.knight");

	private final String translationKey;

	ClassType(String translationKey) {
		this.translationKey = translationKey;
	}

	/** 语言键；由枚举自己持有，改名不会静默丢键。 */
	public String translationKey() {
		return translationKey;
	}
}
