package pl.marcinchwedczuk.fx98.browser.samples.menus;

import javafx.scene.Node;
import javafx.scene.control.MenuItem;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onDescendant;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.highlighted;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.item;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.menu;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.withAccelerator;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.withIcon;

public class MenuItemSample implements ComponentSample {
    @Override
    public String name() {
        return "MenuItem";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), MenuItem.class)
                .note("Menu items are not nodes: they are drawn by the menu's skin. Each tile is a menu "
                        + "shown inline; the highlighted row is the one the mouse would be over "
                        + "(keyboard navigation highlights a row the same way, without :hover).");

        page.popups()
                .tile("Normal", menu(item("Cut"), item("Copy"), item("Paste")))
                .tile("Highlighted (hover)", highlighted("copy", item("Cut"), item("copy", "Copy"), item("Paste")))
                .tile("Disabled", menu(item("Cut"), disabled(item("Copy")), item("Paste")))
                .tile("Disabled, highlighted", highlighted("copy",
                        item("Cut"), disabled(item("copy", "Copy")), item("Paste")))
                .tile("Disabled, with accelerator", menu(
                        withAccelerator(item("Cut"), "Shortcut+X"),
                        disabled(withAccelerator(item("Copy"), "Shortcut+C"))))
                .tile("With icons", menu(
                        withIcon(item("Cut"), FontAwesomeSolid.CUT),
                        withIcon(item("Copy"), FontAwesomeSolid.COPY),
                        withIcon(item("Paste"), FontAwesomeSolid.PASTE)))
                .tile("With accelerators", highlighted("copy",
                        withAccelerator(item("Cut"), "Shortcut+X"),
                        withAccelerator(item("copy", "Copy"), "Shortcut+C"),
                        withAccelerator(item("Paste"), "Shortcut+V")))
                .tile("Mnemonics shown (Alt held)", mnemonics());

        return page.build();
    }

    /** The label of each row shows its mnemonic underline, as when Alt is held. */
    private static Node mnemonics() {
        Node menu = menu(item("cut", "Cu_t"), item("copy", "_Copy"), item("paste", "_Paste"));
        for (String id : new String[] { "cut", "copy", "paste" }) {
            onDescendant(menu, "#" + id + " > .label", ForcedState::showingMnemonics);
        }
        return menu;
    }
}
