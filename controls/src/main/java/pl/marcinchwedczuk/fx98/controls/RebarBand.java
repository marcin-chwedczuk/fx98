package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;

/**
 * A band of a {@link Rebar}: a gripper, an optional label and a child
 * control (a menu bar, a tool bar, a combo box), as in Explorer's and
 * Internet Explorer's bars. Look only: the gripper doesn't move the band.
 *
 * <p>Laid out as comctl32 does (rebar.c): the gripper 3px wide, 2px from
 * the band's left, top and bottom edges; the label 4px after it, the child
 * 4px after the label (or the gripper). The label is the child's mnemonic
 * label ("A_ddress").
 *
 * <p>It holds one node, its {@linkplain #contentProperty() content}: a node
 * added to {@link #getChildren()} replaces it.
 *
 * <p>Style class {@code rebar-band}, with {@code gripper} and {@code label}.
 */
public class RebarBand extends Pane {
    private static final double PRE_GRIPPER = 2, GRIPPER_WIDTH = 3, SPACE = 4, POST_TEXT = 4, GRIPPER_INSET_Y = 2;

    private final Region gripper = new Region();
    private final Label label = new Label();
    private final ObjectProperty<Node> content = new SimpleObjectProperty<>(this, "content");
    private final ContentChild contentChild = new ContentChild(this, content, gripper, label);
    private final BooleanProperty gripperVisible = new SimpleBooleanProperty(this, "gripperVisible", true) {
        @Override
        protected void invalidated() {
            gripper.setVisible(get());
            requestParentLayout();
            requestLayout();
        }
    };
    private final BooleanProperty breakBefore = new SimpleBooleanProperty(this, "breakBefore", false) {
        @Override
        protected void invalidated() {
            requestParentLayout();
        }
    };
    private final DoubleProperty bandWidth = new SimpleDoubleProperty(this, "bandWidth", -1) {
        @Override
        protected void invalidated() {
            requestParentLayout();
        }
    };

    public RebarBand() {
        this(null, null);
    }

    public RebarBand(Node content) {
        this(null, content);
    }

    public RebarBand(String label, Node content) {
        getStyleClass().add("rebar-band");
        gripper.getStyleClass().add("gripper");
        this.label.getStyleClass().add("label");
        this.label.setMnemonicParsing(true);
        this.label.setText(label);
        this.label.managedProperty().bind(this.label.textProperty().isNotEmpty());
        this.label.visibleProperty().bind(this.label.managedProperty());
        this.content.addListener((obs, old, now) -> this.label.setLabelFor(now));
        setContent(content);
    }

    public final ObjectProperty<Node> contentProperty() {
        contentChild.settle();
        return content;
    }
    public final Node getContent() { return contentProperty().get(); }
    public final void setContent(Node value) { content.set(value); }

    public final StringProperty textProperty() { return label.textProperty(); }
    public final String getText() { return label.getText(); }
    public final void setText(String value) { label.setText(value); }

    public final BooleanProperty gripperVisibleProperty() { return gripperVisible; }
    public final boolean isGripperVisible() { return gripperVisible.get(); }
    public final void setGripperVisible(boolean value) { gripperVisible.set(value); }

    /** Starts a new row of the rebar (comctl32's RBBS_BREAK). */
    public final BooleanProperty breakBeforeProperty() { return breakBefore; }
    public final boolean isBreakBefore() { return breakBefore.get(); }
    public final void setBreakBefore(boolean value) { breakBefore.set(value); }

    /**
     * The band's width in its row, or -1 for its preferred width. The last
     * band of a row takes the rest of the row.
     */
    public final DoubleProperty bandWidthProperty() { return bandWidth; }
    public final double getBandWidth() { return bandWidth.get(); }
    public final void setBandWidth(double value) { bandWidth.set(value); }

    private double contentX() {
        double x = isGripperVisible() ? PRE_GRIPPER + GRIPPER_WIDTH + SPACE : 0;
        if (label.isManaged()) x += Math.ceil(label.prefWidth(-1)) + POST_TEXT;
        return snappedLeftInset() + x;
    }

    @Override
    protected double computePrefWidth(double height) {
        Node c = getContent();
        return contentX() + (c == null ? 0 : c.prefWidth(-1)) + snappedRightInset();
    }

    @Override
    protected double computeMinWidth(double height) {
        Node c = getContent();
        return contentX() + (c == null ? 0 : c.minWidth(-1)) + snappedRightInset();
    }

    @Override
    protected double computePrefHeight(double width) {
        Node c = getContent();
        double h = Math.max(c == null ? 0 : c.prefHeight(-1), label.isManaged() ? label.prefHeight(-1) : 0);
        return snappedTopInset() + h + snappedBottomInset();
    }

    @Override
    protected double computeMinHeight(double width) {
        return computePrefHeight(width);
    }

    @Override
    protected void layoutChildren() {
        Insets in = getInsets();
        double top = snappedTopInset(), h = getHeight() - top - snappedBottomInset();
        double x = snappedLeftInset();
        if (isGripperVisible()) {
            gripper.resizeRelocate(x + PRE_GRIPPER, top + GRIPPER_INSET_Y, GRIPPER_WIDTH, Math.max(0, h - 2 * GRIPPER_INSET_Y));
            x += PRE_GRIPPER + GRIPPER_WIDTH + SPACE;
        }
        if (label.isManaged()) {
            double lw = Math.ceil(label.prefWidth(-1)), lh = label.prefHeight(-1);
            label.resizeRelocate(x, top + Math.round((h - lh) / 2), lw, lh);
            x += lw + POST_TEXT;
        }
        Node c = getContent();
        if (c != null) {
            double w = Math.max(0, getWidth() - snappedRightInset() - x);
            double ch = Math.min(h, c.prefHeight(w));
            if (c.isResizable() && c.maxHeight(w) >= h) ch = h;
            c.resizeRelocate(x, top + Math.round((h - ch) / 2), w, ch);
        }
    }

    /** The node shown as the gripper (styled {@code gripper}). */
    Region getGripper() {
        return gripper;
    }

    /** The label (styled {@code label}). */
    public Label getLabel() {
        return label;
    }
}
