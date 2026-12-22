package pl.marcinchwedczuk.fx98.gui.demo;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;

import java.util.Map;

/**
 * Windows Me's Shut Down dialog, look only: a banner (Me's picture replaced
 * by the Sails logo and the product's name), the computer icon, the choice
 * of what to do and its description, and OK, Cancel and Help. Picking a
 * choice changes the description, as in Me; OK, Cancel and the close
 * button only close the dialog.
 */
final class ShutDownDialog {
    static final String TITLE = "Shut Down OpenSails";
    static final double CLIENT_WIDTH = 312;
    static final double CLIENT_HEIGHT = 206;
    static final double WIDTH = CLIENT_WIDTH + 6;
    static final double HEIGHT = CLIENT_HEIGHT + 25;
    private static final double BANNER_HEIGHT = 60;

    private static final Map<String, String> DESCRIPTIONS = Map.of(
            "Stand by", "Maintains your session, keeping the computer running on low power "
                    + "with data still in memory.",
            "Shut down", "Ends your session and shuts down OpenSails so that you can safely "
                    + "turn off power.",
            "Restart", "Ends your session, shuts down OpenSails, and starts OpenSails again.");

    private ShutDownDialog() { }

    /** A new Shut Down dialog, centred on a desktop of the given size. */
    static MdiWindow create(double desktopWidth, double desktopHeight) {
        DialogPage client = new DialogPage();
        client.getStyleClass().add("shut-down-dialog");
        client.setPrefSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        client.setMinSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        client.setMaxSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        MdiWindow window = new MdiWindow(TITLE, client);

        Label name = new Label("OpenSails Me");
        name.getStyleClass().add("banner-name");
        HBox banner = new HBox(12, SailsLogo.create(36), name);
        banner.getStyleClass().add("shut-down-banner");
        banner.setAlignment(Pos.CENTER_LEFT);
        client.at(banner, 0, 0, CLIENT_WIDTH, BANNER_HEIGHT);
        client.at(new Separator(), 0, BANNER_HEIGHT, CLIENT_WIDTH, 2);

        client.at(DialogIcons.shutDown32().icon(), 13, 74, 32, 32);
        ComboBox<String> action = new ComboBox<>();
        action.getItems().addAll("Stand by", "Shut down", "Restart");
        action.getSelectionModel().select("Shut down");
        Label question = new Label("_What do you want the computer to do?");
        question.setMnemonicParsing(true);
        question.setLabelFor(action);
        client.at(question, 58, 74, -1, -1);
        client.at(action, 58, 92, 241, 21);

        Label description = new Label();
        description.setWrapText(true);
        description.textProperty().bind(action.valueProperty().map(DESCRIPTIONS::get));
        client.at(description, 58, 122, 241, 30);

        Button ok = RunDialog.button("OK");
        ok.setDefaultButton(true);
        Button cancel = RunDialog.button("Cancel");
        cancel.setCancelButton(true);
        Button help = RunDialog.button("_Help");
        client.at(ok, 64, 172, 75, 23);
        client.at(cancel, 145, 172, 75, 23);
        client.at(help, 226, 172, 75, 23);
        ok.setOnAction(e -> RunDialog.close(window));
        cancel.setOnAction(e -> RunDialog.close(window));

        window.setSizable(false);
        window.setMinimizable(false);
        window.setMaximizable(false);
        window.setBounds(Math.round((desktopWidth - WIDTH) / 2), Math.round((desktopHeight - HEIGHT) / 2),
                WIDTH, HEIGHT);
        DialogPage.showMnemonics(client);
        return window;
    }
}
