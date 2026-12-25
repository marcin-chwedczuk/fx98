package pl.marcinchwedczuk.fx98.browser;

import javafx.application.Application;
import javafx.stage.Stage;
import pl.marcinchwedczuk.fx98.browser.mainwindow.MainWindow;

/**
 * JavaFX App
 */
public class App extends Application {
    @Override
    public void start(Stage stage) {
        Theme.initial().apply();
        MainWindow.showOn(stage);
    }

    public static void main(String[] args) {
        launch();
    }
}