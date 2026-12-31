package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.beans.property.ReadOnlyProperty;
import javafx.collections.ObservableList;
import javafx.css.CssMetaData;
import javafx.css.StyleOrigin;
import javafx.css.Styleable;
import javafx.css.StyleableProperty;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.TableCell;
import javafx.scene.control.TreeTableCell;

import java.util.List;
import java.util.Objects;

/** What the skins of table and tree table rows share: rows as high as their cells need. */
final class RowHeights {
    /** comctl32's report view: the text + 1. The stylesheet's -fx-cell-size, until it arrives. */
    private static final double DEFAULT_ROW_HEIGHT = 14;

    private RowHeights() { }

    /**
     * The height of a row's content: its {@code -fx-cell-size}, or more if a
     * cell needs it. (JavaFX's own skin doesn't ask the cells when the size is
     * below 24px.)
     */
    static double contentHeight(List<Node> children, ReadOnlyProperty<Number> cellSize) {
        // Null: not styled yet; the property then says JavaFX's 24px.
        boolean styled = ((StyleableProperty<?>) cellSize).getStyleOrigin() != null;
        double height = styled ? cellSize.getValue().doubleValue() : DEFAULT_ROW_HEIGHT;
        for (Node n : children) {
            if (n instanceof IndexedCell<?> cell) height = Math.max(height, cell.prefHeight(wrappingWidth(cell)));
        }
        return height;
    }

    /** The width a cell's text wraps at: its column's; -1 for one that doesn't wrap. */
    private static double wrappingWidth(IndexedCell<?> cell) {
        if (cell.getContentBias() != Orientation.HORIZONTAL) return -1;
        if (cell instanceof TableCell<?, ?> c && c.getTableColumn() != null) return c.getTableColumn().getWidth();
        if (cell instanceof TreeTableCell<?, ?> c && c.getTableColumn() != null) return c.getTableColumn().getWidth();
        return -1;
    }

    /**
     * JavaFX's shared style cache can put a property of a skin that comes
     * from -fx-skin back to its initial value (see {@link Fx98TreeCellSkin}):
     * when it does, has the row styled again. If a stylesheet asks for the
     * initial value, that changes nothing.
     */
    static void restyleIfReset(IndexedCell<?> row, ReadOnlyProperty<Number> property) {
        @SuppressWarnings("unchecked")
        StyleableProperty<Number> styleable = (StyleableProperty<Number>) property;
        if (styleable.getStyleOrigin() == StyleOrigin.USER) return;
        @SuppressWarnings("unchecked")
        CssMetaData<Styleable, Number> meta = (CssMetaData<Styleable, Number>) styleable.getCssMetaData();
        if (!Objects.equals(meta.getInitialValue(row).doubleValue(), property.getValue().doubleValue())) return;
        ObservableList<String> classes = row.getStyleClass();
        if (!classes.isEmpty()) classes.set(0, classes.get(0));
    }
}
