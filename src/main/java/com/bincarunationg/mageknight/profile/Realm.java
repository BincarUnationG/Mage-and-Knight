package com.bincarunationg.mageknight.profile;

/**
 * 境界
 * <p>计算规则见 {@code com.bincarunationg.mageknight.rule.TierUtil#realmOf}。</p>
 */
public enum Realm {
	/** 凡（无职业, 9~5 阶）。 */
	MORTAL("mk.realm.mortal"),
	/** 传说（4~3 阶）。 */
	LEGEND("mk.realm.legend"),
	/** 神话（2~0 阶）。 */
	MYTH("mk.realm.myth");

	private final String translationKey;

	Realm(String translationKey) {
		this.translationKey = translationKey;
	}

	/** 语言键；由枚举自己持有，改名不会静默丢键。 */
	public String translationKey() {
		return translationKey;
	}
}
