package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.collections.ListChangeListener;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.Slider;
import javafx.scene.control.skin.SliderSkin;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.ClosePath;
import javafx.scene.shape.HLineTo;
import javafx.scene.shape.LineTo;
import javafx.scene.shape.MoveTo;
import javafx.scene.shape.Path;
import javafx.scene.shape.PathElement;
import javafx.scene.shape.VLineTo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * A Slider skin whose thumb points at the ticks, as a Windows trackbar's
 * does (comctl32's TRACKBAR_DrawThumb without TBS_BOTH): down on a
 * horizontal slider, right on a vertical one, also when the ticks are
 * hidden.
 *
 * <p>The thumb keeps its size from the stylesheet (11x21 in fx98) and has
 * no background of its own. Inside it the skin draws, pixel by pixel:
 * <ul>
 * <li>a face ({@code .face}), a region clipped to the thumb's shape, so
 *     the stylesheet can give it a plain or a dithered background;</li>
 * <li>its edge, Windows' soft raised edge: {@code .highlight} on the top
 *     and left side and the lit slope of the point, {@code .light} inside
 *     it, {@code .shadow} and {@code .dark-shadow} on the right side and
 *     the other slope. They are paths, coloured by their {@code -fx-fill}.
 *     </li>
 * </ul>
 * The point is half the thumb's width deep (5px for 11px).
 *
 * <p>The thumb is also kept on whole pixels, where comctl32 puts it (the
 * start of its way plus the value's share of it, rounded down): SliderSkin
 * places it at the value's exact position, half a pixel off for an odd
 * width, and a thumb between pixels is drawn blurred. The skin moves it by
 * a translation, so SliderSkin's own positions (and animation) stay as
 * they are.
 *
 * <p>The channel (the track) runs the thumb's whole way, from its left
 * edge at the minimum to its right edge at the maximum, as Windows' does
 * (TRACKBAR_CalcChannel); SliderSkin's runs between the thumb's centres,
 * a thumb's width shorter. The tick marks start half a thumb in from it and
 * sit on whole pixels as the thumb does, so the point is always over a
 * tick (SliderSkin's are half a pixel off and between pixels, blurred).
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98SliderSkin extends SliderSkin {
    private final StackPane thumb;
    private final Region face = new Region();
    private final Path highlight = edge("highlight");
    private final Path light = edge("light");
    private final Path shadow = edge("shadow");
    private final Path darkShadow = edge("dark-shadow");

    public Fx98SliderSkin(Slider control) {
        super(control);
        thumb = (StackPane) getChildren().stream()
                .filter(n -> n.getStyleClass().contains("thumb"))
                .findFirst().orElseThrow();
        face.getStyleClass().add("face");
        face.setManaged(false);
        face.setMouseTransparent(true);
        thumb.getChildren().addAll(face, highlight, light, shadow, darkShadow);

        registerChangeListener(thumb.widthProperty(), e -> drawThumb());
        registerChangeListener(thumb.heightProperty(), e -> drawThumb());
        registerChangeListener(control.orientationProperty(), e -> drawThumb());
        registerChangeListener(thumb.layoutXProperty(), e -> placeThumb());
        registerChangeListener(thumb.layoutYProperty(), e -> placeThumb());
        drawThumb();
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) return;
        hooked.forEach((p, l) -> p.getElements().removeListener(l));
        hooked.clear();
        thumb.getChildren().removeAll(face, highlight, light, shadow, darkShadow);
        super.dispose();
    }

    @Override
    protected void layoutChildren(double x, double y, double w, double h) {
        super.layoutChildren(x, y, w, h);
        Region track = (Region) getChildren().stream()
                .filter(n -> n.getStyleClass().contains("track"))
                .findFirst().orElse(null);
        if (track == null) return;
        // The thumb's way: the content area along the slider; across, half
        // the thumb's length less 3 below its top (TRACKBAR_CalcChannel:
        // len / 2 - 1, the thumb 2 in). SliderSkin centres it, a pixel lower.
        boolean horizontal = getSkinnable().getOrientation() == Orientation.HORIZONTAL;
        if (horizontal) {
            double top = thumb.getLayoutY() + Math.floor(snapSizeY(thumb.prefHeight(-1)) / 2) - 3;
            track.resizeRelocate(snapPositionX(x), top, snapSizeX(w), track.getHeight());
        } else {
            double left = thumb.getLayoutX() + Math.floor(snapSizeX(thumb.prefWidth(-1)) / 2) - 3;
            track.resizeRelocate(left, snapPositionY(y), track.getWidth(), snapSizeY(h));
        }
        placeThumb();

        // The ticks: the first under the thumb's centre at the minimum.
        for (Node n : getChildren()) {
            if (n instanceof NumberAxis axis) {
                if (horizontal) axis.setLayoutX(snapPositionX(x) + Math.floor(snapSizeX(thumb.prefWidth(-1)) / 2));
                else axis.setLayoutY(snapPositionY(y) + Math.floor(snapSizeY(thumb.prefHeight(-1)) / 2));
                for (Node part : axis.getChildrenUnmodifiable()) {
                    if (part instanceof Path marks && !hooked.containsKey(marks)) {
                        ListChangeListener<PathElement> snap = c -> {
                            while (c.next()) {
                                if (c.wasAdded()) c.getAddedSubList().forEach(e -> snapTick(marks, e));
                            }
                        };
                        hooked.put(marks, snap);
                        marks.getElements().addListener(snap);
                        marks.getElements().forEach(e -> snapTick(marks, e));
                    }
                }
            }
        }
    }

    // The axis rebuilds its tick marks (one MoveTo and LineTo each) on every
    // layout; each is moved onto a whole pixel as it is added.
    private final Map<Path, ListChangeListener<PathElement>> hooked = new WeakHashMap<>();

    /**
     * Puts a tick mark's point on a whole pixel. Windows' ticks are all
     * alike: a minor tick (which ValueAxis starts a pixel off the axis)
     * starts on the axis too, so with the same length it matches a major one.
     */
    private void snapTick(Path marks, PathElement e) {
        boolean minor = marks.getStyleClass().contains("axis-minor-tick-mark");
        boolean horizontal = getSkinnable().getOrientation() == Orientation.HORIZONTAL;
        if (e instanceof MoveTo m) {
            m.setX(minor && !horizontal ? 0 : Math.floor(m.getX() + 1e-9));
            m.setY(minor && horizontal ? 0 : Math.floor(m.getY() + 1e-9));
        } else if (e instanceof LineTo l) {
            l.setX(Math.floor(l.getX() + 1e-9));
            l.setY(Math.floor(l.getY() + 1e-9));
        }
    }

    private static Path edge(String styleClass) {
        Path p = new Path();
        p.getStyleClass().add(styleClass);
        p.setStroke(null);
        p.setManaged(false);
        p.setMouseTransparent(true);
        return p;
    }

    private void placeThumb() {
        double x = thumb.getLayoutX(), y = thumb.getLayoutY();
        if (getSkinnable().getOrientation() == Orientation.HORIZONTAL) {
            // SliderSkin: snapped (start + half the thumb) - half the thumb + share.
            double thumbWidth = snapSizeX(thumb.prefWidth(-1));
            double start = snappedLeftInset();
            double off = snapPositionX(start + thumbWidth / 2) - thumbWidth / 2 - start;
            thumb.setTranslateX(Math.floor(x - off + 1e-9) - x);
            thumb.setTranslateY(Math.floor(y + 1e-9) - y);
        } else {
            thumb.setTranslateX(Math.floor(x + 1e-9) - x);
            thumb.setTranslateY(Math.floor(y + 1e-9) - y);
        }
    }

    /**
     * Draws the thumb in its own coordinates. The pixels are worked out for
     * a thumb pointing down, {@code w} across and {@code h} along the point,
     * then turned for a vertical slider (pointing right), where across is y.
     */
    private void drawThumb() {
        boolean vertical = getSkinnable().getOrientation() == Orientation.VERTICAL;
        int w = (int) Math.round(vertical ? thumb.getHeight() : thumb.getWidth());
        int h = (int) Math.round(vertical ? thumb.getWidth() : thumb.getHeight());
        Pixels hl = new Pixels(vertical), li = new Pixels(vertical), sh = new Pixels(vertical),
                dk = new Pixels(vertical), body = new Pixels(vertical);
        if (w >= 3 && h >= 3) {
            int depth = Math.min(w / 2, h - 2);
            int square = h - depth;     // rows of the rectangular part
            // The rectangular part: DrawEdge(EDGE_RAISED, BF_LEFT | BF_TOP | BF_RIGHT | BF_SOFT).
            hl.run(0, 0, w - 1);            // top
            hl.column(0, 1, square);        // left
            dk.column(w - 1, 0, square);    // right
            li.run(1, 1, w - 3);
            li.column(1, 2, square);
            sh.column(w - 2, 1, square);
            for (int v = 0; v < square; v++) body.run(v, 0, w);
            // The point: two slopes meeting at the centre's column.
            for (int k = 0; k < depth; k++) {
                int v = square + k;
                if (k == depth - 1) {
                    dk.run(v, depth, 1);
                    body.run(v, depth, 1);
                    continue;
                }
                int left = k + 1, right = w - 2 - k;
                hl.run(v, left, 1);
                dk.run(v, right, 1);
                if (right - 1 > left) sh.run(v, right - 1, 1);
                if (left + 1 < right - 1) li.run(v, left + 1, 1);
                body.run(v, left, right - left + 1);
            }
        }
        highlight.getElements().setAll(hl.elements);
        light.getElements().setAll(li.elements);
        shadow.getElements().setAll(sh.elements);
        darkShadow.getElements().setAll(dk.elements);

        face.resize(thumb.getWidth(), thumb.getHeight());
        Path clip = new Path(body.elements);
        clip.setStroke(null);
        clip.setFill(Color.BLACK);
        face.setClip(clip);
    }

    /** Whole-pixel squares and runs, as closed rectangles of a path. */
    private static final class Pixels {
        final List<PathElement> elements = new ArrayList<>();
        private final boolean turned;

        Pixels(boolean turned) {
            this.turned = turned;
        }

        /** {@code length} pixels across from {@code (u, v)}. */
        void run(int v, int u, int length) {
            if (length > 0) rect(u, v, length, 1);
        }

        /** Pixels along from {@code (u, from)} to {@code (u, to)} (excluded). */
        void column(int u, int from, int to) {
            if (to > from) rect(u, from, 1, to - from);
        }

        private void rect(int u, int v, int du, int dv) {
            int x = turned ? v : u, y = turned ? u : v;
            int dx = turned ? dv : du, dy = turned ? du : dv;
            elements.add(new MoveTo(x, y));
            elements.add(new HLineTo(x + dx));
            elements.add(new VLineTo(y + dy));
            elements.add(new HLineTo(x));
            elements.add(new ClosePath());
        }
    }
}
