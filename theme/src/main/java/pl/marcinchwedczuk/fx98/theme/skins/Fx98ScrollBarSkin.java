package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.css.PseudoClass;
import javafx.event.EventHandler;
import javafx.geometry.Bounds;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.skin.ScrollBarSkin;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;
import javafx.stage.Window;
import javafx.util.Duration;

/**
 * A scroll bar that follows the mouse like Windows' (user32 scroll.c):
 * <ul>
 * <li>An arrow button is drawn pressed, and the track dark, only while the
 *     pointer is on the part that was pressed. Off it scrolling pauses, and it
 *     goes on when the pointer comes back.</li>
 * <li>Only the track between the thumb and the arrow is dark, on the side that
 *     was pressed. Paging stops when the thumb gets to the pointer.</li>
 * <li>The thumb goes back to where its drag started while the pointer is far
 *     from the scroll bar.</li>
 * <li>Only the primary button scrolls.</li>
 * </ul>
 *
 * <p>It replaces the mouse handlers {@link ScrollBarSkin} sets on its parts
 * with {@code setOnMouse...}, and finds the parts by their style classes: check
 * both when JavaFX is updated.
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98ScrollBarSkin extends ScrollBarSkin {
    private static final PseudoClass PRESSED = PseudoClass.getPseudoClass("pressed");

    /** SCROLL_FIRST_DELAY and SCROLL_REPEAT_DELAY. */
    private static final Duration FIRST_DELAY = Duration.millis(200);
    private static final Duration REPEAT_DELAY = Duration.millis(50);

    /**
     * How far the pointer can go while it drags the thumb, in widths of the
     * scroll bar: beside it, and past its ends (point_in_scroll_rect).
     */
    private static final int DRAG_BESIDE = 8;
    private static final int DRAG_PAST_ENDS = 2;

    private enum Part {DECREMENT, INCREMENT, TRACK_BEFORE_THUMB, TRACK_AFTER_THUMB}

    private final Node track;
    private final Node thumb;
    /** Null on touch devices. */
    private final Node decrementButton;
    private final Node incrementButton;

    /** The dark track: as big as the track, so the dither fits it, and clipped to one side of the thumb. */
    private final Region pressedTrack = new Region();
    private final Rectangle pressedTrackClip = new Rectangle();

    /** The part the mouse button was pressed on, until its release; or null. */
    private Part held;
    /** Where the pointer is while a part is held, in the scroll bar's coordinates. */
    private Point2D pointer = Point2D.ZERO;
    /** Runs while the held part scrolls; stopped while the pointer is off it. */
    private final PauseTransition repeat = new PauseTransition();

    private boolean draggingThumb;
    private double valueBeforeDrag;

    /** Its window, while a part is held. */
    private Window window;
    private final ChangeListener<Boolean> windowFocusChanged = (o, was, focused) -> {
        // The release may go to another application.
        if (!focused) release();
    };

    public Fx98ScrollBarSkin(ScrollBar bar) {
        super(bar);
        track = part("track");
        thumb = part("thumb");
        decrementButton = part("decrement-button");
        incrementButton = part("increment-button");

        pressedTrack.getStyleClass().add("track-pressed");
        pressedTrack.setManaged(false);
        pressedTrack.setMouseTransparent(true);
        pressedTrack.setVisible(false);
        pressedTrack.setClip(pressedTrackClip);
        getChildren().add(getChildren().indexOf(thumb), pressedTrack);

        repeat.setOnFinished(e -> {
            if (canScroll()) scroll(REPEAT_DELAY);
            else pause();
        });
        thumb.boundsInParentProperty().addListener((o, was, is) -> {
            if (isScrolling()) followThumb();
        });

        track.setOnMousePressed(e -> {
            // As in JavaFX, other buttons' presses go on to the parent.
            if (e.getButton() != MouseButton.PRIMARY) return;
            pointer = inBar(e);
            press(isOver(Part.TRACK_BEFORE_THUMB) ? Part.TRACK_BEFORE_THUMB : Part.TRACK_AFTER_THUMB);
            e.consume();
        });
        followMouse(track);
        if (decrementButton != null) handleButton(decrementButton, Part.DECREMENT);
        if (incrementButton != null) handleButton(incrementButton, Part.INCREMENT);
        handleThumb();
    }

    private Node part(String styleClass) {
        return getChildren().stream()
                .filter(n -> n.getStyleClass().contains(styleClass))
                .findFirst().orElse(null);
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) return;
        release();
        getChildren().remove(pressedTrack);
        super.dispose();
    }

    @Override
    protected void layoutChildren(double x, double y, double w, double h) {
        super.layoutChildren(x, y, w, h);
        if (isScrolling()) followThumb();
    }

    // The arrow buttons and the track

    private void handleButton(Node button, Part part) {
        button.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                pointer = inBar(e);
                press(part);
            }
            e.consume();
        });
        followMouse(button);
    }

    /** The node that was pressed gets the drags and the release, wherever the pointer is. */
    private void followMouse(Node node) {
        node.setOnMouseDragged(e -> {
            if (held == null) return;
            pointer = inBar(e);
            if (!canScroll()) pause();
            else if (!isScrolling()) scroll(REPEAT_DELAY);
        });
        node.setOnMouseReleased(e -> {
            // Not isPrimaryButtonDown(): on macOS it can still be true here.
            if (e.getButton() == MouseButton.PRIMARY) release();
            e.consume();
        });
    }

    private void press(Part part) {
        release();
        ScrollBar bar = getSkinnable();
        if (!bar.isFocused() && bar.isFocusTraversable()) bar.requestFocus();
        held = part;
        if (bar.getScene() != null) window = bar.getScene().getWindow();
        if (window != null) window.focusedProperty().addListener(windowFocusChanged);
        if (canScroll()) scroll(FIRST_DELAY);
        else pause();
    }

    private void release() {
        held = null;
        if (window != null) window.focusedProperty().removeListener(windowFocusChanged);
        window = null;
        pause();
    }

    private boolean isScrolling() {
        return repeat.getStatus() == Animation.Status.RUNNING;
    }

    private void pause() {
        repeat.stop();
        draw();
    }

    /** Scrolls a step, and again after the delay. */
    private void scroll(Duration delay) {
        // First the timer: the step can move the thumb to the pointer, which stops it.
        repeat.setDuration(delay);
        repeat.playFromStart();

        ScrollBar bar = getSkinnable();
        // As in JavaFX, the buttons don't scroll when the thumb fills the track.
        boolean fits = thumb.isVisible() && length(thumb) >= length(track);
        switch (held) {
            case DECREMENT -> {
                if (!fits) bar.decrement();
            }
            case INCREMENT -> {
                if (!fits) bar.increment();
            }
            // A page towards the end. Lists have their own paging, in adjustValue.
            case TRACK_BEFORE_THUMB -> bar.adjustValue(0);
            case TRACK_AFTER_THUMB -> bar.adjustValue(1);
        }
        draw();
    }

    private void followThumb() {
        if (canScroll()) draw();
        else pause();
    }

    private boolean canScroll() {
        return held != null && isOver(held) && isUsable();
    }

    private boolean isUsable() {
        ScrollBar bar = getSkinnable();
        if (bar.isDisabled() || window == null || !window.isShowing()
                || bar.getScene() == null || bar.getScene().getWindow() != window) return false;
        for (Node n = bar; n != null; n = n.getParent()) {
            if (!n.isVisible()) return false;
        }
        return true;
    }

    private boolean isOver(Part part) {
        return switch (part) {
            case DECREMENT -> isOver(decrementButton);
            case INCREMENT -> isOver(incrementButton);
            case TRACK_BEFORE_THUMB -> isOver(track) && along(pointer) < start(thumb);
            case TRACK_AFTER_THUMB -> isOver(track) && along(pointer) >= end(thumb);
        };
    }

    private boolean isOver(Node node) {
        return node.getBoundsInParent().contains(pointer);
    }

    private void draw() {
        Part pressed = isScrolling() ? held : null;
        // JavaFX has set :pressed already; it leaves it on until the release.
        if (decrementButton != null) {
            decrementButton.pseudoClassStateChanged(PRESSED, pressed == Part.DECREMENT);
        }
        if (incrementButton != null) {
            incrementButton.pseudoClassStateChanged(PRESSED, pressed == Part.INCREMENT);
        }

        boolean before = pressed == Part.TRACK_BEFORE_THUMB;
        pressedTrack.setVisible(before || pressed == Part.TRACK_AFTER_THUMB);
        if (!pressedTrack.isVisible()) return;

        Bounds all = track.getBoundsInParent();
        pressedTrack.resizeRelocate(all.getMinX(), all.getMinY(), all.getWidth(), all.getHeight());
        double from = before ? 0 : end(thumb) - start(track);
        double length = Math.max(0, (before ? start(thumb) - start(track) : length(track)) - from);
        pressedTrackClip.setX(isVertical() ? 0 : from);
        pressedTrackClip.setY(isVertical() ? from : 0);
        pressedTrackClip.setWidth(isVertical() ? all.getWidth() : length);
        pressedTrackClip.setHeight(isVertical() ? length : all.getHeight());
    }

    // The thumb

    private void handleThumb() {
        EventHandler<? super MouseEvent> press = thumb.getOnMousePressed();
        EventHandler<? super MouseEvent> drag = thumb.getOnMouseDragged();

        thumb.setOnMousePressed(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                draggingThumb = true;
                valueBeforeDrag = getSkinnable().getValue();
                press.handle(e);
            }
            e.consume();
        });
        thumb.setOnMouseDragged(e -> {
            if (draggingThumb && (e.isSynthesized() || isNearBar(inBar(e)))) {
                drag.handle(e);
            } else if (draggingThumb) {
                ScrollBar bar = getSkinnable();
                // The range may have changed since the press.
                bar.setValue(Math.max(bar.getMin(), Math.min(valueBeforeDrag, bar.getMax())));
            }
            e.consume();
        });
        thumb.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            if (e.getButton() == MouseButton.PRIMARY) draggingThumb = false;
        });
    }

    private boolean isNearBar(Point2D p) {
        ScrollBar bar = getSkinnable();
        double breadth = isVertical() ? bar.getWidth() : bar.getHeight();
        double x = breadth * (isVertical() ? DRAG_BESIDE : DRAG_PAST_ENDS);
        double y = breadth * (isVertical() ? DRAG_PAST_ENDS : DRAG_BESIDE);
        return p.getX() >= -x && p.getX() < bar.getWidth() + x
                && p.getY() >= -y && p.getY() < bar.getHeight() + y;
    }

    // Positions along the scroll bar

    private Point2D inBar(MouseEvent e) {
        return getSkinnable().sceneToLocal(e.getSceneX(), e.getSceneY());
    }

    private boolean isVertical() {
        return getSkinnable().getOrientation() == Orientation.VERTICAL;
    }

    private double along(Point2D p) {
        return isVertical() ? p.getY() : p.getX();
    }

    private double start(Node part) {
        Bounds b = part.getBoundsInParent();
        return isVertical() ? b.getMinY() : b.getMinX();
    }

    private double end(Node part) {
        Bounds b = part.getBoundsInParent();
        return isVertical() ? b.getMaxY() : b.getMaxX();
    }

    private double length(Node part) {
        return end(part) - start(part);
    }
}
