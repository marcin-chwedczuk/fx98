package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.layout.Pane;

import java.util.ArrayList;
import java.util.List;

/**
 * A Windows status bar: sunken {@link StatusBarPane}s 2px apart, and a
 * {@link SizeGrip} at the right end that resizes the window. Put it at the
 * bottom of the window's content.
 *
 * <p>Setting {@link #simpleTextProperty() simple text} shows one pane across
 * the whole bar instead of the panes (as Explorer does while a menu item is
 * highlighted); set it back to null to bring the panes back.
 *
 * <p>The grip hides while the enclosing {@link WindowFrame} is maximized or
 * isn't sizable.
 *
 * <p>A node added to {@link #getChildren()} is added to the {@linkplain
 * #getPanes() panes}, in a pane of its own if it isn't one.
 *
 * <p>Style class {@code status-bar}; the simple pane has {@code simple}.
 */
public class StatusBar extends Pane {
    private static final double GAP = 2;

    private final ObservableList<StatusBarPane> panes = FXCollections.observableArrayList();
    private boolean rebuilding;
    private final StatusBarPane simplePane = new StatusBarPane();
    private final SizeGrip grip = new SizeGrip();
    private final StringProperty simpleText = new SimpleStringProperty(this, "simpleText") {
        @Override
        protected void invalidated() {
            rebuildChildren();
        }
    };
    private final BooleanProperty sizeGripVisible = new SimpleBooleanProperty(this, "sizeGripVisible", true) {
        @Override
        protected void invalidated() {
            requestLayout();
        }
    };

    public StatusBar() {
        getStyleClass().add("status-bar");
        simplePane.getStyleClass().add("simple");
        simplePane.textProperty().bind(simpleText);
        panes.addListener((ListChangeListener<StatusBarPane>) c -> rebuildChildren());
        rebuildChildren();
    }

    public StatusBar(StatusBarPane... panes) {
        this();
        this.panes.setAll(panes);
    }

    public ObservableList<StatusBarPane> getPanes() {
        settle();
        return panes;
    }

    /** One message across the bar, hiding the panes; null for the panes. */
    public final StringProperty simpleTextProperty() { return simpleText; }
    public final String getSimpleText() { return simpleText.get(); }
    public final void setSimpleText(String value) { simpleText.set(value); }

    public final BooleanProperty sizeGripVisibleProperty() { return sizeGripVisible; }
    public final boolean isSizeGripVisible() { return sizeGripVisible.get(); }
    public final void setSizeGripVisible(boolean value) { sizeGripVisible.set(value); }

    public SizeGrip getSizeGrip() {
        return grip;
    }

    private boolean isSimple() {
        return simpleText.get() != null;
    }

    private void rebuildChildren() {
        List<Node> nodes = new ArrayList<>();
        if (isSimple()) nodes.add(simplePane);
        else nodes.addAll(panes);
        nodes.add(grip);
        if (nodes.equals(getChildren())) return;
        boolean before = rebuilding;
        rebuilding = true;
        try {
            getChildren().setAll(nodes);
        } finally {
            rebuilding = before;
        }
    }

    /**
     * Brings the panes in step with {@link #getChildren()}, which FXML and Scene
     * Builder add to. (Not from a listener: a JavaFX list can't be changed there.)
     */
    private void settle() {
        if (rebuilding) return;
        rebuilding = true;
        try {
            // While simple text shows, the panes aren't children, so they stay.
            List<StatusBarPane> now = new ArrayList<>(isSimple() ? panes : List.of());
            for (Node child : List.copyOf(getChildren())) {
                if (child == grip || child == simplePane) continue;
                now.add(child instanceof StatusBarPane pane ? pane : new StatusBarPane("", child));
            }
            if (!now.equals(panes)) panes.setAll(now);
            rebuildChildren();
        } finally {
            rebuilding = false;
        }
    }

    private List<StatusBarPane> shownPanes() {
        settle();
        if (isSimple()) return List.of(simplePane);
        List<StatusBarPane> shown = new ArrayList<>();
        for (StatusBarPane p : panes) {
            if (p.isManaged()) shown.add(p);
        }
        return shown;
    }

    private boolean gripShown() {
        if (!isSizeGripVisible()) return false;
        WindowFrame frame = SizeGrip.enclosingFrame(this);
        return frame == null || (frame.isSizable() && !frame.isMaximized());
    }

    @Override
    protected void layoutChildren() {
        Insets in = getInsets();
        double x = in.getLeft();
        double y = in.getTop();
        double width = getWidth() - in.getLeft() - in.getRight();
        double h = getHeight() - in.getTop() - in.getBottom();

        List<StatusBarPane> shown = shownPanes();
        double[] widths = new double[shown.size()];
        double total = GAP * Math.max(0, shown.size() - 1);
        List<Integer> growers = new ArrayList<>();
        for (int i = 0; i < shown.size(); i++) {
            widths[i] = Math.ceil(shown.get(i).prefWidth(h));
            total += widths[i];
            if (shown.get(i).isGrow()) growers.add(i);
        }
        if (growers.isEmpty() && !shown.isEmpty()) growers.add(0);
        double extra = width - total;
        for (int k = 0; k < growers.size(); k++) {
            int i = growers.get(k);
            double share = Math.floor(extra / (growers.size() - k));
            widths[i] = Math.max(0, widths[i] + share);
            extra -= share;
        }
        for (int i = 0; i < shown.size(); i++) {
            boolean last = i == shown.size() - 1;
            double w = last ? Math.max(0, in.getLeft() + width - x) : widths[i];
            shown.get(i).resizeRelocate(x, y, w, h);
            x += widths[i] + GAP;
        }

        boolean showGrip = gripShown();
        grip.setVisible(showGrip);
        if (showGrip) {
            double gw = grip.prefWidth(-1);
            double gh = grip.prefHeight(-1);
            grip.resizeRelocate(getWidth() - in.getRight() - gw, getHeight() - in.getBottom() - gh, gw, gh);
        }
    }

    @Override
    protected double computePrefHeight(double width) {
        Insets in = getInsets();
        double h = 0;
        for (StatusBarPane p : shownPanes()) h = Math.max(h, p.prefHeight(-1));
        return in.getTop() + h + in.getBottom();
    }

    @Override
    protected double computeMinHeight(double width) {
        return computePrefHeight(width);
    }

    @Override
    protected double computeMaxHeight(double width) {
        return computePrefHeight(width);
    }

    @Override
    protected double computePrefWidth(double height) {
        Insets in = getInsets();
        double w = 0;
        List<StatusBarPane> shown = shownPanes();
        for (StatusBarPane p : shown) w += p.prefWidth(-1);
        return in.getLeft() + w + GAP * Math.max(0, shown.size() - 1) + in.getRight();
    }
}
