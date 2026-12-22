package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.shape.Line;
import javafx.util.Callback;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

/**
 * A tree row as Windows draws it (comctl32's tree view with TVS_HASLINES and
 * TVS_HASBUTTONS): dotted lines joining each item to its parent and
 * siblings, a 9x9 box with + or - on items that have children, the item's
 * {@linkplain TreeItem#getGraphic() graphic} (its icon), and the text, which
 * alone is highlighted when selected.
 *
 * <p>Each level is 19px wide; an item's line and box are centred 8px into
 * its level's column, its icon starts at the column's end, the text 3px
 * after the icon. Like Explorer's folder tree, the top-level items have no
 * lines or box (comctl32 without TVS_LINESATROOT) unless {@link
 * #linesAtRootProperty() linesAtRoot} is set.
 *
 * <p>Use with {@link #forTreeView()}. Style class {@code lined-tree-cell},
 * with {@code tree-lines} (the lines' pane), {@code tree-line} (each dotted
 * line), {@code expander} (the box) and {@code item-text} (the text).
 */
public class LinedTreeCell<T> extends TreeCell<T> {
    private static final double INDENT = 19, CENTER = 8, ICON_GAP = 3;

    private final StringConverter<T> converter;
    private final Pane lines = new Pane();
    private final Region expander = new Region();
    private final Label text = new Label();
    private final HBox row = new HBox();
    private final BooleanProperty linesAtRoot = new SimpleBooleanProperty(this, "linesAtRoot", false) {
        @Override
        protected void invalidated() {
            refresh();
        }
    };

    public LinedTreeCell() {
        this(null);
    }

    /** @param converter the items' text; null for {@code toString()} */
    public LinedTreeCell(StringConverter<T> converter) {
        this.converter = converter;
        getStyleClass().add("lined-tree-cell");
        lines.getStyleClass().add("tree-lines");
        expander.getStyleClass().add("expander");
        expander.setManaged(false);
        text.getStyleClass().add("item-text");
        text.setMinWidth(Region.USE_PREF_SIZE);
        row.getStyleClass().add("tree-row");
        row.setFillHeight(true);
        // No JavaFX disclosure arrows: the box is drawn with the lines.
        setDisclosureNode(new Region());
        expander.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && getTreeItem() != null) {
                getTreeItem().setExpanded(!getTreeItem().isExpanded());
                e.consume();
            }
        });
        expander.setOnMousePressed(e -> e.consume());
    }

    /** A cell factory for a tree view. */
    public static <T> Callback<TreeView<T>, TreeCell<T>> forTreeView() {
        return tree -> new LinedTreeCell<>();
    }

    /** A cell factory for a tree view, with the items' text. */
    public static <T> Callback<TreeView<T>, TreeCell<T>> forTreeView(StringConverter<T> converter) {
        return tree -> new LinedTreeCell<>(converter);
    }

    /** Gives the top-level items lines and boxes too (comctl32's TVS_LINESATROOT). */
    public final BooleanProperty linesAtRootProperty() { return linesAtRoot; }
    public final boolean isLinesAtRoot() { return linesAtRoot.get(); }
    public final void setLinesAtRoot(boolean value) { linesAtRoot.set(value); }

    @Override
    protected void updateItem(T item, boolean empty) {
        super.updateItem(item, empty);
        setText(null);
        refresh();
    }

    private void refresh() {
        TreeItem<T> treeItem = getTreeItem();
        if (isEmpty() || treeItem == null || getTreeView() == null) {
            setGraphic(null);
            return;
        }
        T item = getItem();
        text.setText(converter != null ? converter.toString(item) : item == null ? "" : item.toString());
        drawLines(treeItem);

        List<Node> children = new ArrayList<>();
        children.add(lines);
        Node icon = treeItem.getGraphic();
        if (icon != null) children.add(icon);
        children.add(text);
        row.getChildren().setAll(children);
        row.setSpacing(0);
        if (icon != null) HBox.setMargin(text, new javafx.geometry.Insets(0, 0, 0, ICON_GAP));
        else HBox.setMargin(text, null);
        // TreeCellSkin puts 3px before the graphic when the item has one:
        // the lines start at the row's left edge.
        row.setTranslateX(icon != null ? -3 : 0);
        setGraphic(row);
    }

    private void drawLines(TreeItem<T> treeItem) {
        TreeView<T> tree = getTreeView();
        // The item's ancestors from the top visible level down to the item.
        List<TreeItem<T>> path = new ArrayList<>();
        for (TreeItem<T> i = treeItem; i != null; i = i.getParent()) path.addFirst(i);
        if (!tree.isShowRoot() && !path.isEmpty()) path.removeFirst();
        int depth = path.size() - (isLinesAtRoot() ? 0 : 1);

        double h = Math.max(16, getHeight() > 0 ? getHeight() : 16);
        double mid = Math.floor(h / 2);
        List<Node> shapes = new ArrayList<>();
        for (int c = 0; c < depth; c++) {
            TreeItem<T> owner = path.get(isLinesAtRoot() ? c : c + 1);
            double x = c * INDENT + CENTER + 0.5;
            boolean more = owner.nextSibling() != null;
            if (c < depth - 1) {
                if (more) shapes.add(line(x, 0, x, h));
            } else {
                boolean first = owner.getParent() == null || (isLinesAtRoot() && owner.previousSibling() == null
                        && path.size() == 1);
                if (!first) shapes.add(line(x, 0, x, mid));
                if (more) shapes.add(line(x, mid, x, h));
                shapes.add(line(x, mid + 0.5, (c + 1) * INDENT, mid + 0.5));
                if (!owner.isLeaf()) {
                    expander.resizeRelocate(c * INDENT + CENTER - 4, mid - 4, 9, 9);
                    shapes.add(expander);
                }
            }
        }
        lines.getChildren().setAll(shapes);
        double w = depth * INDENT;
        lines.setMinSize(w, h);
        lines.setPrefSize(w, h);
        lines.setMaxSize(w, h);
    }

    private static Line line(double x1, double y1, double x2, double y2) {
        Line l = new Line(x1, y1, x2, y2);
        l.getStyleClass().add("tree-line");
        l.setManaged(false);
        return l;
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        // The row's height is known only now.
        if (getTreeItem() != null && !isEmpty() && Math.abs(lines.getPrefHeight() - getHeight()) > 0.5) {
            drawLines(getTreeItem());
        }
    }
}
