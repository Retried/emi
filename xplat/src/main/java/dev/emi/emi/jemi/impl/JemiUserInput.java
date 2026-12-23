package dev.emi.emi.jemi.impl;

import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.runtime.IJeiKeyMapping;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;

public record JemiUserInput(InputUtil.Key key, int modifiers, boolean simulate) implements IJeiUserInput {

	@Override
	public InputUtil.Key getKey() {
		return key;
	}

	@Override
	public int getModifiers() {
		return modifiers;
	}

	@Override
	public boolean isSimulate() {
		return simulate;
	}

	@Override
	public boolean is(KeyBinding keyMapping) {
		return switch (key.getCategory()) {
			case MOUSE -> keyMapping.matchesMouse(key.getCode());
			case KEYSYM -> keyMapping.matchesKey(key.getCode(), InputUtil.UNKNOWN_KEY.getCode());
			case SCANCODE -> keyMapping.matchesKey(InputUtil.UNKNOWN_KEY.getCode(), key.getCode());
		};
	}

	@Override
	public boolean is(IJeiKeyMapping keyMapping) {
		return keyMapping.isActiveAndMatches(key);
	}
}
