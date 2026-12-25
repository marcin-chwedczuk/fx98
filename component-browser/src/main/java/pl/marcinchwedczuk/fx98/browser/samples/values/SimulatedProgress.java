package pl.marcinchwedczuk.fx98.browser.samples.values;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.layout.HBox;
import javafx.util.Duration;

/**
 * A fake "copying files" task driving progress controls in interactive tiles.
 * The animation stops when the controls leave the scene, so switching pages
 * does not leave timers running.
 */
final class SimulatedProgress {
    private final DoubleProperty progress = new SimpleDoubleProperty(0);
    private final Timeline timeline = new Timeline(new KeyFrame(Duration.millis(100), e -> step()));

    SimulatedProgress() {
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    DoubleProperty progressProperty() {
        return progress;
    }

    /** Start / Indeterminate / Reset buttons. Stops the animation when removed from the scene. */
    Node controls() {
        Button start = new Button("_Start");
        start.setOnAction(e -> {
            if (progress.get() < 0 || progress.get() >= 1) {
                progress.set(0);
            }
            timeline.play();
        });

        Button indeterminate = new Button("_Indeterminate");
        indeterminate.setOnAction(e -> {
            timeline.stop();
            progress.set(ProgressIndicator.INDETERMINATE_PROGRESS);
        });

        Button reset = new Button("_Reset");
        reset.setOnAction(e -> {
            timeline.stop();
            progress.set(0);
        });

        HBox buttons = new HBox(6, start, indeterminate, reset);
        buttons.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                timeline.stop();
            }
        });
        return buttons;
    }

    static Label statusLabel(SimulatedProgress task) {
        Label status = new Label();
        status.textProperty().bind(task.progressProperty().map(p -> p.doubleValue() < 0
                ? "Please wait..."
                : String.format("%.0f %% complete", p.doubleValue() * 100)));
        return status;
    }

    private void step() {
        double next = Math.min(1, progress.get() + 0.02);
        progress.set(next);
        if (next >= 1) {
            timeline.stop();
        }
    }
}
