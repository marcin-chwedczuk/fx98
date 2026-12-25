package pl.marcinchwedczuk.fx98.browser.samples.menus;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.PopupPreview;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import java.util.ArrayList;
import java.util.List;

import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.check;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.highlighted;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.item;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.menu;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.separator;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.submenu;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.withAccelerator;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.withIcon;

public class ContextMenuSample implements ComponentSample {
    @Override
    public String name() {
        return "ContextMenu";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ContextMenu.class)
                .note("Menus are shown inline here. The interactive section opens real popup menus.");

        page.popups()
                .tile("Desktop menu", menu(desktopItems()))
                .tile("Highlighted item", highlighted("refresh", desktopItems()))
                .tile("All item kinds", menu(allKinds()))
                .tile("Long menu (scroll arrows)", longMenu())
                .tile("Text field's built-in menu", textFieldMenu());

        page.interactive()
                .tile("Right-click the area, or the text field for its built-in menu", interactive());

        return page.build();
    }

    private static MenuItem[] desktopItems() {
        return new MenuItem[] {
                submenu("arrange", "Arrange Icons", item("by Name"), item("by Type"), item("by Size")),
                item("Line Up Icons"),
                separator(),
                item("refresh", "Refresh"),
                separator(),
                disabled(item("Paste")),
                disabled(item("Paste Shortcut")),
                separator(),
                submenu("new", "New", item("Folder"), item("Shortcut")),
                separator(),
                item("Properties")
        };
    }

    private static MenuItem[] allKinds() {
        return new MenuItem[] {
                withAccelerator(withIcon(item("Item with icon"), FontAwesomeSolid.COPY), "Shortcut+C"),
                disabled(item("Disabled item")),
                separator(),
                check("Check item", true),
                MenuTiles.radios(0, "Radio item").get(0),
                separator(),
                submenu("sub", "Submenu", item("Child"))
        };
    }

    /** A menu taller than its maximum height shows scroll arrows. */
    private static Node longMenu() {
        List<MenuItem> items = new ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            items.add(item("Font size " + (6 + i)));
        }
        Node menu = menu(items.toArray(MenuItem[]::new));
        // Limit the menu's height, like a screen edge would.
        ((Region) menu.lookup(".context-menu")).setMaxHeight(150);
        return menu;
    }

    /** The menu a TextField shows on right-click, owned by the text field. */
    private static Node textFieldMenu() {
        return PopupPreview.contextMenu(new TextField(), List.of(
                item("Undo"), item("Redo"), separator(),
                item("Cut"), item("Copy"), item("Paste"), item("Delete"), separator(),
                item("Select All")));
    }

    private static Node interactive() {
        Label area = new Label("Right-click here");
        StackPane target = new StackPane(area);
        target.setPrefSize(260, 90);
        target.setPadding(new Insets(8));
        target.setAlignment(Pos.CENTER);
        target.getStyleClass().add("contextMenuTarget");
        target.setStyle("-fx-border-color: gray; -fx-border-style: dashed;");

        ContextMenu menu = new ContextMenu(desktopItems());
        target.setOnContextMenuRequested(e -> menu.show(target, e.getScreenX(), e.getScreenY()));

        TextField field = new TextField("Right-click me for the text menu");
        field.setPrefColumnCount(24);
        return new VBox(10, target, field);
    }
}
