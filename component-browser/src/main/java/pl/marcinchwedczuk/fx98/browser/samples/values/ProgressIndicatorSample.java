package pl.marcinchwedczuk.fx98.browser.samples.values;

import javafx.scene.Node;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;

public class ProgressIndicatorSample implements ComponentSample {
    private static final double INDETERMINATE = ProgressIndicator.INDETERMINATE_PROGRESS;

    @Override
    public String name() {
        return "ProgressIndicator";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ProgressIndicator.class)
                .note("Windows 2000 has no progress indicator, so its look in the theme is a free choice.");

        page.states()
                .tile("0 %", indicator(0))
                .tile("25 %", indicator(0.25))
                .tile("75 %", indicator(0.75))
                .tile("100 % (done)", indicator(1))
                .tile("Indeterminate", indicator(INDETERMINATE))
                .tile("Disabled", disabled(indicator(0.75)));

        page.variants()
                .tile("Small", sized(indicator(0.6), 24))
                .tile("Large", sized(indicator(0.6), 80))
                .tile("Large indeterminate", sized(indicator(INDETERMINATE), 80));

        page.interactive()
                .tile("Copying files...", interactiveIndicators());

        return page.build();
    }

    private static ProgressIndicator indicator(double progress) {
        return new ProgressIndicator(progress);
    }

    private static ProgressIndicator sized(ProgressIndicator indicator, double size) {
        indicator.setPrefSize(size, size);
        return indicator;
    }

    private static Node interactiveIndicators() {
        SimulatedProgress task = new SimulatedProgress();
        ProgressIndicator indicator = sized(indicator(0), 60);
        indicator.progressProperty().bind(task.progressProperty());
        return new VBox(8, new HBox(indicator), SimulatedProgress.statusLabel(task), task.controls());
    }
}
