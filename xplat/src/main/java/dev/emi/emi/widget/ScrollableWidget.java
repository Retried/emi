package dev.emi.emi.widget;

/**
 * A widget which can consume scrolling, instead of it changing the page of the recipe screen.
 */
public interface ScrollableWidget {

	boolean mouseScrolled(int mouseX, int mouseY, double amount);
}
