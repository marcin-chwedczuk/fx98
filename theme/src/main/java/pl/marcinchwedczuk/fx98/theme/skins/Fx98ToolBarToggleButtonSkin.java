package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.scene.control.ToggleButton;
import javafx.scene.control.skin.ToggleButtonSkin;

/**
 * The skin of a toggle button in a tool bar: its preferred height is at least
 * its minimum height.
 *
 * <p>The stylesheet makes these buttons at least 22px high, and higher for
 * larger images and fonts. A ToolBar sizes itself, and finds the items that
 * don't fit, from its items' preferred heights alone.
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98ToolBarToggleButtonSkin extends ToggleButtonSkin {
    public Fx98ToolBarToggleButtonSkin(ToggleButton button) {
        super(button);
    }

    @Override
    protected double computePrefHeight(double width, double topInset, double rightInset, double bottomInset, double leftInset) {
        // (The minimum is negative when it isn't set.)
        return Math.max(super.computePrefHeight(width, topInset, rightInset, bottomInset, leftInset),
                getSkinnable().getMinHeight());
    }
}
