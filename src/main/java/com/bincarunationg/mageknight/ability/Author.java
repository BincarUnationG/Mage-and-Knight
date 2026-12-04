package com.bincarunationg.mageknight.ability;

import java.util.UUID;

/**
 * 蓝图 / 书籍类能力的作者。
 *
 * <p>用来做归属校验（"这本书只有原作者能改"）与知识流传的统计。
 * 内置能力没有作者，用 {@link #NONE}。</p>
 *
 * @param id  玩家 UUID
 * @param name 玩家名快照，离线时也能显示
 */
public record Author(UUID id, String name) {
	/** 无作者（内置能力）。 */
	public static final Author NONE = new Author(new UUID(0L, 0L), "");

	public Author {
		id = (id == null) ? NONE.id : id;
		name = (name == null) ? "" : name;
	}

	public static Author of(UUID id, String name) {
		return new Author(id, name);
	}

	/** 是否有真实作者。 */
	public boolean isPresent() {
		return !NONE.id.equals(id);
	}
}
