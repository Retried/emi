package dev.emi.emi.jemi;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import dev.emi.emi.EmiPort;
import dev.emi.emi.EmiUtil;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.stack.EmiStackInteraction;
import dev.emi.emi.api.widget.Bounds;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.api.widget.WidgetHolder;
import dev.emi.emi.input.EmiInput;
import dev.emi.emi.jemi.impl.JemiExtrasCategory;
import dev.emi.emi.jemi.impl.JemiIngredientAcceptor;
import dev.emi.emi.jemi.impl.JemiRecipeLayoutBuilder;
import dev.emi.emi.jemi.impl.JemiRecipeSlot;
import dev.emi.emi.jemi.impl.JemiRecipeSlotBuilder;
import dev.emi.emi.jemi.impl.JemiRecipeSlotsView;
import dev.emi.emi.jemi.impl.JemiTooltipBuilder;
import dev.emi.emi.jemi.impl.JemiUserInput;
import dev.emi.emi.jemi.widget.JemiSlotWidget;
import dev.emi.emi.jemi.widget.JemiTankWidget;
import dev.emi.emi.runtime.EmiDrawContext;
import dev.emi.emi.runtime.EmiLog;
import dev.emi.emi.runtime.ProxyRecipeManager;
import dev.emi.emi.screen.EmiScreenManager;
import dev.emi.emi.screen.RecipeScreen;
import dev.emi.emi.screen.WidgetGroup;
import dev.emi.emi.widget.ScrollableWidget;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotView;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.RecipeSlotUnderMouse;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.gui.widgets.ISlottedRecipeWidget;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.library.focus.FocusGroup;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.tooltip.TooltipComponent;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.Rect2i;
import net.minecraft.recipe.Recipe;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

public class JemiRecipe<T> implements EmiRecipe {
	public List<EmiIngredient> inputs = Lists.newArrayList();
	public List<EmiIngredient> catalysts = Lists.newArrayList();
	public List<EmiStack> outputs = Lists.newArrayList();
	public EmiRecipeCategory recipeCategory;
	public Identifier originalId, id;
	public IRecipeCategory<T> category;
	public T recipe;
	public boolean allowTree = true;

	public JemiRecipe(EmiRecipeCategory recipeCategory, IRecipeCategory<T> category, T recipe) {
		this.recipeCategory = recipeCategory;
		this.category = category;
		this.recipe = recipe;
		this.originalId = category.getRegistryName(recipe);
		if (this.originalId != null) {
			this.id = EmiPort.id("jei", "/" + EmiUtil.subId(this.originalId));
		}
		JemiRecipeLayoutBuilder builder = new JemiRecipeLayoutBuilder();
		category.setRecipe(builder, recipe, JemiPlugin.runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup());
		for (JemiRecipeSlotBuilder jrsb : builder.slots) {
			jrsb.acceptor.coerceStacks(jrsb.tooltipCallbacks, jrsb.renderers);
		}
		for (JemiIngredientAcceptor acceptor : builder.ingredients) {
			EmiIngredient stack = acceptor.build();
			if (acceptor.role == RecipeIngredientRole.INPUT) {
				inputs.add(stack);
			} else if (acceptor.role == RecipeIngredientRole.CATALYST) {
				catalysts.add(stack);
			} else if (acceptor.role == RecipeIngredientRole.OUTPUT) {
				if (stack.getEmiStacks().size() > 1) {
					allowTree = false;
				}
				outputs.addAll(stack.getEmiStacks());
			}
		}
	}

	@Override
	public EmiRecipeCategory getCategory() {
		return recipeCategory;
	}

	@Override
	public @Nullable Recipe<?> getBackingRecipe() {
		return ProxyRecipeManager.getRecipe(originalId);
	}

	@Override
	public @Nullable Identifier getId() {
		return id;
	}

	@Override
	public List<EmiIngredient> getInputs() {
		return inputs;
	}

	@Override
	public List<EmiIngredient> getCatalysts() {
		return catalysts;
	}

	@Override
	public List<EmiStack> getOutputs() {
		return outputs;
	}

	@Override
	public int getDisplayWidth() {
		return category.getWidth();
	}

	@Override
	public int getDisplayHeight() {
		return category.getHeight();
	}

	@Override
	public boolean supportsRecipeTree() {
		return allowTree && EmiRecipe.super.supportsRecipeTree();
	}

	@Override
	@SuppressWarnings("unchecked")
	public void addWidgets(WidgetHolder widgets) {
		JemiExtrasCategory<T> extras = new JemiExtrasCategory<>(category);
		Optional<IRecipeLayoutDrawable<T>> opt = JemiPlugin.runtime.getRecipeManager().createRecipeLayoutDrawable(extras, recipe, FocusGroup.EMPTY);
		JemiRecipeLayoutBuilder builder = new JemiRecipeLayoutBuilder();
		category.setRecipe(builder, recipe, JemiPlugin.runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup());
		for (JemiRecipeSlotBuilder jrsb : builder.slots) {
			jrsb.acceptor.coerceStacks(jrsb.tooltipCallbacks, jrsb.renderers);
		}
		// Categories depending on JEI's internals can fail to create a layout, their slots can still be displayed
		IRecipeLayoutDrawable<T> layout = opt.orElse(null);
		List<JemiRecipeSlot> slots = (layout == null ? builder.slots : takeSlots(layout, extras, builder.slots))
			.stream().map(JemiRecipeSlot::new).toList();
		IRecipeSlotsView slotsView = layout == null ? new JemiRecipeSlotsView(slots) : layout.getRecipeSlotsView();
		widgets.add(new JemiWidget(0, 0, getDisplayWidth(), getDisplayHeight(), layout, slotsView, extras.widgets));
		for (JemiRecipeSlot slot : slots) {
			if (slot.tankInfo != null && !slot.getIngredients(JemiUtil.getFluidType()).toList().isEmpty()) {
				widgets.add(new JemiTankWidget(slot, this));
			} else {
				widgets.add(new JemiSlotWidget(slot, this));
			}
		}
	}

	/**
	 * Has JEI create the extras of the recipe, then stops JEI from drawing the slots EMI is able to draw.
	 * @return The slots EMI should draw. Others are part of a widget, like a scrolling grid, that JEI has to draw.
	 */
	private List<JemiRecipeSlotBuilder> takeSlots(IRecipeLayoutDrawable<T> layout, JemiExtrasCategory<T> extras, List<JemiRecipeSlotBuilder> slots) {
		if (!(layout instanceof IRecipeExtrasBuilder layoutExtras)) {
			return slots;
		}
		List<IRecipeSlotView> views = layout.getRecipeSlotsView().getSlotViews();
		List<Rect2i> originalAreas = views.stream().map(v -> v instanceof IRecipeSlotDrawable d ? d.getAreaIncludingBackground() : null).toList();
		// Querying slots creates the extras, which can move slots or claim them for a widget
		List<IRecipeSlotDrawable> unclaimed = List.copyOf(layoutExtras.getRecipeSlots().getSlots());
		layoutExtras.addSlottedWidget(EmptySlottedWidget.INSTANCE, unclaimed);
		extras.slotsTaken = true;
		if (views.size() != slots.size()) {
			return slots;
		}
		Set<IRecipeSlotView> unclaimedSet = Sets.newIdentityHashSet();
		unclaimedSet.addAll(unclaimed);
		List<JemiRecipeSlotBuilder> taken = Lists.newArrayList();
		for (int i = 0; i < views.size(); i++) {
			if (!unclaimedSet.contains(views.get(i))) {
				continue;
			}
			JemiRecipeSlotBuilder slot = slots.get(i);
			Rect2i original = originalAreas.get(i);
			if (original != null && views.get(i) instanceof IRecipeSlotDrawable drawable) {
				Rect2i area = drawable.getAreaIncludingBackground();
				slot.setPosition(slot.x + area.getX() - original.getX(), slot.y + area.getY() - original.getY());
			}
			taken.add(slot);
		}
		return taken;
	}

	private static class EmptySlottedWidget implements ISlottedRecipeWidget {
		private static final EmptySlottedWidget INSTANCE = new EmptySlottedWidget();

		@Override
		public Rect2i getArea() {
			return new Rect2i(0, 0, 0, 0);
		}

		@Override
		public Optional<RecipeSlotUnderMouse> getSlotUnderMouse(double mouseX, double mouseY) {
			return Optional.empty();
		}
	}

	public class JemiWidget extends Widget implements ScrollableWidget {
		private static final long TICK_MILLIS = 50;
		private static final int MAX_TICKS = 20;

		private final @Nullable IRecipeLayoutDrawable<T> recipeLayoutDrawable;
		private final IRecipeSlotsView slotsView;
		private final List<IRecipeWidget> jeiWidgets;
		private final Bounds bounds;
		private final int x, y;
		private long lastTick = Util.getMeasuringTimeMs();

		public JemiWidget(int x, int y, int w, int h, @Nullable IRecipeLayoutDrawable<T> recipeLayoutDrawable,
				IRecipeSlotsView slotsView, List<IRecipeWidget> jeiWidgets) {
			this.recipeLayoutDrawable = recipeLayoutDrawable;
			this.slotsView = slotsView;
			this.jeiWidgets = jeiWidgets;
			this.bounds = new Bounds(x, y, w, h);
			this.x = x;
			this.y = y;
		}

		@Override
		public Bounds getBounds() {
			return bounds;
		}

		private void tick() {
			long ticks = (Util.getMeasuringTimeMs() - lastTick) / TICK_MILLIS;
			lastTick += ticks * TICK_MILLIS;
			for (int i = 0; i < Math.min(ticks, MAX_TICKS); i++) {
				recipeLayoutDrawable.tick();
			}
		}

		@Override
		@SuppressWarnings("removal")
		public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
			if (recipeLayoutDrawable != null) {
				tick();
			}
			EmiDrawContext context = EmiDrawContext.wrap(matrices);
			context.push();
			context.translate(x, y);
			IDrawable background = category.getBackground();
			if (background != null) {
				background.draw(context.raw());
			}
			category.draw(recipe, slotsView, context.raw(), mouseX, mouseY);
			context.resetColor();
			if (recipeLayoutDrawable != null) {
				recipeLayoutDrawable.drawRecipe(context.raw(), mouseX, mouseY);
				context.resetColor();
			}
			context.pop();
		}

		/**
		 * @return The stack hovered in one of JEI's widgets. Regular slots have their own EMI widgets.
		 */
		private EmiStack getHoveredStack(int mouseX, int mouseY) {
			if (recipeLayoutDrawable == null) {
				return EmiStack.EMPTY;
			}
			return recipeLayoutDrawable.getSlotUnderMouse(mouseX, mouseY)
				.flatMap(s -> s.slot().getDisplayedIngredient())
				.map(JemiUtil::getStack)
				.orElse(EmiStack.EMPTY);
		}

		@Override
		public List<TooltipComponent> getTooltip(int mouseX, int mouseY) {
			EmiStack stack = getHoveredStack(mouseX, mouseY);
			if (!stack.isEmpty()) {
				return stack.getTooltip();
			}
			JemiTooltipBuilder builder = new JemiTooltipBuilder();
			category.getTooltip(builder, recipe, slotsView, mouseX, mouseY);
			for (IRecipeWidget widget : jeiWidgets) {
				Rect2i area = widget.getArea();
				if (area.contains(mouseX, mouseY)) {
					widget.getTooltip(builder, mouseX - area.getX(), mouseY - area.getY());
				}
			}
			return builder.build();
		}

		@Override
		public boolean mouseClicked(int mouseX, int mouseY, int button) {
			if (EmiScreenManager.stackInteraction(new EmiStackInteraction(getHoveredStack(mouseX, mouseY), null, true), bind -> bind.matchesMouse(button))) {
				return true;
			}
			InputUtil.Key key = InputUtil.Type.MOUSE.createFromCode(button);
			int modifiers = (EmiInput.isShiftDown() ? GLFW.GLFW_MOD_SHIFT : 0)
				| (EmiInput.isControlDown() ? GLFW.GLFW_MOD_CONTROL : 0)
				| (EmiInput.isAltDown() ? GLFW.GLFW_MOD_ALT : 0);
			if (recipeLayoutDrawable == null) {
				return category.handleInput(recipe, mouseX, mouseY, key);
			}
			// JEI simulates input when the mouse is pressed, and executes it once it's released
			IJeiInputHandler handler = recipeLayoutDrawable.getInputHandler();
			handler.handleInput(mouseX, mouseY, new JemiUserInput(key, modifiers, true));
			return handler.handleInput(mouseX, mouseY, new JemiUserInput(key, modifiers, false));
		}

		@Override
		public boolean mouseScrolled(int mouseX, int mouseY, double amount) {
			return recipeLayoutDrawable != null && recipeLayoutDrawable.getInputHandler().handleMouseScrolled(mouseX, mouseY, amount);
		}

		@Override
		public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
			int mouseX = EmiScreenManager.lastMouseX, mouseY = EmiScreenManager.lastMouseY;
			if (MinecraftClient.getInstance().currentScreen instanceof RecipeScreen screen) {
				WidgetGroup group = screen.getGroup(this);
				if (group != null) {
					mouseX -= group.x();
					mouseY -= group.y();
				}
			}
			if (EmiScreenManager.stackInteraction(new EmiStackInteraction(getHoveredStack(mouseX, mouseY), null, true), bind -> bind.matchesKey(keyCode, scanCode))) {
				return true;
			}
			InputUtil.Key key = InputUtil.fromKeyCode(keyCode, scanCode);
			if (recipeLayoutDrawable == null) {
				return category.handleInput(recipe, mouseX, mouseY, key);
			}
			return recipeLayoutDrawable.getInputHandler().handleInput(mouseX, mouseY, new JemiUserInput(key, modifiers, false));
		}
	}
}
