package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.controls.StatusBar;
import pl.marcinchwedczuk.fx98.controls.StatusBarPane;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.browser.Theme;
import pl.marcinchwedczuk.fx98.browser.demo.DemoDesktop;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentCatalog;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentGroup;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;

import java.io.IOException;

public class MainWindow {
    private static final String TITLE = "fx98 Component Browser";

    /**
     * Shows the browser on {@code window}. With the fx98 theme the window gets
     * fx98's frame and caption (an undecorated stage); with Modena it keeps
     * the system's.
     */
    public static MainWindow showOn(Stage window) {
        try {
            FXMLLoader loader = new FXMLLoader(MainWindow.class.getResource("MainWindow.fxml"));
            BorderPane content = loader.load();
            MainWindow controller = loader.getController();
            controller.stage = window;

            window.setTitle(TITLE);
            if (Theme.current() == Theme.FX98) {
                WindowFrame.decorate(window, content);
            } else {
                window.setScene(new Scene(content));
            }
            window.show();

            return controller;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Stage stage;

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

    /** Opens the simulated desktop; fx98 only (the demo compares fx98 with Windows Me). */
    @FXML
    private Button demoButton;

    @FXML
    private StatusBar statusBar;

    @FXML
    private StatusBarPane selectionPane;

    @FXML
    private StatusBarPane countPane;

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

        countPane.setText(ComponentCatalog.count() + " components");
        showTheme();
        showSelection(null);
    }

    /**
     * Applies the other theme and opens the browser again in a new window,
     * on the same page and scroll position: a stage's decorations (fx98's
     * frame or the system's) can't change once it is shown.
     */
    @FXML
    private void switchTheme() {
        Theme.current().other().apply();
        if (stage == null) {
            showTheme();
            rebuildPreview();
            return;
        }
        Stage next = new Stage();
        next.setX(stage.getX());
        next.setY(stage.getY());
        next.setWidth(stage.getWidth());
        next.setHeight(stage.getHeight());
        double scroll = scrollPosition();
        MainWindow reopened = showOn(next);
        reopened.select(componentTree.getSelectionModel().getSelectedItem(), scroll);
        stage.hide();
    }

    @FXML
    private void openDemo() {
        DemoDesktop.open();
    }

    /** Selects the item with the same value as {@code item} from another browser window. */
    private void select(TreeItem<Object> item, double scroll) {
        if (item == null) return;
        for (TreeItem<Object> group : componentTree.getRoot().getChildren()) {
            if (matches(group, item)) {
                componentTree.getSelectionModel().select(group);
                return;
            }
            for (TreeItem<Object> sample : group.getChildren()) {
                if (matches(sample, item)) {
                    componentTree.getSelectionModel().select(sample);
                    componentTree.scrollTo(componentTree.getRow(sample));
                    restoreScroll(scroll);
                    return;
                }
            }
        }
    }

    private static boolean matches(TreeItem<Object> a, TreeItem<Object> b) {
        return a.getValue().toString().equals(b.getValue().toString())
                && (a.getParent() == null) == (b.getParent() == null)
                && (a.getParent() == null || a.getParent().getValue().toString().equals(b.getParent().getValue().toString()));
    }

    /**
     * Builds the open sample page again, keeping its scroll position. A
     * control keeps the skin it was given when it was first styled: a theme's
     * -fx-skin (fx98's tab pane and choice box skins) only reaches controls
     * created after the theme was applied.
     */
    private void rebuildPreview() {
        double scroll = scrollPosition();
        showPreview(componentTree.getSelectionModel().getSelectedItem());
        restoreScroll(scroll);
    }

    private double scrollPosition() {
        return previewPane.getChildren().stream()
                .filter(ScrollPane.class::isInstance).map(ScrollPane.class::cast)
                .findFirst().map(ScrollPane::getVvalue).orElse(0.0);
    }

    private void restoreScroll(double position) {
        previewPane.getChildren().stream()
                .filter(ScrollPane.class::isInstance).map(ScrollPane.class::cast)
                .findFirst().ifPresent(scroll -> {
                    scroll.applyCss();
                    scroll.layout();
                    scroll.setVvalue(position);
                });
    }

    private void showTheme() {
        Theme theme = Theme.current();
        themeLabel.setText("Theme: " + theme.displayName());
        themeSwitch.setText("Switch to " + theme.other().displayName());
        demoButton.setDisable(theme != Theme.FX98);
    }

    private void showSelection(TreeItem<Object> item) {
        if (item != null && item.getValue() instanceof SampleItem sampleItem) {
            selectionPane.setText(sampleItem.sample().name() + " (" + item.getParent().getValue() + ")");
        } else if (item != null) {
            selectionPane.setText(item.getChildren().size() + " component(s) in " + item.getValue());
        } else {
            selectionPane.setText("Select a component in the tree to preview it.");
        }
    }

    private void showPreview(TreeItem<Object> item) {
        showSelection(item);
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
