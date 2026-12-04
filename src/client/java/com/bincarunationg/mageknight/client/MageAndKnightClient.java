package com.bincarunationg.mageknight.client;

import com.bincarunationg.mageknight.MageKnightIds;

import com.bincarunationg.mageknight.client.screen.CharacterScreen;
import com.bincarunationg.mageknight.client.screen.TabButton;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;

import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class MageAndKnightClient implements ClientModInitializer {
	/** 模组页签的图标；背包页签用原版工作台物品。 */
	private static final Identifier TAB_ICON = MageKnightIds.id("textures/gui/tab/tab_icon.png");

	@Override
	public void onInitializeClient() {
		ClientSettings.load();
		ClientProfileReceiver.register();
		// 断线清缓存，避免把上一个存档的数据带进新世界
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientProfileCache.clear());
		EnergyHudRenderer.register();
		registerInventoryTab();
		registerOptionsToggle();

		MageKnightIds.LOGGER.info("Client init done: profile sync, HUD, character panel");
	}

	/** 生存物品栏顶部的页签；创造物品栏自带页签条，不插手。 */
	private static void registerInventoryTab() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (!(screen instanceof InventoryScreen inventory)) {
				return;
			}
			TabButton bag = new TabButton(0, 0, 0, true, new ItemStack(Items.CRAFTING_TABLE), () -> { });
			Screens.getButtons(screen).add(bag);

			// 没选职业时模组入口不出现：面板里没有有意义的内容
			TabButton archive = null;
			if (ClientProfileCache.hasClass()) {
				archive = new TabButton(0, 0, 1, false, TAB_ICON,
					() -> client.setScreen(new CharacterScreen()));
				Screens.getButtons(screen).add(archive);
			}

			TabButton archiveTab = archive;
			placeTabs(inventory, bag, archiveTab);
			// 配方书展开、窗口缩放都会挪面板，每 tick 跟着重排
			ScreenEvents.afterTick(screen).register(s -> placeTabs(inventory, bag, archiveTab));
		});
	}

	private static void placeTabs(InventoryScreen screen, TabButton bag, TabButton archive) {
		int x = screen.getRecipeBookWidget().findLeftEdge(screen.width, 176);
		int y = (screen.height - 166) / 2 - 28;
		bag.setPosition(x, y);
		if (archive != null) {
			archive.setPosition(x + TabButton.WIDTH, y);
		}
	}

	/** 设置页里加一个能量条开关，塞在「完成」左边。 */
	private static void registerOptionsToggle() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (!(screen instanceof OptionsScreen)) {
				return;
			}
			ButtonWidget toggle = ButtonWidget.builder(energyHudLabel(), button -> {
				ClientSettings.toggleEnergyHud();
				button.setMessage(energyHudLabel());
			}).dimensions(Math.max(2, scaledWidth / 2 - 160), scaledHeight - 27, 58, 20).build();
			Screens.getButtons(screen).add(toggle);
		});
	}

	private static Text energyHudLabel() {
		return Text.translatable("mk.opt.energy_hud").append(" ").append(
			Text.translatable(ClientSettings.showEnergyHud() ? "mk.opt.on" : "mk.opt.off"));
	}
}
