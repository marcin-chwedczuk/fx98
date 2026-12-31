package pl.marcinchwedczuk.fx98.controls;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.geometry.Dimension2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.util.List;

/** Hosts a frame as the root of an undecorated stage. */
final class StageHost implements FrameHost {
    private final Stage stage;
    private final WindowFrame frame;

    /** The frame is closing the stage: its handlers have been asked. */
    private boolean closing;
    /** The frame is changing the stage's maximized, rather than following it. */
    private boolean restoring;

    private final ChangeListener<Boolean> focusListener;
    private final ChangeListener<Boolean> resizableListener;
    private final ChangeListener<Boolean> maximizedListener;

    /** The system's close requests ask the frame's handlers first; the frame's own have done so. */
    private final EventHandler<WindowEvent> closeFilter;

    private StageHost(Stage stage, WindowFrame frame) {
        this.stage = stage;
        this.frame = frame;
        focusListener = (obs, old, now) -> frame.setActive(now);
        resizableListener = (obs, old, now) -> {
            frame.setSizable(now);
            frame.updateState();
        };
        maximizedListener = (obs, old, now) -> {
            if (restoring) return;
            if (now) followMaximized();
            else followRestored();
        };
        closeFilter = e -> {
            if (closing || e.getTarget() != stage) return;
            // While the user is still being asked (a second Cmd+Q), it stays open.
            if (frame.isAskingToClose() || !frame.requestClose()) e.consume();
        };
    }

    static void install(Stage stage, WindowFrame frame) {
        StageHost previous = of(stage);
        if (previous != null) {
            previous.uninstall();
            // The new frame may have taken its content.
            Node content = previous.frame.getContent();
            if (content != null && content.getParent() != previous.frame) previous.frame.setContent(null);
        }
        StageHost host = new StageHost(stage, frame);
        stage.getProperties().put(StageHost.class, host);

        frame.setHost(host);
        if (stage.getTitle() == null && !stage.titleProperty().isBound()) stage.setTitle(frame.getTitle());
        frame.titleProperty().bindBidirectional(stage.titleProperty());
        frame.setActive(stage.isFocused());
        if (!stage.isResizable()) frame.setSizable(false);
        if (stage.isMaximized()) host.followMaximized();
        stage.focusedProperty().addListener(host.focusListener);
        stage.resizableProperty().addListener(host.resizableListener);
        stage.maximizedProperty().addListener(host.maximizedListener);
        stage.addEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, host.closeFilter);

        frame.sceneProperty().addListener((obs, old, now) -> {
            if (now != null) installKeys(now);
        });
        if (frame.getScene() != null) installKeys(frame.getScene());
    }

    /** The host of the frame the stage has, or null. */
    static StageHost of(Stage stage) {
        return (StageHost) stage.getProperties().get(StageHost.class);
    }

    private void uninstall() {
        frame.titleProperty().unbindBidirectional(stage.titleProperty());
        stage.focusedProperty().removeListener(focusListener);
        stage.resizableProperty().removeListener(resizableListener);
        stage.maximizedProperty().removeListener(maximizedListener);
        stage.removeEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, closeFilter);
        stage.getProperties().remove(StageHost.class);
        frame.setHost(null);
    }

    WindowFrame frame() {
        return frame;
    }

    private static void installKeys(Scene scene) {
        if (scene.getProperties().putIfAbsent(StageHost.class, Boolean.TRUE) != null) return;
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            // The scene can get another frame later.
            if (!(scene.getRoot() instanceof WindowFrame frame) || !(frame.host instanceof StageHost)) return;
            if (e.isAltDown() && !e.isControlDown() && !e.isShiftDown()) {
                if (e.getCode() == KeyCode.SPACE) {
                    frame.showSystemMenu();
                    e.consume();
                } else if (e.getCode() == KeyCode.F4) {
                    frame.close();
                    e.consume();
                }
            }
        });
    }

    /**
     * The application (or the system) maximized the stage, which moves and
     * sizes it itself, after this.
     */
    private void followMaximized() {
        if (frame.isMaximized()) return; // by the frame, which has the normal bounds
        frame.setRestoreBounds(bounds());
        frame.setMaximizedState(true);
    }

    /** The application (or the system) restored the stage. */
    private void followRestored() {
        if (!frame.isMaximized()) return;
        frame.setMaximizedState(false);
        // After the stage has moved to what it takes for the normal bounds: it
        // doesn't know them if it was maximized before it was shown, or by the frame.
        Platform.runLater(() -> {
            Rectangle2D b = frame.restoreBounds();
            if (!frame.isMaximized() && b != null) setBounds(b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight());
        });
    }

    @Override
    public void beforeRestore() {
        if (!stage.isMaximized()) return;
        restoring = true;
        try {
            stage.setMaximized(false);
        } finally {
            restoring = false;
        }
    }

    @Override
    public boolean canMaximize() {
        return stage.isResizable();
    }

    @Override
    public Dimension2D minSize() {
        return new Dimension2D(stage.getMinWidth(), stage.getMinHeight());
    }

    @Override
    public Dimension2D maxSize() {
        return new Dimension2D(stage.getMaxWidth(), stage.getMaxHeight());
    }

    @Override
    public Rectangle2D bounds() {
        return new Rectangle2D(stage.getX(), stage.getY(),
                sizeBeforeShown(stage.getWidth(), stage.getScene().getWidth()),
                sizeBeforeShown(stage.getHeight(), stage.getScene().getHeight()));
    }

    /** A stage has no size of its own until it is shown; its scene may have been given one. */
    private static double sizeBeforeShown(double stageSize, double sceneSize) {
        return Double.isNaN(stageSize) && sceneSize > 0 ? sceneSize : stageSize;
    }

    @Override
    public void setBounds(double x, double y, double width, double height) {
        // A window maximized before it was shown has never had these.
        if (Double.isNaN(width) || Double.isNaN(height)) frame.applyCss(); // the normal frame's edges again
        if (Double.isNaN(width)) width = Math.ceil(frame.prefWidth(-1));
        if (Double.isNaN(height)) height = Math.ceil(frame.prefHeight(width));
        Rectangle2D screen = maximizedBounds();
        // Where JavaFX puts a new stage: a third of the free height above it.
        if (Double.isNaN(x)) x = Math.round(screen.getMinX() + Math.max(0, screen.getWidth() - width) / 2);
        if (Double.isNaN(y)) y = Math.round(screen.getMinY() + Math.max(0, screen.getHeight() - height) / 3);
        if (stage.getX() != x) stage.setX(x);
        if (stage.getY() != y) stage.setY(y);
        if (stage.getWidth() != width) stage.setWidth(width);
        if (stage.getHeight() != height) stage.setHeight(height);
    }

    @Override
    public Rectangle2D maximizedBounds() {
        List<Screen> screens = Screen.getScreensForRectangle(
                stage.getX() + stage.getWidth() / 2, stage.getY() + stage.getHeight() / 2, 1, 1);
        Screen screen = screens.isEmpty() ? Screen.getPrimary() : screens.get(0);
        Rectangle2D area = screen.getVisualBounds();
        return new Rectangle2D(area.getMinX(), area.getMinY(),
                Math.min(area.getWidth(), stage.getMaxWidth()), Math.min(area.getHeight(), stage.getMaxHeight()));
    }

    @Override
    public void minimize(WindowFrame frame) {
        stage.setIconified(true);
    }

    @Override
    public void restoreFromMinimized(WindowFrame frame) {
        stage.setIconified(false);
    }

    @Override
    public void close(WindowFrame frame) {
        // As a native close button does: every close request handler and filter
        // of the stage runs, then JavaFX hides it, unless one consumed the event.
        boolean before = closing;
        closing = true;
        try {
            Event.fireEvent(stage, new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST));
        } finally {
            closing = before;
        }
    }

    @Override
    public void activate(WindowFrame frame) { }

    @Override
    public String closeShortcut() {
        return "Alt+F4";
    }
}
