package com.bincarunationg.mageknight.ability;

import net.minecraft.util.Identifier;

/**
 * 原生程序：由 {@code NativeAbility} 实现类执行，不受积木目录约束。
 *
 * @param implId 实现标识，例如 {@code mage-and-knight:fireball}
 */
public record NativeProgram(Identifier implId) implements AbilityProgram {
}
