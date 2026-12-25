package pl.marcinchwedczuk.fx98.browser.samples.labels;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;

public class SeparatorSample implements ComponentSample {
    @Override
    public String name() {
        return "Separator";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Separator.class)
                .note("Windows 2000 separators are etched lines: a dark grey line with a white line "
                        + "beside it.");

        page.states()
                .tile("Horizontal", horizontal(new Separator()))
                .tile("Vertical", vertical(new Separator(Orientation.VERTICAL)))
                .tile("Disabled", horizontal(disabled(new Separator())));

        return page.build();
    }

    private static Node horizontal(Separator separator) {
        VBox box = new VBox(6, new Label("General"), separator, new Label("Advanced"));
        box.setPrefWidth(180);
        return box;
    }

    private static Node vertical(Separator separator) {
        HBox box = new HBox(6, new Label("Left"), separator, new Label("Right"));
        box.setPrefHeight(40);
        return box;
    }
}
