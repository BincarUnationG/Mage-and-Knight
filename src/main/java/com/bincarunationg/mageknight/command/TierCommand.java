package com.bincarunationg.mageknight.command;

import com.bincarunationg.mageknight.command.tier.TierCommandRouter;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.server.command.ServerCommandSource;

/** 调试指令 `/tier` 的注册入口；具体子命令在 {@code command.tier} 包里。 */
public final class TierCommand {
	private TierCommand() {
	}

	public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
		dispatcher.register(TierCommandRouter.build());
	}
}
