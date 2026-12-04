package com.bincarunationg.mageknight.rule;

/**
 * 灵感的「经验曲线」。
 *
 * <p>完全照原版经验等级的路子：等级越高，升下一级要的点数越多（原版是 2L+7、5L-38、9L-158
 * 三段）。灵感同样没有上限，面板上显示的是「当前点数在下一级进度条里的位置」和等级号。
 * 因为越往上越贵，攒着不用只会让下一次研究/学习更肉痛，所以规则上鼓励及时花掉。</p>
 *
 * <p>灵感本身仍然是 {@code PlayerProfile} 里的一个 int；等级是算出来的派生值，不单独存。</p>
 */
public final class InspirationRules {
	/** 等级上限，只用来防止异常数据把循环拖死；正常玩到不了。 */
	private static final int MAX_LEVEL = 10000;

	private InspirationRules() {
	}

	/** 从 {@code level} 升到 {@code level + 1} 需要多少灵感（原版经验公式）。 */
	public static int pointsForLevel(int level) {
		if (level <= 15) {
			return 2 * level + 7;
		}
		if (level <= 30) {
			return 5 * level - 38;
		}
		return 9 * level - 158;
	}

	/** 达到 {@code level} 级为止累计需要的灵感。 */
	public static int totalForLevel(int level) {
		int total = 0;
		for (int i = 0; i < level; i++) {
			total += pointsForLevel(i);
		}
		return total;
	}

	/** 当前点数对应的灵感等级。 */
	public static int levelFor(int inspiration) {
		int level = 0;
		int total = 0;
		while (level < MAX_LEVEL) {
			int need = pointsForLevel(level);
			if (inspiration < total + need) {
				break;
			}
			total += need;
			level++;
		}
		return level;
	}

	/** 当前等级内的进度（0~1），用于经验条。 */
	public static float progress(int inspiration) {
		int level = levelFor(inspiration);
		int need = pointsForLevel(level);
		if (need <= 0) {
			return 0.0F;
		}
		int into = inspiration - totalForLevel(level);
		return into < 0 ? 0.0F : Math.min(into / (float) need, 1.0F);
	}
}
