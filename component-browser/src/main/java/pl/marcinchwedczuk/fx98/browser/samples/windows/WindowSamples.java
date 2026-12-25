package pl.marcinchwedczuk.fx98.browser.samples.windows;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Window;
import pl.marcinchwedczuk.fx98.controls.StatusBar;
import pl.marcinchwedczuk.fx98.controls.StatusBarPane;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;

/** Shared pieces of the window samples. */
final class WindowSamples {
    private WindowSamples() { }

    /** A 16x16 placeholder icon: a little window (the theme ships no icons). */
    static Node windowIcon() {
        Rectangle body = new Rectangle(1, 2, 14, 12);
        body.setFill(Color.WHITE);
        body.setStroke(Color.BLACK);
        body.setStrokeWidth(1);
        body.setX(1.5);
        body.setY(2.5);
        body.setWidth(13);
        body.setHeight(11);
        Rectangle bar = new Rectangle(2, 3, 12, 3);
        bar.setFill(Color.web("#000080"));
        return sized(new Group(body, bar));
    }

    /** A 16x16 placeholder document icon. */
    static Node documentIcon() {
        Rectangle page = new Rectangle(3.5, 1.5, 9, 13);
        page.setFill(Color.WHITE);
        page.setStroke(Color.BLACK);
        Rectangle l1 = new Rectangle(5, 4, 6, 1);
        Rectangle l2 = new Rectangle(5, 6, 6, 1);
        Rectangle l3 = new Rectangle(5, 8, 6, 1);
        Rectangle l4 = new Rectangle(5, 10, 4, 1);
        for (Rectangle l : new Rectangle[] {l1, l2, l3, l4}) l.setFill(Color.web("#808080"));
        return sized(new Group(page, l1, l2, l3, l4));
    }

    private static Node sized(Group g) {
        g.setManaged(true);
        Rectangle bounds = new Rectangle(0, 0, 16, 16);
        bounds.setFill(Color.TRANSPARENT);
        g.getChildren().addFirst(bounds);
        return g;
    }

    static Menu menu(String text, MenuItem... items) {
        return new Menu(text, null, items);
    }

    static MenuItem item(String text) {
        return new MenuItem(text);
    }

    /** An Explorer-like client area: menu bar, folder tree, file list and status bar. */
    static BorderPane explorerContent(boolean withStatusBar) {
        MenuBar menuBar = new MenuBar(
                menu("_File", item("_Open"), item("_Delete"), new SeparatorMenuItem(), item("_Close")),
                menu("_Edit", item("_Undo"), new SeparatorMenuItem(), item("Cu_t"), item("_Copy"), item("_Paste")),
                menu("_View", item("_Refresh")),
                menu("_Help", item("_About")));

        TreeItem<String> desktop = new TreeItem<>("Desktop");
        TreeItem<String> docs = new TreeItem<>("My Documents");
        docs.getChildren().addAll(new TreeItem<>("My Music"), new TreeItem<>("My Pictures"), new TreeItem<>("vb"));
        docs.setExpanded(true);
        desktop.getChildren().addAll(docs, new TreeItem<>("My Computer"), new TreeItem<>("Recycle Bin"));
        desktop.setExpanded(true);
        TreeView<String> tree = new TreeView<>(desktop);
        tree.getSelectionModel().select(docs);

        ListView<String> files = new ListView<>();
        files.getItems().addAll("My Music", "My Pictures", "vb", "doc.html");

        SplitPane split = new SplitPane(tree, files);
        split.setDividerPositions(0.35);

        BorderPane content = new BorderPane(split);
        content.setTop(menuBar);
        if (withStatusBar) content.setBottom(explorerStatusBar());
        return content;
    }

    static StatusBar explorerStatusBar() {
        StatusBarPane objects = new StatusBarPane("4 object(s) (Disk free space: 15,1 GB)");
        objects.setGrow(true);
        StatusBarPane size = new StatusBarPane("13 bytes");
        size.setPrefWidth(76);
        StatusBarPane zone = new StatusBarPane("My Computer");
        zone.setPrefWidth(150);
        return new StatusBar(objects, size, zone);
    }

    /** A frame shown inline in a tile, at a fixed size. */
    static WindowFrame inlineFrame(WindowFrame frame, double width, double height) {
        frame.setPrefSize(width, height);
        frame.setMinSize(width, height);
        frame.setMaxSize(width, height);
        return frame;
    }

    /** Takes a never-shown stage's frame out of its scene, to show it inline. */
    static WindowFrame detach(WindowFrame frame) {
        Scene scene = frame.getScene();
        if (scene != null && scene.getRoot() == frame) scene.setRoot(new Group());
        frame.setActive(true);
        return frame;
    }

    static Window ownerOf(Node node) {
        return node.getScene() == null ? null : node.getScene().getWindow();
    }

    static Region spacer() {
        Region r = new Region();
        r.setMinSize(0, 0);
        return r;
    }
}
