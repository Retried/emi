package dev.emi.emi.jemi;

import java.util.List;
import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.jemi.impl.JemiRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.transfer.IRecipeTransferContext;
import mezz.jei.api.recipe.transfer.IRecipeTransferListener;
import mezz.jei.api.recipe.transfer.RecipeTransferResult;
import mezz.jei.common.transfer.RecipeTransferContext;
import mezz.jei.common.transfer.RecipeTransferLifecycleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.screen.ScreenHandler;

/**
 * Mods can listen to JEI transferring recipes, for example Polymorph uses it to select the transferred recipe.
 * JEI only informs listeners of transfers from its own screens, so EMI has to do so for its own.
 */
public class JemiTransfer {

	public static <T extends ScreenHandler, R> IRecipeTransferContext<R, T> createContext(RecipeType<R> type, R recipe,
			JemiRecipeSlotsView view, EmiCraftContext<T> context) {
		RecipeTransferLifecycleManager lifecycle = getLifecycle();
		return new RecipeTransferContext<R, T>(lifecycle.getNextTransferId(), recipe, type, context.getScreen(), view,
			MinecraftClient.getInstance().player, context.getAmount() > 1, lifecycle);
	}

	public static void beforeTransfer(IRecipeTransferContext<?, ?> context) {
		getLifecycle().beforeRecipeTransfer(context);
	}

	/**
	 * Informs listeners of a fill performed by one of EMI's handlers.
	 * @return A callback for whether the fill was successful, or null if there is nothing to inform.
	 */
	public static <R> @Nullable Consumer<Boolean> beginFill(IRecipeCategory<R> category, EmiRecipe recipe, EmiCraftContext<?> context) {
		if (getListeners().isEmpty()) {
			return null;
		}
		RecipeType<R> type = category.getRecipeType();
		R raw = JemiRecipeHandler.getRawRecipe(recipe, type);
		if (raw == null) {
			return null;
		}
		JemiRecipeSlotsView view = JemiRecipeHandler.createSlotsView(recipe, raw, type, List.of());
		IRecipeTransferContext<R, ?> transfer = createContext(type, raw, view, context);
		beforeTransfer(transfer);
		return success -> transfer.completeRecipeTransfer(success ? RecipeTransferResult.SUCCESS : RecipeTransferResult.REJECTED);
	}

	private static List<IRecipeTransferListener> getListeners() {
		return JemiPlugin.runtime.getRecipeTransferManager().getRecipeTransferListeners();
	}

	private static RecipeTransferLifecycleManager getLifecycle() {
		return new RecipeTransferLifecycleManager(getListeners());
	}
}
