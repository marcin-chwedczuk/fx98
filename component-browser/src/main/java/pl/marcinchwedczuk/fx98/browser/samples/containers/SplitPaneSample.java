package pl.marcinchwedczuk.fx98.browser.samples.containers;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.StackPane;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onPart;

public class SplitPaneSample implements ComponentSample {
    @Override
    public String name() {
        return "SplitPane";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), SplitPane.class)
                .note("Windows 2000 splitters are plain gaps with no grabber; dragging shows a dithered bar.");

        page.states()
                .tile("Horizontal", split(Orientation.HORIZONTAL, "Folders", "Contents"))
                .tile("Vertical", split(Orientation.VERTICAL, "Messages", "Preview"))
                .tile("Divider hover", onPart(split(Orientation.HORIZONTAL, "Folders", "Contents"),
                        ".split-pane-divider", ForcedState::hovered))
                .tile("Divider pressed (dragging)", dividerPressed())
                .tile("Three panes", split(Orientation.HORIZONTAL, "A", "B", "C"))
                .tile("Disabled", disabled(split(Orientation.HORIZONTAL, "Folders", "Contents")));

        SplitPane live = split(Orientation.HORIZONTAL, "Folders", "Contents");
        live.setPrefSize(360, 140);
        page.interactive()
                .tile("Drag the divider", live);

        return page.build();
    }

    /** A press on the divider is a press on the split pane too. */
    private static SplitPane dividerPressed() {
        SplitPane split = hovered(split(Orientation.HORIZONTAL, "Folders", "Contents"));
        ForcedState.pressedPart(split);
        return onPart(split, ".split-pane-divider", node -> ForcedState.pressedPart(hovered(node)));
    }

    private static SplitPane split(Orientation orientation, String... panes) {
        SplitPane split = new SplitPane();
        split.setOrientation(orientation);
        for (String text : panes) {
            StackPane pane = new StackPane(new Label(text));
            pane.setMinSize(0, 0);
            split.getItems().add(pane);
        }
        split.setPrefSize(220, 100);
        return split;
    }
}
