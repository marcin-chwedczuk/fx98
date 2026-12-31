package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.MenuButton;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Labeled;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.TextFieldTreeCell;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.control.Control;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.Label;
import javafx.scene.control.Skin;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableRow;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.skin.TreeTableRowSkin;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;

/** Rows, tabs and tool bar buttons with content other than one line of text. */
public class CellsIT {
    private static final String LONG_TEXT = "A text much too long for one line of a narrow column. ".repeat(3).trim();

    private final FxRobot robot = new FxRobot();
    private final List<Throwable> fxErrors = new CopyOnWriteArrayList<>();
    private Thread.UncaughtExceptionHandler previousHandler;
    private Stage stage;

    @BeforeEach
    public void setup() throws Exception {
        previousHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> fxErrors.add(error));
        FxToolkit.registerPrimaryStage();
        fx(Fx98Theme::install);
    }

    @AfterEach
    public void cleanup() throws Exception {
        fx(() -> {
            if (stage != null) stage.hide();
            Fx98Theme.uninstall();
        });
        FxToolkit.cleanupStages();
        Thread.setDefaultUncaughtExceptionHandler(previousHandler);
        assertThat(fxErrors).as("exceptions on the FX thread").isEmpty();
    }

    // ---- Row heights ----

    @Test
    public void table_rows_are_as_high_as_their_cells_need() {
        TableView<String> table = new TableView<>();
        TableColumn<String, String> text = new TableColumn<>("Text");
        text.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()));
        TableColumn<String, String> special = new TableColumn<>("Special");
        special.setPrefWidth(120);
        special.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()));
        special.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(!empty && "wrapped".equals(item) ? LONG_TEXT : null);
                setWrapText(!empty && "wrapped".equals(item));
                setGraphic(empty ? null : graphicFor(item));
            }
        });
        table.getColumns().addAll(List.of(text, special));
        table.getItems().addAll("plain", "button", "image", "wrapped", "plain");
        show(table);

        List<Double> heights = rowHeights(table, 5);
        assertThat(heights.get(0)).as("text").isEqualTo(14);
        assertThat(heights.get(1)).as("a push button").isEqualTo(23);
        assertThat(heights.get(2)).as("a 32px image").isEqualTo(32);
        assertThat(heights.get(3)).as("wrapped text").isGreaterThan(5 * 13);
        assertThat(heights.get(4)).isEqualTo(14);
        assertRowsContainTheirCells(table, 5);

        // The rows follow the column's width and changes of the items.
        fx(() -> special.setPrefWidth(360));
        assertThat(rowHeights(table, 5).get(3)).isBetween(26.0, heights.get(3) - 13);
        fx(() -> table.getItems().set(1, "plain"));
        assertThat(rowHeights(table, 5).get(1)).isEqualTo(14);

        fx(() -> table.setFixedCellSize(20));
        assertThat(rowHeights(table, 5)).as("a fixed size wins").containsOnly(20.0);
    }

    @Test
    public void tree_table_rows_are_as_high_as_their_cells_and_icons_need() {
        TreeItem<String> root = new TreeItem<>("plain");
        root.setExpanded(true);
        for (String s : List.of("button", "plain", "icon", "wrapped")) {
            root.getChildren().add(new TreeItem<>(s, "icon".equals(s) ? new Rectangle(32, 32) : null));
        }
        TreeTableView<String> table = new TreeTableView<>(root);
        TreeTableColumn<String, String> text = new TreeTableColumn<>("Text");
        text.setPrefWidth(150);
        text.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValue()));
        TreeTableColumn<String, String> special = new TreeTableColumn<>("Special");
        special.setPrefWidth(120);
        special.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValue()));
        special.setCellFactory(c -> new TreeTableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(!empty && "wrapped".equals(item) ? LONG_TEXT : null);
                setWrapText(!empty && "wrapped".equals(item));
                setGraphic(empty ? null : graphicFor(item));
            }
        });
        table.getColumns().addAll(List.of(text, special));
        show(table);

        List<Double> heights = rowHeights(table, 5);
        assertThat(heights.get(0)).as("text").isEqualTo(14);
        assertThat(heights.get(1)).as("a push button").isEqualTo(23);
        assertThat(heights.get(2)).isEqualTo(14);
        assertThat(heights.get(3)).as("a 32px icon").isEqualTo(32);
        assertThat(heights.get(4)).as("wrapped text").isGreaterThan(5 * 13);
        assertRowsContainTheirCells(table, 5);
    }

    @Test
    public void table_rows_keep_their_height_and_indent_through_every_state() {
        TreeItem<String> root = new TreeItem<>("root");
        root.setExpanded(true);
        for (int i = 0; i < 200; i++) root.getChildren().add(new TreeItem<>("item " + i));
        TreeTableView<String> table = new TreeTableView<>(root);
        TreeTableColumn<String, String> text = new TreeTableColumn<>("Text");
        text.setPrefWidth(200);
        text.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValue()));
        table.getColumns().add(text);
        Button other = new Button("Other");
        fx(() -> {
            stage = new Stage();
            stage.setScene(new Scene(new VBox(table, other), 420, 300));
            stage.show();
        });
        // Selecting, focusing and scrolling restyle the rows: JavaFX's style
        // cache must not take their -fx-cell-size or -fx-indent away.
        for (int round = 0; round < 3; round++) {
            for (int row : new int[] { 0, 3, 90, 91, 200, 1 }) {
                fx(() -> {
                    table.requestFocus();
                    table.getSelectionModel().clearAndSelect(row);
                    table.scrollTo(row);
                });
                assertStandardRows(table);
                fx(other::requestFocus);
                assertStandardRows(table);
            }
            fx(() -> root.setExpanded(false));
            fx(() -> root.setExpanded(true));
            assertStandardRows(table);
        }
    }

    @Test
    public void an_applications_cell_size_is_the_rows_least_height() {
        TableView<String> table = new TableView<>();
        TableColumn<String, String> text = new TableColumn<>("Text");
        text.setCellValueFactory(d -> new SimpleStringProperty(d.getValue()));
        table.getColumns().add(text);
        table.getItems().addAll("a", "b", "c");
        fx(() -> {
            stage = new Stage();
            Scene scene = new Scene(table, 420, 300);
            scene.getStylesheets().add("data:text/css,.table-row-cell{-fx-cell-size:30px;}");
            stage.setScene(scene);
            stage.show();
        });
        assertThat(rowHeights(table, 3)).containsOnly(30.0);
        fx(() -> table.getSelectionModel().select(1));
        assertThat(rowHeights(table, 3)).containsOnly(30.0);
    }

    // ---- Tabs ----

    @Test
    public void tabs_grow_with_their_icons_and_fonts_on_every_side() {
        for (Side side : Side.values()) {
            Tab icon = new Tab("Icon", new Label());
            icon.setGraphic(new Rectangle(32, 32));
            TabPane tabs = new TabPane(new Tab("Text", new Label()), icon);
            TabPane plain = new TabPane(new Tab("Text", new Label()));
            TabPane large = new TabPane(new Tab("Text", new Label()));
            large.setStyle("-fx-font-size: 24px;");
            for (TabPane p : List.of(tabs, plain, large)) p.setSide(side);
            show(new VBox(tabs, plain, large));

            double standard = tabOf(plain, 0).getHeight();
            assertThat(standard).as(side + ": text").isBetween(21.0, 22.0);
            assertThat(tabOf(tabs, 1).getHeight()).as(side + ": a 32px icon").isEqualTo(standard + 16);
            assertThat(tabOf(large, 0).getHeight()).as(side + ": a large font").isGreaterThan(standard + 8);
            for (TabPane p : List.of(tabs, large)) {
                Region tab = tabOf(p, p == tabs ? 1 : 0);
                Region label = (Region) tab.lookup(".tab-label");
                assertThat(label.getHeight()).as(side + ": label not cut").isEqualTo(label.prefHeight(-1));
                Region row = (Region) p.lookup(".tab-header-area");
                assertThat(row.getHeight()).as(side + ": the row holds the tab").isGreaterThanOrEqualTo(tab.getHeight());
            }
            fx(stage::hide);
        }
    }

    private static Region tabOf(TabPane pane, int index) {
        return pane.lookupAll(".tab").stream().map(Region.class::cast).toList().get(index);
    }

    // ---- Tool bars ----

    @Test
    public void tool_bar_buttons_grow_with_their_images_and_never_shrink_below_22px() {
        for (Orientation orientation : Orientation.values()) {
            List<Labeled> small = toolBarButtons(null, null);
            List<Labeled> icons = toolBarButtons(16, null);
            List<Labeled> large = toolBarButtons(32, null);
            List<Labeled> font = toolBarButtons(null, "-fx-font-size: 24px;");
            List<ToolBar> bars = new ArrayList<>();
            for (List<Labeled> buttons : List.of(small, icons, large, font)) {
                ToolBar bar = new ToolBar(buttons.toArray(Node[]::new));
                bar.setOrientation(orientation);
                bars.add(bar);
            }
            show(orientation == Orientation.VERTICAL ? new HBox(bars.toArray(Node[]::new)) : new VBox(bars.toArray(Node[]::new)));

            assertThat(small).as(orientation + ": text").extracting(Labeled::getHeight).containsOnly(22.0);
            assertThat(icons).as(orientation + ": 16px").extracting(Labeled::getHeight).containsOnly(22.0);
            assertThat(large).as(orientation + ": 32px").extracting(Labeled::getHeight).containsOnly(38.0);
            assertThat(font).as(orientation + ": a large font").allSatisfy(b -> assertThat(b.getHeight()).isGreaterThan(30));
            if (orientation == Orientation.HORIZONTAL) {
                assertThat(bars).extracting(ToolBar::getHeight).startsWith(28.0, 28.0, 44.0);
            }
            fx(stage::hide);
        }
    }

    @Test
    public void a_button_styled_color_picker_keeps_its_skin_in_a_tool_bar() {
        ColorPicker picker = new ColorPicker();
        picker.getStyleClass().add(ColorPicker.STYLE_CLASS_BUTTON);
        show(new VBox(new ToolBar(picker)));
        assertThat(picker.getSkin().getClass().getSimpleName()).isEqualTo("Fx98ColorPickerSkin");
        assertThat(picker.getHeight()).isEqualTo(22);
    }

    /** One of each kind, with a square image of the given size or a text. */
    private static List<Labeled> toolBarButtons(Integer image, String style) {
        List<Labeled> buttons = List.of(new Button(), new ToggleButton(), new MenuButton(), new SplitMenuButton());
        for (Labeled b : buttons) {
            if (image == null) b.setText("Text");
            else b.setGraphic(new Rectangle(image, image));
            b.setStyle(style);
        }
        return buttons;
    }

    // ---- Selected tree rows ----

    @Test
    public void a_selected_tree_row_with_only_a_graphic_is_highlighted_behind_it() {
        Label only = new Label("Only a graphic");
        Label beside = new Label("Beside the text");
        TreeItem<String> root = new TreeItem<>("root");
        root.setExpanded(true);
        root.getChildren().addAll(List.of(new TreeItem<>("only"), new TreeItem<>("beside")));
        TreeView<String> tree = new TreeView<>(root);
        tree.setCellFactory(t -> new TreeCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || "only".equals(item) ? null : item);
                setGraphic(empty ? null : "only".equals(item) ? only : "beside".equals(item) ? beside : null);
            }
        });
        show(tree);

        fx(() -> tree.getSelectionModel().select(1));
        TreeCell<?> row = (TreeCell<?>) only.getParent();
        Region box = (Region) row.lookup(".text-box");
        assertThat(box.isVisible()).isTrue();
        assertThat(box.getBackground().getFills().getFirst().getFill()).isEqualTo(HIGHLIGHT);
        assertThat(only.getTextFill()).isEqualTo(Color.WHITE);
        Bounds label = only.getBoundsInParent();
        assertThat(box.getBoundsInParent().contains(label.getCenterX(), box.getHeight() / 2)).isTrue();
        assertThat(box.getBoundsInParent().getMinX()).isBetween(label.getMinX() - 3, label.getMinX());
        assertThat(box.getBoundsInParent().getMaxX()).isBetween(label.getMaxX(), label.getMaxX() + 3);

        // With a text, only that is highlighted: what's beside it stays black on white.
        fx(() -> tree.getSelectionModel().clearAndSelect(2));
        assertThat(only.getTextFill()).as("no longer selected").isEqualTo(Color.BLACK);
        assertThat(beside.getTextFill()).isEqualTo(Color.BLACK);
        Region besideBox = (Region) beside.getParent().lookup(".text-box");
        assertThat(besideBox.getBoundsInParent().getMinX()).isGreaterThan(beside.getBoundsInParent().getMinX() + 20);
        assertThat(((TreeCell<?>) beside.getParent()).getTextFill()).isEqualTo(Color.WHITE);
    }

    @Test
    public void a_tree_row_being_edited_has_no_highlight_around_its_text_field() {
        TreeItem<String> root = new TreeItem<>("root");
        TreeView<String> tree = new TreeView<>(root);
        tree.setEditable(true);
        tree.setCellFactory(TextFieldTreeCell.forTreeView());
        show(tree);
        fx(() -> {
            tree.getSelectionModel().select(0);
            tree.edit(root);
        });
        TreeCell<?> row = (TreeCell<?>) tree.lookup(".text-field").getParent();
        assertThat(row.isEditing()).isTrue();
        assertThat(row.lookup(".text-box").isVisible()).isFalse();
        fx(row::cancelEdit);
        assertThat(row.lookup(".text-box").isVisible()).isTrue();
        assertThat(row.getTextFill()).isEqualTo(Color.WHITE);
    }

    // ---- Text colours in selected rows ----

    @Test
    public void controls_in_selected_list_rows_are_as_readable_as_labels() {
        List<Labeled> controls = List.of(new Label("Label"), new CheckBox("Check box"),
                new RadioButton("Radio button"), new Hyperlink("Link"));
        ListView<Labeled> list = new ListView<>();
        list.getItems().addAll(controls);
        CheckBox outside = new CheckBox("Outside");
        show(new VBox(list, outside));

        List<Paint> normal = controls.stream().map(Labeled::getTextFill).toList();
        assertThat(normal.subList(0, 3)).containsOnly(Color.BLACK);
        assertThat(normal.get(3)).as("a link").isNotEqualTo(Color.BLACK).isNotEqualTo(Color.WHITE);
        for (int i = 0; i < controls.size(); i++) {
            int index = i;
            fx(() -> list.getSelectionModel().clearAndSelect(index));
            for (int j = 0; j < controls.size(); j++) {
                assertThat(controls.get(j).getTextFill()).as(controls.get(j).getText())
                        .isEqualTo(j == i ? Color.WHITE : normal.get(j));
            }
        }
        assertThat(outside.getTextFill()).isEqualTo(Color.BLACK);
    }

    @Test
    public void labels_in_combo_box_cells_have_the_colour_of_the_text() {
        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll("One", "Two", "Three");
        combo.setCellFactory(c -> new LabelCell());
        combo.setButtonCell(new LabelCell());
        combo.getSelectionModel().select(1);
        Button other = new Button("Other");
        show(new VBox(combo, other));

        LabelCell field = (LabelCell) combo.getButtonCell();
        fx(other::requestFocus);
        assertThat(field.label.getTextFill()).as("in the field").isEqualTo(Color.BLACK);
        fx(combo::requestFocus);
        assertThat(field.getBackground().getFills().getFirst().getFill()).isEqualTo(HIGHLIGHT);
        assertThat(field.label.getTextFill()).as("in the focused field").isEqualTo(Color.WHITE);

        robot.moveTo(other); // away from the list: the selected row is lit
        fx(combo::show);
        assertThat(field.label.getTextFill()).as("in the field, list open").isEqualTo(Color.BLACK);
        ListView<?> list = (ListView<?>) ((ComboBoxListViewSkin<?>) combo.getSkin()).getPopupContent();
        assertThat(listLabels(list)).containsExactly(Color.BLACK, Color.WHITE, Color.BLACK);
        Node third = listCells(list).get(2);
        robot.moveTo(third);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(listLabels(list)).as("only the row under the mouse is lit")
                .containsExactly(Color.BLACK, Color.BLACK, Color.WHITE);
        fx(combo::hide);
        fx(() -> combo.setDisable(true));
        assertThat(field.label.getTextFill()).as("disabled").isEqualTo(field.getTextFill()).isNotEqualTo(Color.BLACK);
    }

    private static final Color HIGHLIGHT = Color.web("#0a246a");

    /** Shows its text in a label, as cells with icons and layouts of their own do. */
    private static final class LabelCell extends ListCell<String> {
        final Label label = new Label();

        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            label.setText(item);
            setGraphic(empty ? null : new HBox(label));
        }
    }

    private static List<LabelCell> listCells(ListView<?> list) {
        return list.lookupAll(".list-cell").stream().map(LabelCell.class::cast).filter(c -> !c.isEmpty())
                .sorted(Comparator.comparingInt(IndexedCell::getIndex)).toList();
    }

    private static List<Paint> listLabels(ListView<?> list) {
        return listCells(list).stream().map(c -> c.label.getTextFill()).toList();
    }

    // ---- Helpers ----

    private static Node graphicFor(String item) {
        return switch (item) {
            case "button" -> new Button("Press");
            case "image" -> new Rectangle(32, 32);
            default -> null;
        };
    }

    private static void assertStandardRows(TreeTableView<String> table) {
        for (IndexedCell<?> row : rows(table)) {
            assertThat(row.getHeight()).as("height of row " + row.getIndex()).isEqualTo(14);
            Skin<?> skin = row.getSkin();
            assertThat(((TreeTableRowSkin<?>) skin).getIndent()).as("indent of row " + row.getIndex()).isEqualTo(19);
        }
    }

    private void fx(Runnable action) {
        robot.interact(action);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private void show(Parent root) {
        fx(() -> {
            stage = new Stage();
            stage.setScene(new Scene(root, 520, 400));
            stage.show();
        });
    }

    /** The visible rows with items, from the top. */
    private static List<IndexedCell<?>> rows(Control table) {
        List<IndexedCell<?>> rows = new ArrayList<>();
        for (String selector : List.of(".table-row-cell", ".tree-table-row-cell")) {
            for (Node n : table.lookupAll(selector)) {
                if (n instanceof IndexedCell<?> c && c.isVisible() && !c.isEmpty() && c.getParent().isVisible()) rows.add(c);
            }
        }
        rows.sort(Comparator.comparingInt(IndexedCell::getIndex));
        return rows;
    }

    private static List<Double> rowHeights(Control table, int count) {
        List<IndexedCell<?>> rows = rows(table);
        assertThat(rows).extracting(IndexedCell::getIndex).hasSize(count).doesNotHaveDuplicates();
        // One under another, without gaps.
        for (int i = 1; i < count; i++) {
            assertThat(rows.get(i).getLayoutY()).isEqualTo(rows.get(i - 1).getLayoutY() + rows.get(i - 1).getHeight());
        }
        return rows.stream().map(IndexedCell::getHeight).toList();
    }

    private static void assertRowsContainTheirCells(Control table, int count) {
        for (IndexedCell<?> row : rows(table)) {
            for (Node cell : row.getChildrenUnmodifiable()) {
                if (!(cell instanceof IndexedCell<?> c)) continue;
                for (Node n : c.getChildrenUnmodifiable()) {
                    if (n instanceof javafx.scene.text.Text t && t.getText().isEmpty()) continue;
                    Bounds b = row.sceneToLocal(n.localToScene(n.getLayoutBounds()));
                    // (The text's line box overhangs by its empty last pixel.)
                    assertThat(b.getMinY()).as(n + " in row " + row.getIndex()).isGreaterThanOrEqualTo(-1.5);
                    assertThat(b.getMaxY()).as(n + " in row " + row.getIndex()).isLessThanOrEqualTo(row.getHeight() + 1.5);
                }
            }
        }
    }
}
