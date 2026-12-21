package pl.marcinchwedczuk.fx98.controls;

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

    private StageHost(Stage stage) {
        this.stage = stage;
    }

    static void install(Stage stage, WindowFrame frame) {
        StageHost host = new StageHost(stage);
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
        return new Rectangle2D(stage.getX(), stage.getY(), stage.getWidth(), stage.getHeight());
    }

    @Override
    public void setBounds(double x, double y, double width, double height) {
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
        // The stage's own close request handler may still veto it.
        var handler = stage.getOnCloseRequest();
        if (handler != null) {
            WindowEvent request = new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST);
            handler.handle(request);
            if (request.isConsumed()) return;
        }
        stage.hide();
    }

    @Override
    public void activate(WindowFrame frame) { }

    @Override
    public String closeShortcut() {
        return "Alt+F4";
    }
}
