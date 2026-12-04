package com.bincarunationg.mageknight.rule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** 灵感的经验曲线：三段公式与等级/进度换算。 */
class InspirationRulesTest {
	@Test
	void pointsForLevelUsesThreeSegments() {
		assertEquals(7, InspirationRules.pointsForLevel(0));
		assertEquals(37, InspirationRules.pointsForLevel(15));
		assertEquals(42, InspirationRules.pointsForLevel(16));
		assertEquals(112, InspirationRules.pointsForLevel(30));
		assertEquals(121, InspirationRules.pointsForLevel(31));
	}

	@Test
	void levelForBoundaries() {
		assertEquals(0, InspirationRules.levelFor(0));
		assertEquals(0, InspirationRules.levelFor(6));
		assertEquals(1, InspirationRules.levelFor(7));
		assertEquals(1, InspirationRules.levelFor(15));
		assertEquals(2, InspirationRules.levelFor(16));
	}

	@Test
	void progressStaysInRange() {
		assertEquals(0.0F, InspirationRules.progress(0));
		assertEquals(0.0F, InspirationRules.progress(7));
		assertEquals(6.0F / 7.0F, InspirationRules.progress(6), 1e-6);
		assertTrue(InspirationRules.progress(9999) <= 1.0F);
	}

	@Test
	void totalForLevelMatchesSum() {
		assertEquals(0, InspirationRules.totalForLevel(0));
		assertEquals(7, InspirationRules.totalForLevel(1));
		assertEquals(16, InspirationRules.totalForLevel(2));
	}
}
