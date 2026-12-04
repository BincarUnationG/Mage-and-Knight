package com.bincarunationg.mageknight.rule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.bincarunationg.mageknight.profile.ClassType;

import org.junit.jupiter.api.Test;

/** 位阶数值表：下标就是位阶，越界必须被夹回。 */
class TierTableTest {
	@Test
	void energyCapFollowsTier() {
		assertEquals(800, TierTable.energyCap(ClassType.MAGE, 0));
		assertEquals(100, TierTable.energyCap(ClassType.MAGE, 9));
		assertEquals(220, TierTable.energyCap(ClassType.KNIGHT, 5));
	}

	@Test
	void energyCapRejectsNoClass() {
		assertEquals(0, TierTable.energyCap(null, 5));
		assertEquals(0, TierTable.energyCap(ClassType.NONE, 5));
	}

	@Test
	void energyCapClampsTier() {
		assertEquals(800, TierTable.energyCap(ClassType.MAGE, -3));
		assertEquals(100, TierTable.energyCap(ClassType.MAGE, 42));
	}

	@Test
	void slotCountDiffersByClass() {
		assertEquals(6, TierTable.slotCount(ClassType.MAGE, 0));
		assertEquals(1, TierTable.slotCount(ClassType.MAGE, 9));
		assertEquals(0, TierTable.slotCount(ClassType.KNIGHT, 9));
	}

	@Test
	void expCapIsZeroAtApex() {
		assertEquals(0L, TierTable.expCap(0));
		assertEquals(700L, TierTable.expCap(9));
		assertEquals(3000L, TierTable.expCap(5));
	}
}
