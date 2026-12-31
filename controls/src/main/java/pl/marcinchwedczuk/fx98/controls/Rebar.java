package pl.marcinchwedczuk.fx98.controls;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;

import java.util.ArrayList;
import java.util.List;

/**
 * A rebar (a "cool bar"): rows of {@link RebarBand}s in an etched frame,
 * as at the top of Explorer and Internet Explorer windows. Look only: the
 * bands can't be moved or resized with the mouse.
 *
 * <p>A band starts a new row when it {@linkplain RebarBand#breakBeforeProperty()
 * breaks before}. Bands take their {@linkplain RebarBand#bandWidthProperty()
 * width} (else their preferred width); the row's spare width goes to its
 * last band without a set width (else to its last band). Rows are as high as their highest band. Between rows and between
 * the bands of a row is a 2px etched line (comctl32's band borders).
 *
 * <p>A node added to {@link #getChildren()} is added to the {@linkplain
 * #getBands() bands}, in a band of its own if it isn't one.
 *
 * <p>Style class {@code rebar}; the lines are {@code rebar-divider}s, with
 * {@code horizontal} or {@code vertical}; the padding holds the frame.
 */
public class Rebar extends Pane {
    private static final double DIVIDER = 2;

    private final ObservableList<RebarBand> bands = FXCollections.observableArrayList();
    private boolean rebuilding;
    private final List<Region> dividers = new ArrayList<>();

    public Rebar() {
        getStyleClass().add("rebar");
        bands.addListener((ListChangeListener<RebarBand>) c -> rebuild());
    }

    public Rebar(RebarBand... bands) {
        this();
        this.bands.setAll(bands);
    }

    public ObservableList<RebarBand> getBands() {
        settle();
        return bands;
    }

    /**
     * Brings the bands in step with {@link #getChildren()}, which FXML and Scene
     * Builder add to. (Not from a listener: a JavaFX list can't be changed there.)
     */
    private void settle() {
        if (rebuilding) return;
        rebuilding = true;
        try {
            List<RebarBand> now = new ArrayList<>();
            for (Node child : List.copyOf(getChildren())) {
                if (child instanceof Region r && dividers.contains(r)) continue;
                now.add(child instanceof RebarBand band ? band : new RebarBand(child));
            }
            if (!now.equals(bands)) bands.setAll(now);
            else if (!getChildren().containsAll(dividers)) rebuild();
        } finally {
            rebuilding = false;
        }
    }

    private void rebuild() {
        boolean before = rebuilding;
        rebuilding = true;
        try {
            dividers.clear();
            List<Node> nodes = new ArrayList<>(bands);
            List<List<RebarBand>> rows = rows();
            for (int r = 0; r < rows.size(); r++) {
                if (r > 0) nodes.add(divider("horizontal"));
                for (int b = 1; b < rows.get(r).size(); b++) nodes.add(divider("vertical"));
            }
            getChildren().setAll(nodes);
        } finally {
            rebuilding = before;
        }
    }

    private Region divider(String orientation) {
        Region d = new Region();
        d.getStyleClass().addAll("rebar-divider", orientation);
        d.setManaged(false);
        dividers.add(d);
        return d;
    }

    private List<List<RebarBand>> rows() {
        settle();
        List<List<RebarBand>> rows = new ArrayList<>();
        for (RebarBand band : bands) {
            if (!band.isVisible()) continue;
            if (rows.isEmpty() || band.isBreakBefore()) rows.add(new ArrayList<>());
            rows.getLast().add(band);
        }
        return rows;
    }

    private static double rowHeight(List<RebarBand> row) {
        double h = 0;
        for (RebarBand b : row) h = Math.max(h, Math.ceil(b.prefHeight(-1)));
        return h;
    }

    private static double bandWidth(RebarBand b) {
        return b.getBandWidth() >= 0 ? b.getBandWidth() : Math.ceil(b.prefWidth(-1));
    }

    @Override
    protected double computePrefHeight(double width) {
        List<List<RebarBand>> rows = rows();
        double h = 0;
        for (List<RebarBand> row : rows) h += rowHeight(row);
        h += DIVIDER * Math.max(0, rows.size() - 1);
        return snappedTopInset() + h + snappedBottomInset();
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
        double w = 0;
        for (List<RebarBand> row : rows()) {
            double rw = DIVIDER * (row.size() - 1);
            for (RebarBand b : row) rw += bandWidth(b);
            w = Math.max(w, rw);
        }
        return snappedLeftInset() + w + snappedRightInset();
    }

    @Override
    protected double computeMinWidth(double height) {
        return snappedLeftInset() + snappedRightInset();
    }

    @Override
    protected void layoutChildren() {
        if (dividers.size() != expectedDividers()) {
            rebuild();
        }
        double left = snappedLeftInset(), right = getWidth() - snappedRightInset();
        double y = snappedTopInset();
        int d = 0;
        List<List<RebarBand>> rows = rows();
        for (int r = 0; r < rows.size(); r++) {
            List<RebarBand> row = rows.get(r);
            if (r > 0) {
                dividers.get(d++).resizeRelocate(left, y, right - left, DIVIDER);
                y += DIVIDER;
            }
            double h = rowHeight(row);
            double used = DIVIDER * (row.size() - 1);
            for (RebarBand band : row) used += bandWidth(band);
            int grower = row.size() - 1;
            for (int b = row.size() - 1; b >= 0; b--) {
                if (row.get(b).getBandWidth() < 0) {
                    grower = b;
                    break;
                }
            }
            double x = left;
            for (int b = 0; b < row.size(); b++) {
                RebarBand band = row.get(b);
                if (b > 0) {
                    dividers.get(d++).resizeRelocate(x, y, DIVIDER, h);
                    x += DIVIDER;
                }
                double w = bandWidth(band) + (b == grower ? (right - left) - used : 0);
                band.resizeRelocate(x, y, Math.max(0, w), h);
                x += w;
            }
            y += h;
        }
        for (RebarBand band : bands) {
            if (!band.isVisible()) band.resizeRelocate(0, 0, 0, 0);
        }
    }

    private int expectedDividers() {
        List<List<RebarBand>> rows = rows();
        int n = Math.max(0, rows.size() - 1);
        for (List<RebarBand> row : rows) n += row.size() - 1;
        return n;
    }
}
