package pl.marcinchwedczuk.fx98.controls;

import javafx.event.Event;
import javafx.geometry.Rectangle2D;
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

    private StageHost(Stage stage, WindowFrame frame) {
        this.stage = stage;
        this.frame = frame;
    }

    static void install(Stage stage, WindowFrame frame) {
        StageHost host = new StageHost(stage, frame);
        frame.setHost(host);
        frame.titleProperty().bindBidirectional(stage.titleProperty());
        frame.setActive(stage.isFocused());
        stage.focusedProperty().addListener((obs, old, now) -> frame.setActive(now));

        frame.sceneProperty().addListener((obs, old, now) -> {
            if (now != null) installKeys(frame);
        });
        if (frame.getScene() != null) installKeys(frame);
    }

    private static void installKeys(WindowFrame frame) {
        var scene = frame.getScene();
        if (scene.getProperties().containsKey(StageHost.class)) return;
        scene.getProperties().put(StageHost.class, Boolean.TRUE);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (scene.getRoot() != frame) return;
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
        return screen.getVisualBounds();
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
        Event.fireEvent(stage, new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST));
    }

    @Override
    public void activate(WindowFrame frame) { }

    @Override
    public String closeShortcut() {
        return "Alt+F4";
    }
}
