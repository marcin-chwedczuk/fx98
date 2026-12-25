package pl.marcinchwedczuk.fx98.browser.samples.menus;

import javafx.scene.Node;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.PopupPreview;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.frozen;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onDescendant;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.showing;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.check;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.item;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.separator;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.withAccelerator;

public class MenuBarSample implements ComponentSample {
    private static final String[] MENUS = { "File", "Edit", "View", "Help" };
    private static final int FILE = 0;
    private static final int EDIT = 1;

    @Override
    public String name() {
        return "MenuBar";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), MenuBar.class)
                .note("A MenuBar listens to keys on the whole window (Alt, F10, arrows), so the static "
                        + "tiles use a copy of its node structure instead: .menu-bar > .container > "
                        + ".menu-button.menu, the selectors a theme uses. Alt or F10 highlights the "
                        + "first menu the same way as the mouse. Try mnemonics (Alt) on the live bar.");

        page.states()
                .tile("Normal", staticBar(-1, null))
                .tile("\"File\" highlighted (hover, Alt or F10)", staticBar(FILE, ForcedState::hovered))
                .tile("\"Edit\" open", staticBar(EDIT, MenuBarSample::open))
                .tile("\"Edit\" disabled", staticBar(EDIT, ForcedState::disabled))
                .tile("Disabled", disabled(staticBar(-1, null)));

        page.popups()
                .tile("\"File\" menu open, \"Recent Files\" highlighted", fileMenuOpen());

        page.interactive()
                .tile("Menu bar (Alt or F10 activates it on Windows)", liveBar());

        return page.build();
    }

    /** An open menu's button: showing, and the mouse is over it. */
    private static Node open(Node button) {
        return showing(hovered(button));
    }

    /**
     * The node structure MenuBarSkin builds, without its window-wide key
     * handling: a .menu-bar region, a .container box, and a menu button per
     * menu with the classes of MenuBarSkin's buttons. The buttons have no
     * items or mnemonics, so they register nothing on the scene.
     *
     * @param index menu to put into {@code state}, or -1
     */
    static HBox staticBar(int index, UnaryOperator<Node> state) {
        HBox container = new HBox();
        container.getStyleClass().setAll("container");
        for (int i = 0; i < MENUS.length; i++) {
            MenuButton button = new MenuButton(MENUS[i]);
            button.setMnemonicParsing(false);
            button.getStyleClass().add("menu");
            if (i == index) {
                state.apply(button);
            }
            container.getChildren().add(button);
        }
        HBox bar = new HBox(container);
        bar.getStyleClass().setAll("menu-bar");
        bar.setPrefWidth(300);
        bar.setMinWidth(300);
        return bar;
    }

    private static MenuBar liveBar() {
        MenuBar bar = new MenuBar(
                new Menu("_File", null, MenuTiles.fileMenuItems().toArray(MenuItem[]::new)),
                new Menu("_Edit", null,
                        MenuTiles.disabled(withAccelerator(item("Undo"), "Shortcut+Z")),
                        separator(),
                        withAccelerator(item("Cut"), "Shortcut+X"),
                        withAccelerator(item("Copy"), "Shortcut+C"),
                        withAccelerator(item("Paste"), "Shortcut+V")),
                new Menu("_View", null, viewItems().toArray(MenuItem[]::new)),
                new Menu("_Help", null, item("Help Topics"), separator(), item("About fx98...")));
        bar.setPrefWidth(300);
        bar.setMinWidth(300);
        return bar;
    }

    private static List<MenuItem> viewItems() {
        List<MenuItem> items = new ArrayList<>(List.of(check("Status Bar", true), separator()));
        items.addAll(MenuTiles.radios(3, "Large Icons", "Small Icons", "List", "Details"));
        return items;
    }

    /**
     * A static bar with "File" open and the File menu shown inline under it.
     * The dropdown's CSS ancestors are those of a real one: the menu bar, its
     * container and the open (showing, hovered) menu button.
     */
    private static Node fileMenuOpen() {
        HBox bar = frozen(staticBar(FILE, MenuBarSample::open));
        Node dropdown = PopupPreview.contextMenu(
                new String[] { "menu-bar", "container", "menu-button menu:showing:hover" },
                MenuTiles.fileMenuItems(), menu -> { });
        return new VBox(bar, onDescendant(dropdown, "#recent", MenuTiles::highlight));
    }
}
