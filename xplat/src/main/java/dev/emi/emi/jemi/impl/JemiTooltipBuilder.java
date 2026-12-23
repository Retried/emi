package dev.emi.emi.jemi.impl;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;

import dev.emi.emi.EmiPort;
import dev.emi.emi.runtime.EmiLog;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IJeiKeyMapping;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.item.TooltipData;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Language;

public class JemiTooltipBuilder implements ITooltipBuilder {
	private final List<Either<StringVisitable, TooltipData>> lines = Lists.newArrayList();

	/**
	 * @return The contents of the tooltip, in a form EMI can render
	 */
	public List<TooltipComponent> build() {
		List<TooltipComponent> list = Lists.newArrayList();
		for (Either<StringVisitable, TooltipData> line : lines) {
			try {
				list.add(line.map(
					text -> TooltipComponent.of(text instanceof Text t ? t.asOrderedText() : Language.getInstance().reorder(text)),
					data -> data instanceof TooltipComponent component ? component : TooltipComponent.of(data)
				));
			} catch (Exception e) {
				EmiLog.error("Error converting JEI tooltip", e);
			}
		}
		return list;
	}

	@Override
	public void add(Text text) {
		add((StringVisitable) text);
	}

	@Override
	public void add(StringVisitable text) {
		if (text != null) {
			lines.add(Either.left(text));
		}
	}

	@Override
	public void addAll(Collection<? extends Text> texts) {
		for (Text text : texts) {
			add(text);
		}
	}

	@Override
	public void add(TooltipData data) {
		if (data != null) {
			lines.add(Either.right(data));
		}
	}

	@Override
	public void addKeyUsageComponent(String translationKey, IJeiKeyMapping keyMapping) {
		Text key = keyMapping.getTranslatedKeyMessage().copy().formatted(Formatting.BOLD);
		add(EmiPort.translatable(translationKey, key).copy().formatted(Formatting.ITALIC, Formatting.GRAY));
	}

	@Override
	public void setIngredient(ITypedIngredient<?> typedIngredient) {
		// EMI renders tooltips from components alone, the ingredient isn't needed
	}

	@Override
	public void clearIngredient() {
	}

	@Override
	public void clear() {
		lines.clear();
	}

	@Override
	public List<Either<StringVisitable, TooltipData>> getLines() {
		return lines;
	}

	@Override
	public List<Text> getLegacyComponents() {
		List<Text> list = Lists.newArrayList();
		for (Either<StringVisitable, TooltipData> line : lines) {
			if (line.left().orElse(null) instanceof Text text) {
				list.add(text);
			}
		}
		return list;
	}

	@Override
	@SuppressWarnings("removal")
	public List<Text> toLegacyToComponents() {
		return getLegacyComponents();
	}

	@Override
	@SuppressWarnings("removal")
	public void removeAll(List<Text> texts) {
		for (Text text : texts) {
			for (int i = 0; i < lines.size(); i++) {
				if (Objects.equals(lines.get(i).left().orElse(null), text)) {
					lines.remove(i);
					break;
				}
			}
		}
	}
}
