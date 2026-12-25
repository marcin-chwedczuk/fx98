package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.scene.control.Alert;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.browser.Theme;

public class UiService {
    public static void infoDialog(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setTitle("Information");
        // ID for tests
        alert.getDialogPane().setId("info-dialog");
        if (Theme.current() == Theme.FX98) {
            WindowFrame.decorate(alert);
        }
        alert.showAndWait();
    }
}
