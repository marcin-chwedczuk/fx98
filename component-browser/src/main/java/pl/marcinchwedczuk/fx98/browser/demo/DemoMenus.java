package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Pane;

/** The demo desktop's menus, as in Windows Me (with OpenSails for Windows). Look only. */
final class DemoMenus {
    private DemoMenus() { }

    /** The desktop's right-click menu. */
    static ContextMenu desktopMenu(Runnable properties) {
        Menu activeDesktop = menu("Active _Desktop",
                check("Show _Web Content", false),
                new SeparatorMenuItem(),
                item("_Customize my Desktop..."),
                item("_Update Now"));
        Menu arrange = menu("Arrange _Icons",
                item("by _Name"),
                item("by _Type"),
                item("by _Size"),
                item("by _Date"),
                new SeparatorMenuItem(),
                check("_Auto Arrange", false));
        Menu newMenu = menu("Ne_w",
                item("_Folder"),
                item("_Shortcut"),
                new SeparatorMenuItem(),
                item("Text Document"),
                item("WordPad Document"),
                item("Bitmap Image"),
                item("Wave Sound"),
                item("Briefcase"));
        MenuItem paste = item("_Paste");
        paste.setDisable(true);
        MenuItem pasteShortcut = item("Paste _Shortcut");
        pasteShortcut.setDisable(true);
        MenuItem props = item("P_roperties");
        props.setOnAction(e -> properties.run());

        ContextMenu menu = new ContextMenu(
                activeDesktop,
                new SeparatorMenuItem(),
                arrange,
                item("_Line Up Icons"),
                item("R_efresh"),
                new SeparatorMenuItem(),
                paste,
                pasteShortcut,
                new SeparatorMenuItem(),
                newMenu,
                new SeparatorMenuItem(),
                props);
        menu.getStyleClass().add("desktop-menu");
        return menu;
    }

    /**
     * The Sails menu, like Windows Me's Start menu: 32px rows with large
     * icons (placeholders) next to a band with the product name.
     */
    /** What the Sails menu's items open. */
    record StartActions(Runnable displayProperties, Runnable wordPad, Runnable explorer,
                        Runnable calculator, Runnable paint, Runnable run, Runnable shutDown) { }

    static ContextMenu startMenu(StartActions actions) {
        MenuItem display = item("_Display");
        display.setOnAction(e -> actions.displayProperties().run());
        Menu settings = menu("_Settings",
                item("_Control Panel"),
                item("Dial-Up _Networking"),
                item("_Printers"),
                item("_Taskbar and Start Menu..."),
                item("_Folder Options..."),
                new SeparatorMenuItem(),
                display);
        MenuItem explorerItem = new MenuItem("OpenSails Explorer");
        explorerItem.setOnAction(e -> actions.explorer().run());
        MenuItem wordPadItem = new MenuItem("WordPad");
        wordPadItem.setOnAction(e -> actions.wordPad().run());
        MenuItem calculatorItem = new MenuItem("Calculator");
        calculatorItem.setOnAction(e -> actions.calculator().run());
        MenuItem paintItem = new MenuItem("Paint");
        paintItem.setOnAction(e -> actions.paint().run());
        MenuItem run = item("_Run...");
        run.setOnAction(e -> actions.run().run());
        MenuItem shutDown = item("Sh_ut Down...");
        shutDown.setOnAction(e -> actions.shutDown().run());
        Menu accessories = new Menu("Accessories", null,
                emptyFolder("Accessibility"),
                emptyFolder("Communications"),
                emptyFolder("Entertainment"),
                emptyFolder("System Tools"),
                new MenuItem("Address Book"),
                calculatorItem,
                new MenuItem("Imaging"),
                new MenuItem("Notepad"),
                paintItem,
                new MenuItem("Synchronize"),
                explorerItem,
                wordPadItem);
        ContextMenu menu = new ContextMenu(
                large(item("OpenSails Update"), SailsLogo.create(32)),
                new SeparatorMenuItem(),
                large(menu("_Programs", accessories, new MenuItem("Internet Explorer"), new MenuItem("Outlook Express"))),
                large(menu("_Documents", item("My Documents"))),
                large(settings),
                large(menu("Sear_ch", item("For _Files or Folders..."), item("On the _Internet..."))),
                large(item("_Help")),
                large(run),
                new SeparatorMenuItem(),
                large(item("_Log Off Sailor...")),
                large(shutDown));
        return StartMenuStrip.install(menu);
    }

    private static <T extends MenuItem> T large(T item) {
        return large(item, StartMenuIcon.placeholder());
    }

    /**
     * The icon in a 32x32 box: its column is exactly 32px (strokes may
     * overhang). The group, put at the box's top left, keeps an icon's own transforms
     * (a scale about its centre) inside the box.
     */
    private static <T extends MenuItem> T large(T item, Node icon) {
        Group drawn = new Group(icon);
        drawn.relocate(0, 0);
        Pane box = new Pane(drawn);
        box.setMinSize(32, 32);
        box.setPrefSize(32, 32);
        box.setMaxSize(32, 32);
        item.setGraphic(box);
        return item;
    }

    /** A Programs folder whose items are left out: Windows shows "(Empty)". */
    private static Menu emptyFolder(String text) {
        MenuItem empty = new MenuItem("(Empty)");
        empty.setDisable(true);
        return new Menu(text, null, empty);
    }

    static Menu menu(String text, MenuItem... items) {
        Menu menu = new Menu(text, null, items);
        menu.setMnemonicParsing(true);
        return menu;
    }

    static MenuItem item(String text) {
        MenuItem item = new MenuItem(text);
        item.setMnemonicParsing(true);
        return item;
    }

    /** An item with its shortcut shown (and working, though it does nothing). */
    static MenuItem item(String text, String accelerator) {
        MenuItem item = item(text);
        item.setAccelerator(KeyCombination.keyCombination(accelerator));
        return item;
    }

    static <T extends MenuItem> T disabled(T item) {
        item.setDisable(true);
        return item;
    }

    static CheckMenuItem check(String text, boolean selected) {
        CheckMenuItem item = new CheckMenuItem(text);
        item.setMnemonicParsing(true);
        item.setSelected(selected);
        return item;
    }
}
