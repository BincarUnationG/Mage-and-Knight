package com.bincarunationg.mageknight.server;

import com.bincarunationg.mageknight.rule.PlayerStats;

import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerEntity;

/** 把游戏里的玩家属性收成规则层认识的纯数据。 */
public final class PlayerStatsAdapter {
	private PlayerStatsAdapter() {
	}

	public static PlayerStats of(PlayerEntity player) {
		return new PlayerStats(
			player.getArmor(),
			(float) attribute(player, EntityAttributes.GENERIC_ARMOR_TOUGHNESS),
			attribute(player, EntityAttributes.GENERIC_ATTACK_DAMAGE));
	}

	private static double attribute(PlayerEntity player, EntityAttribute attribute) {
		EntityAttributeInstance instance = player.getAttributeInstance(attribute);
		return instance == null ? 0.0 : instance.getValue();
	}
}
