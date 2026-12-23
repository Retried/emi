package dev.emi.emi.jemi.runtime;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.config.SidebarType;
import dev.emi.emi.jemi.JemiUtil;
import dev.emi.emi.runtime.EmiFavorite;
import dev.emi.emi.runtime.EmiFavorites;
import dev.emi.emi.runtime.EmiPersistentData;
import dev.emi.emi.screen.EmiScreenManager;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IBookmarkManager;

public class JemiBookmarkManager implements IBookmarkManager {

	@Override
	public boolean contains(ITypedIngredient<?> ingredient) {
		return contains(JemiUtil.getStack(ingredient));
	}

	@Override
	public boolean add(ITypedIngredient<?> ingredient) {
		EmiStack stack = JemiUtil.getStack(ingredient);
		if (stack.isEmpty() || contains(stack)) {
			return false;
		}
		EmiFavorites.addFavorite(stack);
		EmiScreenManager.repopulatePanels(SidebarType.FAVORITES);
		return contains(stack);
	}

	@Override
	public boolean remove(ITypedIngredient<?> ingredient) {
		EmiStack stack = JemiUtil.getStack(ingredient);
		if (stack.isEmpty() || !EmiFavorites.removeFavorite(stack)) {
			return false;
		}
		EmiPersistentData.save();
		EmiScreenManager.repopulatePanels(SidebarType.FAVORITES);
		return true;
	}

	private static boolean contains(EmiStack stack) {
		for (EmiFavorite favorite : EmiFavorites.favorites) {
			if (favorite.getRecipe() == null && favorite.strictEquals(stack)) {
				return true;
			}
		}
		return false;
	}
}
