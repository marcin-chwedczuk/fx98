package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.skin.TableRowSkin;

/**
 * A table row at least as high as {@code -fx-cell-size} (14px, as in
 * Windows' report views) and as high as its cells need: buttons, images and
 * wrapped text aren't cut off.
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98TableRowSkin<T> extends TableRowSkin<T> {
    public Fx98TableRowSkin(TableRow<T> row) {
        super(row);
        registerChangeListener(cellSizeProperty(), e -> RowHeights.restyleIfReset(row, cellSizeProperty()));
    }

    @Override
    protected double computePrefHeight(double width, double topInset, double rightInset, double bottomInset, double leftInset) {
        // Also has the row update its cells.
        double height = super.computePrefHeight(width, topInset, rightInset, bottomInset, leftInset);
        TableView<T> table = getSkinnable().getTableView();
        if (table != null && table.getFixedCellSize() > 0) return height;
        return topInset + snapSizeY(RowHeights.contentHeight(getChildren(), cellSizeProperty())) + bottomInset;
    }
}
