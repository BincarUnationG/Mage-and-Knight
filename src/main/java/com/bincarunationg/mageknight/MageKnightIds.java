package com.bincarunationg.mageknight;

import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 模组标识、{@link Identifier} 与日志的统一来源。
 *
 * <p>其他包（{@code ability}/{@code net}/{@code server}/{@code client}）只依赖这个类，
 * 不 import 主入口 {@link MageAndKnight}，避免反向依赖。</p>
 */
public final class MageKnightIds {
	public static final String MOD_ID = "mage-and-knight";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private MageKnightIds() {
	}

	public static Identifier id(String path) {
		return new Identifier(MOD_ID, path);
	}

	/** 网络通道 id，与 {@link #id(String)} 同源，单独给一层语义。 */
	public static Identifier channel(String name) {
		return id(name);
	}
}
