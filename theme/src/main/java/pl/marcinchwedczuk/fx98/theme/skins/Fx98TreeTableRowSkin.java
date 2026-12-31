package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.scene.Node;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableRow;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.skin.TreeTableRowSkin;

/**
 * A tree table row at least as high as {@code -fx-cell-size} (14px, as in
 * Windows' report views) and as high as its cells and its item's icon need.
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98TreeTableRowSkin<T> extends TreeTableRowSkin<T> {
    public Fx98TreeTableRowSkin(TreeTableRow<T> row) {
        super(row);
        registerChangeListener(cellSizeProperty(), e -> RowHeights.restyleIfReset(row, cellSizeProperty()));
        registerChangeListener(indentProperty(), e -> {
            RowHeights.restyleIfReset(row, indentProperty());
            row.requestLayout();
        });
    }

    @Override
    protected double computePrefHeight(double width, double topInset, double rightInset, double bottomInset, double leftInset) {
        // Also has the row update its cells.
        double height = super.computePrefHeight(width, topInset, rightInset, bottomInset, leftInset);
        TreeTableView<T> table = getSkinnable().getTreeTableView();
        if (table != null && table.getFixedCellSize() > 0) return height;
        double content = RowHeights.contentHeight(getChildren(), cellSizeProperty());
        TreeItem<T> item = getSkinnable().isEmpty() ? null : getSkinnable().getTreeItem();
        Node icon = item == null ? null : item.getGraphic();
        if (icon != null) content = Math.max(content, icon.prefHeight(-1));
        return topInset + snapSizeY(content) + bottomInset;
    }
}
