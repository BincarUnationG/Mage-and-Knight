package com.bincarunationg.mageknight.ability.builder;

import com.bincarunationg.mageknight.ability.AbilityDefinition;
import com.bincarunationg.mageknight.ability.AbilityKind;
import com.bincarunationg.mageknight.ability.AbilityProgram;

import com.bincarunationg.mageknight.ability.cast.AbilityCost;
import com.bincarunationg.mageknight.ability.cast.AbilityTiming;
import com.bincarunationg.mageknight.ability.cast.Activation;
import com.bincarunationg.mageknight.ability.cast.CastChannel;
import com.bincarunationg.mageknight.ability.cast.Trigger;

import java.util.List;

import net.minecraft.util.Identifier;

/** 形态化构造器：按形态预设字段，build() 时严格自检。 */
public final class AbilityShapes {
	private AbilityShapes() {
	}

	/** 形态化构造器父类：build() 时严格自检。 */
	public abstract static class ShapeBuilder extends AbilityBuilder {
		ShapeBuilder(Identifier id, AbilityKind kind, AbilityProgram program) {
			super(id, kind, program);
		}

		/** 协变覆盖，链式调用仍落到严格 build()。 */
		@Override
		public ShapeBuilder channels(CastChannel... values) {
			super.channels(values);
			return this;
		}

		@Override
		public AbilityDefinition build() {
			AbilityDefinition definition = super.build();
			List<String> issues = AbilityProblems.of(definition);
			if (!issues.isEmpty()) {
				throw new IllegalStateException("ability " + definition.id() + ": " + String.join("; ", issues));
			}
			return definition;
		}
	}

	/** 引导型：按住持续生效，按间隔扣能量。 */
	public static final class ChanneledBuilder extends ShapeBuilder {
		ChanneledBuilder(Identifier id, AbilityKind kind, AbilityProgram program, int drainEnergy, int intervalTicks) {
			super(id, kind, program);
			activation(Activation.CHANNEL);
			cost(AbilityCost.FREE.withDrain(drainEnergy, intervalTicks));
		}
	}

	/** 充能型：按发数消耗，逐发恢复；冷却可按需另加。 */
	public static final class ChargeBuilder extends ShapeBuilder {
		ChargeBuilder(Identifier id, AbilityKind kind, AbilityProgram program, int charges, int rechargeTicks) {
			super(id, kind, program);
			timing(AbilityTiming.charged(charges, rechargeTicks));
		}
	}

	/** 常驻被动：没有施法动作。 */
	public static final class PassiveBuilder extends ShapeBuilder {
		PassiveBuilder(Identifier id, AbilityKind kind, AbilityProgram program) {
			super(id, kind, program);
			activation(Activation.PASSIVE);
		}
	}

	/** 事件触发：必须指定事件源。 */
	public static final class TriggeredBuilder extends ShapeBuilder {
		TriggeredBuilder(Identifier id, AbilityKind kind, AbilityProgram program, Trigger source) {
			super(id, kind, program);
			activation(Activation.TRIGGERED);
			trigger(source);
		}
	}

	/** 光环：激活期间对半径内持续生效。 */
	public static final class AuraBuilder extends ShapeBuilder {
		AuraBuilder(Identifier id, AbilityKind kind, AbilityProgram program, double radius) {
			super(id, kind, program);
			activation(Activation.AURA);
			param("radius", radius);
		}
	}

	/** 仪式：由方块或界面布置并结算。 */
	public static final class RitualBuilder extends ShapeBuilder {
		RitualBuilder(Identifier id, AbilityKind kind, AbilityProgram program) {
			super(id, kind, program);
			activation(Activation.RITUAL);
			channels(CastChannel.RITUAL);
		}
	}

	public static ChanneledBuilder channeled(Identifier id, AbilityKind kind, AbilityProgram program,
			int drainEnergy, int intervalTicks) {
		return new ChanneledBuilder(id, kind, program, drainEnergy, intervalTicks);
	}

	public static ChargeBuilder charged(Identifier id, AbilityKind kind, AbilityProgram program,
			int charges, int rechargeTicks) {
		return new ChargeBuilder(id, kind, program, charges, rechargeTicks);
	}

	public static PassiveBuilder passive(Identifier id, AbilityKind kind, AbilityProgram program) {
		return new PassiveBuilder(id, kind, program);
	}

	public static TriggeredBuilder triggered(Identifier id, AbilityKind kind, AbilityProgram program, Trigger source) {
		return new TriggeredBuilder(id, kind, program, source);
	}

	public static AuraBuilder aura(Identifier id, AbilityKind kind, AbilityProgram program, double radius) {
		return new AuraBuilder(id, kind, program, radius);
	}

	public static RitualBuilder ritual(Identifier id, AbilityKind kind, AbilityProgram program) {
		return new RitualBuilder(id, kind, program);
	}
}
