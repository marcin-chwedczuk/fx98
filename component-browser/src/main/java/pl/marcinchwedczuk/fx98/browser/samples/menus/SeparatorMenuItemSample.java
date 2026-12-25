package pl.marcinchwedczuk.fx98.browser.samples.menus;

import javafx.scene.Node;
import javafx.scene.control.SeparatorMenuItem;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.item;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.menu;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.separator;

public class SeparatorMenuItemSample implements ComponentSample {
    @Override
    public String name() {
        return "SeparatorMenuItem";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), SeparatorMenuItem.class)
                .note("Windows 2000 draws a separator as an etched line: a dark line over a light one.");

        page.popups()
                .tile("Separators between groups", menu(
                        item("Undo"), separator(), item("Cut"), item("Copy"), item("Paste"),
                        separator(), item("Select All")))
                .tile("Two separators in a row", menu(item("Open"), separator(), separator(), item("Close")));

        return page.build();
    }
}
