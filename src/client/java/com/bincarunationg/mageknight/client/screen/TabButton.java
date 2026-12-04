package com.bincarunationg.mageknight.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * 原版创造物品栏样式的页签。
 *
 * <p>直接引用原版 {@code creative_inventory/tabs.png}：每个页签 26×32，选中态与未选中态是同一张图的两行，
 * 底部 4 像素压在面板上沿，所以看起来和容器连在一起。图标和原版一样用物品渲染。</p>
 */
public class TabButton extends ClickableWidget {
	private static final Identifier TABS =
		new Identifier("minecraft", "textures/gui/container/creative_inventory/tabs.png");

	public static final int WIDTH = 26;
	public static final int HEIGHT = 32;

	private final int index;
	private final boolean selected;
	private final ItemStack icon;
	private final Identifier iconTexture;
	private final Runnable onClick;

	public TabButton(int x, int y, int index, boolean selected, ItemStack icon, Runnable onClick) {
		super(x, y, WIDTH, HEIGHT, Text.empty());
		this.index = index;
		this.selected = selected;
		this.icon = icon;
		this.iconTexture = null;
		this.onClick = onClick;
	}

	/** 用 16×16 贴图当图标（模组自己的页签图标走这个构造）。 */
	public TabButton(int x, int y, int index, boolean selected, Identifier iconTexture, Runnable onClick) {
		super(x, y, WIDTH, HEIGHT, Text.empty());
		this.index = index;
		this.selected = selected;
		this.icon = ItemStack.EMPTY;
		this.iconTexture = iconTexture;
		this.onClick = onClick;
	}

	@Override
	protected void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
		context.drawTexture(TABS, this.getX(), this.getY(), this.index * WIDTH, this.selected ? 32 : 0, WIDTH, HEIGHT);
		context.getMatrices().push();
		context.getMatrices().translate(0.0F, 0.0F, 100.0F);
		if (this.iconTexture != null) {
			context.drawTexture(this.iconTexture, this.getX() + 5, this.getY() + 9, 0.0F, 0.0F, 16, 16, 16, 16);
		} else {
			context.drawItem(this.icon, this.getX() + 5, this.getY() + 9);
		}
		context.getMatrices().pop();
	}

	@Override
	public void onClick(double mouseX, double mouseY) {
		if (!this.selected) {
			this.onClick.run();
		}
	}

	@Override
	protected void appendClickableNarrations(NarrationMessageBuilder builder) {
		this.appendDefaultNarrations(builder);
	}
}
