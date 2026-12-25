package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.collections.FXCollections;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;
import pl.marcinchwedczuk.fx98.controls.StatusBar;
import pl.marcinchwedczuk.fx98.controls.StatusBarPane;

import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.check;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.disabled;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.item;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.menu;

/**
 * Windows Me's WordPad with an empty document: its menus, its toolbar and
 * format bar (MFC's raised buttons, docked) and its status bar, as in a
 * screenshot of Me. Look only; the ruler is left out (View > Ruler off).
 */
final class WordPad {
    static final String TITLE = "Document - WordPad";
    /** Windows Me's default WordPad window on an 800x600 screen. */
    static final double X = 4, Y = 6, WIDTH = 768, HEIGHT = 537;

    private WordPad() { }

    static MdiWindow create() {
        VBox bars = new VBox(menuBar(), dockRow(standardBar()), dockRow(formatBar()));

        TextArea document = new TextArea();
        document.setFont(Font.font("Times New Roman", 13.333));
        document.setWrapText(true);

        // MFC's status bar: 16px panes (Explorer's are 18px), ending before
        // the size grip (Explorer's last pane runs under it).
        StatusBarPane help = statusPane("For Help, press F1", 0);
        help.getStyleClass().add("no-borders");
        help.setGrow(true);
        StatusBarPane gripRoom = statusPane("", 16);
        gripRoom.getStyleClass().add("no-borders");

        MdiWindow window = new MdiWindow(TITLE, new BorderPane(document, bars, null, new StatusBar(help, statusPane("", 27), statusPane("", 31), gripRoom), null));
        window.setIcon(new PixelIcon(WordPadIcons.APP));
        window.setBounds(X, Y, WIDTH, HEIGHT);
        return window;
    }

    private static StatusBarPane statusPane(String text, double width) {
        StatusBarPane pane = new StatusBarPane(text);
        if (width > 0) pane.setPrefWidth(width);
        // Through the properties: Region's setters keep a value in a plain
        // field until the property exists, and the theme's CSS then wins.
        pane.minHeightProperty().set(16);
        pane.prefHeightProperty().set(16);
        return pane;
    }

    private static MenuBar menuBar() {
        Menu file = menu("_File",
                item("_New...", "Ctrl+N"),
                item("_Open...", "Ctrl+O"),
                item("_Save", "Ctrl+S"),
                item("Save _As..."),
                new SeparatorMenuItem(),
                item("_Print...", "Ctrl+P"),
                item("Print Pre_view"),
                item("Page Set_up..."),
                new SeparatorMenuItem(),
                disabled(item("Recent File")),
                new SeparatorMenuItem(),
                item("Sen_d..."),
                new SeparatorMenuItem(),
                item("E_xit"));
        Menu edit = menu("_Edit",
                disabled(item("_Undo", "Ctrl+Z")),
                new SeparatorMenuItem(),
                disabled(item("Cu_t", "Ctrl+X")),
                disabled(item("_Copy", "Ctrl+C")),
                disabled(item("_Paste", "Ctrl+V")),
                disabled(item("Paste _Special...")),
                disabled(item("Cle_ar", "Delete")),
                item("Select A_ll", "Ctrl+A"),
                new SeparatorMenuItem(),
                disabled(item("_Find...", "Ctrl+F")),
                disabled(item("Find _Next", "F3")),
                disabled(item("R_eplace...", "Ctrl+H")),
                new SeparatorMenuItem(),
                disabled(item("Lin_ks...")),
                disabled(item("Object P_roperties", "Alt+Enter")),
                disabled(item("_Object")));
        Menu view = menu("_View",
                check("_Toolbar", true),
                check("_Format Bar", true),
                check("_Ruler", false),
                check("_Status Bar", true),
                new SeparatorMenuItem(),
                item("_Options..."));
        Menu insert = menu("_Insert",
                item("_Date and Time..."),
                item("_Object..."));
        Menu format = menu("F_ormat",
                item("_Font..."),
                item("_Bullet Style"),
                item("_Paragraph..."),
                item("_Tabs..."));
        Menu help = menu("_Help",
                item("_Help Topics"),
                new SeparatorMenuItem(),
                item("_About WordPad"));
        return MenuMnemonics.alwaysShown(new MenuBar(file, edit, view, insert, format, help));
    }

    private static ToolBar standardBar() {
        return dockedBar(
                button(WordPadIcons.NEW, "New"),
                button(WordPadIcons.OPEN, "Open"),
                button(WordPadIcons.SAVE, "Save"),
                gap(),
                button(WordPadIcons.PRINT, "Print"),
                button(WordPadIcons.PREVIEW, "Print Preview"),
                gap(),
                greyed(button(WordPadIcons.FIND, "Find")),
                gap(),
                greyed(button(WordPadIcons.CUT, "Cut")),
                greyed(button(WordPadIcons.COPY, "Copy")),
                greyed(button(WordPadIcons.PASTE, "Paste")),
                greyed(button(WordPadIcons.UNDO, "Undo")),
                gap(),
                button(WordPadIcons.DATE, "Date/Time"));
    }

    private static ToolBar formatBar() {
        ComboBox<String> font = new ComboBox<>(FXCollections.observableArrayList(
                "Arial", "Courier New", "Tahoma", "Times New Roman", "Times New Roman (Central European)",
                "Verdana"));
        font.setEditable(true);
        font.setValue("Times New Roman (Central European)");
        font.setPrefWidth(240);
        ComboBox<String> size = new ComboBox<>(FXCollections.observableArrayList(
                "8", "9", "10", "11", "12", "14", "16", "18", "20", "22", "24", "26", "28", "36", "48", "72"));
        size.setEditable(true);
        size.setValue("10");
        size.setPrefWidth(50);

        ToggleGroup alignment = new ToggleGroup();
        ToggleButton left = toggle(WordPadIcons.ALIGN_LEFT, "Align Left");
        left.setToggleGroup(alignment);
        left.setSelected(true);
        ToggleButton center = toggle(WordPadIcons.ALIGN_CENTER, "Center");
        center.setToggleGroup(alignment);
        ToggleButton right = toggle(WordPadIcons.ALIGN_RIGHT, "Align Right");
        right.setToggleGroup(alignment);

        return dockedBar(
                font,
                gap(),
                size,
                gap(),
                toggle(WordPadIcons.BOLD, "Bold"),
                toggle(WordPadIcons.ITALIC, "Italic"),
                toggle(WordPadIcons.UNDERLINE, "Underline"),
                button(WordPadIcons.COLOR, "Color"),
                gap(),
                left,
                center,
                right,
                gap(),
                toggle(WordPadIcons.BULLETS, "Bullets"));
    }

    /**
     * A row of the frame's dock: the bar at its width, then the etched line
     * under the menu bar running on to the window's edge (an empty
     * Explorer-style tool bar).
     */
    private static HBox dockRow(ToolBar bar) {
        ToolBar rest = new ToolBar();
        rest.setMinWidth(0);
        HBox.setHgrow(rest, Priority.ALWAYS);
        bar.setMinWidth(ToolBar.USE_PREF_SIZE);
        return new HBox(bar, rest);
    }

    private static ToolBar dockedBar(Node... items) {
        ToolBar bar = new ToolBar(items);
        bar.getStyleClass().addAll("raised", "docked");
        return bar;
    }

    private static Button button(String[] icon, String tip) {
        return tool(new Button(), icon, tip);
    }

    private static ToggleButton toggle(String[] icon, String tip) {
        return tool(new ToggleButton(), icon, tip);
    }

    private static <T extends ButtonBase> T tool(T button, String[] icon, String tip) {
        button.setGraphic(new PixelIcon(icon));
        button.setTooltip(new Tooltip(tip));
        button.setFocusTraversable(false);
        return button;
    }

    private static <T extends Node> T greyed(T node) {
        node.setDisable(true);
        return node;
    }

    /** The blank 8px between groups of buttons. */
    private static Node gap() {
        return new Separator(Orientation.VERTICAL);
    }
}
