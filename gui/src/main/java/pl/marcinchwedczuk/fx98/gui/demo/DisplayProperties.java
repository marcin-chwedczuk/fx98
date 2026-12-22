package pl.marcinchwedczuk.fx98.gui.demo;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.Spinner;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.gui.samples.ForcedState;
import pl.marcinchwedczuk.fx98.gui.samples.MnemonicPreview;

/**
 * Windows Me's Display Properties, look only: its six pages with their
 * controls where Me puts them (measured on Me screenshots, in the dialog's
 * client coordinates). The monitor and other pictures are left out, their
 * places left empty. OK, Cancel and the close button close it.
 *
 * <p>As in Windows Me, mnemonics are underlined without Alt. The look is the
 * fx98 controls' own; the demo's style sheet adds only the preview's
 * desktop colour and the colour sample.
 */
final class DisplayProperties {
    /** The dialog's client area and outer size (a 3px frame, an 18px caption and a 1px line). */
    static final double CLIENT_WIDTH = 398;
    static final double CLIENT_HEIGHT = 423;
    static final double WIDTH = CLIENT_WIDTH + 6;
    static final double HEIGHT = CLIENT_HEIGHT + 25;

    private final Pane client = new Pane();
    private final MdiWindow window = new MdiWindow("Display Properties", client);
    private final TabPane tabs = new TabPane();

    private DisplayProperties() {
        client.getStyleClass().add("display-properties");
        client.setPrefSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        client.setMinSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        client.setMaxSize(CLIENT_WIDTH, CLIENT_HEIGHT);

        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().addAll(
                new Tab("Background", background()),
                new Tab("Screen Saver", screenSaver()),
                new Tab("Appearance", appearance()),
                new Tab("Effects", effects()),
                new Tab("Web", web()),
                new Tab("Settings", settings()));
        tabs.setPrefSize(386, 380);
        tabs.relocate(6, 7);

        Button ok = button("OK", 155, 393);
        ok.setDefaultButton(true);
        Button cancel = button("Cancel", 236, 393);
        cancel.setCancelButton(true);
        Button apply = button("_Apply", 317, 393);
        apply.setDisable(true);
        ok.setOnAction(e -> close());
        cancel.setOnAction(e -> close());
        client.getChildren().addAll(tabs, ok, cancel, apply);

        window.setSizable(false);
        window.setMinimizable(false);
        window.setMaximizable(false);
        window.setHelpButton(true);
        showMnemonics(client);
    }

    /** A new Display Properties window, for the given desktop size, centred. */
    static MdiWindow create(double desktopWidth, double desktopHeight) {
        DisplayProperties dialog = new DisplayProperties();
        dialog.window.setBounds(Math.round((desktopWidth - WIDTH) / 2), Math.round((desktopHeight - HEIGHT) / 2),
                WIDTH, HEIGHT);
        return dialog.window;
    }

    private void close() {
        if (window.getDesktop() != null) {
            window.getDesktop().getWindows().remove(window);
        }
    }

    private Button button(String text, double x, double y) {
        Button button = new Button(text);
        button.setMnemonicParsing(true);
        button.setPrefSize(75, 23);
        button.relocate(x, y);
        return button;
    }

    private DialogPage page() {
        return new DialogPage(client);
    }

    // ---- Background ----

    private Node background() {
        DialogPage p = page();
        p.label("_Select a background picture or HTML document as Wallpaper:", 21, 244);
        ListView<String> wallpapers = iconList(FXCollections.observableArrayList(
                "(None)", "1stboot", "Black Thatch", "Blue Rivets", "Boiling Point", "Bubbles",
                "Carved Stone", "Circles", "Clouds", "Forest", "Gold Weave", "Houndstooth", "Metal Links",
                "Mosaic", "Pinstripe", "Prairie Wind", "Red Blocks", "Rhododendron", "River Sumida",
                "Santa Fe Stucco", "Setup", "Straw Mat", "Tiles", "Triangles", "Waves", "OpenSails Me",
                "Zebra", "Ancient Ruins", "Autumn Leaves", "Clay Pots", "Day at the Beach", "Fall Memories",
                "Fly Away", "Golden Palace", "Highway", "Inside a Computer", "Jungle", "Leonardo da Vinci",
                "Mystery", "Nature", "Peanuts", "Science", "Space", "Sports", "Underwater"));
        wallpapers.getSelectionModel().select(0);
        p.at(wallpapers, 21, 258, 272, 114);
        p.at(button("_Browse..."), 303, 260, 75, 23);
        p.disabledLabel("Picture _Display:", 304, 298);
        p.at(disabled(combo("Center", "Tile", "Stretch")), 303, 312, 75, 21);
        p.at(button("_Pattern..."), 303, 346, 75, 23);
        return p;
    }

    // ---- Screen Saver ----

    private Node screenSaver() {
        DialogPage p = page();
        p.group("_Screen Saver", 21, 219, 377, 290);
        p.at(combo("(None)", "Blank Screen", "Flying OpenSails", "Mystify Your Mind", "Scrolling Marquee"),
                30, 231, 173, 21);
        p.at(disabled(button("Se_ttings...")), 208, 229, 75, 23);
        p.at(disabled(button("Pre_view")), 289, 229, 75, 23);
        p.check("_Password protected", 30, 264, false).setDisable(true);
        p.at(disabled(button("_Change...")), 154, 258, 75, 23);
        p.disabledLabel("_Wait:", 241, 265);
        Spinner<Integer> wait = new Spinner<>(1, 60, 14);
        p.at(disabled(wait), 270, 260, 45, 21);
        p.disabledLabel("minutes", 322, 265);

        p.group("Energy saving features of monitor", 21, 300, 377, 378);
        p.label("To adjust the power settings for your monitor,\nclick Settings.", 139, 314);
        p.at(button("S_ettings..."), 288, 351, 75, 23);
        return p;
    }

    // ---- Appearance ----

    private Node appearance() {
        DialogPage p = page();
        p.at(appearancePreview(), 21, 38, 356, 193);

        p.label("_Scheme:", 22, 242);
        p.at(combo("OpenSails Standard", "Brick", "Desert", "Eggplant", "High Contrast Black", "Lilac",
                "Maple", "Marine (high color)", "Plum (high color)", "Pumpkin (large)", "Rainy Day",
                "Red, White, and Blue (VGA)", "Rose", "Slate", "Spruce", "Storm (VGA)", "Teal (VGA)", "Wheat"),
                21, 257, 197, 21);
        p.at(button("Sa_ve As..."), 223, 257, 75, 23);
        p.at(button("_Delete"), 303, 257, 75, 23);

        p.label("_Item:", 22, 289);
        p.at(combo("Desktop", "3D Objects", "Active Title Bar", "Active Window Border", "Application Background",
                "Caption Buttons", "Icon", "Icon Spacing (Horizontal)", "Icon Spacing (Vertical)",
                "Inactive Title Bar", "Inactive Window Border", "Menu", "Message Box", "Palette Title",
                "Scrollbar", "Selected Items", "ToolTip", "Window"), 21, 304, 197, 21);
        p.disabledLabel("Si_ze:", 224, 289);
        p.at(disabled(new Spinner<Integer>()), 223, 304, 57, 21);
        p.label("Co_lor:", 287, 289);
        p.at(new ColorPicker(Color.web("#3a6ea5")), 286, 304, 42, 21);
        p.disabledLabel("Color _2:", 335, 289);
        p.at(disabled(new ColorPicker(Color.TRANSPARENT)), 334, 304, 42, 21);

        p.disabledLabel("_Font:", 22, 337);
        p.at(disabled(new ComboBox<String>()), 21, 351, 197, 21);
        p.disabledLabel("Si_ze:", 224, 337);
        p.at(disabled(new ComboBox<String>()), 223, 351, 57, 21);
        p.disabledLabel("Colo_r:", 287, 337);
        p.at(disabled(new ColorPicker(Color.TRANSPARENT)), 286, 351, 42, 21);
        ToggleButton bold = new ToggleButton("B");
        bold.setFont(Font.font("Tahoma", FontWeight.BOLD, 11));
        p.at(disabled(bold), 334, 351, 20, 21);
        ToggleButton italic = new ToggleButton("I");
        italic.setFont(Font.font("Tahoma", FontPosture.ITALIC, 11));
        p.at(disabled(italic), 355, 351, 20, 21);
        return p;
    }

    /**
     * The scheme preview: an inactive and an active window and a message box
     * on the desktop, all fx98 controls (window frames, a menu bar, a text
     * area, a push button) in a sunken scroll pane; positions inside its 2px
     * edge. Only a picture: it takes no input.
     */
    private Node appearancePreview() {
        Pane desktop = new Pane();
        desktop.getStyleClass().add("preview-desktop");

        WindowFrame inactive = previewWindow("Inactive Window", new Pane(), true);
        inactive.setActive(false);
        inactive.resizeRelocate(9, 8, 316, 156);

        Menu disabledMenu = new Menu("Disabled");
        disabledMenu.setDisable(true);
        MenuBar menu = new MenuBar(new Menu("Normal"), disabledMenu, new Menu("Selected"));
        // "Selected" drawn as an open menu's title: pushed in.
        ForcedState.onDescendant(menu, ".menu-button", 2, ForcedState::showing);
        TextArea document = new TextArea("Window Text\n\n\n\n\n\n\n");
        document.setFont(Font.font("Tahoma", FontWeight.BOLD, 13));
        // Editable (read-only text areas are grey); the preview takes no input anyway.
        document.setFocusTraversable(false);
        WindowFrame active = previewWindow("Active Window", new BorderPane(document, menu, null, null, null), true);
        active.setActive(true);
        active.resizeRelocate(13, 31, 334, 132);

        Button ok = ForcedState.defaultLook(new Button("OK"));
        ok.setFont(Font.font("Tahoma", FontWeight.BOLD, 11));
        ok.setPrefSize(72, 24);
        Label messageText = new Label("Message Text");
        messageText.setMaxWidth(Double.MAX_VALUE);
        VBox message = new VBox(4, messageText, ok);
        message.setAlignment(Pos.TOP_CENTER);
        message.setPadding(new Insets(4, 4, 2, 4));
        WindowFrame messageBox = previewWindow("Message Box", message, false);
        messageBox.setActive(true);
        messageBox.resizeRelocate(21, 116, 213, 69);

        // Placed by hand: the pane would size them to their preferred sizes.
        for (WindowFrame w : new WindowFrame[] { inactive, active, messageBox }) {
            w.setManaged(false);
        }
        desktop.getChildren().addAll(inactive, active, messageBox);

        ScrollPane preview = new ScrollPane(desktop);
        preview.setFitToWidth(true);
        preview.setFitToHeight(true);
        preview.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        preview.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        preview.setMouseTransparent(true);
        preview.setFocusTraversable(false);
        return preview;
    }

    private static WindowFrame previewWindow(String title, Node content, boolean sizable) {
        WindowFrame frame = new WindowFrame(title, content);
        frame.setSizable(sizable);
        frame.setMinimizable(sizable);
        frame.setMaximizable(sizable);
        return frame;
    }

    // ---- Effects ----

    private Node effects() {
        DialogPage p = page();
        p.group("Desktop icons", 21, 43, 376, 189);
        ListView<String> icons = new ListView<>(FXCollections.observableArrayList(
                "My Computer", "My Documents", "My Network Places", "Recycle Bin (full)", "Recycle Bin (empty)"));
        icons.setOrientation(Orientation.HORIZONTAL);
        icons.setFixedCellSize(75);
        icons.setCellFactory(v -> new LargeIconCell());
        icons.getSelectionModel().select(0);
        p.at(icons, 33, 57, 331, 91);
        p.at(button("_Change Icon..."), 177, 155, 90, 23);
        p.at(button("De_fault Icon"), 274, 155, 90, 23);

        p.group("Visual effects", 21, 207, 376, 338);
        p.check("Use _transition effects for menus and tooltips", 33, 223, true);
        p.check("_Smooth edges of screen fonts", 33, 246, false);
        p.check("Use _large icons", 33, 268, false);
        p.check("Show _icons using all possible colors", 33, 291, true);
        p.check("Show _window contents while dragging", 33, 314, false);
        return p;
    }

    // ---- Web ----

    private Node web() {
        DialogPage p = page();
        p.check("Show _Web content on my Active Desktop", 22, 242, false);
        // The list is disabled until web content is turned on (its check boxes stay usable).
        ListView<String> items = new ListView<>(FXCollections.observableArrayList("My Current Home Page"));
        items.setCellFactory(CheckBoxListCell.forListView(item -> new SimpleBooleanProperty(false)));
        items.setDisable(true);
        p.at(items, 21, 258, 272, 114);
        p.at(disabled(button("_New...")), 303, 260, 75, 23);
        p.at(disabled(button("_Delete")), 303, 289, 75, 23);
        p.at(disabled(button("_Properties")), 303, 318, 75, 23);
        return p;
    }

    // ---- Settings ----

    private Node settings() {
        DialogPage p = page();
        p.label("Display:", 22, 233);
        p.label("Default Monitor on S3 Trio32/64 PCI (732/764)", 22, 249);

        p.group("Colors", 21, 285, 193, 343);
        p.at(combo("High Color (16 bit)", "16 Colors", "256 Colors", "True Color (24 bit)"), 30, 296, 154, 21);
        Region colors = new Region();
        colors.getStyleClass().add("color-bar");
        p.at(colors, 30, 322, 154, 14);

        p.group("Screen area", 204, 285, 376, 343);
        p.label("Less", 214, 298);
        p.label("More", 340, 298);
        Slider area = new Slider(0, 4, 2);
        area.setMajorTickUnit(1);
        area.setMinorTickCount(0);
        area.setSnapToTicks(true);
        p.at(area, 247, 296, 80, 21);
        p.label("1024 by 768 pixels", 244, 327);

        p.check("E_xtend my OpenSails desktop onto this monitor.", 22, 359, true).setDisable(true);
        p.at(button("A_dvanced..."), 298, 353, 78, 23);
        return p;
    }

    // ---- Controls ----

    private static Button button(String text) {
        Button button = new Button(text);
        button.setMnemonicParsing(true);
        return button;
    }

    private static ComboBox<String> combo(String value, String... others) {
        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().add(value);
        combo.getItems().addAll(others);
        combo.setValue(value);
        return combo;
    }

    private static <T extends Node> T disabled(T node) {
        node.setDisable(true);
        return node;
    }

    /** A list of small-icon items (the icons left out, their place kept). */
    private static ListView<String> iconList(ObservableList<String> items) {
        ListView<String> list = new ListView<>(items);
        list.setFixedCellSize(17);
        list.setCellFactory(v -> new SmallIconCell());
        return list;
    }

    /** A row: a 16x16 icon place, left empty, before the text. */
    private static final class SmallIconCell extends ListCell<String> {
        private final Region icon = new Region();

        SmallIconCell() {
            icon.setMinSize(16, 16);
            icon.setPrefSize(16, 16);
            setGraphicTextGap(3);
        }

        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty ? null : item);
            setGraphic(empty || item == null ? null : icon);
        }
    }

    /** A large-icon item: the (placeholder) 32x32 icon over its text. */
    private static final class LargeIconCell extends ListCell<String> {
        LargeIconCell() {
            setContentDisplay(ContentDisplay.TOP);
            setWrapText(true);
            setTextAlignment(TextAlignment.CENTER);
            setAlignment(Pos.TOP_CENTER);
            setGraphicTextGap(4);
            // Two lines of text under the icon: no taller than the list.
            setPrefHeight(64);
            setMaxHeight(64);
        }

        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty ? null : item);
            setGraphic(empty || item == null ? null : StartMenuIcon.placeholder());
        }
    }

    /** Underlines every mnemonic in the dialog, as Windows Me does without Alt. */
    private static void showMnemonics(Node node) {
        if (node instanceof Labeled labeled && labeled.isMnemonicParsing()
                && labeled.getText() != null && labeled.getText().contains("_")) {
            MnemonicPreview.showingMnemonics(labeled);
        }
        if (node instanceof TabPane tabPane) {
            tabPane.getTabs().forEach(t -> showMnemonics(t.getContent()));
        }
        if (node instanceof Parent parent) {
            parent.getChildrenUnmodifiable().forEach(DisplayProperties::showMnemonics);
        }
    }
}
