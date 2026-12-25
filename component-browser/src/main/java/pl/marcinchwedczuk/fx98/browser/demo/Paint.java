package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;
import pl.marcinchwedczuk.fx98.controls.StatusBar;
import pl.marcinchwedczuk.fx98.controls.StatusBarPane;

import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.check;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.disabled;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.item;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.menu;

/**
 * Windows Me's Paint, look only, measured on Me: the tool box (sixteen
 * 25x25 tools, the pencil chosen, and the empty tool options well), the grey
 * workspace with the white picture and its resize handles, the colour box
 * and the status bar. Me's window was larger than the demo's screen: the
 * window is smaller, its parts are Me's sizes. Nothing draws.
 */
final class Paint {
    static final String TITLE = "untitled - Paint";
    static final double X = 16, Y = 10, WIDTH = 760, HEIGHT = 548;

    /** Me's picture size (it follows the screen's). */
    private static final double PICTURE_WIDTH = 470, PICTURE_HEIGHT = 342;
    private static final double TOOL = 25;
    private static final int PENCIL = 6;

    /** Paint's 28 colours, as on Windows Me, top row then bottom row. */
    private static final String[] PALETTE = {
            "#000000", "#808080", "#800000", "#808000", "#008000", "#008080", "#000080",
            "#800080", "#808040", "#004040", "#0080ff", "#004080", "#8000ff", "#804000",
            "#ffffff", "#c0c0c0", "#ff0000", "#ffff00", "#00ff00", "#00ffff", "#0000ff",
            "#ff00ff", "#ffff80", "#00ff80", "#80ffff", "#8080ff", "#ff0080", "#ff8040" };

    private Paint() { }

    static MdiWindow create() {
        HBox middle = new HBox(toolBox(), workspace());
        HBox.setHgrow(middle.getChildren().get(1), Priority.ALWAYS);

        VBox bottom = new VBox(colorBox(), statusBar());
        MenuBar menus = menuBar();
        BorderPane client = new BorderPane(middle, menus, null, bottom, null);
        BorderPane.setMargin(menus, new Insets(0, 0, 1, 0));
        client.getStyleClass().add("paint");

        MdiWindow window = new MdiWindow(TITLE, client);
        window.setIcon(PaintIcons.app16().icon());
        window.setBounds(X, Y, WIDTH, HEIGHT);
        return window;
    }

    // ---- Tool box ----

    /** Two columns of tools under an etched line, and the tool options well. */
    private static Node toolBox() {
        DialogPage box = new DialogPage();
        box.getStyleClass().add("tool-box");
        box.setMinWidth(57);
        box.setPrefWidth(57);
        ToggleGroup tools = new ToggleGroup();
        Pix[] icons = PaintIcons.tools();
        for (int i = 0; i < icons.length; i++) {
            ToggleButton tool = new ToggleButton(null, icons[i].icon());
            tool.setToggleGroup(tools);
            tool.setFocusTraversable(false);
            tool.getStyleClass().add("tool");
            tool.setSelected(i == PENCIL);
            box.at(tool, 4 + (i % 2) * TOOL, (i / 2) * TOOL, TOOL, TOOL);
        }
        // As in Paint, the menu bar's etched line is drawn over the first
        // row of tools: their top two rows are hidden under it.
        Region line = new Region();
        line.getStyleClass().add("etched-line");
        line.setMouseTransparent(true);
        box.at(line, 0, 0, 57, 2);
        Region options = new Region();
        options.getStyleClass().add("tool-options");
        box.at(options, 8, 203, 42, 67);
        return box;
    }

    // ---- Workspace ----

    /** The app workspace grey in a sunken edge, the picture 3px in, its handles around it. */
    private static Node workspace() {
        Pane workspace = new Pane();
        workspace.getStyleClass().add("paint-workspace");
        workspace.setMinSize(0, 0);
        double x = 5, y = 5, w = PICTURE_WIDTH, h = PICTURE_HEIGHT;
        Region picture = new Region();
        picture.getStyleClass().add("paint-picture");
        picture.resizeRelocate(x, y, w, h);
        picture.setManaged(false);
        workspace.getChildren().add(picture);
        double midX = x + Math.floor(w / 2) - 1, midY = y + Math.floor(h / 2) - 1;
        // Only the right and bottom handles resize the picture: they are filled.
        handle(workspace, x - 3, y - 3, false);
        handle(workspace, midX, y - 3, false);
        handle(workspace, x + w, y - 3, false);
        handle(workspace, x - 3, midY, false);
        handle(workspace, x + w, midY, true);
        handle(workspace, x - 3, y + h, false);
        handle(workspace, midX, y + h, true);
        handle(workspace, x + w, y + h, true);
        return workspace;
    }

    private static void handle(Pane workspace, double x, double y, boolean active) {
        Region handle = new Region();
        handle.getStyleClass().addAll("picture-handle", active ? "active" : "inactive");
        handle.resizeRelocate(x, y, 3, 3);
        handle.setManaged(false);
        workspace.getChildren().add(handle);
    }

    // ---- Colour box ----

    /** The foreground and background colours over a dither, then the palette's wells. */
    private static Node colorBox() {
        DialogPage box = new DialogPage();
        box.getStyleClass().add("color-box");
        box.setMinHeight(47);
        box.setPrefHeight(47);

        Region current = new Region();
        current.getStyleClass().add("current-colors");
        box.at(current, 0, 7, 30, 32);
        Region dither = new Region();
        dither.setBackground(new Background(new BackgroundFill(whiteDither(), null, null)));
        dither.setMouseTransparent(true);
        box.at(dither, 2, 9, 26, 28);
        box.at(swatch("#ffffff"), 11, 19, 15, 15);
        box.at(swatch("#000000"), 3, 12, 16, 16);

        for (int i = 0; i < PALETTE.length; i++) {
            Region well = new Region();
            well.getStyleClass().add("color-well");
            well.setStyle("-paint-color: " + PALETTE[i] + ";");
            box.at(well, 31 + (i % 14) * 16, 7 + (i / 14) * 16, 16, 16);
        }
        return box;
    }

    /** A colour in a thin raised frame with a 2px face margin. */
    private static Region swatch(String color) {
        Region swatch = new Region();
        swatch.getStyleClass().add("current-color");
        swatch.setStyle("-paint-color: " + color + ";");
        return swatch;
    }

    /** White on every other pixel, clear between: over the face, Windows' 50% dither. */
    private static ImagePattern whiteDither() {
        WritableImage image = new WritableImage(2, 2);
        image.getPixelWriter().setColor(0, 0, Color.WHITE);
        image.getPixelWriter().setColor(1, 1, Color.WHITE);
        return new ImagePattern(image, 0, 0, 2, 2, false);
    }

    // ---- Status bar ----

    private static Node statusBar() {
        StatusBarPane help = pane("For Help, click Help Topics on the Help Menu.", 0);
        help.setGrow(true);
        StatusBarPane gripRoom = pane("", 16);
        gripRoom.getStyleClass().add("no-borders");
        Region line = new Region();
        line.getStyleClass().add("etched-line");
        return new VBox(line, new StatusBar(help, pane("", 117), pane("", 117), gripRoom));
    }

    private static StatusBarPane pane(String text, double width) {
        StatusBarPane pane = new StatusBarPane(text);
        if (width > 0) pane.setPrefWidth(width);
        // Through the properties: Region's setters keep a value in a plain
        // field until the property exists, and the theme's CSS then wins.
        pane.minHeightProperty().set(21);
        pane.prefHeightProperty().set(21);
        return pane;
    }

    // ---- Menus ----

    private static MenuBar menuBar() {
        Menu file = menu("_File",
                item("_New", "Ctrl+N"),
                item("_Open...", "Ctrl+O"),
                item("_Save", "Ctrl+S"),
                item("Save _As..."),
                new SeparatorMenuItem(),
                item("Print Pre_view"),
                item("Page Se_tup..."),
                item("_Print...", "Ctrl+P"),
                new SeparatorMenuItem(),
                item("S_end..."),
                new SeparatorMenuItem(),
                disabled(item("Set As _Wallpaper (Tiled)")),
                disabled(item("Set As Wa_llpaper (Centered)")),
                new SeparatorMenuItem(),
                disabled(item("Recent File")),
                new SeparatorMenuItem(),
                item("E_xit", "Alt+F4"));
        Menu edit = menu("_Edit",
                disabled(item("_Undo", "Ctrl+Z")),
                disabled(item("_Repeat", "F4")),
                new SeparatorMenuItem(),
                disabled(item("Cu_t", "Ctrl+X")),
                disabled(item("_Copy", "Ctrl+C")),
                item("_Paste", "Ctrl+V"),
                disabled(item("C_lear Selection", "Delete")),
                item("Select _All", "Ctrl+A"),
                new SeparatorMenuItem(),
                disabled(item("C_opy To...")),
                item("Paste _From..."));
        Menu zoom = menu("_Zoom",
                item("_Normal Size", "Ctrl+Page Up"),
                item("_Large Size", "Ctrl+Page Down"),
                item("C_ustom..."),
                new SeparatorMenuItem(),
                disabled(item("Show _Grid", "Ctrl+G")),
                disabled(item("Show T_humbnail")));
        Menu view = menu("_View",
                check("_Tool Box", true),
                check("_Color Box", true),
                check("_Status Bar", true),
                disabled(check("T_ext Toolbar", false)),
                new SeparatorMenuItem(),
                zoom,
                item("_View Bitmap", "Ctrl+F"));
        view.getItems().get(0).setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+T"));
        view.getItems().get(1).setAccelerator(javafx.scene.input.KeyCombination.keyCombination("Ctrl+L"));
        Menu image = menu("_Image",
                item("_Flip/Rotate...", "Ctrl+R"),
                item("_Stretch/Skew...", "Ctrl+W"),
                item("_Invert Colors", "Ctrl+I"),
                item("_Attributes...", "Ctrl+E"),
                item("_Clear Image", "Ctrl+Shift+N"),
                check("_Draw Opaque", true));
        Menu colors = menu("_Colors", item("_Edit Colors..."));
        Menu help = menu("_Help", item("_Help Topics"), new SeparatorMenuItem(), item("_About Paint"));
        return MenuMnemonics.alwaysShown(new MenuBar(file, edit, view, image, colors, help));
    }
}
