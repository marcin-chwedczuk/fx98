package pl.marcinchwedczuk.fx98.browser.samples.containers;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onPart;

public class ScrollBarSample implements ComponentSample {
    @Override
    public String name() {
        return "ScrollBar";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ScrollBar.class)
                .note("Windows 2000 scroll bars have raised arrow buttons that look pushed in while "
                        + "pressed, a dithered track that darkens where it is pressed, and a raised thumb. "
                        + "The parts are .increment-button, .decrement-button, .track and .thumb. "
                        + "As in Windows, only the track between the thumb and the arrow darkens, and only "
                        + "while the pointer is on it (.track-pressed, which the theme's skin adds): "
                        + "hold the mouse button on the tracks below to see it.");

        page.states()
                .tile("Normal", bar(Orientation.HORIZONTAL))
                .tile("Thumb hover", part(Orientation.HORIZONTAL, ".thumb", false))
                .tile("Thumb pressed (dragging)", part(Orientation.HORIZONTAL, ".thumb", true))
                .tile("Arrow button hover", part(Orientation.HORIZONTAL, ".increment-button", false))
                .tile("Arrow button pressed", part(Orientation.HORIZONTAL, ".increment-button", true))
                .tile("Thumb at the start", value(bar(Orientation.HORIZONTAL), 0))
                .tile("Thumb at the end", value(bar(Orientation.HORIZONTAL), 100))
                .tile("Large thumb (little to scroll)", visibleAmount(bar(Orientation.HORIZONTAL), 80))
                .tile("Nothing to scroll", visibleAmount(bar(Orientation.HORIZONTAL), 100))
                .tile("Disabled", disabled(bar(Orientation.HORIZONTAL)));

        page.states("Vertical")
                .tile("Vertical", bar(Orientation.VERTICAL))
                .tile("Vertical, thumb pressed", part(Orientation.VERTICAL, ".thumb", true))
                .tile("Vertical, arrow pressed", part(Orientation.VERTICAL, ".decrement-button", true))
                .tile("Vertical, disabled", disabled(bar(Orientation.VERTICAL)));

        page.interactive()
                .tile("Drag the thumb, click the arrows or the track", interactive());

        return page.build();
    }

    private static ScrollBar bar(Orientation orientation) {
        ScrollBar bar = new ScrollBar();
        bar.setOrientation(orientation);
        bar.setMax(100);
        bar.setValue(30);
        bar.setVisibleAmount(20);
        if (orientation == Orientation.HORIZONTAL) {
            bar.setPrefWidth(180);
        } else {
            bar.setPrefHeight(120);
        }
        return bar;
    }

    /**
     * Hover or press on one part. The pointer over a part is over the bar too,
     * and a press is on the part and all its ancestors.
     */
    private static ScrollBar part(Orientation orientation, String part, boolean pressed) {
        ScrollBar bar = hovered(bar(orientation));
        if (pressed) {
            ForcedState.pressedPart(bar);
        }
        return onPart(bar, part, node -> pressed
                ? ForcedState.pressedPart(hovered(node))
                : hovered(node));
    }

    private static ScrollBar value(ScrollBar bar, double value) {
        bar.setValue(value);
        return bar;
    }

    private static ScrollBar visibleAmount(ScrollBar bar, double amount) {
        bar.setVisibleAmount(amount);
        return bar;
    }

    private static Node interactive() {
        ScrollBar horizontal = bar(Orientation.HORIZONTAL);
        horizontal.setPrefWidth(240);
        ScrollBar vertical = bar(Orientation.VERTICAL);
        Label value = new Label();
        value.textProperty().bind(horizontal.valueProperty().asString("Horizontal: %.0f")
                .concat(vertical.valueProperty().asString(", vertical: %.0f")));
        return new HBox(16, new VBox(8, horizontal, value), vertical);
    }
}
