package com.bincarunationg.mageknight.ability.cast;

/**
 * 施法目标类型：工具提示、瞄准辅助与服务端校验都读它。
 */
public enum TargetType {
	/** 无目标。 */
	NONE,
	/** 自己。 */
	SELF,
	/** 单个实体。 */
	ENTITY,
	/** 方块 / 方块面。 */
	BLOCK,
	/** 区域：以落点为中心的球形或柱形，半径进 {@code params}。 */
	AREA,
	/** 方向：只看视线方向，例如射线与位移。 */
	DIRECTION
}
