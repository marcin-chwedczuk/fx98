package pl.marcinchwedczuk.fx98.browser.samples.lists;

import javafx.beans.binding.Bindings;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.control.skin.TableColumnHeader;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;
import pl.marcinchwedczuk.fx98.browser.samples.lists.ListsData.FileEntry;

import java.time.LocalDate;
import java.util.List;
import java.util.function.UnaryOperator;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focusedByMouse;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onDescendant;

public class TableViewSample implements ComponentSample {
    @Override
    public String name() {
        return "TableView";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), TableView.class)
                .note("Windows 2000 report views have no grid lines and no alternating row colours; "
                        + "modena draws both. Pressing a header also focuses the table. Column resize "
                        + "areas and cursors cannot be shown here.");

        page.states()
                .tile("Selection, table not focused", selected(table(), 2))
                .tile("Selection, table focused", focused(selected(table(), 2)))
                .tile("Multiple rows, focused", focused(multiSelected(table(), 1, 2, 3)))
                .tile("Cell selection, focused", focused(cellSelected(table(), 2)))
                .tile("Focused row, not selected", focused(focusedRow(multiSelected(table(), 1), 3)))
                .tile("Hover row", hoverRow(table(), 1))
                .tile("Editing a cell", editing(table(), 4))
                .tile("Sorted by size, descending", sortedBySize(table()))
                .tile("Sorted by type, then name", sortedByTypeThenName(table()))
                .tile("Column header hover", onFirstHeader(table(), ForcedState::hovered))
                .tile("Column header pressed", onFirstHeader(focusedByMouse(table()),
                        header -> ForcedState.pressedPart(ForcedState.hovered(header))))
                .tile("Empty (placeholder)", empty())
                .tile("Disabled", disabled(selected(table(), 2)));

        page.variants()
                .tile("Nested column headers", nestedColumns())
                .tile("Column menu button", menuButton(table()))
                .tile("Columns fit the width", constrained(table()))
                .tile("Narrow columns (column filler)", narrowColumns(table()));

        page.interactive()
                .tile("Sort (click headers), reorder and resize columns, double-click a name to rename",
                        interactiveTable());

        return page.build();
    }

    private static TableView<FileEntry> table() {
        TableView<FileEntry> table = new TableView<>(ListsData.files());
        table.getColumns().setAll(List.of(nameColumn(), sizeColumn(), typeColumn(), modifiedColumn()));
        table.setPrefSize(330, 160);
        return table;
    }

    private static TableColumn<FileEntry, String> nameColumn() {
        TableColumn<FileEntry, String> column = new TableColumn<>("Name");
        column.setCellValueFactory(c -> c.getValue().nameProperty());
        column.setPrefWidth(130);
        return column;
    }

    private static TableColumn<FileEntry, Long> sizeColumn() {
        TableColumn<FileEntry, Long> column = new TableColumn<>("Size");
        column.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().sizeKb()));
        column.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Long size, boolean empty) {
                super.updateItem(size, empty);
                FileEntry file = empty || getTableRow() == null ? null : getTableRow().getItem();
                setText(file == null ? null : file.sizeText());
            }
        });
        column.setStyle("-fx-alignment: CENTER-RIGHT;");
        column.setPrefWidth(80);
        return column;
    }

    private static TableColumn<FileEntry, String> typeColumn() {
        TableColumn<FileEntry, String> column = new TableColumn<>("Type");
        column.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().type()));
        column.setPrefWidth(130);
        return column;
    }

    private static TableColumn<FileEntry, LocalDate> modifiedColumn() {
        TableColumn<FileEntry, LocalDate> column = new TableColumn<>("Modified");
        column.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().modified()));
        column.setPrefWidth(90);
        return column;
    }

    private static TableView<FileEntry> selected(TableView<FileEntry> table, int row) {
        table.getSelectionModel().select(row);
        return table;
    }

    private static TableView<FileEntry> multiSelected(TableView<FileEntry> table, int... rows) {
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        for (int row : rows) {
            table.getSelectionModel().select(row);
        }
        return table;
    }

    private static TableView<FileEntry> cellSelected(TableView<FileEntry> table, int row) {
        table.getSelectionModel().setCellSelectionEnabled(true);
        table.getSelectionModel().select(row, table.getColumns().get(2));
        return table;
    }

    private static TableView<FileEntry> focusedRow(TableView<FileEntry> table, int row) {
        table.getFocusModel().focus(row);
        return table;
    }

    /**
     * The visible header of the first column. The skin also has a hidden,
     * 0x0 {@code .column-header} (the root header's label), so filter on the column.
     */
    private static TableView<FileEntry> onFirstHeader(TableView<FileEntry> table, UnaryOperator<Node> state) {
        return onDescendant(table, ".column-header",
                node -> node instanceof TableColumnHeader header && header.getTableColumn() != null, state);
    }

    private static TableView<FileEntry> sortedByTypeThenName(TableView<FileEntry> table) {
        table.getSortOrder().setAll(List.of(table.getColumns().get(2), table.getColumns().get(0)));
        return table;
    }

    private static TableView<FileEntry> narrowColumns(TableView<FileEntry> table) {
        table.getColumns().forEach(column -> column.setPrefWidth(60));
        return table;
    }

    private static TableView<FileEntry> hoverRow(TableView<FileEntry> table, int row) {
        table.setRowFactory(SpecialCells.tableRows(row));
        return table;
    }

    /** The name cell of {@code row} looks like a TextFieldTableCell being edited. */
    @SuppressWarnings("unchecked")
    private static TableView<FileEntry> editing(TableView<FileEntry> table, int row) {
        TableColumn<FileEntry, String> name = (TableColumn<FileEntry, String>) table.getColumns().get(0);
        name.setCellFactory(c -> new TableCell<>() {
            private final SpecialCells.EditorCache editor =
                    new SpecialCells.EditorCache(this, row, "text-field-table-cell");

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                editor.show(empty ? null : item, null, getIndex());
            }
        });
        return selected(table, row);
    }

    private static TableView<FileEntry> sortedBySize(TableView<FileEntry> table) {
        TableColumn<FileEntry, ?> size = table.getColumns().get(1);
        size.setSortType(TableColumn.SortType.DESCENDING);
        table.getSortOrder().add(size);
        return table;
    }

    private static TableView<FileEntry> empty() {
        TableView<FileEntry> table = table();
        table.setItems(FXCollections.observableArrayList());
        table.setPlaceholder(new Label("This folder is empty."));
        return table;
    }

    private static TableView<FileEntry> nestedColumns() {
        TableView<FileEntry> table = new TableView<>(ListsData.files());
        TableColumn<FileEntry, String> details = new TableColumn<>("Details");
        details.getColumns().setAll(List.of(typeColumn(), modifiedColumnAsString()));
        table.getColumns().setAll(List.of(nameColumn(), details));
        table.setPrefSize(330, 160);
        return table;
    }

    private static TableColumn<FileEntry, String> modifiedColumnAsString() {
        TableColumn<FileEntry, String> column = new TableColumn<>("Modified");
        column.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().modified().toString()));
        return column;
    }

    private static TableView<FileEntry> menuButton(TableView<FileEntry> table) {
        table.setTableMenuButtonVisible(true);
        return table;
    }

    private static TableView<FileEntry> constrained(TableView<FileEntry> table) {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        return table;
    }

    @SuppressWarnings("unchecked")
    private static Node interactiveTable() {
        TableView<FileEntry> table = table();
        table.setPrefSize(460, 220);
        table.setEditable(true);
        table.setTableMenuButtonVisible(true);
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        TableColumn<FileEntry, String> name = (TableColumn<FileEntry, String>) table.getColumns().get(0);
        name.setCellFactory(TextFieldTableCell.forTableColumn());

        Label status = new Label();
        status.textProperty().bind(Bindings.size(table.getSelectionModel().getSelectedIndices())
                .asString("%d object(s) selected"));
        return new VBox(6, table, status);
    }
}
