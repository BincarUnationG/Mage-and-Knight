package com.bincarunationg.mageknight.client;

import com.bincarunationg.mageknight.MageKnightIds;

import com.bincarunationg.mageknight.profile.ClassType;
import com.bincarunationg.mageknight.profile.Realm;
import com.bincarunationg.mageknight.rule.TierUtil;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/**
 * 能量条 HUD。
 *
 * <p>贴图尺寸和这里的常量是绑定的：改 {@link #BAR_W}/{@link #BAR_H} 必须同步重导 PNG。</p>
 *
 * <p>不显示数值、不做低能量闪烁；是否显示由客户端设置 {@link ClientSettings#showEnergyHud()} 控制。</p>
 */
public final class EnergyHudRenderer {
	// ─ 贴图 ─
	private static final Identifier TEX_FRAME = MageKnightIds.id("textures/gui/hud/energy_bar_frame.png");
	private static final Identifier TEX_TROUGH = MageKnightIds.id("textures/gui/hud/energy_bar_trough.png");
	private static final Identifier TEX_LIQUID_MAGE = MageKnightIds.id("textures/gui/hud/energy_bar_mage.png");
	private static final Identifier TEX_LIQUID_KNIGHT = MageKnightIds.id("textures/gui/hud/energy_bar_knight.png");
	private static final Identifier TEX_LIQUID_MYTHIC = MageKnightIds.id("textures/gui/hud/energy_bar_mythic.png");
	private static final Identifier TEX_SIGIL_MAGE = MageKnightIds.id("textures/gui/hud/sigil_mage.png");
	private static final Identifier TEX_SIGIL_KNIGHT = MageKnightIds.id("textures/gui/hud/sigil_knight.png");

	// ─ 尺寸 ─
	private static final int BAR_W = 81;
	private static final int BAR_H = 10;
	/** 左右竖边框宽度。 */
	private static final int SIDE = 1;
	/** 液体窗口上下各留 2px。 */
	private static final int LIQUID_TOP = 2;
	/** 液体窗口尺寸 = 液体贴图宽度 × 单帧高度：79×6。 */
	private static final int LIQUID_W = BAR_W - SIDE * 2;
	private static final int LIQUID_H = BAR_H - LIQUID_TOP * 2;
	/** 液体贴图是纵向多帧条带：79 × (6 × 帧数)。 */
	private static final int LIQUID_FRAMES = 8;
	/** 每帧停留的 tick 数；8 帧 × 4 tick ≈ 1.6 秒一个循环。 */
	private static final float LIQUID_FRAME_TICKS = 4.0F;
	/** 徽记绘制尺寸。两张贴图现在都是 10×10，1:1 画出来，不做缩放。 */
	private static final int SIGIL_SIZE = 10;
	/** 骑士盾贴图原始尺寸（用户改的 10×10 版本）。 */
	private static final int SIGIL_TEX_KNIGHT = 10;
	/** 法师徽记贴图原始尺寸（9×9 原画按最近邻烘成 10×10，像素与之前放大时一致）。 */
	private static final int SIGIL_TEX_MAGE = 10;
	/** 徽记相对条顶边的纵向偏移：−4 → 底边落在条内第 6 行，距下边框留 2px。 */
	private static final int SIGIL_OFFSET_Y = -4;

	// ─ 位置 ─
	private static final int HEALTH_ROW_FROM_BOTTOM = 39;
	private static final int HEART_ROW_STEP = 10;
	private static final boolean X_ALIGN_RIGHT = false;

	private EnergyHudRenderer() {
	}

	public static void register() {
		HudRenderCallback.EVENT.register(EnergyHudRenderer::onHudRender);
	}

	private static void onHudRender(DrawContext context, float tickDelta) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.options.hudHidden
				|| client.player.isSpectator() || !client.player.isAlive()
				|| !ClientProfileCache.hasClass()
				|| !ClientSettings.showEnergyHud()) {
			return;
		}

		int max = Math.max(ClientProfileCache.maxEnergy(), 0);
		int current = Math.max(0, Math.min(ClientProfileCache.energy(), max));

		ClassType classType = ClientProfileCache.classType();
		boolean mythic = TierUtil.realmOf(classType, ClientProfileCache.tier()) == Realm.MYTH;
		Identifier liquid = mythic ? TEX_LIQUID_MYTHIC
				: (classType == ClassType.KNIGHT ? TEX_LIQUID_KNIGHT : TEX_LIQUID_MAGE);

		int screenWidth = context.getScaledWindowWidth();
		// 贴在饥饿条上方：右边缘和饥饿条右边缘对齐
		int x = X_ALIGN_RIGHT ? screenWidth - 4 - BAR_W : screenWidth / 2 + 91 - BAR_W;

		// 位置的原始推导
		float vital = client.player.getMaxHealth() + client.player.getAbsorptionAmount();
		int heartRows = Math.max(1, (int) Math.ceil(vital / 20.0F));
		int rowSpacing = Math.max(10 - (heartRows - 2), 3);
		// 紧贴饥饿条上沿：底边留 1px 缝，不再额外抬一行（右边没有盔甲行）
		int topRowFromBottom = HEALTH_ROW_FROM_BOTTOM + (heartRows - 1) * rowSpacing + 1;

		int y = context.getScaledWindowHeight() - (topRowFromBottom + BAR_H);

		// 聊天框遮挡渲染调整
		context.getMatrices().push();
		context.getMatrices().translate(0.0F, 0.0F, 75.0F);

		// 液体宽度
		int filled = max <= 0 ? 0 : (int) ((long) LIQUID_W * current / max);
		int liquidX = x + SIDE;
		int liquidY = y + LIQUID_TOP;

		// 空槽
		context.drawTexture(TEX_TROUGH, liquidX, liquidY, 0.0F, 0.0F,
			LIQUID_W, LIQUID_H, LIQUID_W, LIQUID_H);

		// 液体：按 player.age 选帧，只偏移 v，避免在 u 方向越出贴图
		if (filled > 0) {
			int frame = (int) ((client.player.age / LIQUID_FRAME_TICKS) % LIQUID_FRAMES);
			float v = (float) frame * LIQUID_H;
			context.drawTexture(liquid, liquidX, liquidY, 0.0F, v,
				filled, LIQUID_H, LIQUID_W, LIQUID_H * LIQUID_FRAMES);
			// 液面边缘 1px 提亮，读起来像有一层反光的液面
			context.fill(liquidX + filled - 1, liquidY, liquidX + filled, liquidY + LIQUID_H, 0x55FFFFFF);
		}

		context.drawTexture(TEX_FRAME, x, y, 0.0F, 0.0F, BAR_W, BAR_H, BAR_W, BAR_H);

		// 职业徽记
		drawSigil(context, classType, mythic, x + BAR_W / 2 - SIGIL_SIZE / 2, y + SIGIL_OFFSET_Y);

		context.getMatrices().pop();
	}

	private static void drawSigil(DrawContext context, ClassType classType, boolean mythic, int x, int y) {
		boolean knight = classType == ClassType.KNIGHT;
		Identifier texture = knight ? TEX_SIGIL_KNIGHT : TEX_SIGIL_MAGE;
		int tex = knight ? SIGIL_TEX_KNIGHT : SIGIL_TEX_MAGE;
		context.setShaderColor(1.0F, mythic ? 0.92F : 1.0F, mythic ? 0.62F : 1.0F, 1.0F);
		// 骑士盾贴图本身就是 10×10，按原尺寸画，中间十字的竖线保持 1px
		context.drawTexture(texture, x, y, 0.0F, 0.0F, SIGIL_SIZE, SIGIL_SIZE, tex, tex);
		context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
	}
}
