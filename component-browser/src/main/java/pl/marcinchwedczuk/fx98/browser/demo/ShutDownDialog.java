package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;

import java.util.Map;

/**
 * Windows Me's Shut Down dialog, look only (measured on Me): the computer
 * icon, the choice of what to do with its description, and OK, Cancel and
 * Help. Picking a choice changes the description, as in Me; OK, Cancel and
 * the close button only close the dialog. The desktop shows it over the
 * dimmed screen.
 */
final class ShutDownDialog {
    static final String TITLE = "Shut Down OpenSails";
    static final double CLIENT_WIDTH = 317;
    static final double CLIENT_HEIGHT = 167;
    static final double WIDTH = CLIENT_WIDTH + 6;
    static final double HEIGHT = CLIENT_HEIGHT + 25;

    private static final Map<String, String> DESCRIPTIONS = Map.of(
            "Stand by", "Maintains your session, keeping the computer running on low power "
                    + "with data still in memory.",
            "Shut down", "Ends your session and shuts down OpenSails so that you can safely "
                    + "turn off power.",
            "Restart", "Ends your session, shuts down OpenSails, and starts OpenSails again.");

    private ShutDownDialog() { }

    /** A new Shut Down dialog, centred on a screen of the given size. */
    static MdiWindow create(double screenWidth, double screenHeight) {
        DialogPage client = new DialogPage();
        client.getStyleClass().add("shut-down-dialog");
        client.setPrefSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        client.setMinSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        client.setMaxSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        MdiWindow window = new MdiWindow(TITLE, client);

        client.at(DialogIcons.shutDown32().icon(), 11, 11, 32, 32);
        ComboBox<String> action = new ComboBox<>();
        action.getItems().addAll("Stand by", "Shut down", "Restart");
        action.getSelectionModel().select("Shut down");
        Label question = client.label("What do you want the computer to do?", 59, 13);
        question.setLabelFor(action);
        client.at(action, 59, 33, 248, 21);

        Label description = new Label();
        description.setWrapText(true);
        description.textProperty().bind(action.valueProperty().map(DESCRIPTIONS::get));
        client.at(description, 59, 67 - DialogPage.LABEL_CAP, 248, 30);

        Button ok = RunDialog.button("OK");
        ok.setDefaultButton(true);
        Button cancel = RunDialog.button("Cancel");
        cancel.setCancelButton(true);
        Button help = RunDialog.button("_Help");
        client.at(ok, 69, 133, 75, 23);
        client.at(cancel, 150, 133, 75, 23);
        client.at(help, 231, 133, 75, 23);
        ok.setOnAction(e -> RunDialog.close(window));
        cancel.setOnAction(e -> RunDialog.close(window));

        window.setSizable(false);
        window.setMinimizable(false);
        window.setMaximizable(false);
        window.setBounds(Math.round((screenWidth - WIDTH) / 2), Math.round((screenHeight - HEIGHT) / 2),
                WIDTH, HEIGHT);
        DialogPage.showMnemonics(client);
        action.sceneProperty().addListener((o, was, scene) -> {
            if (scene != null) Platform.runLater(action::requestFocus);
        });
        return window;
    }
}
