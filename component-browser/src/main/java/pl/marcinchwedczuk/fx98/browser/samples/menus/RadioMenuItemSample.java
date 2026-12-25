package pl.marcinchwedczuk.fx98.browser.samples.menus;

import javafx.scene.Node;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import java.util.List;

import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.highlighted;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.menu;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.radios;

public class RadioMenuItemSample implements ComponentSample {
    private static final String[] VIEWS = { "Large Icons", "Small Icons", "List", "Details" };

    @Override
    public String name() {
        return "RadioMenuItem";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), RadioMenuItem.class);

        page.popups()
                .tile("One selected in a group", menu(views(-1, -1)))
                .tile("Highlighted, selected", highlighted("item", views(3, -1)))
                .tile("Highlighted, not selected", highlighted("item", views(1, -1)))
                .tile("Disabled", menu(views(-1, 3)))
                .tile("Disabled, highlighted", highlighted("item", views(3, 3)));

        return page.build();
    }

    /**
     * The view radio group with "Details" selected.
     *
     * @param idIndex       item that gets the id "item", or -1
     * @param disabledIndex item that is disabled, or -1
     */
    private static MenuItem[] views(int idIndex, int disabledIndex) {
        List<RadioMenuItem> items = radios(3, VIEWS);
        if (idIndex >= 0) {
            items.get(idIndex).setId("item");
        }
        if (disabledIndex >= 0) {
            items.get(disabledIndex).setDisable(true);
        }
        return items.toArray(MenuItem[]::new);
    }
}
