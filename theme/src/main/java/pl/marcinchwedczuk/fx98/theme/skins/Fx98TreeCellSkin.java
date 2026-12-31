package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.css.CssMetaData;
import javafx.css.PseudoClass;
import javafx.css.StyleOrigin;
import javafx.css.StyleableProperty;
import javafx.event.EventHandler;
import javafx.event.WeakEventHandler;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.control.skin.TreeCellSkin;
import javafx.scene.layout.Region;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.PathElement;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A tree row as comctl32 draws it (TVS_HASLINES | TVS_HASBUTTONS |
 * TVS_LINESATROOT): dotted lines joining every item to its parent and
 * siblings, the item's icon right after its level's column (the expand
 * box's), and only the text highlighted when selected, the focus rectangle
 * around it.
 *
 * <p>Like Explorer's folder tree, a tree view with style class
 * {@code no-root-lines} has no lines or boxes on its top level (comctl32
 * without TVS_LINESATROOT), whose items start at the left edge.
 *
 * <p>Adds two children to the cell: {@code tree-lines} (a path of the
 * dotted lines' pixels) and {@code text-box} (behind the text: the
 * highlight and the focus rectangle). A row with a graphic and no text
 * (and not being edited) has the pseudo-class {@code graphic-only}, and the
 * box behind the graphic.
 */
public class Fx98TreeCellSkin<T> extends TreeCellSkin<T> {
    /** Style class of a tree view without lines and boxes on its top level. */
    public static final String NO_ROOT_LINES = "no-root-lines";

    // TreeCellSkin's gap between the expand box's column and the graphic is
    // 3px; comctl32 puts the icon 1px into the column.
    private static final double GRAPHIC_SHIFT = 4;
    private static final double TEXT_BOX_PADDING = 2;
    private static final PseudoClass GRAPHIC_ONLY = PseudoClass.getPseudoClass("graphic-only");
    private static final String BOX_CENTRE_KEY = Fx98TreeCellSkin.class.getName() + ".boxCentre";
    private static final String ROW_HEIGHTS_KEY = Fx98TreeCellSkin.class.getName() + ".rowHeights";

    private final Path lines = new Path();
    private final Region textBox = new Region();

    private final EventHandler<TreeItem.TreeModificationEvent<T>> structureChanged =
            e -> getSkinnable().requestLayout();
    private final WeakEventHandler<TreeItem.TreeModificationEvent<T>> weakStructureChanged =
            new WeakEventHandler<>(structureChanged);
    private TreeItem<T> watchedRoot;
    private final InvalidationListener rootChanged = o -> watchRoot();
    private final WeakInvalidationListener weakRootChanged = new WeakInvalidationListener(rootChanged);
    private TreeView<T> watchedTree;
    private double lastIndent = Double.NaN;

    public Fx98TreeCellSkin(TreeCell<T> cell) {
        super(cell);
        lines.getStyleClass().add("tree-lines");
        lines.setManaged(false);
        textBox.getStyleClass().add("text-box");
        textBox.setManaged(false);
        textBox.setMouseTransparent(true);
        addOwnChildren();

        // A row's lines depend on its item's siblings and ancestors, which
        // can change without the row's item changing.
        registerChangeListener(cell.treeViewProperty(), e -> watchRoot());
        registerChangeListener(cell.indexProperty(), e -> cell.requestLayout());
        registerChangeListener(cell.textProperty(), e -> updateGraphicOnly());
        registerChangeListener(cell.graphicProperty(), e -> updateGraphicOnly());
        registerChangeListener(cell.contentDisplayProperty(), e -> updateGraphicOnly());
        registerChangeListener(cell.editingProperty(), e -> updateGraphicOnly());
        updateGraphicOnly();
        // The skin, set by the stylesheet, gets its -fx-indent a CSS pass
        // after the cell's first layout; TreeCellSkin doesn't lay out again.
        registerChangeListener(indentProperty(), e -> {
            restyleIfIndentLost();
            cell.requestLayout();
        });
        watchRoot();
    }

    /**
     * Works around JavaFX's shared style cache losing -fx-indent.
     *
     * <p>Cells in the same state share their computed styles (one entry
     * per state). A cell that gets this skin from -fx-skin is styled once
     * before the skin exists, without the skin's -fx-indent; when that
     * first styling makes a state's entry (a leaf row of a tree without the
     * focus, say), the entry has no -fx-indent, and CSS puts every other
     * cell entering that state back to the initial indent (CssStyleHelper's
     * fast path, JDK-8127435's reset). The rows then lie at 10px a level.
     *
     * <p>When CSS puts the indent back to its initial value, this has the
     * cell styled again (if a stylesheet does ask for the initial value,
     * that changes nothing).
     */
    private void restyleIfIndentLost() {
        @SuppressWarnings("unchecked")
        StyleableProperty<Number> indent = (StyleableProperty<Number>) (StyleableProperty<?>) indentProperty();
        double now = getIndent();
        boolean reset = now != lastIndent && indent.getStyleOrigin() != StyleOrigin.USER
                && initialIndent(indent) == now;
        lastIndent = now;
        if (reset) {
            // Replacing a style class with itself re-styles the cell with
            // the same styles: JavaFX then looks every value up again and
            // puts it into the shared entry.
            List<String> classes = getSkinnable().getStyleClass();
            if (!classes.isEmpty()) classes.set(0, classes.get(0));
        }
    }

    @SuppressWarnings("unchecked")
    private double initialIndent(StyleableProperty<Number> indent) {
        CssMetaData<TreeCell<T>, Number> meta = (CssMetaData<TreeCell<T>, Number>) indent.getCssMetaData();
        Number initial = meta.getInitialValue(getSkinnable());
        return initial == null ? Double.NaN : initial.doubleValue();
    }

    @Override
    public void dispose() {
        watch(null);
        if (watchedTree != null) watchedTree.rootProperty().removeListener(weakRootChanged);
        watchedTree = null;
        getSkinnable().pseudoClassStateChanged(GRAPHIC_ONLY, false);
        getChildren().removeAll(lines, textBox);
        super.dispose();
    }

    @Override
    protected void updateChildren() {
        super.updateChildren();
        addOwnChildren();
    }

    private void addOwnChildren() {
        // LabeledSkinBase's constructor updates the children before this
        // skin's fields are set: the constructor adds them then.
        if (lines == null) return;
        // Behind the label and the box.
        getChildren().removeAll(lines, textBox);
        getChildren().addAll(0, List.of(lines, textBox));
    }

    private void watchRoot() {
        TreeView<T> tree = getSkinnable() == null ? null : getSkinnable().getTreeView();
        if (tree != watchedTree) {
            if (watchedTree != null) watchedTree.rootProperty().removeListener(weakRootChanged);
            if (tree != null) tree.rootProperty().addListener(weakRootChanged);
            watchedTree = tree;
        }
        watch(tree == null ? null : tree.getRoot());
    }

    private void watch(TreeItem<T> root) {
        if (root == watchedRoot) return;
        if (watchedRoot != null) watchedRoot.removeEventHandler(TreeItem.treeNotificationEvent(), weakStructureChanged);
        if (root != null) root.addEventHandler(TreeItem.treeNotificationEvent(), weakStructureChanged);
        watchedRoot = root;
    }

    @Override
    protected void layoutChildren(double x, double y, double w, double h) {
        TreeCell<T> cell = getSkinnable();
        TreeView<T> tree = cell.getTreeView();
        if (tree == null) {
            super.layoutChildren(x, y, w, h);
            return;
        }
        refreshIfStale(cell, tree);

        boolean rootLines = !tree.getStyleClass().contains(NO_ROOT_LINES);
        double indent = getIndent();
        double shift = rootLines ? 0 : indent;
        super.layoutChildren(x - shift, y, w + shift, h);
        // A new skin gets its -fx-indent in the CSS pass that TreeCellSkin
        // runs while it lays out (updateDisclosureNode applies the CSS): the
        // box was placed with the new indent, the rest with the old one.
        if (getIndent() != indent) {
            indent = getIndent();
            shift = rootLines ? 0 : indent;
            super.layoutChildren(x - shift, y, w + shift, h);
        }

        TreeItem<T> item = cell.isEmpty() ? null : cell.getTreeItem();
        int level = item == null ? 0 : tree.getTreeItemLevel(item) - (tree.isShowRoot() ? 0 : 1);
        Node disclosure = cell.getDisclosureNode();
        boolean hasBox = item != null && !item.isLeaf() && (rootLines || level > 0);
        if (disclosure != null && item != null && !item.isLeaf() && !hasBox) disclosure.setVisible(false);
        if (hasBox && disclosure != null) {
            // Centred in the row (TreeCellSkin puts it at the top).
            disclosure.setLayoutY(snapPositionY(y + Math.floor((h - disclosure.getLayoutBounds().getHeight()) / 2)));
        }

        double boxCentre = boxCentre(tree, disclosure, hasBox, x - shift + indent * level);
        drawLines(tree, item, level, rootLines, hasBox, x - shift, indent, boxCentre, h);
        placeTextBox(cell, h);

        // Updating a stale cell and hiding the top level's box request a
        // layout of the cell while it is being laid out: Parent.layout()
        // has marked it clean already and its parent, laying out too, does
        // not hear of it. The cell would stay marked and ignore every later
        // request (its lines going stale). All of it is laid out above:
        // layout() during the cell's own layout only clears the mark.
        if (cell.isNeedsLayout()) cell.layout();
    }

    /**
     * Puts the icon 1px into its level's column: TreeCellSkin leaves a 3px
     * gap after the column when the cell has a graphic. (Moving the icon
     * after TreeCellSkin placed it would mark the cell for layout again on
     * every layout.)
     */
    @Override
    protected void layoutLabelInArea(double x, double y, double w, double h) {
        TreeCell<T> cell = getSkinnable();
        if (cell.getGraphic() != null && !cell.isEmpty() && cell.getTreeItem() != null) {
            super.layoutLabelInArea(x - GRAPHIC_SHIFT, y, w + GRAPHIC_SHIFT, h);
        } else {
            super.layoutLabelInArea(x, y, w, h);
        }
    }

    /**
     * JavaFX keeps a reused cell's TreeItem when the item now at its index
     * has an equal value (JDK-8092593's shortcut), e.g. two folders named
     * the same after a node is expanded: the cell would show the old item's
     * icon, box and lines. Updates such a cell fully.
     */
    private void refreshIfStale(TreeCell<T> cell, TreeView<T> tree) {
        int index = cell.getIndex();
        if (cell.isEmpty() || index < 0 || index >= tree.getExpandedItemCount()) return;
        TreeItem<T> actual = tree.getTreeItem(index);
        if (actual != null && actual != cell.getTreeItem()) {
            cell.updateIndex(-1);
            cell.updateIndex(index);
        }
    }

    /**
     * The expand box's centre, from the start of its level's column: measured
     * on a row with a box, and remembered for the tree's other rows (7 for
     * the theme's 9px box until a row has measured it). When a row measures
     * another centre (the box was restyled), the other rows are laid out
     * again, as those without a box drew with the old one.
     *
     * <p>A parent is laid out before its children: the box, new or newly
     * shown, is laid out here first, or its arrow would still be at 0 and
     * 0 wide (and the wrong centre remembered for every row).
     */
    private double boxCentre(TreeView<?> tree, Node disclosure, boolean hasBox, double columnX) {
        if (hasBox && disclosure instanceof Region d && d.isVisible() && d.getWidth() > 0) {
            if (d.isNeedsLayout()) d.layout();
            Node arrow = d.getChildrenUnmodifiable().isEmpty() ? null : d.getChildrenUnmodifiable().getFirst();
            double centre = arrow instanceof Region a && a.getWidth() > 0
                    ? d.getLayoutX() + a.getLayoutX() + Math.floor(a.getWidth() / 2) - columnX
                    : d.getLayoutX() + Math.floor(d.getWidth() / 2) - columnX;
            Object before = tree.getProperties().put(BOX_CENTRE_KEY, centre);
            if (before instanceof Double b && b != centre) layOutRowsBelow(-1);
            return centre;
        }
        return tree.getProperties().get(BOX_CENTRE_KEY) instanceof Double c ? c : 7;
    }

    /**
     * Whether the row's top is at an odd y in the tree (1) or an even one
     * (0), for the dots' checkerboard. Only a row height's parity matters:
     * the top of row i is odd when i times the typical height, plus the
     * rows above whose height differs from it in parity, is odd. A tree
     * with a fixed cell size has no such rows; otherwise the rows tell
     * their heights as they are laid out (the typical one is the first
     * measured), and the tree remembers the items whose rows differ.
     */
    private int rowTopParity(TreeView<T> tree, TreeItem<T> item, int index, long height) {
        long fixed = Math.round(tree.getFixedCellSize());
        if (fixed > 0) return (int) ((index * fixed) & 1);

        RowHeights rows = (RowHeights) tree.getProperties().computeIfAbsent(ROW_HEIGHTS_KEY, k -> new RowHeights());
        if (rows.typical <= 0) rows.typical = height;
        boolean differs = height > 0 && ((height - rows.typical) & 1) != 0;
        boolean changed = differs ? rows.differing.put(item, Boolean.TRUE) == null : rows.differing.remove(item) != null;

        long top = index * rows.typical;
        for (TreeItem<?> other : List.copyOf(rows.differing.keySet())) {
            @SuppressWarnings("unchecked")
            int row = tree.getRow((TreeItem<T>) other);
            if (row >= 0 && row < index) top++;
        }
        // The rows below, laid out already, counted this one wrong.
        if (changed) layOutRowsBelow(index);
        return (int) (top & 1);
    }

    /** As TreeCellSkin does when the boxes get wider: lays the other rows below {@code index} out now. */
    private void layOutRowsBelow(int index) {
        if (!(getSkinnable().getParent() instanceof javafx.scene.Parent sheet)) return;
        for (Node n : List.copyOf(sheet.getChildrenUnmodifiable())) {
            if (n != getSkinnable() && n.isVisible() && n instanceof TreeCell<?> other && other.getIndex() > index) {
                other.requestLayout();
                other.layout();
            }
        }
    }

    /** A tree's row heights, as far as the dots need them. */
    private static final class RowHeights {
        /** The typical row height; 0 until a row is laid out. */
        long typical;
        /** The items whose rows differ from the typical height in parity. */
        final Map<TreeItem<?>, Boolean> differing = new WeakHashMap<>();
    }

    private void drawLines(TreeView<T> tree, TreeItem<T> item, int level, boolean rootLines, boolean hasBox,
                           double x0, double indent, double boxCentre, double h) {
        List<PathElement> dots = new ArrayList<>();
        if (item != null) {
            // The item and its ancestors, from the top visible level down.
            List<TreeItem<T>> path = new ArrayList<>();
            for (TreeItem<T> i = item; i != null && path.size() <= level; i = i.getParent()) path.addFirst(i);
            // The row's top in the tree, not its position on screen, which
            // changes as the tree scrolls.
            int rowY = rowTopParity(tree, item, getSkinnable().getIndex(), Math.round(getSkinnable().getHeight()));
            int mid = (int) Math.floor(h / 2);
            for (int c = rootLines ? 0 : 1; c <= level && c < path.size(); c++) {
                TreeItem<T> owner = path.get(c);
                int cx = (int) Math.round(x0 + indent * c + boxCentre);
                boolean more = owner.nextSibling() != null;
                if (c < level) {
                    if (more) vertical(dots, cx, 0, (int) h, rowY);
                    continue;
                }
                boolean above = c > 0 || owner.previousSibling() != null;
                // To the column's end, or the icon's start.
                int end = (int) Math.round(x0 + indent * (c + 1));
                Node graphic = getSkinnable().getGraphic();
                if (graphic != null && graphic.isVisible() && graphic.getParent() == getSkinnable()) {
                    end = Math.min(end, (int) Math.floor(graphic.getBoundsInParent().getMinX()));
                }
                if (hasBox) {
                    // The box (9x9 around the centre) covers the lines' ends.
                    if (above) vertical(dots, cx, 0, mid - 4, rowY);
                    if (more) vertical(dots, cx, mid + 5, (int) h, rowY);
                    horizontal(dots, cx + 5, end, mid, rowY);
                } else {
                    if (above) vertical(dots, cx, 0, mid, rowY);
                    if (more) vertical(dots, cx, mid, (int) h, rowY);
                    horizontal(dots, cx + 1, end, mid, rowY);
                }
            }
        }
        lines.getElements().setAll(dots);
    }

    // comctl32 draws the lines with a checkerboard brush: a pixel is dotted
    // when its x + y (in the tree's coordinates) is even, so the dots of the
    // rows meet up.
    private static void vertical(List<PathElement> dots, int x, int from, int to, int rowY) {
        for (int y = from; y < to; y++) {
            if (((x + y + rowY) & 1) == 0) dot(dots, x, y);
        }
    }

    private static void horizontal(List<PathElement> dots, int from, int to, int y, int rowY) {
        for (int x = from; x < to; x++) {
            if (((x + y + rowY) & 1) == 0) dot(dots, x, y);
        }
    }

    private static void dot(List<PathElement> dots, int x, int y) {
        dots.add(new MoveTo(x, y + 0.5));
        dots.add(new LineTo(x + 1, y + 0.5));
    }

    private void updateGraphicOnly() {
        TreeCell<T> cell = getSkinnable();
        if (cell == null) return;
        ContentDisplay display = cell.getContentDisplay();
        boolean noText = cell.getText() == null || cell.getText().isEmpty() || display == ContentDisplay.GRAPHIC_ONLY;
        cell.pseudoClassStateChanged(GRAPHIC_ONLY,
                noText && cell.getGraphic() != null && display != ContentDisplay.TEXT_ONLY && !cell.isEditing());
    }

    private void placeTextBox(TreeCell<T> cell, double h) {
        Text text = null;
        for (Node n : getChildren()) if (n instanceof Text t) text = t;
        String s = text == null ? null : text.getText();
        Node shown = text != null && text.isVisible() && s != null && !s.isEmpty() ? text
                : cell.isEditing() ? null // the graphic is the editor
                : cell.getGraphic();
        if (cell.isEmpty() || shown == null || !shown.isVisible() || shown.getParent() != cell) {
            textBox.setVisible(false);
            return;
        }
        Bounds b = shown.getBoundsInParent();
        double left = snapPositionX(b.getMinX() - TEXT_BOX_PADDING);
        double right = snapPositionX(b.getMaxX() + TEXT_BOX_PADDING);
        textBox.setVisible(true);
        textBox.resizeRelocate(left, 0, right - left, snapSizeY(cell.getHeight()));
    }

    @Override
    protected double computePrefWidth(double height, double topInset, double rightInset, double bottomInset, double leftInset) {
        double pw = super.computePrefWidth(height, topInset, rightInset, bottomInset, leftInset);
        TreeCell<T> cell = getSkinnable();
        TreeView<T> tree = cell.getTreeView();
        if (tree != null && tree.getStyleClass().contains(NO_ROOT_LINES)) pw -= getIndent();
        if (cell.getGraphic() != null) pw -= GRAPHIC_SHIFT;
        return pw + TEXT_BOX_PADDING;
    }
}
