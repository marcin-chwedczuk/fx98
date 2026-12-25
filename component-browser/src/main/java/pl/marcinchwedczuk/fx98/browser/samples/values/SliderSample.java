package pl.marcinchwedczuk.fx98.browser.samples.values;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focusedByMouse;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onPart;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.pressedPart;
import static pl.marcinchwedczuk.fx98.browser.samples.SampleControls.mnemonicLabel;

public class SliderSample implements ComponentSample {
    @Override
    public String name() {
        return "Slider";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Slider.class)
                .note("Tick marks are always below (horizontal) or right of (vertical) the track: "
                        + "the skin hard-codes the side, and there is no pseudo-class for "
                        + "\"has tick marks\". fx98's skin therefore points the thumb at that side "
                        + "always, as a Windows trackbar does by default (also without ticks). The tick "
                        + "axis is a chart axis: modena styles it both as .slider .axis and as a generic .axis.");

        page.states()
                .tile("Normal", slider())
                .tile("Hover", hovered(slider()))
                .tile("Thumb hover", onPart(hovered(slider()), ".thumb", ForcedState::hovered))
                .tile("Thumb pressed (dragging)", onPart(focusedByMouse(hovered(slider())), ".thumb",
                        thumb -> pressedPart(hovered(thumb))))
                .tile("Focused", focused(slider()))
                .tile("Disabled", disabled(slider()))
                .tile("Minimum", value(slider(), 0))
                .tile("Maximum", value(slider(), 100));

        page.states("With tick marks")
                .tile("Ticks", ticks(slider(), false))
                .tile("Ticks and labels", ticks(slider(), true))
                .tile("Ticks, thumb at minimum", value(ticks(slider(), false), 0))
                .tile("Ticks, thumb at maximum", value(ticks(slider(), false), 100))
                .tile("Ticks, disabled", disabled(ticks(slider(), true)));

        page.states("Vertical")
                .tile("Vertical", vertical(slider()))
                .tile("Vertical, thumb hover", onPart(hovered(vertical(slider())), ".thumb", ForcedState::hovered))
                .tile("Vertical, focused", focused(vertical(slider())))
                .tile("Vertical, ticks and labels", ticks(vertical(slider()), true))
                .tile("Vertical, disabled", disabled(ticks(vertical(slider()), false)));

        page.interactive()
                .tile("Balance and volume", interactiveSliders());

        return page.build();
    }

    private static Slider slider() {
        Slider slider = new Slider(0, 100, 40);
        slider.setPrefWidth(140);
        return slider;
    }

    private static Slider value(Slider slider, double value) {
        slider.setValue(value);
        return slider;
    }

    private static Slider ticks(Slider slider, boolean labels) {
        slider.setShowTickMarks(true);
        slider.setShowTickLabels(labels);
        slider.setMajorTickUnit(25);
        slider.setMinorTickCount(4);
        return slider;
    }

    private static Slider vertical(Slider slider) {
        slider.setOrientation(Orientation.VERTICAL);
        slider.setPrefHeight(120);
        return slider;
    }

    /** Like the Windows Volume Control: horizontal balance, vertical volume. */
    private static Node interactiveSliders() {
        Slider balance = new Slider(-10, 10, 0);
        balance.setShowTickMarks(true);
        balance.setMajorTickUnit(10);
        balance.setMinorTickCount(1);
        balance.setPrefWidth(120);
        Label balanceValue = new Label();
        balanceValue.textProperty().bind(balance.valueProperty().asString("%.1f"));

        Slider volume = vertical(ticks(slider(), false));
        volume.setSnapToTicks(true);
        Label volumeValue = new Label();
        volumeValue.textProperty().bind(volume.valueProperty().asString("%.0f %%"));

        VBox balanceBox = new VBox(4, mnemonicLabel("_Balance:", balance), balance, balanceValue);
        VBox volumeBox = new VBox(4, mnemonicLabel("Vol_ume (snaps to ticks):", volume), volume, volumeValue);
        return new HBox(24, balanceBox, volumeBox);
    }
}
