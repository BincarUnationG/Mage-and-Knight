package com.bincarunationg.mageknight.client;

import com.bincarunationg.mageknight.MageKnightIds;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.fabricmc.loader.api.FabricLoader;

/**
 * 客户端设置，存 {@code config/mage-and-knight-client.json}。
 *
 * <p>只放纯客户端显示项，不参与任何判定。</p>
 */
public final class ClientSettings {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String KEY_SHOW_ENERGY_HUD = "showEnergyHud";

	private static boolean showEnergyHud = true;
	private static boolean loaded;

	private ClientSettings() {
	}

	public static void load() {
		if (loaded) {
			return;
		}
		loaded = true;
		Path path = file();
		if (!Files.isRegularFile(path)) {
			save();
			return;
		}
		try {
			String json = Files.readString(path, StandardCharsets.UTF_8);
			JsonObject root = JsonParser.parseString(json).getAsJsonObject();
			if (root.has(KEY_SHOW_ENERGY_HUD)) {
				showEnergyHud = root.get(KEY_SHOW_ENERGY_HUD).getAsBoolean();
			}
		} catch (RuntimeException | IOException e) {
			MageKnightIds.LOGGER.warn("Cannot read client settings, using defaults", e);
		}
	}

	public static void save() {
		JsonObject root = new JsonObject();
		root.addProperty(KEY_SHOW_ENERGY_HUD, showEnergyHud);
		try {
			Files.createDirectories(file().getParent());
			Files.writeString(file(), GSON.toJson(root), StandardCharsets.UTF_8);
		} catch (IOException e) {
			MageKnightIds.LOGGER.warn("Cannot write client settings", e);
		}
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("mage-and-knight-client.json");
	}

	public static boolean showEnergyHud() {
		return showEnergyHud;
	}

	public static void toggleEnergyHud() {
		showEnergyHud = !showEnergyHud;
		save();
	}
}
