package com.bincarunationg.mageknight.rule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bincarunationg.mageknight.profile.ClassType;
import com.bincarunationg.mageknight.profile.Realm;

import org.junit.jupiter.api.Test;

/** 境界推导与强弱值：0 阶最强、9 阶起步。 */
class TierUtilTest {
	@Test
	void realmFollowsTier() {
		assertEquals(Realm.MORTAL, TierUtil.realmOf(ClassType.MAGE, 9));
		assertEquals(Realm.MORTAL, TierUtil.realmOf(ClassType.MAGE, 5));
		assertEquals(Realm.LEGEND, TierUtil.realmOf(ClassType.MAGE, 4));
		assertEquals(Realm.LEGEND, TierUtil.realmOf(ClassType.MAGE, 3));
		assertEquals(Realm.MYTH, TierUtil.realmOf(ClassType.MAGE, 2));
		assertEquals(Realm.MYTH, TierUtil.realmOf(ClassType.MAGE, 0));
	}

	@Test
	void noClassIsMortal() {
		assertEquals(Realm.MORTAL, TierUtil.realmOf(null, 0));
		assertEquals(Realm.MORTAL, TierUtil.realmOf(ClassType.NONE, 0));
	}

	@Test
	void rankUsesSentinelForNoClass() {
		assertEquals(3, TierUtil.rankOf(ClassType.KNIGHT, 3));
		assertEquals(TierUtil.RANK_NONE, TierUtil.rankOf(ClassType.NONE, 3));
		assertEquals(TierUtil.RANK_NONE, TierUtil.rankOf(null, 3));
	}
}
