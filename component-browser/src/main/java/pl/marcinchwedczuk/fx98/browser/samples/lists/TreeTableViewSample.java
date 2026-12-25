package pl.marcinchwedczuk.fx98.browser.samples.lists;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableCell;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.cell.TextFieldTreeTableCell;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;
import pl.marcinchwedczuk.fx98.browser.samples.lists.ListsData.FileEntry;

import java.util.List;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;

public class TreeTableViewSample implements ComponentSample {
    @Override
    public String name() {
        return "TreeTableView";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), TreeTableView.class);

        page.states()
                .tile("Selection, not focused", selected(treeTable(), 3))
                .tile("Selection, focused", focused(selected(treeTable(), 3)))
                .tile("Multiple rows, focused", focused(multiSelected(treeTable(), 2, 3, 4)))
                .tile("Hover row", hoverRow(treeTable(), 2))
                .tile("Sorted by name", sortedByName(treeTable()))
                .tile("Empty (placeholder)", empty())
                .tile("Disabled", disabled(selected(treeTable(), 3)));

        page.interactive()
                .tile("Expand folders, sort, double-click a name to rename", interactiveTreeTable());

        return page.build();
    }

    private static TreeTableView<FileEntry> treeTable() {
        TreeTableView<FileEntry> table = new TreeTableView<>(ListsData.fileTree());
        table.getColumns().setAll(List.of(nameColumn(), sizeColumn(), typeColumn()));
        table.setPrefSize(360, 170);
        return table;
    }

    private static TreeTableColumn<FileEntry, String> nameColumn() {
        TreeTableColumn<FileEntry, String> column = new TreeTableColumn<>("Name");
        column.setCellValueFactory(c -> c.getValue().getValue().nameProperty());
        column.setPrefWidth(170);
        return column;
    }

    /** Sorts by the size in KB; shows it formatted, blank for folders. */
    private static TreeTableColumn<FileEntry, Long> sizeColumn() {
        TreeTableColumn<FileEntry, Long> column = new TreeTableColumn<>("Size");
        column.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getValue().sizeKb()));
        column.setCellFactory(c -> new TreeTableCell<>() {
            @Override
            protected void updateItem(Long size, boolean empty) {
                super.updateItem(size, empty);
                FileEntry file = empty || getTableRow() == null ? null : getTableRow().getItem();
                setText(file == null ? null : file.sizeText());
            }
        });
        column.setStyle("-fx-alignment: CENTER-RIGHT;");
        column.setPrefWidth(70);
        return column;
    }

    private static TreeTableColumn<FileEntry, String> typeColumn() {
        TreeTableColumn<FileEntry, String> column = new TreeTableColumn<>("Type");
        column.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getValue().type()));
        column.setPrefWidth(110);
        return column;
    }

    private static TreeTableView<FileEntry> selected(TreeTableView<FileEntry> table, int row) {
        table.getSelectionModel().select(row);
        return table;
    }

    private static TreeTableView<FileEntry> multiSelected(TreeTableView<FileEntry> table, int... rows) {
        table.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        for (int row : rows) {
            table.getSelectionModel().select(row);
        }
        return table;
    }

    private static TreeTableView<FileEntry> hoverRow(TreeTableView<FileEntry> table, int row) {
        table.setRowFactory(SpecialCells.treeTableRows(row));
        return table;
    }

    private static TreeTableView<FileEntry> sortedByName(TreeTableView<FileEntry> table) {
        table.getSortOrder().add(table.getColumns().get(0));
        return table;
    }

    private static TreeTableView<FileEntry> empty() {
        TreeTableView<FileEntry> table = treeTable();
        table.setRoot(null);
        table.setPlaceholder(new Label("This folder is empty."));
        return table;
    }

    @SuppressWarnings("unchecked")
    private static Node interactiveTreeTable() {
        TreeTableView<FileEntry> table = treeTable();
        table.setPrefSize(460, 240);
        table.setEditable(true);
        table.setTableMenuButtonVisible(true);
        ((TreeTableColumn<FileEntry, String>) table.getColumns().get(0))
                .setCellFactory(TextFieldTreeTableCell.forTreeTableColumn());

        Label status = new Label();
        status.textProperty().bind(table.getSelectionModel().selectedItemProperty()
                .map(TreeItem::getValue).map(f -> "Selected: " + f.name()).orElse("Nothing selected"));
        return new VBox(6, table, status);
    }
}
