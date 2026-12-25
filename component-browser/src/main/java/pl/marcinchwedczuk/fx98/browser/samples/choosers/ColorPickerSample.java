package pl.marcinchwedczuk.fx98.browser.samples.choosers;

import javafx.scene.Node;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.skin.ColorPickerSkin;
import pl.marcinchwedczuk.fx98.browser.Theme;
import pl.marcinchwedczuk.fx98.theme.skins.Fx98ColorPickerSkin;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.PopupPreview;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focusedByMouse;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onPart;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.showing;

public class ColorPickerSample implements ComponentSample {
    /** The classic Windows desktop teal. */
    private static final Color DESKTOP_TEAL = Color.web("#008080");

    @Override
    public String name() {
        return "ColorPicker";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ColorPicker.class)
                .note("fx98's palette has no \"Custom Color...\": JavaFX's custom colour dialog is a native "
                        + "window that a theme can't give an fx98 frame (Windows' colour drop-downs have none either).");

        page.states()
                .tile("Normal", picker())
                .tile("Hover", hovered(picker()))
                .tile("Showing (popup open)", focusedByMouse(showing(picker())))
                .tile("Focused", focused(picker()))
                .tile("Disabled", disabled(picker()));

        page.variants()
                .tile("Button style", styled(ColorPicker.STYLE_CLASS_BUTTON))
                .tile("Split button style", styled(ColorPicker.STYLE_CLASS_SPLIT_BUTTON))
                .tile("Split button, colour part hover", splitPart(".color-picker-label", false))
                .tile("Split button, colour part pressed", splitPart(".color-picker-label", true))
                .tile("Split button, arrow hover", splitPart(".arrow-button", false))
                .tile("Split button, arrow pressed", splitPart(".arrow-button", true));

        page.popups()
                .tile("Palette (hover a colour)", palette());

        page.interactive()
                .tile("Pick a colour", interactivePicker());

        return page.build();
    }

    private static ColorPicker picker() {
        return new ColorPicker(DESKTOP_TEAL);
    }

    private static ColorPicker styled(String styleClass) {
        ColorPicker picker = picker();
        picker.getStyleClass().add(styleClass);
        return picker;
    }

    private static ColorPicker splitPart(String part, boolean pressed) {
        ColorPicker picker = hovered(styled(ColorPicker.STYLE_CLASS_SPLIT_BUTTON));
        if (pressed) {
            focusedByMouse(picker);
        }
        return onPart(picker, part, node -> pressed
                ? ForcedState.pressedPart(ForcedState.hovered(node))
                : ForcedState.hovered(node));
    }

    /** The skin's real palette, shown inline. */
    private static Node palette() {
        ColorPicker picker = picker();
        Node content = Theme.current() == Theme.FX98
                ? new InlineFx98ColorPickerSkin(picker).popupContent()
                : new InlineColorPickerSkin(picker).popupContent();
        return PopupPreview.popup(picker, "combo-box-popup", content);
    }

    private static Node interactivePicker() {
        ColorPicker picker = picker();
        Label status = new Label();
        status.textProperty().bind(picker.valueProperty().map(c -> "Colour: " + c));
        return new VBox(8, picker, status);
    }

    /** ColorPickerSkin#getPopupContent is protected; these expose it. */
    private static final class InlineColorPickerSkin extends ColorPickerSkin {
        InlineColorPickerSkin(ColorPicker picker) {
            super(picker);
        }

        Node popupContent() {
            return getPopupContent();
        }
    }

    private static final class InlineFx98ColorPickerSkin extends Fx98ColorPickerSkin {
        InlineFx98ColorPickerSkin(ColorPicker picker) {
            super(picker);
        }

        Node popupContent() {
            return getPopupContent();
        }
    }
}
