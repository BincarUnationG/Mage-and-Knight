package com.bincarunationg.mageknight.ability;

/**
 * 能力程序：说明这段能力"怎么跑"。
 *
 * <p>两种生产者共用一个接口：</p>
 * <ul>
 *     <li>{@link NativeProgram}：整条是 Java 实现，适合有独特机制的能力；</li>
 *     <li>以后会有 {@code ComposedProgram}：积木 AST，适合动态蓝图。</li>
 * </ul>
 *
 * <p>统一的是管线（校验、扣费、冷却、同步、表现协议），不是效果实现。</p>
 */
public sealed interface AbilityProgram permits NativeProgram {
}
