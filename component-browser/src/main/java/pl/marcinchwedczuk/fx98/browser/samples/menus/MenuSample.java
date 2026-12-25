package pl.marcinchwedczuk.fx98.browser.samples.menus;

import javafx.scene.Node;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import java.util.List;

import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.highlighted;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.item;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.menu;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.submenu;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.withIcon;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.withOpenSubmenu;

public class MenuSample implements ComponentSample {
    @Override
    public String name() {
        return "Menu";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Menu.class)
                .note("A Menu inside another menu is a submenu: its row shows an arrow and opens "
                        + "the submenu beside it. Menus in a menu bar are on the MenuBar page.");

        page.popups()
                .tile("Submenu, closed", menu(item("Open"), sendTo(), item("Delete")))
                .tile("Submenu, highlighted", highlighted("send-to", item("Open"), sendTo(), item("Delete")))
                .tile("Submenu, open", withOpenSubmenu("send-to",
                        List.of(item("Open"), sendTo(), item("Delete")), sendToItems()))
                .tile("Submenu, disabled", menu(item("Open"), disabled(sendTo()), item("Delete")))
                .tile("Submenu, disabled, highlighted", highlighted("send-to",
                        item("Open"), disabled(sendTo()), item("Delete")))
                .tile("Submenu with icon", menu(item("Open"),
                        withIcon(sendTo(), FontAwesomeSolid.SHARE), item("Delete")));

        return page.build();
    }

    private static Menu sendTo() {
        return submenu("send-to", "Send To", sendToItems().toArray(MenuItem[]::new));
    }

    private static List<MenuItem> sendToItems() {
        return List.of(
                withIcon(item("3½ Floppy (A:)"), FontAwesomeSolid.SAVE),
                withIcon(item("Desktop (create shortcut)"), FontAwesomeSolid.DESKTOP),
                withIcon(item("My Documents"), FontAwesomeSolid.FOLDER));
    }
}
