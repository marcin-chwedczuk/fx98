package pl.marcinchwedczuk.fx98.gui.mainwindow;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.gui.Theme;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentCatalog;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentGroup;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentSample;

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

    /** Values are {@link ComponentGroup}s (branches) and {@link ComponentSample}s (leaves). */
    @FXML
    private TreeView<Object> componentTree;

    @FXML
    private StackPane previewPane;

    @FXML
    private Label previewPlaceholder;

    @FXML
    private Label themeLabel;

    @FXML
    private Button themeSwitch;

    @FXML
    private void initialize() {
        TreeItem<Object> root = new TreeItem<>("Components");
        for (ComponentGroup group : ComponentGroup.values()) {
            TreeItem<Object> groupItem = new TreeItem<>(group, groupIcon(group));
            for (ComponentSample sample : ComponentCatalog.samplesOf(group)) {
                groupItem.getChildren().add(new TreeItem<>(new SampleItem(sample)));
            }
            groupItem.setExpanded(!groupItem.isLeaf());
            root.getChildren().add(groupItem);
        }
        componentTree.setRoot(root);

        componentTree.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldItem, newItem) -> showPreview(newItem));

        // Keep the tree width fixed when the window is resized.
        SplitPane.setResizableWithParent(componentTree, false);

        showTheme();
    }

    @FXML
    private void switchTheme() {
        Theme.current().other().apply();
        showTheme();
        rebuildPreview();
    }

    /**
     * Builds the open sample page again, keeping its scroll position. A
     * control keeps the skin it was given when it was first styled: a theme's
     * -fx-skin (fx98's tab pane and choice box skins) only reaches controls
     * created after the theme was applied.
     */
    private void rebuildPreview() {
        double scrollPosition = previewPane.getChildren().stream()
                .filter(ScrollPane.class::isInstance).map(ScrollPane.class::cast)
                .findFirst().map(ScrollPane::getVvalue).orElse(0.0);
        showPreview(componentTree.getSelectionModel().getSelectedItem());
        previewPane.getChildren().stream()
                .filter(ScrollPane.class::isInstance).map(ScrollPane.class::cast)
                .findFirst().ifPresent(scroll -> {
                    scroll.applyCss();
                    scroll.layout();
                    scroll.setVvalue(scrollPosition);
                });
    }

    private void showTheme() {
        Theme theme = Theme.current();
        themeLabel.setText("Theme: " + theme.displayName());
        themeSwitch.setText("Switch to " + theme.other().displayName());
    }

    private void showPreview(TreeItem<Object> item) {
        if (item != null && item.getValue() instanceof SampleItem sampleItem) {
            ScrollPane scroll = new ScrollPane(sampleItem.sample().createPreview());
            scroll.setFitToWidth(true);
            scroll.getStyleClass().add("previewScroll");
            previewPane.getChildren().setAll(scroll);
        } else {
            previewPane.getChildren().setAll(previewPlaceholder);
        }
    }

    private static FontIcon groupIcon(ComponentGroup group) {
        FontIcon icon = new FontIcon(group.icon());
        icon.getStyleClass().add("groupIcon");
        return icon;
    }

    /** Tree value wrapping a sample, so the tree cell shows the sample's name. */
    record SampleItem(ComponentSample sample) {
        @Override
        public String toString() {
            return sample.name();
        }
    }
}
