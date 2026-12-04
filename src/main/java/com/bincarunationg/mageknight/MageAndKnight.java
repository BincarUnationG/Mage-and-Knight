package com.bincarunationg.mageknight;

import com.bincarunationg.mageknight.ability.Abilities;
import com.bincarunationg.mageknight.command.TierCommand;
import com.bincarunationg.mageknight.net.ProfileSync;
import com.bincarunationg.mageknight.profile.ProfileHolder;
import com.bincarunationg.mageknight.profile.ProfileLifecycle;
import com.bincarunationg.mageknight.registry.MageItemGroup;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

import net.minecraft.entity.player.PlayerEntity;

/** 服务端主入口；标识与日志见 {@link MageKnightIds}。 */
public class MageAndKnight implements ModInitializer {
	@Override
	public void onInitialize() {
		// 能力定义表：必须在指令与网络注册之前就绪
		Abilities.init();

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
			TierCommand.register(dispatcher));

		ProfileLifecycle.register();
		ProfileSync.register();
		MageItemGroup.register();

		selfCheck();

		MageKnightIds.LOGGER.info("Mage and Knight initialized.");
	}

	/** 启动日志，确认 mixin 是否把接口注入了 PlayerEntity。 */
	private static void selfCheck() {
		if (ProfileHolder.class.isAssignableFrom(PlayerEntity.class)) {
			MageKnightIds.LOGGER.info("PlayerProfile attached to PlayerEntity: OK");
		} else {
			MageKnightIds.LOGGER.error("PlayerProfile mixin NOT applied to PlayerEntity! profiles will not work.");
		}
	}
}
