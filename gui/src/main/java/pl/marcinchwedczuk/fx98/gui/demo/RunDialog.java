package pl.marcinchwedczuk.fx98.gui.demo;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;

/**
 * Windows' Run dialog, look only: its template (227x83 dialog units, the
 * controls where Windows 2000 and Me put them) in pixels for the 8pt dialog
 * font (a dialog unit is 6/4px across and 13/8px down). It opens at the
 * desktop's bottom left, above the taskbar, with the Open box focused. OK,
 * Cancel and the close button close it.
 */
final class RunDialog {
    static final String TITLE = "Run";
    static final double CLIENT_WIDTH = 341;
    static final double CLIENT_HEIGHT = 135;
    static final double WIDTH = CLIENT_WIDTH + 6;
    static final double HEIGHT = CLIENT_HEIGHT + 25;

    private RunDialog() { }

    /** A new Run dialog at the bottom left of a desktop of the given height. */
    static MdiWindow create(double desktopHeight) {
        DialogPage client = new DialogPage();
        client.getStyleClass().add("run-dialog");
        client.setPrefSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        client.setMinSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        client.setMaxSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        MdiWindow window = new MdiWindow(TITLE, client);

        client.at(DialogIcons.run32().icon(), 11, 18, 32, 32);
        Label description = new Label("Type the name of a program, folder, document, or Internet "
                + "resource, and OpenSails will open it for you.");
        description.setWrapText(true);
        client.at(description, 54, 18, 273, 29);

        ComboBox<String> open = new ComboBox<>();
        open.setEditable(true);
        open.getItems().addAll("C:\\WINDOWS\\NOTEPAD.EXE", "regedit", "command");
        Label openLabel = new Label("_Open:");
        openLabel.setMnemonicParsing(true);
        openLabel.setLabelFor(open);
        client.at(openLabel, 11, 63, -1, -1);
        client.at(open, 54, 60, 275, 21);

        Button ok = button("OK");
        ok.setDefaultButton(true);
        Button cancel = button("Cancel");
        cancel.setCancelButton(true);
        Button browse = button("_Browse...");
        client.at(ok, 93, 102, 75, 23);
        client.at(cancel, 174, 102, 75, 23);
        client.at(browse, 255, 102, 75, 23);
        ok.setOnAction(e -> close(window));
        cancel.setOnAction(e -> close(window));

        window.setSizable(false);
        window.setMinimizable(false);
        window.setMaximizable(false);
        window.setHelpButton(true);
        window.setBounds(12, Math.round(desktopHeight - HEIGHT - 12), WIDTH, HEIGHT);
        DialogPage.showMnemonics(client);
        open.sceneProperty().addListener((o, was, scene) -> {
            if (scene != null) Platform.runLater(open.getEditor()::requestFocus);
        });
        return window;
    }

    static Button button(String text) {
        Button button = new Button(text);
        button.setMnemonicParsing(true);
        return button;
    }

    static void close(MdiWindow window) {
        if (window.getDesktop() != null) {
            window.getDesktop().getWindows().remove(window);
        }
    }
}
