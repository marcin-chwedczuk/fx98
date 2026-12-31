package pl.marcinchwedczuk.fx98.browser.samples.lists;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeTableRow;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.layout.HBox;
import javafx.util.Callback;
import pl.marcinchwedczuk.fx98.browser.samples.FakeFocus;

/**
 * Cell and row factories that put one row into a state that normally needs
 * the mouse or a real edit: hovered, or being edited.
 *
 * <p>Cells are reused for different rows as the view scrolls, so the state is
 * decided by the cell's current index, not set once.
 *
 * <p>A real edit moves keyboard focus into the editor, which would steal it
 * from the browser. So the "editing" cell shows the editor the way
 * {@code TextFieldListCell} does (text cleared, a selected TextField as the
 * graphic) using a {@link FakeFocus} text field.
 */
final class SpecialCells {
    private static final PseudoClass HOVER = PseudoClass.getPseudoClass("hover");

    /** No row in this state. */
    static final int NONE = -1;

    private SpecialCells() { }

    static <T> Callback<ListView<T>, ListCell<T>> listCells(int hoverIndex, int editIndex) {
        return list -> new ListCell<>() {
            private final EditorCache editor = new EditorCache(this, editIndex, "text-field-list-cell");

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                editor.show(empty ? null : item, null, getIndex());
            }

            @Override
            public void updateIndex(int index) {
                super.updateIndex(index);
                pseudoClassStateChanged(HOVER, index == hoverIndex);
            }
        };
    }

    static <T> Callback<TreeView<T>, TreeCell<T>> treeCells(int hoverIndex, int editIndex) {
        return tree -> new TreeCell<>() {
            private final EditorCache editor = new EditorCache(this, editIndex, "text-field-tree-cell");

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                Node graphic = empty || getTreeItem() == null ? null : getTreeItem().getGraphic();
                editor.show(empty ? null : item, graphic, getIndex());
                // fx98 doesn't highlight a tree cell that is really being edited.
                setStyle(!empty && getIndex() == editIndex ? "-fx98-row-selection: transparent;" : null);
            }

            @Override
            public void updateIndex(int index) {
                super.updateIndex(index);
                pseudoClassStateChanged(HOVER, index == hoverIndex);
            }
        };
    }

    static <T> Callback<TableView<T>, TableRow<T>> tableRows(int hoverIndex) {
        return table -> new TableRow<>() {
            @Override
            public void updateIndex(int index) {
                super.updateIndex(index);
                pseudoClassStateChanged(HOVER, index == hoverIndex);
            }
        };
    }

    static <T> Callback<TreeTableView<T>, TreeTableRow<T>> treeTableRows(int hoverIndex) {
        return table -> new TreeTableRow<>() {
            @Override
            public void updateIndex(int index) {
                super.updateIndex(index);
                pseudoClassStateChanged(HOVER, index == hoverIndex);
            }
        };
    }

    /**
     * Shows an item like the default cell does, or, for the edited row, like a
     * TextField*Cell in edit mode: no text, the editor as the graphic (next to
     * the item graphic, as TextFieldTreeCell does). Like the real cells, every
     * cell of an editable factory carries the {@code text-field-*-cell} class.
     * One editor per cell is reused.
     */
    static final class EditorCache {
        /** Spacing TextFieldTreeCell uses between the item graphic and the editor. */
        private static final double GRAPHIC_GAP = 3;

        private final IndexedCell<?> cell;
        private final int editIndex;
        private TextField editor;

        EditorCache(IndexedCell<?> cell, int editIndex, String editableStyleClass) {
            this.cell = cell;
            this.editIndex = editIndex;
            if (editIndex != NONE) {
                cell.getStyleClass().add(editableStyleClass);
            }
        }

        void show(Object item, Node graphic, int index) {
            if (item == null) {
                cell.setText(null);
                cell.setGraphic(null);
            } else if (index == editIndex) {
                TextField field = editor(item.toString());
                cell.setText(null);
                cell.setGraphic(graphic == null ? field : new HBox(GRAPHIC_GAP, graphic, field));
            } else {
                cell.setText(item.toString());
                cell.setGraphic(graphic);
            }
        }

        private TextField editor(String text) {
            if (editor == null) {
                editor = new FakeFocus.FocusedTextField();
            }
            editor.setText(text);
            editor.selectAll();
            return editor;
        }
    }
}
