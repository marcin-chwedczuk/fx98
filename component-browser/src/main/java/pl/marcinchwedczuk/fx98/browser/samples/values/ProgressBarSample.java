package pl.marcinchwedczuk.fx98.browser.samples.values;

import javafx.scene.Node;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;

public class ProgressBarSample implements ComponentSample {
    @Override
    public String name() {
        return "ProgressBar";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ProgressBar.class)
                .note("Windows 2000 draws progress as separate blocks and shows only whole blocks. "
                        + "A repeating gradient on .bar can draw blocks, but the bar width is continuous, "
                        + "so the last block may be cut (see 33 % and 97 %). Windows 2000 has no "
                        + "indeterminate bar, and JavaFX has no vertical one.");

        page.states()
                .tile("0 %", bar(0))
                .tile("5 %", bar(0.05))
                .tile("33 %", bar(0.33))
                .tile("50 %", bar(0.5))
                .tile("97 %", bar(0.97))
                .tile("100 %", bar(1))
                .tile("Indeterminate", bar(ProgressIndicator.INDETERMINATE_PROGRESS))
                .tile("Disabled", disabled(bar(0.5)));

        ProgressBar wide = bar(0.7);
        wide.setPrefWidth(320);
        ProgressBar tall = bar(0.7);
        tall.setPrefHeight(30);
        ProgressBar smooth = bar(0.6);
        smooth.getStyleClass().add("smooth");
        page.variants()
                .tile("Wide", wide)
                .tile("Tall", tall)
                .tile("Smooth (style class \"smooth\")", smooth);

        page.interactive()
                .tile("Copying files...", interactiveBar());

        return page.build();
    }

    private static ProgressBar bar(double progress) {
        ProgressBar bar = new ProgressBar(progress);
        bar.setPrefWidth(160);
        return bar;
    }

    private static Node interactiveBar() {
        SimulatedProgress task = new SimulatedProgress();
        ProgressBar bar = bar(0);
        bar.setPrefWidth(300);
        bar.progressProperty().bind(task.progressProperty());

        return new VBox(8, bar, SimulatedProgress.statusLabel(task), task.controls());
    }
}
