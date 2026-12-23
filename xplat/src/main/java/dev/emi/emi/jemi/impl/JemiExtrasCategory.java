package dev.emi.emi.jemi.impl;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.google.common.collect.Lists;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Wraps a category such that a JEI layout of it only draws what the category adds in
 * {@link IRecipeCategory#createRecipeExtras}. EMI draws the rest of the recipe on its own.
 */
public class JemiExtrasCategory<T> implements IRecipeCategory<T> {
	private final IRecipeCategory<T> category;
	/** Widgets created by the category, populated when JEI creates the extras */
	public final List<IRecipeWidget> widgets = Lists.newArrayList();
	/** Set once the layout no longer owns its slots, as categories expect to be passed all of them */
	public boolean slotsTaken = false;

	public JemiExtrasCategory(IRecipeCategory<T> category) {
		this.category = category;
	}

	@Override
	public RecipeType<T> getRecipeType() {
		return category.getRecipeType();
	}

	@Override
	public Text getTitle() {
		return category.getTitle();
	}

	@Override
	public int getWidth() {
		return category.getWidth();
	}

	@Override
	public int getHeight() {
		return category.getHeight();
	}

	@Override
	public @Nullable IDrawable getIcon() {
		return category.getIcon();
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, T recipe, IFocusGroup focuses) {
		category.setRecipe(builder, recipe, focuses);
	}

	@Override
	public void createRecipeExtras(IRecipeExtrasBuilder builder, T recipe, IFocusGroup focuses) {
		category.createRecipeExtras(new JemiExtrasBuilder(builder, widgets), recipe, focuses);
	}

	@Override
	public void onDisplayedIngredientsUpdate(T recipe, List<IRecipeSlotDrawable> recipeSlots, IFocusGroup focuses) {
		if (!slotsTaken) {
			category.onDisplayedIngredientsUpdate(recipe, recipeSlots, focuses);
		}
	}

	@Override
	@SuppressWarnings("removal")
	public boolean handleInput(T recipe, double mouseX, double mouseY, InputUtil.Key input) {
		return category.handleInput(recipe, mouseX, mouseY, input);
	}

	@Override
	public boolean needsRecipeBorder() {
		return false;
	}

	@Override
	public boolean isHandled(T recipe) {
		return category.isHandled(recipe);
	}

	@Override
	public @Nullable Identifier getRegistryName(T recipe) {
		return category.getRegistryName(recipe);
	}

	@Override
	public List<Identifier> getSourceRecipeIds(T recipe) {
		return category.getSourceRecipeIds(recipe);
	}
}
