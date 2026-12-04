package com.bincarunationg.mageknight.rule;

/**
 * 规则层能吃的玩家基础数值——只放纯数据，不出现任何 Minecraft 类型，便于脱离游戏单测。
 *
 * <p>目前能量/槽位上限还没用到这些值，是给第三批「装备与状态效果加成」预留的输入；
 * 服务端用 {@code server.PlayerStatsAdapter.of(player)} 取。</p>
 */
public record PlayerStats(int armor, float armorToughness, double attackDamage) {
	public static final PlayerStats EMPTY = new PlayerStats(0, 0.0F, 0.0);
}
