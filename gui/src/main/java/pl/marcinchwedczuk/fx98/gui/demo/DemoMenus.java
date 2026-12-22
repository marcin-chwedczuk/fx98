package pl.marcinchwedczuk.fx98.gui.demo;

import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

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

    /** The Sails (Start) menu. */
    static ContextMenu startMenu(Runnable displayProperties) {
        MenuItem display = item("_Display");
        display.setOnAction(e -> displayProperties.run());
        Menu settings = menu("_Settings",
                item("_Control Panel"),
                item("Dial-Up _Networking"),
                item("_Printers"),
                item("_Taskbar and Start Menu..."),
                item("_Folder Options..."),
                new SeparatorMenuItem(),
                display);
        ContextMenu menu = new ContextMenu(
                item("OpenSails Update"),
                new SeparatorMenuItem(),
                menu("_Programs", item("Accessories"), item("Internet Explorer"), item("Outlook Express")),
                menu("_Documents", item("My Documents")),
                settings,
                menu("S_earch", item("For _Files or Folders..."), item("On the _Internet...")),
                item("_Help"),
                item("_Run..."),
                new SeparatorMenuItem(),
                item("Sh_ut Down..."));
        menu.getStyleClass().add("start-menu");
        return menu;
    }

    private static Menu menu(String text, MenuItem... items) {
        Menu menu = new Menu(text, null, items);
        menu.setMnemonicParsing(true);
        return menu;
    }

    private static MenuItem item(String text) {
        MenuItem item = new MenuItem(text);
        item.setMnemonicParsing(true);
        return item;
    }

    private static CheckMenuItem check(String text, boolean selected) {
        CheckMenuItem item = new CheckMenuItem(text);
        item.setMnemonicParsing(true);
        item.setSelected(selected);
        return item;
    }
}
