package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.ToolBar;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.effect.Blend;
import javafx.scene.effect.BlendMode;
import javafx.scene.effect.ColorInput;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;
import pl.marcinchwedczuk.fx98.controls.Rebar;
import pl.marcinchwedczuk.fx98.controls.RebarBand;
import pl.marcinchwedczuk.fx98.controls.StatusBar;
import pl.marcinchwedczuk.fx98.controls.StatusBarPane;

import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.check;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.disabled;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.item;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.menu;

/**
 * Windows Me's Explorer showing drive C:, with the Folders bar: the rebar
 * (menu, buttons, address), the folder tree, the folder in web view (its
 * pictures left out) and the status bar. Look only, but for the Folders
 * button and the views: Details lists the folder in a table, and the web
 * view's panel and the status bar describe the item chosen there.
 */
final class Explorer {
    static final String TITLE = "C:\\";
    /** As in a Windows Me screenshot on an 800x600 screen. */
    static final double X = 5, Y = 8, WIDTH = 745, HEIGHT = 549;
    private static final double FOLDERS_WIDTH = 200;

    private Explorer() { }

    /** The folder's views (Thumbnails left out). */
    enum View { LARGE_ICONS, SMALL_ICONS, LIST, DETAILS }

    /** What the menus, the buttons and the views share. */
    private record State(ObjectProperty<View> view, BooleanProperty folders, ObjectProperty<FileEntry> selected) { }

    static MdiWindow create() {
        State state = new State(new SimpleObjectProperty<>(View.LARGE_ICONS), new SimpleBooleanProperty(true),
                new SimpleObjectProperty<>());
        Node foldersBar = foldersBar();
        Node icons = folderView(state);
        TableView<FileEntry> table = fileTable(state);
        Node details = detailsView(state, table);

        SplitPane panes = new SplitPane(foldersBar, icons);
        SplitPane.setResizableWithParent(foldersBar, false);
        // The bar keeps its 200px; the divider follows once the panes have a width.
        Runnable placeDivider = () -> {
            double w = panes.getWidth();
            if (w > 0 && panes.getItems().size() > 1) panes.setDividerPositions((FOLDERS_WIDTH + 2) / w);
        };
        panes.widthProperty().addListener((o, was, now) -> placeDivider.run());
        // Details shows the table; the other views the icons (only large ones are drawn).
        Runnable showPanes = () -> {
            List<Node> items = new ArrayList<>();
            if (state.folders().get()) items.add(foldersBar);
            items.add(state.view().get() == View.DETAILS ? details : icons);
            panes.getItems().setAll(items);
            placeDivider.run();
        };
        state.folders().addListener((o, was, now) -> showPanes.run());
        state.view().addListener((o, was, view) -> {
            table.getSelectionModel().clearSelection();
            showPanes.run();
        });
        // The table has the focus once Details shows it (the scroll pane's
        // skin puts it into the scene on the next pulse).
        table.sceneProperty().addListener((o, was, scene) -> {
            if (scene != null) javafx.application.Platform.runLater(table::requestFocus);
        });

        BorderPane content = new BorderPane(panes, rebar(state), null, statusBar(state), null);
        BorderPane.setMargin(content.getTop(), new Insets(0, 0, 3, 0));
        MdiWindow window = new MdiWindow(TITLE, content);
        window.setIcon(ExplorerIcons.explorer16().icon());
        window.setBounds(X, Y, WIDTH, HEIGHT);
        return window;
    }

    // ---- The rebar ----

    private static Rebar rebar(State state) {
        RebarBand menuBand = new RebarBand(menuBar(state));
        RebarBand logo = new RebarBand(logo());
        logo.setGripperVisible(false);
        logo.setBandWidth(38);

        RebarBand buttons = new RebarBand(buttons(state));
        buttons.setBreakBefore(true);

        ComboBox<String> address = new ComboBox<>(FXCollections.observableArrayList("C:\\"));
        address.setValue("C:\\");
        address.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item);
                setGraphic(empty ? null : ExplorerIcons.drive16().icon());
            }
        });
        address.setMaxWidth(Double.MAX_VALUE);
        address.prefHeightProperty().set(22);
        address.minHeightProperty().set(22);
        HBox.setHgrow(address, Priority.ALWAYS);
        Button go = new Button("Go", ExplorerIcons.go16().icon());
        go.setFocusTraversable(false);
        HBox addressRow = new HBox(address, new ToolBar(go));
        addressRow.setAlignment(Pos.CENTER_LEFT);
        RebarBand addressBand = new RebarBand("A_ddress", addressRow);
        addressBand.setBreakBefore(true);

        return new Rebar(menuBand, logo, buttons, addressBand);
    }

    /** The throbber's place: black, with the OpenSails logo. */
    private static Node logo() {
        StackPane box = new StackPane(SailsLogo.create(18));
        box.setStyle("-fx-background-color: black;");
        box.setPrefSize(38, 22);
        box.setMinSize(38, 22);
        return box;
    }

    private static MenuBar menuBar(State state) {
        Menu file = menu("_File",
                menu("Ne_w", item("_Folder"), item("_Shortcut"), new SeparatorMenuItem(),
                        item("Text Document"), item("WordPad Document"), item("Bitmap Image")),
                new SeparatorMenuItem(),
                disabled(item("Create _Shortcut")),
                disabled(item("_Delete")),
                disabled(item("Rena_me")),
                item("P_roperties"),
                new SeparatorMenuItem(),
                check("Wor_k Offline", false),
                item("_Close"));
        Menu edit = menu("_Edit",
                disabled(item("_Undo", "Ctrl+Z")),
                new SeparatorMenuItem(),
                disabled(item("Cu_t", "Ctrl+X")),
                disabled(item("_Copy", "Ctrl+C")),
                disabled(item("_Paste", "Ctrl+V")),
                disabled(item("Paste _Shortcut")),
                new SeparatorMenuItem(),
                disabled(item("Copy To _Folder...")),
                disabled(item("Mo_ve To Folder...")),
                new SeparatorMenuItem(),
                item("Select _All", "Ctrl+A"),
                item("_Invert Selection"));
        List<RadioMenuItem> views = viewItems(state);
        CheckMenuItem foldersItem = check("F_olders", true);
        foldersItem.selectedProperty().bindBidirectional(state.folders());
        Menu view = menu("_View",
                menu("_Toolbars", check("_Standard Buttons", true), check("_Address Bar", true),
                        check("_Links", false), check("_Radio", false), new SeparatorMenuItem(), item("_Customize...")),
                check("Status _Bar", true),
                menu("_Explorer Bar", check("_Search", false), check("_Favorites", false), check("_History", false),
                        foldersItem, new SeparatorMenuItem(), check("Tip of the _Day", false)),
                new SeparatorMenuItem(),
                check("As _Web Page", true),
                new SeparatorMenuItem(),
                views.get(0),
                views.get(1),
                views.get(2),
                views.get(3),
                views.get(4),
                new SeparatorMenuItem(),
                menu("Arrange _Icons", item("by _Name"), item("by _Type"), item("by _Size"), item("by _Date"),
                        new SeparatorMenuItem(), check("_Auto Arrange", false)),
                item("Lin_e Up Icons"),
                new SeparatorMenuItem(),
                item("_Customize This Folder..."),
                menu("G_o To", item("_Back"), disabled(item("_Forward")), item("_Up One Level"),
                        new SeparatorMenuItem(), item("_Home Page"), item("_My Computer")),
                item("_Refresh"));
        Menu favorites = menu("F_avorites",
                item("_Add to Favorites..."),
                item("_Organize Favorites..."),
                new SeparatorMenuItem(),
                menu("Links", disabled(item("(Empty)"))),
                menu("Media", disabled(item("(Empty)"))),
                item("My Documents"));
        Menu tools = menu("_Tools",
                item("Map _Network Drive..."),
                item("_Disconnect Network Drive..."),
                item("_Synchronize..."),
                new SeparatorMenuItem(),
                item("Folder _Options..."));
        Menu help = menu("_Help",
                item("_Help Topics"),
                new SeparatorMenuItem(),
                item("_About OpenSails"));
        return MenuMnemonics.alwaysShown(new MenuBar(file, edit, view, favorites, tools, help));
    }

    private static RadioMenuItem radio(String text, ToggleGroup group, boolean selected) {
        RadioMenuItem item = new RadioMenuItem(text);
        item.setMnemonicParsing(true);
        item.setToggleGroup(group);
        item.setSelected(selected);
        return item;
    }

    /**
     * The views' radio items, for the View menu or the Views button: each
     * list its own group, all following the window's view.
     */
    private static List<RadioMenuItem> viewItems(State state) {
        ToggleGroup group = new ToggleGroup();
        List<RadioMenuItem> items = new ArrayList<>();
        String[] texts = { "Lar_ge Icons", "S_mall Icons", "_List", "_Details" };
        for (int i = 0; i < texts.length; i++) {
            View view = View.values()[i];
            RadioMenuItem item = radio(texts[i], group, state.view().get() == view);
            item.setOnAction(e -> state.view().set(view));
            state.view().addListener((o, was, now) -> item.setSelected(now == view));
            items.add(item);
        }
        RadioMenuItem thumbnails = radio("T_humbnails", group, false);
        // Not drawn: the current view stays chosen.
        thumbnails.setOnAction(e -> items.get(state.view().get().ordinal()).setSelected(true));
        items.add(thumbnails);
        return items;
    }

    /** Back, Forward, Up | Search, Folders, History | Move To, Copy To, Delete, Undo | Views. */
    private static ToolBar buttons(State state) {
        SplitMenuButton back = new SplitMenuButton(new MenuItem("My Computer"));
        back.setText("Back");
        back.setGraphic(ExplorerIcons.back16(true).icon());
        SplitMenuButton forward = new SplitMenuButton();
        forward.setGraphic(ExplorerIcons.forward16(true).icon());
        forward.setDisable(true);
        ToggleButton folders = new ToggleButton("Folders", ExplorerIcons.folders16().icon());
        folders.selectedProperty().bindBidirectional(state.folders());
        MenuButton views = new MenuButton(null, ExplorerIcons.views16().icon());
        views.getStyleClass().add("views-button");
        views.getItems().addAll(viewItems(state));
        ToolBar bar = new ToolBar(
                back, forward, iconButton(ExplorerIcons.up16(), "Up"),
                new Separator(Orientation.VERTICAL),
                textButton("Search", ExplorerIcons.search16()), folders, textButton("History", ExplorerIcons.history16()),
                new Separator(Orientation.VERTICAL),
                iconButton(ExplorerIcons.moveTo16(), "Move To"), iconButton(ExplorerIcons.copyTo16(), "Copy To"),
                iconButton(ExplorerIcons.delete16(), "Delete"), iconButton(ExplorerIcons.undo16(), "Undo"),
                new Separator(Orientation.VERTICAL),
                views);
        bar.getItems().forEach(n -> n.setFocusTraversable(false));
        return bar;
    }

    private static Button iconButton(Pix icon, String tip) {
        Button b = new Button(null, icon.icon());
        b.setTooltip(new javafx.scene.control.Tooltip(tip));
        return b;
    }

    private static Button textButton(String text, Pix icon) {
        return new Button(text, icon.icon());
    }

    // ---- The Folders bar ----

    private static Node foldersBar() {
        Label title = new Label("Folders");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button close = new Button(null, ExplorerIcons.close8().icon());
        close.setFocusTraversable(false);
        HBox header = new HBox(title, spacer, new ToolBar(close));
        header.getStyleClass().add("folders-header");
        header.setAlignment(Pos.CENTER_LEFT);

        TreeView<String> tree = new TreeView<>(folderTree());
        // Explorer's folder tree: no lines or box on its top level (Desktop).
        tree.getStyleClass().add("no-root-lines");
        tree.setFocusTraversable(true);

        VBox bar = new VBox(header, new Separator(Orientation.HORIZONTAL), tree);
        VBox.setVgrow(tree, Priority.ALWAYS);
        bar.getStyleClass().add("folders-bar");
        bar.setMinWidth(0);

        TreeItem<String> drive = tree.getRoot().getChildren().get(1).getChildren().get(1);
        tree.getSelectionModel().select(drive);
        // The tree has the focus when the window opens, as in Explorer.
        tree.sceneProperty().addListener((o, was, scene) -> {
            if (scene != null) javafx.application.Platform.runLater(tree::requestFocus);
        });
        return bar;
    }

    private static TreeItem<String> folderTree() {
        TreeItem<String> computer = node("My Computer", ExplorerIcons.computer16(), true,
                unlisted("3.5 Floppy (A:)", ExplorerIcons.floppy16()),
                node("WIN (C:)", ExplorerIcons.drive16(), true,
                        node("_RESTORE", ExplorerIcons.folder16(true), false),
                        folders("My Documents", "My Music", "My Pictures"),
                        folders("Program Files", "Accessories", "Common Files", "Internet Explorer",
                                "Online Services", "Outlook Express", "Windows Media Player"),
                        folders("WINDOWS", "All Users", "Application Data", "COMMAND", "Cookies",
                                "Desktop", "Favorites", "Fonts", "Help", "History", "Start Menu",
                                "SYSTEM", "TEMP")),
                unlisted("OpenSails Me (D:)", ExplorerIcons.cd16()),
                unlisted("Control Panel", ExplorerIcons.controlPanel16()));
        return node("Desktop", ExplorerIcons.desktop16(), true,
                node("My Documents", ExplorerIcons.documents16(), false,
                        folders("My Music"), folders("My Pictures")),
                computer,
                node("My Network Places", ExplorerIcons.network16(), false,
                        node("Entire Network", ExplorerIcons.network16(), false)),
                node("Recycle Bin", ExplorerIcons.recycleBin16(), false),
                node("My Briefcase", ExplorerIcons.briefcase16(), false),
                node("Online Services", ExplorerIcons.folder16(false), false));
    }

    @SafeVarargs
    private static TreeItem<String> node(String text, Pix icon, boolean expanded, TreeItem<String>... children) {
        TreeItem<String> item = new TreeItem<>(text, icon.icon());
        item.getChildren().addAll(children);
        item.setExpanded(expanded);
        return item;
    }

    /** A folder with the given subfolders. */
    private static TreeItem<String> folders(String name, String... subfolders) {
        TreeItem<String> folder = node(name, ExplorerIcons.folder16(false), false);
        for (String sub : subfolders) folder.getChildren().add(node(sub, ExplorerIcons.folder16(false), false));
        return folder;
    }

    /** A drive or folder whose contents aren't listed: + box, nothing inside. */
    private static TreeItem<String> unlisted(String text, Pix icon) {
        TreeItem<String> item = new TreeItem<>(text, icon.icon()) {
            @Override
            public boolean isLeaf() {
                return false;
            }
        };
        return item;
    }

    // ---- The folder ----

    private static Node folderView(State state) {
        TilePane icons = new TilePane();
        icons.setPrefColumns(4);
        icons.setPrefTileWidth(75);
        icons.setPrefTileHeight(75);
        icons.setPadding(new Insets(2, 0, 0, 0));
        icons.getChildren().addAll(
                icon("_RESTORE", ExplorerIcons.folder32(true)),
                icon("My Documents", ExplorerIcons.folder32(false)),
                icon("Program Files", ExplorerIcons.folder32(false)),
                icon("WINDOWS", ExplorerIcons.folder32(false)),
                icon("AUTOEXEC.BAT", ExplorerIcons.settingsPage32()),
                icon("AUTOEXEC.NAV", ExplorerIcons.program32()),
                icon("BOOTLOG.PRV", ExplorerIcons.settingsPage32()),
                icon("BOOTLOG.TXT", ExplorerIcons.textPage32()),
                icon("CLASSES.1ST", ExplorerIcons.settingsPage32()),
                icon("command.com", ExplorerIcons.program32()),
                icon("CONFIG.BAK", ExplorerIcons.settingsPage32()),
                icon("CONFIG.SYS", ExplorerIcons.systemPage32()),
                icon("DETLOG.TXT", ExplorerIcons.textPage32()),
                icon("io.sys", ExplorerIcons.systemPage32()),
                icon("MSDOS.---", ExplorerIcons.settingsPage32()),
                icon("MSDOS.SYS", ExplorerIcons.systemPage32()),
                icon("NETLOG.TXT", ExplorerIcons.textPage32()),
                icon("SETUPLOG.TXT", ExplorerIcons.textPage32()),
                icon("SUHDLOG.DAT", ExplorerIcons.settingsPage32()),
                icon("SYSTEM.1ST", ExplorerIcons.settingsPage32()),
                icon("VIDEOROM.BIN", ExplorerIcons.settingsPage32()));

        HBox page = new HBox(driveInfo(state), icons);
        page.getStyleClass().add("folder-page");
        ScrollPane view = new ScrollPane(page);
        view.setFitToWidth(true);
        view.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        view.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        view.getStyleClass().add("folder-view");
        view.setMinWidth(0);
        return view;
    }

    private static Node icon(String name, Pix icon) {
        Label label = new Label(name, icon.icon());
        label.setContentDisplay(ContentDisplay.TOP);
        label.setGraphicTextGap(4);
        label.setTextOverrun(OverrunStyle.ELLIPSIS);
        label.setMaxWidth(73);
        label.setTextAlignment(TextAlignment.CENTER);
        label.setAlignment(Pos.TOP_CENTER);
        VBox tile = new VBox(label);
        tile.setAlignment(Pos.TOP_CENTER);
        tile.setPadding(new Insets(2, 1, 0, 1));
        return tile;
    }

    /**
     * The web view's panel: the drive's name, then its sizes, or what the
     * item chosen in Details is (its pictures left out).
     */
    private static Node driveInfo(State state) {
        Label name = new Label("WIN (C:)");
        name.setFont(Font.font("Verdana", FontWeight.BOLD, 16));
        Region rule = new Region();
        rule.getStyleClass().add("folder-rule");
        rule.setPrefHeight(2);

        Hyperlink hide = new Hyperlink("Hide the contents of this drive");
        hide.setFocusTraversable(false);
        // The full stop right after the link (the theme pads links for their focus rectangle).
        hide.paddingProperty().set(Insets.EMPTY);
        hide.setBorder(null);
        TextFlow hideLine = new TextFlow(hide, new javafx.scene.text.Text("."));

        List<Node> drive = List.of(
                spaced(hideLine, 13, 0),
                spaced(new Label("Select an item to view its description."), 9, 0),
                spaced(new Label("Capacity: 15,9 GB"), 27, 0),
                spaced(legend("Used: 849 MB", "used"), 12, 0),
                spaced(legend("Free: 15,1 GB", "free"), 11, 0));
        VBox info = new VBox(
                spaced(new Pane(), 0, 44),
                spaced(name, 6, 0),
                spaced(rule, 4, 0));
        info.getChildren().addAll(drive);
        state.selected().addListener((o, was, item) -> {
            info.getChildren().remove(3, info.getChildren().size());
            info.getChildren().addAll(item == null ? drive : itemInfo(item));
        });
        info.setPadding(new Insets(0, 0, 0, 10));
        info.setMinWidth(200);
        info.setPrefWidth(200);
        info.setMaxWidth(200);
        return info;
    }

    /** What the panel says of a chosen item, as Me's web view template does. */
    private static List<Node> itemInfo(FileEntry item) {
        Label name = new Label(item.name());
        name.getStyleClass().add("item-name");
        List<Node> lines = new ArrayList<>(List.of(
                spaced(name, 15, 0),
                spaced(new Label(item.type()), -1, 0),
                spaced(new Label("Modified: " + item.modified()), 12, 0)));
        if (!item.isFolder()) {
            lines.add(spaced(new Label("Size: " + item.sizeText()), 13, 0));
            lines.add(spaced(new Label("Attributes: (normal)"), 11, 0));
        }
        return lines;
    }

    private static <T extends Region> T spaced(T node, double top, double height) {
        VBox.setMargin(node, new Insets(top, 0, 0, 0));
        if (height > 0) {
            node.setMinHeight(height);
            node.setPrefHeight(height);
        }
        return node;
    }

    private static Label legend(String text, String kind) {
        Region swatch = new Region();
        swatch.getStyleClass().addAll("legend-swatch", kind);
        swatch.setMinSize(11, 11);
        swatch.setMaxSize(11, 11);
        Label label = new Label(text, swatch);
        label.setGraphicTextGap(10);
        label.setPadding(new Insets(0, 0, 0, 16));
        return label;
    }

    // ---- The folder in Details view ----

    /** A file or folder of C:. Folders have no size. */
    record FileEntry(String name, Pix icon, long bytes, String type, String modified) {
        boolean isFolder() {
            return bytes < 0;
        }

        /** As the Size column shows it: whole kilobytes, rounded up. */
        String sizeText() {
            return isFolder() ? "" : (bytes + 1023) / 1024 + " KB";
        }

        /** As the status bar shows it: bytes, then kilobytes to one place. */
        String bytesText() {
            return bytes < 1024 ? bytes + " bytes"
                    : String.format(Locale.ROOT, "%.1f KB", bytes / 1024.0).replace('.', ',');
        }
    }

    private static List<FileEntry> files() {
        String day = "2024-06-17 ";
        return List.of(
                new FileEntry("_RESTORE", ExplorerIcons.folder16(true), -1, "File Folder", day + "18:01"),
                new FileEntry("My Documents", ExplorerIcons.folder16(false), -1, "File Folder", day + "18:09"),
                new FileEntry("Program Files", ExplorerIcons.folder16(false), -1, "File Folder", day + "17:49"),
                new FileEntry("WINDOWS", ExplorerIcons.folder16(false), -1, "File Folder", day + "17:49"),
                new FileEntry("AUTOEXEC.BAK", ExplorerIcons.settingsPage16(), 225, "BAK File", day + "18:10"),
                new FileEntry("AUTOEXEC.BAT", ExplorerIcons.batchPage16(), 225, "MS-DOS Batch File", day + "18:10"),
                new FileEntry("BOOTLOG.PRV", ExplorerIcons.settingsPage16(), 43_812, "PRV File", day + "18:10"),
                new FileEntry("BOOTLOG.TXT", ExplorerIcons.textPage16(), 56_903, "Text Document", day + "18:14"),
                new FileEntry("CLASSES.1ST", ExplorerIcons.settingsPage16(), 246_415, "1ST File", day + "17:56"),
                new FileEntry("command.com", ExplorerIcons.program16(), 93_040, "MS-DOS Application", "2000-06-08 17:00"),
                new FileEntry("CONFIG.BAK", ExplorerIcons.settingsPage16(), 0, "BAK File", day + "18:10"),
                new FileEntry("CONFIG.SYS", ExplorerIcons.systemPage16(), 0, "System file", day + "18:10"),
                new FileEntry("DETLOG.TXT", ExplorerIcons.textPage16(), 42_618, "Text Document", day + "18:02"),
                new FileEntry("io.sys", ExplorerIcons.systemPage16(), 110_080, "System file", "2000-06-08 17:00"),
                new FileEntry("MSDOS.---", ExplorerIcons.settingsPage16(), 9, "--- File", day + "17:49"),
                new FileEntry("MSDOS.SYS", ExplorerIcons.systemPage16(), 1_676, "System file", day + "18:08"),
                new FileEntry("NETLOG.TXT", ExplorerIcons.textPage16(), 7_996, "Text Document", day + "18:09"),
                new FileEntry("SETUPLOG.TXT", ExplorerIcons.textPage16(), 171_627, "Text Document", day + "18:13"),
                new FileEntry("SUHDLOG.DAT", ExplorerIcons.settingsPage16(), 5_166, "DAT File", day + "17:56"),
                new FileEntry("SYSTEM.1ST", ExplorerIcons.settingsPage16(), 479_800, "1ST File", day + "17:56"),
                new FileEntry("VIDEOROM.BIN", ExplorerIcons.settingsPage16(), 16_384, "BIN File", day + "18:08"),
                new FileEntry("COMMAND", ExplorerIcons.dosShortcut16(), 967, "Performs text-based (command-line) functions.",
                        "2026-12-22 14:44"));
    }

    /** The web view's panel beside the table, in the same white page and edge as the icons. */
    private static Node detailsView(State state, TableView<FileEntry> table) {
        HBox page = new HBox(driveInfo(state), table);
        HBox.setHgrow(table, Priority.ALWAYS);
        page.getStyleClass().add("folder-page");
        ScrollPane view = new ScrollPane(page);
        view.setFitToWidth(true);
        view.setFitToHeight(true);
        view.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        view.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        view.getStyleClass().add("folder-view");
        view.setMinWidth(0);
        return view;
    }

    /** Name (sorted up, as Explorer lists: folders first), Size, Type, Modified, at Me's widths. */
    private static TableView<FileEntry> fileTable(State state) {
        TableView<FileEntry> table = new TableView<>(FXCollections.observableArrayList(files()));
        table.getStyleClass().add("file-list");

        TableColumn<FileEntry, FileEntry> name = new TableColumn<>("Name");
        name.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue()));
        name.setCellFactory(c -> new NameCell());
        name.getStyleClass().add("name-column");
        // The list is in Explorer's order already: sorting keeps it (a stable sort).
        name.setComparator((a, b) -> 0);
        TableColumn<FileEntry, String> size = column("Size", FileEntry::sizeText, 96);
        size.getStyleClass().add("size-column");
        table.getColumns().setAll(List.of(name, size,
                column("Type", FileEntry::type, 120), column("Modified", FileEntry::modified, 120)));
        name.setPrefWidth(120);
        table.getSortOrder().add(name);

        table.getSelectionModel().selectedItemProperty().addListener((o, was, item) -> state.selected().set(item));
        return table;
    }

    private static TableColumn<FileEntry, String> column(String title, java.util.function.Function<FileEntry, String> value,
                                                         double width) {
        TableColumn<FileEntry, String> column = new TableColumn<>(title);
        column.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(value.apply(c.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    /**
     * The icon, then the name in a box: only the box is highlighted when the
     * item is chosen (Explorer doesn't select whole rows), and the icon is
     * blended with the highlight.
     */
    private static final class NameCell extends TableCell<FileEntry, FileEntry> {
        /** Half the highlight over the icon's own pixels (comctl32's ILD_BLEND50). */
        private static final Blend SELECTED = new Blend(BlendMode.SRC_ATOP, null,
                new ColorInput(0, 0, 16, 16, Color.web("#0a246a", 0.5)));

        private final HBox box = new HBox();
        private final Label text = new Label();
        private Node icon;

        NameCell() {
            text.getStyleClass().add("name-text");
            text.setMaxHeight(Double.MAX_VALUE);
            box.setAlignment(Pos.CENTER_LEFT);
            box.setFillHeight(true);
            tableRowProperty().addListener((o, was, row) -> {
                if (row != null) row.selectedProperty().addListener((oo, w, s) -> tint());
                tint();
            });
        }

        @Override
        protected void updateItem(FileEntry item, boolean empty) {
            super.updateItem(item, empty);
            setText(null);
            if (empty || item == null) {
                setGraphic(null);
                return;
            }
            icon = item.icon().icon();
            text.setText(item.name());
            box.getChildren().setAll(icon, text);
            setGraphic(box);
            tint();
        }

        private void tint() {
            if (icon != null) {
                boolean selected = !isEmpty() && getTableRow() != null && getTableRow().isSelected();
                icon.setEffect(selected ? SELECTED : null);
            }
        }
    }

    // ---- The status bar ----

    private static StatusBar statusBar(State state) {
        String objectsText = "21 object(s) (Disk free space: 15,1 GB)", sizeText = "1,21 MB";
        StatusBarPane objects = new StatusBarPane(objectsText);
        objects.setGrow(true);
        StatusBarPane size = new StatusBarPane(sizeText);
        state.selected().addListener((o, was, item) -> {
            objects.setText(item == null ? objectsText
                    : "Type: " + item.type() + (item.isFolder() ? "" : " Size: " + item.bytesText()));
            size.setText(item == null ? sizeText : item.isFolder() ? "" : item.bytesText());
        });
        size.setPrefWidth(76);
        StatusBarPane zone = new StatusBarPane("My Computer", ExplorerIcons.computer16().icon());
        zone.setPrefWidth(149);
        return new StatusBar(objects, size, zone);
    }
}
