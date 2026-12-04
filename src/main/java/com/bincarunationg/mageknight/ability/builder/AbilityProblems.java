package com.bincarunationg.mageknight.ability.builder;

import com.bincarunationg.mageknight.ability.AbilityDefinition;
import com.bincarunationg.mageknight.ability.NativeProgram;

import com.bincarunationg.mageknight.ability.cast.Activation;
import com.bincarunationg.mageknight.ability.cast.CastChannel;
import com.bincarunationg.mageknight.ability.cast.Trigger;

import java.util.ArrayList;
import java.util.List;

/** 定义层自检：管线字段之间是否自洽。返回空表示没问题。 */
public final class AbilityProblems {
	private AbilityProblems() {
	}

	public static List<String> of(AbilityDefinition definition) {
		List<String> issues = new ArrayList<>();
		if (definition.activation() == Activation.TRIGGERED && definition.trigger() == Trigger.NONE) {
			issues.add("activation=TRIGGERED 但没有指定 trigger");
		}
		if (definition.activation() == Activation.CAST && definition.channels().isEmpty()) {
			issues.add("activation=CAST 但没有指定任何施法渠道");
		}
		if (definition.activation() == Activation.RITUAL && !definition.channels().contains(CastChannel.RITUAL)) {
			issues.add("activation=RITUAL 但渠道里没有 RITUAL");
		}
		if (definition.activation() == Activation.PASSIVE && definition.cast().castTimeTicks() > 0) {
			issues.add("常驻被动不应该有读条时间");
		}
		if (definition.program() instanceof NativeProgram nativeProgram && nativeProgram.implId() == null) {
			issues.add("NativeProgram 没有实现 id");
		}
		if (definition.timing().hasCharges() && definition.timing().cooldownTicks() > 0) {
			issues.add("充能型同时写了整术冷却；确认是否两套都要");
		}
		return issues;
	}
}
