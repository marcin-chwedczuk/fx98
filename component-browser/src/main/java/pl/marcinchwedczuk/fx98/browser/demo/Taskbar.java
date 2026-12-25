package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.geometry.Pos;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * The task bar along the bottom of the demo desktop: 28px, a raised top
 * edge, the Sails button on the left and the clock in a sunken tray on the
 * right. Only the look: there are no window buttons yet.
 *
 * <p>Style class {@code taskbar}, with {@code tray}.
 */
public class Taskbar extends HBox {
    private final StartButton startButton;
    private final Label tray = new Label();

    public Taskbar(ContextMenu startMenu) {
        getStyleClass().add("taskbar");
        setAlignment(Pos.CENTER_LEFT);
        startButton = new StartButton(startMenu);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        tray.getStyleClass().add("tray");
        tray.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a", Locale.US)));

        getChildren().addAll(startButton, spacer, tray);
    }

    public StartButton getStartButton() {
        return startButton;
    }
}
