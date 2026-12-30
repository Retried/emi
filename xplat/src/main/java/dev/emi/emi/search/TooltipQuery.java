package dev.emi.emi.search;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.google.common.collect.Sets;

import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.text.Text;

public class TooltipQuery extends Query {
	private final Set<EmiStack> valid = Sets.newIdentityHashSet();
	private final String name;

	public TooltipQuery(String name) {
		EmiSearch.tooltips.findAll(name.toLowerCase()).forEach(s -> valid.add(s.stack));
		this.name = name.toLowerCase();
	}

	@Override
	public boolean matches(EmiStack stack) {
		return valid.contains(stack);
	}

	@Override
	public boolean matchesUnbaked(EmiStack stack) {
		for (Text text : getText(stack)) {
			if (text.getString().toLowerCase().contains(name)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Tooltips come from other mods and can throw, especially before everything has loaded.
	 * One broken tooltip should not stop the whole search, {@link EmiSearch#bake()} reports the ones that stay broken.
	 */
	public static List<Text> getText(EmiStack stack) {
		try {
			List<Text> lines = stack.getTooltipText();
			if (lines == null) {
				return List.of();
			}
			return lines.stream().skip(1).filter(Objects::nonNull).toList();
		} catch (Exception e) {
			return List.of();
		}
	}
}
