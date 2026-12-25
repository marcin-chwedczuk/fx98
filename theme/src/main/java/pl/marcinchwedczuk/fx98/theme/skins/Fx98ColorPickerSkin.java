package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.scene.Node;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Labeled;
import javafx.scene.control.skin.ColorPickerSkin;
import javafx.scene.shape.Rectangle;
import javafx.stage.PopupWindow;

/**
 * ColorPickerSkin showing only the swatch (no colour name), with an Office
 * 97 style palette: the swatches 16px apart,
 * the one under the mouse (or with the keyboard focus) framed, and the
 * palette opened under the button's left edge, without "Custom Color...".
 *
 * <ul>
 *   <li>ColorPalette's grid assumes swatches 16px apart (it maps a drag to a
 *   swatch by {@code x / 16}) while its 15px squares plus the theme's frame
 *   made 19px: a click with the slightest mouse move picked another colour.
 *   The swatch rectangles are made 11px here, so with their 2px frame and
 *   the grid's 1px gap they are 16px apart again.</li>
 *   <li>The palette's hover square (an enlarged copy of the swatch under the
 *   mouse) is dropped: Windows has none. It was placed in scene coordinates,
 *   so outside a popup it landed far away and stretched the palette. The
 *   focused swatch is framed by the stylesheet instead.</li>
 *   <li>ComboBoxPopupControl centres the popup under the control; Windows'
 *   drop-downs open at its left edge.</li>
 *   <li>"Custom Color..." is hidden: it opens JavaFX's CustomColorDialog, a
 *   native utility window created and shown in one step, which can't get
 *   an fx98 frame. Custom colours the application adds still show.</li>
 * </ul>
 */
public class Fx98ColorPickerSkin extends ColorPickerSkin {
    /** With the 2px frame and the grid's 1px gap: 16px apart, as ColorPalette's grid maps them. */
    private static final double SWATCH_SIZE = 11;

    private Node palette;
    private boolean placingPopup;

    public Fx98ColorPickerSkin(ColorPicker control) {
        super(control);
        // Only the swatch, never the colour's name. The stylesheet's
        // -fx-color-label-visible: false reached this skin only in a later
        // CSS pass, so the name showed until the first pick, and then the
        // button shrank under the mouse (the next click could miss it).
        if (getDisplayNode() instanceof Labeled label) {
            label.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        }
    }

    @Override
    protected Node getPopupContent() {
        Node content = super.getPopupContent();
        if (content != palette) {
            palette = content;
            adjustPalette(content);
        }
        return content;
    }

    private void adjustPalette(Node content) {
        Node hover = content.lookup(".hover-square");
        if (hover != null) {
            // ColorPalette shows it from code on every hover and focus; it
            // goes straight back out of sight (and out of the bounds a Group
            // around the palette counts).
            hover.setManaged(false);
            hover.setVisible(false);
            hover.visibleProperty().addListener((obs, old, now) -> {
                if (now) hover.setVisible(false);
            });
        }
        // No "Custom Color..." (nor the line above it): JavaFX's dialog is a
        // native utility window, made and shown in one go, that no theme can
        // frame. Windows' colour drop-downs have no such link either.
        for (String part : new String[] { ".color-palette > .hyperlink", ".color-palette > .separator" }) {
            Node node = content.lookup(part);
            if (node != null) {
                node.setManaged(false);
                node.setVisible(false);
            }
        }
        for (Node rect : content.lookupAll(".color-rect")) {
            if (rect instanceof Rectangle r) {
                r.setWidth(SWATCH_SIZE);
                r.setHeight(SWATCH_SIZE);
            }
        }
        // Custom colours are added as squares later.
        if (content instanceof javafx.scene.Parent parent) {
            watchCustomColors(parent);
        }
    }

    private void watchCustomColors(javafx.scene.Parent content) {
        ((ColorPicker) getSkinnable()).getCustomColors().addListener((javafx.collections.ListChangeListener<? super javafx.scene.paint.Color>) c ->
                javafx.application.Platform.runLater(() -> {
                    for (Node rect : content.lookupAll(".color-rect")) {
                        if (rect instanceof Rectangle r && r.getWidth() != SWATCH_SIZE) {
                            r.setWidth(SWATCH_SIZE);
                            r.setHeight(SWATCH_SIZE);
                        }
                    }
                }));
    }

    @Override
    public void show() {
        super.show();
        // The palette's window is the popup (ComboBoxPopupControl#getPopup
        // isn't visible here).
        if (palette != null && palette.getScene() != null
                && palette.getScene().getWindow() instanceof PopupWindow popup) {
            if (!popup.getProperties().containsKey(Fx98ColorPickerSkin.class)) {
                popup.getProperties().put(Fx98ColorPickerSkin.class, Boolean.TRUE);
                // ComboBoxPopupControl centres the popup each time it places it.
                popup.anchorXProperty().addListener((obs, old, now) -> alignPopupLeft(popup));
            }
            alignPopupLeft(popup);
        }
    }

    private void alignPopupLeft(PopupWindow popup) {
        if (placingPopup || palette == null || getSkinnable().getScene() == null) return;
        var control = getSkinnable().localToScreen(getSkinnable().getLayoutBounds());
        var content = palette.localToScreen(palette.getLayoutBounds());
        if (control == null || content == null) return;
        double shift = control.getMinX() - content.getMinX();
        if (Math.abs(shift) < 0.5) return;
        placingPopup = true;
        try {
            popup.setAnchorX(popup.getAnchorX() + shift);
        } finally {
            placingPopup = false;
        }
    }
}
