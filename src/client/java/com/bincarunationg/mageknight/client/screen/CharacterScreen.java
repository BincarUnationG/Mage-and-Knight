package com.bincarunationg.mageknight.client.screen;

import com.bincarunationg.mageknight.MageKnightIds;

import java.util.List;
import java.util.Locale;

import com.bincarunationg.mageknight.ability.Abilities;
import com.bincarunationg.mageknight.ability.AbilityDefinition;
import com.bincarunationg.mageknight.ability.AbilityKind;
import com.bincarunationg.mageknight.client.ClientProfileCache;
import com.bincarunationg.mageknight.profile.ClassType;
import com.bincarunationg.mageknight.profile.Realm;
import com.bincarunationg.mageknight.rule.InspirationRules;
import com.bincarunationg.mageknight.rule.TierTable;
import com.bincarunationg.mageknight.rule.TierUtil;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** 角色面板：176×166，坐标都相对面板左上角。 */
public class CharacterScreen extends Screen {
	private static final Identifier PANEL = MageKnightIds.id("textures/gui/panel/character_panel.png");
	/** 纹饰跟着职业/境界换色，和能量条同一套配色。 */
	private static final Identifier PANEL_MAGE = MageKnightIds.id("textures/gui/panel/character_panel_mage.png");
	private static final Identifier PANEL_KNIGHT = MageKnightIds.id("textures/gui/panel/character_panel_knight.png");
	private static final Identifier PANEL_MYSTIC = MageKnightIds.id("textures/gui/panel/character_panel_mystic.png");
	private static final Identifier SLOT = MageKnightIds.id("textures/gui/slot/slot.png");
	/** 进度条贴图：162×8 的框 + 160×6 的填充，按比例裁剪绘制。 */
	private static final Identifier BAR_FRAME = MageKnightIds.id("textures/gui/bar/bar_frame.png");
	private static final Identifier FILL_HP_MORTAL = MageKnightIds.id("textures/gui/bar/bar_fill_hp_mortal.png");
	private static final Identifier FILL_HP_LEGEND = MageKnightIds.id("textures/gui/bar/bar_fill_hp_legend.png");
	private static final Identifier FILL_HP_MYTH = MageKnightIds.id("textures/gui/bar/bar_fill_hp_myth.png");
	private static final Identifier FILL_ENERGY_MAGE = MageKnightIds.id("textures/gui/bar/bar_fill_energy_mage.png");
	private static final Identifier FILL_ENERGY_KNIGHT = MageKnightIds.id("textures/gui/bar/bar_fill_energy_knight.png");
	private static final Identifier FILL_ENERGY_MYTH = MageKnightIds.id("textures/gui/bar/bar_fill_energy_myth.png");
	/** 5px 窄条：布局收紧时用，框与填充配套的窄版贴图。 */
	private static final Identifier BAR_FRAME_SMALL = MageKnightIds.id("textures/gui/bar/bar_frame_small.png");
	/** 经验（熟练度）填充：绿色，不随职业/境界变。 */
	private static final Identifier FILL_EXP = MageKnightIds.id("textures/gui/bar/bar_fill_exp.png");
	/** 原版经验条：从 icons.png 烘成 162×5 的两张（底 + 绿前景），游戏里 1:1 贴。 */
	private static final Identifier BAR_XP_BG = MageKnightIds.id("textures/gui/bar/bar_xp_bg.png");
	private static final Identifier BAR_XP_FILL = MageKnightIds.id("textures/gui/bar/bar_xp_fill.png");
	private static final int BAR_W = 162;
	private static final int BAR_H = 7;
	/** 窄版条高度。 */
	private static final int BAR_H_SMALL = 5;
	/** 经验条贴图高度（原版就是 5px）。 */
	private static final int XP_H = 5;

	private static final int PANEL_W = 176;
	private static final int PANEL_H = 166;
	private static final int SLOT_SIZE = 18;

	private static final int TEXT = 0xFF404040;
	private static final int TEXT_MUTED = 0xFF707070;
	private static final int COLOR_HP = 0xFF922E2E;
	private static final int COLOR_ENERGY = 0xFF3B5C9E;
	private static final int TRACK = 0xFF8B8B8B;
	private static final int SLOT_DISABLED = 0xFF555555;
	private static final int SLOT_SELECTED = 0xFFC6C6C6;

	private static final int TAB_X = 0;
	private static final int TAB_GAP = 27;
	/** 模组页签的图标（16×16，和物品栏里那个页签是同一张）。 */
	private static final Identifier TAB_ICON = MageKnightIds.id("textures/gui/tab/tab_icon.png");
	/** 能力列表格子里的小图标：32×16 图集，左格法术、右格武技。 */
	private static final Identifier ABILITY_ICONS = MageKnightIds.id("textures/gui/icon/ability_icons.png");

	private static final int PAGE_PROFILE = 0;
	private static final int PAGE_ABILITY = 1;

	/** 附魔台的 Standard Galactic Alphabet 字体：只当装饰用，不承载信息。 */
	private static final Style RUNE_STYLE = Style.EMPTY.withFont(new Identifier("minecraft", "alt"));

	private int left;
	private int top;
	private int page = PAGE_PROFILE;
	private int abilityPage;
	private int spellPage;
	/** 属性卡的内部分页：0 = 基础属性，1 = 更多（占位，等真实属性定义）。 */
	private int attrPage;
	private int hoveredAbility = -1;
	private int hoveredSpellSlot = -1;

	public CharacterScreen() {
		super(Text.translatable("mk.gui.title"));
	}

	@Override
	protected void init() {
		// 居中；窗口比面板还小时贴左上角，别把面板推到屏幕外
		this.left = Math.max(0, (this.width - PANEL_W) / 2);
		this.top = Math.max(0, (this.height - PANEL_H) / 2);
		boolean hasClass = ClientProfileCache.hasClass();

		// 顶部页签：左「工作台=背包」用原版物品，右「模组徽记=档案」用自绘 16×16 贴图
		this.addDrawableChild(new TabButton(this.left + TAB_X, this.top - 28, 0, false,
			new ItemStack(Items.CRAFTING_TABLE), () -> {
				if (this.client != null && this.client.player != null) {
					this.client.setScreen(new InventoryScreen(this.client.player));
				}
			}));
		this.addDrawableChild(new TabButton(this.left + TAB_X + TAB_GAP, this.top - 28, 1, true,
			TAB_ICON, () -> { }));

		if (this.page == PAGE_PROFILE) {
			ButtonWidget abilities = ButtonWidget.builder(abilityLabel(),
				b -> switchPage(PAGE_ABILITY)).dimensions(this.left + 24, this.top + 142, 60, 18).build();
			// 没选职业时进不去能力页
			abilities.active = hasClass;
			this.addDrawableChild(abilities);
			this.addDrawableChild(ButtonWidget.builder(Text.translatable("mk.gui.principles"),
				b -> { }).dimensions(this.left + 92, this.top + 142, 60, 18).build()).active = false;

			// 属性卡右上角的翻页：地方太小，六项基础属性之外的内容放到第二页
			PagerButton attrPrev = pagerButton(this.left + 146, this.top + 96, "<", b -> {
				this.attrPage = Math.max(0, this.attrPage - 1);
				this.clearAndInit();
			});
			attrPrev.active = this.attrPage > 0;
			this.addDrawableChild(attrPrev);
			PagerButton attrNext = pagerButton(this.left + 157, this.top + 96, ">", b -> {
				this.attrPage = Math.min(1, this.attrPage + 1);
				this.clearAndInit();
			});
			attrNext.active = this.attrPage < 1;
			this.addDrawableChild(attrNext);
			return;
		}

		this.addDrawableChild(ButtonWidget.builder(Text.translatable("mk.gui.back"),
			b -> switchPage(PAGE_PROFILE)).dimensions(this.left + 122, this.top + 4, 46, 14).build());

		// 已学能力翻页：一直显示，翻到头不循环
		List<String> learned = ClientProfileCache.learned();
		int pages = Math.max(1, (learned.size() + 26) / 27);
		PagerButton prev = pagerButton(this.left + 146, this.top + 78, "<", b -> {
			this.abilityPage = Math.max(0, this.abilityPage - 1);
			this.clearAndInit();
		});
		prev.active = this.abilityPage > 0;
		this.addDrawableChild(prev);
		PagerButton next = pagerButton(this.left + 157, this.top + 78, ">", b -> {
			this.abilityPage = Math.min(pages - 1, this.abilityPage + 1);
			this.clearAndInit();
		});
		next.active = this.abilityPage < pages - 1;
		this.addDrawableChild(next);

		// 槽位翻页：同样不循环
		int spellPages = Math.max(1, (ClientProfileCache.slotCount() + 8) / 9);
		PagerButton spellPrev = pagerButton(this.left + 146, this.top + 135, "<", b -> {
			this.spellPage = Math.max(0, this.spellPage - 1);
			this.clearAndInit();
		});
		spellPrev.active = this.spellPage > 0;
		this.addDrawableChild(spellPrev);
		PagerButton spellNext = pagerButton(this.left + 157, this.top + 135, ">", b -> {
			this.spellPage = Math.min(spellPages - 1, this.spellPage + 1);
			this.clearAndInit();
		});
		spellNext.active = this.spellPage < spellPages - 1;
		this.addDrawableChild(spellNext);
	}

	private PagerButton pagerButton(int x, int y, String label, PagerButton.PressAction action) {
		// 原版创造物品栏那种小号翻页箭头；由调用方负责 addDrawableChild
		return new PagerButton(x, y, "<".equals(label), action);
	}

	private void switchPage(int target) {
		this.page = target;
		this.hoveredAbility = -1;
		this.hoveredSpellSlot = -1;
		this.clearAndInit();
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		// 和原版容器一样先铺一层暗底，否则从物品栏切过来会"忽然变亮"
		this.renderBackground(context);
		context.drawTexture(panelTexture(), this.left, this.top, 0, 0, PANEL_W, PANEL_H, PANEL_W, PANEL_H);
		if (this.page == PAGE_PROFILE) {
			this.renderProfile(context, mouseX, mouseY);
		} else {
			this.renderAbility(context, mouseX, mouseY);
		}
		super.render(context, mouseX, mouseY, delta);
	}

	private void renderProfile(DrawContext context, int mouseX, int mouseY) {
		ClientPlayerEntity player = this.client == null ? null : this.client.player;
		if (player == null) {
			return;
		}
		boolean hasClass = ClientProfileCache.hasClass();
		ClassType type = hasClass ? ClientProfileCache.classType() : ClassType.NONE;
		Realm realm = TierUtil.realmOf(type, ClientProfileCache.tier());
		Text className = hasClass ? Text.translatable(type.translationKey()) : Text.translatable("mk.gui.no_class");

		// 职业与境界合并成一行，省出一条横线的空间给四条进度条
		Text realmLine = hasClass
			? Text.translatable("mk.gui.realm_tier", Text.translatable(realm.translationKey()), ClientProfileCache.tier())
			: Text.translatable("mk.gui.tier_only", ClientProfileCache.tier());
		Text title = className.copy().append(Text.literal(" · ")).append(realmLine);
		context.drawText(this.textRenderer, title, this.left + 7, this.top + 8, hasClass ? TEXT : TEXT_MUTED, false);

		// 法术位/反射位：只显示这阶能用的数量上限，当前选中哪个槽不在面板里表达
		Text slotText = slotLabel().copy().append(Text.literal(" "))
			.append(hasClass ? Text.literal(Integer.toString(ClientProfileCache.slotCount())) : Text.literal("-"));
		context.drawText(this.textRenderer, slotText,
			this.left + 168 - this.textRenderer.getWidth(slotText), this.top + 8, TEXT_MUTED, false);

		// 生命
		float health = hasClass ? player.getHealth() : 0f;
		float maxHealth = hasClass ? player.getMaxHealth() : 0f;
		float healthRatio = maxHealth <= 0 ? 0f : MathHelper.clamp(health / maxHealth, 0f, 1f);
		this.statLabel(context, 26, Text.translatable("mk.gui.health"),
			Math.round(health) + "/" + Math.round(maxHealth), "vita");
		this.barSmall(context, this.left + 7, this.top + 35, healthRatio, this.realmFill(realm));

		// 能量：法师叫「魔力」、骑士叫「意志」
		int energy = hasClass ? ClientProfileCache.energy() : 0;
		int maxEnergy = hasClass ? ClientProfileCache.maxEnergy() : 0;
		Text energyLabel = switch (realm) {
			case MYTH -> Text.translatable("mk.gui.divine");
			default -> switch (type) {
				case MAGE -> Text.translatable("mk.gui.mana");
				case KNIGHT -> Text.translatable("mk.gui.will");
				default -> Text.translatable("mk.gui.energy");
			};
		};
		String energyRune = switch (realm) {
			case MYTH -> "numen";
			default -> type == ClassType.KNIGHT ? "vis" : "mana";
		};
		this.statLabel(context, 43, energyLabel, energy + "/" + maxEnergy, energyRune);
		this.barSmall(context, this.left + 7, this.top + 52,
			maxEnergy <= 0 ? 0f : MathHelper.clamp((float) energy / maxEnergy, 0f, 1f), this.energyFill(realm));

		// 灵感：走原版经验那套曲线，条是距离下一级的进度，等级数字像原版那样压在条上方居中
		int inspiration = hasClass ? ClientProfileCache.inspiration() : 0;
		this.statLabel(context, 60, Text.translatable("mk.gui.inspiration"), "", "spiritvs");
		this.xpBar(context, this.left + 7, this.top + 69,
			hasClass ? InspirationRules.progress(inspiration) : 0.0F);
		if (hasClass) {
			String level = Integer.toString(InspirationRules.levelFor(inspiration));
			int width = this.textRenderer.getWidth(level);
			int lx = this.left + 7 + (BAR_W - width) / 2;
			context.drawText(this.textRenderer, level, lx + 1, this.top + 61, 0xFF000000, false);
			context.drawText(this.textRenderer, level, lx, this.top + 60, 0xFF00E6F4, false);
		}

		// 经验（熟练度）：和生命/能量同一种条，满了数字转金表示可以进阶
		long exp = hasClass ? ClientProfileCache.exp() : 0L;
		long expCap = hasClass ? TierTable.expCap(ClientProfileCache.tier()) : 0L;
		this.statLabel(context, 77, Text.translatable("mk.gui.exp"),
			expCap > 0 ? exp + "/" + expCap : Long.toString(exp), "vsus");
		this.barSmall(context, this.left + 7, this.top + 86,
			expCap <= 0 ? 1.0F : MathHelper.clamp((float) exp / expCap, 0.0F, 1.0F), FILL_EXP);

		// 属性卡：只有标题与六项属性，装饰靠四角折角与边上的短纹，不做整圈闭合
		this.card(context, this.left + 5, this.top + 94, 166, 44, realmTint(realm));
		Text cardTitle = Text.translatable("mk.gui.attributes");
		context.drawText(this.textRenderer, cardTitle, this.left + 18, this.top + 98, TEXT, false);
		this.runes(context, "mores", this.left + 24 + this.textRenderer.getWidth(cardTitle), this.top + 98, 0xFF8B8B8B);

		// 六项属性：3 列 × 2 行；第二页留给以后要加的属性，现在是占位
		if (this.attrPage == 0) {
			this.attr(context, 10, 52, 110, Text.translatable("mk.gui.armor"),
				hasClass ? Integer.toString(player.getArmor()) : "-");
			this.attr(context, 62, 104, 110, Text.translatable("mk.gui.toughness"),
				hasClass ? oneDecimal((float) player.getAttributeValue(EntityAttributes.GENERIC_ARMOR_TOUGHNESS)) : "-");
			this.attr(context, 114, 158, 110, Text.translatable("mk.gui.resist_physical"), hasClass ? "0%" : "-");
			this.attr(context, 10, 52, 124, Text.translatable("mk.gui.resist_magic"), hasClass ? "0%" : "-");
			this.attr(context, 62, 104, 124, Text.translatable("mk.gui.attack"), hasClass ? "0" : "-");
			this.attr(context, 114, 158, 124, Text.translatable("mk.gui.speed"), hasClass ? "100%" : "-");
		} else {
			// 占位：这几个属性还没有数据源，值一律显示 "-"，接线时替换掉
			this.attr(context, 10, 52, 110, Text.translatable("mk.gui.crit"), "-");
			this.attr(context, 62, 104, 110, Text.translatable("mk.gui.pierce"), "-");
			this.attr(context, 114, 158, 110, Text.translatable("mk.gui.lifesteal"), "-");
			this.attr(context, 10, 52, 124, Text.translatable("mk.gui.cast_speed"), "-");
			this.attr(context, 62, 104, 124, Text.translatable("mk.gui.regen"), "-");
			this.attr(context, 114, 158, 124, Text.translatable("mk.gui.resist_all"), "-");
		}
	}

	/** 一行属性：标签在 {@code labelX}，数值右对齐到 {@code valueRight}。 */
	private void attr(DrawContext context, int labelX, int valueRight, int y, Text label, String value) {
		context.drawText(this.textRenderer, label, this.left + labelX, this.top + y, TEXT, false);
		context.drawText(this.textRenderer, value,
			this.left + valueRight - this.textRenderer.getWidth(value), this.top + y, TEXT, false);
	}

	private void renderAbility(DrawContext context, int mouseX, int mouseY) {
		this.hoveredAbility = -1;
		this.hoveredSpellSlot = -1;

		Text abilityTitle = abilityLabel();
		context.drawText(this.textRenderer, abilityTitle, this.left + 7, this.top + 8, TEXT, false);
		this.runes(context, abilityRune(), this.left + 13 + this.textRenderer.getWidth(abilityTitle),
			this.top + 8, 0xFFA0A0A0);

		List<String> learned = ClientProfileCache.learned();
		int pages = Math.max(1, (learned.size() + 26) / 27);
		this.abilityPage = Math.min(this.abilityPage, pages - 1);
		for (int i = 0; i < 27; i++) {
			int index = this.abilityPage * 27 + i;
			int sx = this.left + 7 + (i % 9) * SLOT_SIZE;
			int sy = this.top + 20 + (i / 9) * SLOT_SIZE;
			this.drawSlot(context, sx, sy, false);
			if (index < learned.size()) {
				this.drawAbilityIcon(context, sx, sy, Abilities.find(learned.get(index)));
			}
			if (this.hovered(mouseX, mouseY, sx, sy)) {
				this.innerOutline(context, sx, sy, 0xFFFFFFFF);
				if (index < learned.size()) {
					this.hoveredAbility = index;
				}
			}
		}
		if (pages > 1) {
			String pageText = (this.abilityPage + 1) + "/" + pages;
			context.drawText(this.textRenderer, pageText,
				this.left + 141 - this.textRenderer.getWidth(pageText), this.top + 80, TEXT_MUTED, false);
		}

		// 分隔线：一暗一亮
		context.fill(this.left + 5, this.top + 94, this.left + 170, this.top + 95, 0xFF373737);
		context.fill(this.left + 5, this.top + 95, this.left + 170, this.top + 96, 0xFFC6C6C6);

		Text slotTitle = slotLabel();
		context.drawText(this.textRenderer, slotTitle, this.left + 7, this.top + 101, TEXT, false);
		this.runes(context, slotRune(), this.left + 13 + this.textRenderer.getWidth(slotTitle), this.top + 101, 0xFF8B8B8B);

		int spellPages = Math.max(1, (ClientProfileCache.slotCount() + 8) / 9);
		this.spellPage = Math.min(this.spellPage, spellPages - 1);
		int usable = ClientProfileCache.slotCount();
		for (int i = 0; i < 9; i++) {
			int slot = this.spellPage * 9 + i;
			int sx = this.left + 7 + i * SLOT_SIZE;
			int sy = this.top + 113;
			boolean locked = slot >= usable;
			boolean selected = !locked && slot == ClientProfileCache.selectedSlot();
			this.drawSlot(context, sx, sy, locked, selected);
			if (!locked) {
				String id = ClientProfileCache.slotAbility(slot);
				if (!id.isEmpty()) {
					this.drawAbilityIcon(context, sx, sy, Abilities.find(id));
				}
				if (selected) {
					this.innerOutline(context, sx, sy, 0xFFFFFFFF);
				}
			}
			if (this.hovered(mouseX, mouseY, sx, sy)) {
				this.innerOutline(context, sx, sy, 0xFFFFFFFF);
				if (!locked) {
					this.hoveredSpellSlot = slot;
				}
			}
		}

		String pageText = (this.spellPage + 1) + "/" + spellPages;
		context.drawText(this.textRenderer, pageText,
			this.left + 141 - this.textRenderer.getWidth(pageText), this.top + 137, TEXT_MUTED, false);

		// 页脚符文，纯装饰
		this.runesCentered(context, "codex artivm", this.left + 88, this.top + 152, 0xFF707070);

		if (this.hoveredAbility >= 0 && this.hoveredAbility < learned.size()) {
			AbilityDefinition definition = Abilities.find(learned.get(this.hoveredAbility));
			if (definition != null) {
				context.drawTooltip(this.textRenderer, List.of(
					Text.translatable(definition.translationKey()),
					Text.translatable(definition.kind() == AbilityKind.MARTIAL ? "mk.gui.kind.martial" : "mk.gui.kind.spell")
						.copy().formatted(Formatting.GRAY),
					Text.translatable("mk.gui.ability_line", definition.minTier(), definition.cost().energy())
						.copy().formatted(Formatting.GRAY)
				), mouseX, mouseY);
			}
		}
		if (this.hoveredSpellSlot >= 0) {
			String id = ClientProfileCache.slotAbility(this.hoveredSpellSlot);
			AbilityDefinition definition = id.isEmpty() ? null : Abilities.find(id);
			Text tip = definition == null
				? Text.translatable("mk.gui.slot_empty")
				: Text.translatable(definition.translationKey());
			context.drawTooltip(this.textRenderer, tip, mouseX, mouseY);
		}
	}

	/** 画一个 18×18 槽位；{@code locked} 是禁用态，{@code selected} 是选中态。 */
	private void drawSlot(DrawContext context, int sx, int sy, boolean locked) {
		this.drawSlot(context, sx, sy, locked, false);
	}

	private void drawSlot(DrawContext context, int sx, int sy, boolean locked, boolean selected) {
		context.drawTexture(SLOT, sx, sy, 0, 0, SLOT_SIZE, SLOT_SIZE, SLOT_SIZE, SLOT_SIZE);
		if (locked) {
			context.fill(sx + 1, sy + 1, sx + 17, sy + 17, SLOT_DISABLED);
		} else if (selected) {
			context.fill(sx + 1, sy + 1, sx + 17, sy + 17, SLOT_SELECTED);
		}
	}

	/** 带标题条的凹槽卡片：外框、随境界着色的内框、四角装饰钉。 */
	private void card(DrawContext context, int x, int y, int w, int h, int tint) {
		this.inset(context, x, y, w, h);
		// 只描一圈细外框，内部不做整圈闭合，装饰靠折角与断开的短纹
		context.fill(x, y, x + w, y + 1, 0xFF373737);
		context.fill(x, y + h - 1, x + w, y + h, 0xFF373737);
		context.fill(x, y, x + 1, y + h, 0xFF373737);
		context.fill(x + w - 1, y, x + w, y + h, 0xFF373737);
		int arm = 8;
		corner(context, x + 2, y + 2, 1, 1, arm, tint);
		corner(context, x + w - 2, y + 2, -1, 1, arm, tint);
		corner(context, x + 2, y + h - 2, 1, -1, arm, tint);
		corner(context, x + w - 2, y + h - 2, -1, -1, arm, tint);
		int cx = x + w / 2;
		context.fill(cx - 10, y + 2, cx - 4, y + 3, tint);
		context.fill(cx + 4, y + 2, cx + 10, y + 3, tint);
		context.fill(cx - 10, y + h - 3, cx - 4, y + h - 2, tint);
		context.fill(cx + 4, y + h - 3, cx + 10, y + h - 2, tint);
		int cy = y + h / 2;
		context.fill(x + 2, cy - 8, x + 3, cy - 2, tint);
		context.fill(x + 2, cy + 2, x + 3, cy + 8, tint);
		context.fill(x + w - 3, cy - 8, x + w - 2, cy - 2, tint);
		context.fill(x + w - 3, cy + 2, x + w - 2, cy + 8, tint);
	}

	/** 画一个折角：横臂与竖臂各 {@code arm} 像素，{@code dx/dy} 决定朝向。 */
	private static void corner(DrawContext context, int x, int y, int dx, int dy, int arm, int tint) {
		int hx0 = Math.min(x, x + dx * arm);
		int hx1 = Math.max(x, x + dx * arm);
		int vy0 = Math.min(y, y + dy * arm);
		int vy1 = Math.max(y, y + dy * arm);
		context.fill(hx0, y, hx1, y + 1, tint);
		context.fill(x, vy0, x + 1, vy1, tint);
	}

	/** 卡片配色跟着境界走：凡尘灰、传说紫、神话金。 */
	private static int realmTint(Realm realm) {
		return switch (realm) {
			case MYTH -> 0xFFB58C23;
			case LEGEND -> 0xFF6A5AA8;
			default -> 0xFF8B8B8B;
		};
	}

	/** 槽位内腔 1px 白描边，不外扩、不发光。 */
	private void innerOutline(DrawContext context, int sx, int sy, int color) {
		context.fill(sx + 1, sy + 1, sx + 17, sy + 2, color);
		context.fill(sx + 1, sy + 16, sx + 17, sy + 17, color);
		context.fill(sx + 1, sy + 1, sx + 2, sy + 17, color);
		context.fill(sx + 16, sy + 1, sx + 17, sy + 17, color);
	}

	private void drawAbilityIcon(DrawContext context, int sx, int sy, AbilityDefinition definition) {
		int u = (definition != null && definition.kind() == AbilityKind.MARTIAL) ? 16 : 0;
		context.drawTexture(ABILITY_ICONS, sx + 1, sy + 1, u, 0.0F, 16, 16, 32, 16);
	}

	/** 用附魔台字体画一串符文，左对齐。 */
	private void runes(DrawContext context, String text, int x, int y, int color) {
		context.drawText(this.textRenderer, Text.literal(text).setStyle(RUNE_STYLE), x, y, color, false);
	}

	/** 同上，但 {@code centerX} 是整串的中点。 */
	private void runesCentered(DrawContext context, String text, int centerX, int y, int color) {
		Text rune = Text.literal(text).setStyle(RUNE_STYLE);
		context.drawText(this.textRenderer, rune,
			centerX - this.textRenderer.getWidth(rune) / 2, y, color, false);
	}

	private void inset(DrawContext context, int x, int y, int w, int h) {
		// 和原版槽位一样的层次：底 139、上/左 55、下/右 白
		context.fill(x, y, x + w, y + h, 0xFF8B8B8B);
		context.fill(x, y, x + w, y + 1, 0xFF373737);
		context.fill(x, y, x + 1, y + h, 0xFF373737);
		context.fill(x, y + h - 1, x + w, y + h, 0xFFFFFFFF);
		context.fill(x + w - 1, y, x + w, y + h, 0xFFFFFFFF);
	}

	/** 进度条：先画框贴图，再把填充贴图按比例裁一段贴上去（不做矩形绘制）。 */
	private void bar(DrawContext context, int x, int y, float ratio, Identifier fill) {
		bar(context, x, y, ratio, fill, 0xFFFFFFFF);
	}

	/** 同上，带一层整条染色（经验满时用暖白高亮，其余传白即原色）。 */
	private void bar(DrawContext context, int x, int y, float ratio, Identifier fill, int tint) {
		context.drawTexture(BAR_FRAME, x, y, 0.0F, 0.0F, BAR_W, BAR_H, BAR_W, BAR_H);
		int filled = Math.round((BAR_W - 4) * MathHelper.clamp(ratio, 0f, 1f));
		if (filled > 0) {
			context.setShaderColor(
				((tint >> 16) & 0xFF) / 255.0F, ((tint >> 8) & 0xFF) / 255.0F, (tint & 0xFF) / 255.0F, 1.0F);
			context.drawTexture(fill, x + 2, y + 2, 0.0F, 0.0F,
				filled, BAR_H - 4, BAR_W - 4, BAR_H - 4);
			context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		}
	}

	/** 窄版进度条（5px）：布局收紧时用，框与填充都是窄版贴图。 */
	private void barSmall(DrawContext context, int x, int y, float ratio, Identifier fill) {
		context.drawTexture(BAR_FRAME_SMALL, x, y, 0.0F, 0.0F, BAR_W, BAR_H_SMALL, BAR_W, BAR_H_SMALL);
		int filled = Math.round((BAR_W - 2) * MathHelper.clamp(ratio, 0f, 1f));
		if (filled > 0) {
			context.drawTexture(fill, x + 1, y + 1, 0.0F, 0.0F,
				filled, BAR_H_SMALL - 2, BAR_W - 4, BAR_H_SMALL - 2);
		}
	}

	/** 能力入口的称呼随职业走：法师叫「法术」，骑士叫「武艺」。 */
	private static Text abilityLabel() {
		return switch (ClientProfileCache.classType()) {
			case MAGE -> Text.translatable("mk.gui.spells");
			case KNIGHT -> Text.translatable("mk.gui.martial_arts");
			default -> Text.translatable("mk.gui.abilities");
		};
	}

	/** 槽位那一栏的称呼随职业走：法师是「法术位」，骑士是「反射位」。 */
	private static Text slotLabel() {
		return switch (ClientProfileCache.classType()) {
			case MAGE -> Text.translatable("mk.gui.slots_mage");
			case KNIGHT -> Text.translatable("mk.gui.slots_knight");
			default -> Text.translatable("mk.gui.slots");
		};
	}

	/** 灵感条：原版经验条的样式（贴图从 icons.png 烘出来），按比例裁左侧一段。 */
	private void xpBar(DrawContext context, int x, int y, float ratio) {
		context.drawTexture(BAR_XP_BG, x, y, 0.0F, 0.0F, BAR_W, XP_H, BAR_W, XP_H);
		int filled = Math.round(BAR_W * MathHelper.clamp(ratio, 0f, 1f));
		if (filled > 0) {
			context.drawTexture(BAR_XP_FILL, x, y, 0.0F, 0.0F, filled, XP_H, BAR_W, XP_H);
		}
	}

	/** 生命条颜色跟着境界走：凡尘红、传说紫、神话金。 */
	private Identifier realmFill(Realm realm) {
		return switch (realm) {
			case LEGEND -> FILL_HP_LEGEND;
			case MYTH -> FILL_HP_MYTH;
			default -> FILL_HP_MORTAL;
		};
	}

	/** 能量条颜色跟 HUD 液体一致：神话金，否则按职业——法师蓝、骑士橙。 */
	private Identifier energyFill(Realm realm) {
		if (realm == Realm.MYTH) {
			return FILL_ENERGY_MYTH;
		}
		return ClientProfileCache.classType() == ClassType.KNIGHT ? FILL_ENERGY_KNIGHT : FILL_ENERGY_MAGE;
	}

	/** 面板纹饰跟着职业/境界换色：神话金、法师蓝、骑士橙，无职业用素面板。 */
	private static Identifier panelTexture() {
		if (!ClientProfileCache.hasClass()) {
			return PANEL;
		}
		ClassType type = ClientProfileCache.classType();
		if (TierUtil.realmOf(type, ClientProfileCache.tier()) == Realm.MYTH) {
			return PANEL_MYSTIC;
		}
		return type == ClassType.KNIGHT ? PANEL_KNIGHT : PANEL_MAGE;
	}

	/** 一行数值：标签在左，标签后面跟一枚同义的拉丁符文，值右对齐到 168。 */
	private void statLabel(DrawContext context, int y, Text label, String value, String rune) {
		context.drawText(this.textRenderer, label, this.left + 7, this.top + y, TEXT, false);
		this.runes(context, rune, this.left + 13 + this.textRenderer.getWidth(label), this.top + y, 0xFFA8A8A8);
		if (!value.isEmpty()) {
			context.drawText(this.textRenderer, value,
				this.left + 168 - this.textRenderer.getWidth(value), this.top + y, TEXT_MUTED, false);
		}
	}

	/** 职业名后面的符文：法师 artifex、骑士 miles、无职业 nihil。 */
	private static String classRune(ClassType type) {
		return switch (type) {
			case MAGE -> "artifex";
			case KNIGHT -> "miles";
			default -> "nihil";
		};
	}

	/** 能力页标题后的符文：法师 ars、骑士 martialis。 */
	private static String abilityRune() {
		return ClientProfileCache.classType() == ClassType.KNIGHT ? "martialis" : "ars";
	}

	/** 槽位行标题后的符文：法师 loci（位），骑士 habitus（反射）。 */
	private static String slotRune() {
		return ClientProfileCache.classType() == ClassType.KNIGHT ? "habitus" : "loci";
	}

	private boolean hovered(int mouseX, int mouseY, int sx, int sy) {
		return mouseX >= sx && mouseX < sx + SLOT_SIZE && mouseY >= sy && mouseY < sy + SLOT_SIZE;
	}

	private static String oneDecimal(float value) {
		return String.format(Locale.ROOT, "%.1f", value);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}
		if (this.page == PAGE_ABILITY && button == 0) {
			for (int i = 0; i < 9; i++) {
				int slot = this.spellPage * 9 + i;
				int sx = this.left + 7 + i * SLOT_SIZE;
				int sy = this.top + 113;
				if (slot < ClientProfileCache.slotCount()
					&& mouseX >= sx && mouseX < sx + SLOT_SIZE && mouseY >= sy && mouseY < sy + SLOT_SIZE) {
					// 选中走服务端指令，客户端不自己改状态
					if (this.client != null && this.client.player != null) {
						this.client.player.networkHandler.sendChatCommand("tier select " + (slot + 1));
					}
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (this.client != null && this.client.options.inventoryKey.matchesKey(keyCode, scanCode)) {
			this.close();
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public void close() {
		if (this.client != null && this.client.player != null) {
			this.client.player.closeHandledScreen();
		}
		super.close();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
