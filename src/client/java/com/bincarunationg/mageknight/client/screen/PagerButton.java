package com.bincarunationg.mageknight.client.screen;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import com.bincarunationg.mageknight.MageKnightIds;

/**
 * 小号翻页箭头：直接用 Fabric 创造模式页签翻页那对按钮的贴图，观感和原版创造栏一致。
 *
 * <p>贴图 {@code mage-and-knight:textures/gui/tab/fabric_pager.png} 是一张 256×256 的图集（原样取自 fabric-api 的 creative_buttons）：
 * 每枚按钮 11×12，横向四格依次是「左/右」「悬停左/悬停右」，第二行是禁用态。</p>
 */
public class PagerButton extends ClickableWidget {
	public static final int WIDTH = 11;
	public static final int HEIGHT = 12;

	private static final Identifier TEX = MageKnightIds.id("textures/gui/tab/fabric_pager.png");

	private final boolean pointsLeft;
	private final PressAction onPress;

	public PagerButton(int x, int y, boolean pointsLeft, PressAction onPress) {
		super(x, y, WIDTH, HEIGHT, Text.empty());
		this.pointsLeft = pointsLeft;
		this.onPress = onPress;
		this.setTooltip(Tooltip.of(Text.translatable(pointsLeft ? "mk.gui.page_prev" : "mk.gui.page_next")));
	}

	@Override
	protected void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
		int u = this.active && this.isHovered() ? 22 : 0;
		if (!this.pointsLeft) {
			u += 11;
		}
		int v = this.active ? 0 : 12;
		context.drawTexture(TEX, this.getX(), this.getY(), u, v, WIDTH, HEIGHT, 256, 256);
	}

	@Override
	protected void appendClickableNarrations(NarrationMessageBuilder builder) {
		this.appendDefaultNarrations(builder);
	}

	@Override
	public void onClick(double mouseX, double mouseY) {
		if (this.active) {
			this.onPress.onPress(this);
		}
	}

	@FunctionalInterface
	public interface PressAction {
		void onPress(PagerButton button);
	}
}
