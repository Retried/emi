package dev.emi.emi.jemi.impl;

import java.util.List;
import java.util.function.Consumer;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawablesView;
import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.placement.IPlaceable;
import mezz.jei.api.gui.widgets.IButtonWidget;
import mezz.jei.api.gui.widgets.ICycleButtonWidget;
import mezz.jei.api.gui.widgets.IDrawableWidget;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.gui.widgets.IScrollBoxWidget;
import mezz.jei.api.gui.widgets.IScrollGridWidget;
import mezz.jei.api.gui.widgets.ISlottedRecipeWidget;
import mezz.jei.api.gui.widgets.ITextWidget;
import net.minecraft.text.StringVisitable;

/**
 * Forwards everything to JEI's own builder, while keeping track of the created widgets.
 * JEI only exposes the tooltips of widgets by drawing them, EMI needs to query them.
 */
@SuppressWarnings("removal")
public class JemiExtrasBuilder implements IRecipeExtrasBuilder {
	private final IRecipeExtrasBuilder delegate;
	private final List<IRecipeWidget> widgets;

	public JemiExtrasBuilder(IRecipeExtrasBuilder delegate, List<IRecipeWidget> widgets) {
		this.delegate = delegate;
		this.widgets = widgets;
	}

	private <W> W track(W created) {
		if (created instanceof IRecipeWidget widget) {
			widgets.add(widget);
		}
		return created;
	}

	@Override
	public IRecipeSlotDrawablesView getRecipeSlots() {
		return delegate.getRecipeSlots();
	}

	@Override
	public void addDrawable(IDrawable drawable, int xPos, int yPos) {
		delegate.addDrawable(drawable, xPos, yPos);
	}

	@Override
	public IPlaceable<?> addDrawable(IDrawable drawable) {
		return delegate.addDrawable(drawable);
	}

	@Override
	public IDrawableWidget addDrawableWidget(IDrawable drawable) {
		return track(delegate.addDrawableWidget(drawable));
	}

	@Override
	public IDrawableWidget addTooltipArea(int xPos, int yPos, int width, int height) {
		return track(delegate.addTooltipArea(xPos, yPos, width, height));
	}

	@Override
	public IButtonWidget<?> addButton(int width, int height, Runnable onPress) {
		return track(delegate.addButton(width, height, onPress));
	}

	@Override
	public <T> ICycleButtonWidget<T> addCycleButton(List<T> values, T initialValue, int width, int height, Consumer<T> onValueChanged) {
		return track(delegate.addCycleButton(values, initialValue, width, height, onValueChanged));
	}

	@Override
	public void addWidget(IRecipeWidget widget) {
		delegate.addWidget(track(widget));
	}

	@Override
	public void addSlottedWidget(ISlottedRecipeWidget widget, List<IRecipeSlotDrawable> slots) {
		delegate.addSlottedWidget(track(widget), slots);
	}

	@Override
	public void addInputHandler(IJeiInputHandler inputHandler) {
		delegate.addInputHandler(inputHandler);
	}

	@Override
	public void addGuiEventListener(IJeiGuiEventListener guiEventListener) {
		delegate.addGuiEventListener(guiEventListener);
	}

	@Override
	public IScrollBoxWidget addScrollBoxWidget(int width, int height, int xPos, int yPos) {
		return track(delegate.addScrollBoxWidget(width, height, xPos, yPos));
	}

	@Override
	public IScrollGridWidget addScrollGridWidget(List<IRecipeSlotDrawable> slots, int columns, int visibleRows) {
		return track(delegate.addScrollGridWidget(slots, columns, visibleRows));
	}

	@Override
	public IPlaceable<?> addRecipeArrow() {
		return delegate.addRecipeArrow();
	}

	@Override
	public IDrawableWidget addRecipeArrowWidget() {
		return track(delegate.addRecipeArrowWidget());
	}

	@Override
	public IPlaceable<?> addRecipePlusSign() {
		return delegate.addRecipePlusSign();
	}

	@Override
	public IDrawableWidget addRecipePlusSignWidget() {
		return track(delegate.addRecipePlusSignWidget());
	}

	@Override
	public IPlaceable<?> addAnimatedRecipeArrow(int ticksPerCycle) {
		return delegate.addAnimatedRecipeArrow(ticksPerCycle);
	}

	@Override
	public IDrawableWidget addAnimatedRecipeArrowWidget(int ticksPerCycle) {
		return track(delegate.addAnimatedRecipeArrowWidget(ticksPerCycle));
	}

	@Override
	public IPlaceable<?> addAnimatedRecipeFlame(int cookTime) {
		return delegate.addAnimatedRecipeFlame(cookTime);
	}

	@Override
	public IDrawableWidget addAnimatedRecipeFlameWidget(int cookTime) {
		return track(delegate.addAnimatedRecipeFlameWidget(cookTime));
	}

	@Override
	public ITextWidget addText(List<StringVisitable> text, int maxWidth, int maxHeight) {
		return track(delegate.addText(text, maxWidth, maxHeight));
	}
}
