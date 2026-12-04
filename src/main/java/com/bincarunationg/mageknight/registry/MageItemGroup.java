package com.bincarunationg.mageknight.registry;

import com.bincarunationg.mageknight.MageKnightIds;


import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;

/**
 * 模组自己的创造模式页签。
 *
 * <p>还没有实际物品，先用几样原版物品当占位；之后注册自己的物品时把 {@code entries.add(...)} 换成自己的 item 即可。</p>
 */
public final class MageItemGroup {
	private MageItemGroup() {
	}

	public static ItemGroup register() {
		RegistryKey<ItemGroup> key = RegistryKey.of(RegistryKeys.ITEM_GROUP, MageKnightIds.id("creative_tab"));
		ItemGroup group = Registry.register(Registries.ITEM_GROUP, key,
			FabricItemGroup.builder()
				.icon(() -> new ItemStack(Items.ENCHANTED_BOOK))
				.displayName(Text.translatable("itemGroup.mage-and-knight"))
				.build());

		// TODO 占位：等模组物品注册后换成自己的条目
		ItemGroupEvents.modifyEntriesEvent(key).register(entries -> {
			entries.add(Items.ENCHANTED_BOOK);
			entries.add(Items.AMETHYST_SHARD);
			entries.add(Items.LAPIS_LAZULI);
			entries.add(Items.BLAZE_POWDER);
		});
		MageKnightIds.LOGGER.info("Creative tab registered: {}", MageKnightIds.id("creative_tab"));
		return group;
	}
}
