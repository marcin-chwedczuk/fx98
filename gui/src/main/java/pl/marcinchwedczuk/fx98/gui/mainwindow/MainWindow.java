package pl.marcinchwedczuk.fx98.gui.mainwindow;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;

public class MainWindow {
    public static MainWindow showOn(Stage window) {
        try {
            FXMLLoader loader = new FXMLLoader(MainWindow.class.getResource("MainWindow.fxml"));

            Scene scene = new Scene(loader.load());
            MainWindow controller = loader.getController();

            window.setTitle("fx98 Component Browser");
            window.setScene(scene);
            window.show();

            return controller;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    private TreeView<Object> componentTree;

    @FXML
    private StackPane previewPane;

    @FXML
    private Label previewPlaceholder;

    @FXML
    private void initialize() {
        TreeItem<Object> root = new TreeItem<>("Components");
        for (ComponentGroup group : ComponentGroup.values()) {
            root.getChildren().add(new TreeItem<>(group, groupIcon(group)));
        }
        componentTree.setRoot(root);

        // Keep the tree width fixed when the window is resized.
        SplitPane.setResizableWithParent(componentTree, false);
    }

    private static FontIcon groupIcon(ComponentGroup group) {
        FontIcon icon = new FontIcon(group.icon());
        icon.getStyleClass().add("groupIcon");
        return icon;
    }
}
