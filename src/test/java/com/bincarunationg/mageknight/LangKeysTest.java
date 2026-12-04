package com.bincarunationg.mageknight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/** zh_cn 与 en_us 的键集合必须完全一致，避免某个语言漏翻或写错键名。 */
class LangKeysTest {
	private static final Pattern KEY = Pattern.compile("\"([^\"]+)\"\\s*:");

	@Test
	void bothLanguagesHaveSameKeys() throws Exception {
		Set<String> zh = keys("zh_cn.json");
		Set<String> en = keys("en_us.json");

		assertFalse(zh.isEmpty(), "zh_cn.json 没读到键");
		assertEquals(zh, en, "中英文语言文件的键集合不一致");
	}

	private static Set<String> keys(String file) throws Exception {
		Path path = Path.of("src", "main", "resources", "assets", "mage-and-knight", "lang", file);
		String json = Files.readString(path, StandardCharsets.UTF_8);
		Set<String> keys = new LinkedHashSet<>();
		Matcher matcher = KEY.matcher(json);
		while (matcher.find()) {
			keys.add(matcher.group(1));
		}
		return keys;
	}
}
