package com.bincarunationg.mageknight.command.tier;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;

/** 组装 `/tier` 的命令树：数值组 + 槽位组，顺序与拆分前一致。 */
public final class TierCommandRouter {
	private static final TierValuesCommand VALUES = new TierValuesCommand();
	private static final TierSlotCommand SLOTS = new TierSlotCommand();

	private TierCommandRouter() {
	}

	public static LiteralArgumentBuilder<ServerCommandSource> build() {
		LiteralArgumentBuilder<ServerCommandSource> root =
			CommandManager.literal("tier").executes(ctx -> VALUES.show(ctx.getSource()));
		VALUES.attach(root);
		SLOTS.attach(root);
		return root;
	}
}
