package pl.marcinchwedczuk.fx98.browser.samples.menus;

import javafx.scene.Node;
import javafx.scene.control.CheckMenuItem;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.check;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.highlighted;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.menu;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.withIcon;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.withId;

public class CheckMenuItemSample implements ComponentSample {
    @Override
    public String name() {
        return "CheckMenuItem";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), CheckMenuItem.class);

        page.popups()
                .tile("Checked and unchecked", menu(check("Status Bar", true), check("Toolbar", false)))
                .tile("Highlighted, checked", highlighted("item",
                        withId(check("Status Bar", true), "item"), check("Toolbar", false)))
                .tile("Highlighted, unchecked", highlighted("item",
                        check("Status Bar", true), withId(check("Toolbar", false), "item")))
                .tile("Disabled", menu(disabled(check("Status Bar", true)), disabled(check("Toolbar", false))))
                .tile("Disabled, highlighted", highlighted("item",
                        withId(disabled(check("Status Bar", true)), "item"), check("Toolbar", false)))
                .tile("Checked, with icon", menu(withIcon(check("Word Wrap", true), FontAwesomeSolid.ALIGN_LEFT),
                        check("Toolbar", false)));

        return page.build();
    }
}
