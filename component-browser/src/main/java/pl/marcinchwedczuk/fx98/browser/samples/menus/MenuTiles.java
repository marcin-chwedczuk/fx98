package pl.marcinchwedczuk.fx98.browser.samples.menus;

import javafx.scene.Node;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.HBox;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.PopupPreview;

import java.util.ArrayList;
import java.util.List;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onDescendant;

/**
 * Builds inline menus for the menu samples.
 *
 * <p>A menu item is highlighted when the mouse is over it: its row in the
 * menu is hovered and takes focus. Rows copy their item's id, so
 * {@link #highlighted} forces {@code :hover} and {@code :focused} on the row
 * of the item with a given id.
 */
final class MenuTiles {
    private MenuTiles() { }

    /** An inline context menu; no item highlighted. */
    static Node menu(MenuItem... items) {
        return PopupPreview.contextMenu(null, List.of(items));
    }

    /** An inline context menu with the row of item {@code id} highlighted, as under the mouse. */
    static Node highlighted(String id, MenuItem... items) {
        return onDescendant(menu(items), "#" + id, MenuTiles::highlight);
    }

    /** What the mouse does to a menu row. */
    static Node highlight(Node row) {
        return ForcedState.focusedByMouse(ForcedState.hovered(row));
    }

    /**
     * A menu with its submenu open next to it, like a real cascading menu.
     *
     * <p>While a submenu is open, its Menu gets the {@code showing} style class
     * (copied to its row and label) and its row is highlighted and
     * {@code :selected}. The submenu's CSS owner is that row, inside the parent menu.
     */
    static Node withOpenSubmenu(String submenuId, List<MenuItem> items, List<MenuItem> submenuItems) {
        items.stream()
                .filter(item -> submenuId.equals(item.getId()))
                .forEach(item -> item.getStyleClass().add("showing"));
        Node menu = onDescendant(PopupPreview.contextMenu(null, items), "#" + submenuId,
                row -> ForcedState.selected(highlight(row)));
        Node submenu = PopupPreview.contextMenu(
                new String[] { "context-menu", "menu-item menu showing:focused:hover:selected" },
                submenuItems, m -> { });
        HBox box = new HBox(menu, submenu);
        box.setFillHeight(false);
        // A submenu opens level with its row; close enough for a preview.
        submenu.setTranslateY(24);
        return box;
    }

    static MenuItem item(String text) {
        return new MenuItem(text);
    }

    static MenuItem item(String id, String text) {
        MenuItem item = new MenuItem(text);
        item.setId(id);
        return item;
    }

    static MenuItem withIcon(MenuItem item, FontAwesomeSolid icon) {
        item.setGraphic(new FontIcon(icon));
        return item;
    }

    static MenuItem withAccelerator(MenuItem item, String accelerator) {
        item.setAccelerator(KeyCombination.keyCombination(accelerator));
        return item;
    }

    static <T extends MenuItem> T disabled(T item) {
        item.setDisable(true);
        return item;
    }

    static <T extends MenuItem> T withId(T item, String id) {
        item.setId(id);
        return item;
    }

    static CheckMenuItem check(String text, boolean checked) {
        CheckMenuItem item = new CheckMenuItem(text);
        item.setSelected(checked);
        return item;
    }

    /** Radio items in one group; the item at {@code selected} is chosen. */
    static List<RadioMenuItem> radios(int selected, String... texts) {
        ToggleGroup group = new ToggleGroup();
        List<RadioMenuItem> items = new ArrayList<>();
        for (int i = 0; i < texts.length; i++) {
            RadioMenuItem item = new RadioMenuItem(texts[i]);
            item.setToggleGroup(group);
            item.setSelected(i == selected);
            items.add(item);
        }
        return items;
    }

    static SeparatorMenuItem separator() {
        return new SeparatorMenuItem();
    }

    static Menu submenu(String id, String text, MenuItem... items) {
        Menu menu = new Menu(text, null, items);
        menu.setId(id);
        return menu;
    }

    /** A typical File menu; fresh items each call, as a MenuItem can be in one menu only. */
    static List<MenuItem> fileMenuItems() {
        return List.of(
                withAccelerator(withIcon(item("New"), FontAwesomeSolid.FILE), "Shortcut+N"),
                withAccelerator(withIcon(item("Open..."), FontAwesomeSolid.FOLDER_OPEN), "Shortcut+O"),
                withAccelerator(item("Save"), "Shortcut+S"),
                disabled(item("Save As...")),
                separator(),
                submenu("recent", "Recent Files", item("readme.txt"), item("boot.ini")),
                separator(),
                item("Exit"));
    }
}
