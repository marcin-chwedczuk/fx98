package pl.marcinchwedczuk.fx98.controls;

import javafx.event.EventHandler;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.stage.Window;

/**
 * The size grip at the right end of a {@link StatusBar}: three diagonal
 * ridges. Dragging it resizes the window it is in: the enclosing {@link
 * WindowFrame} (an MDI child or a decorated stage), or else the stage.
 *
 * <p>Style class {@code size-grip}, with {@code grip-light} and
 * {@code grip-shadow} for the ridges' colours.
 */
public class SizeGrip extends Region {
    private WindowFrame frame;
    private Window window;
    private double pressX, pressY, startW, startH;

    public SizeGrip() {
        getStyleClass().add("size-grip");
        Region light = new Region();
        light.getStyleClass().add("grip-light");
        Region shadow = new Region();
        shadow.getStyleClass().add("grip-shadow");
        getChildren().addAll(light, shadow);
        setCursor(Cursor.SE_RESIZE);

        addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            e.consume();
            frame = enclosingFrame(this);
            window = null;
            if (frame != null) {
                if (!frame.isSizable() || frame.isMaximized()) {
                    frame = null;
                    return;
                }
                frame.beginGripResize(e);
            } else if (getScene() != null) {
                window = getScene().getWindow();
                pressX = e.getScreenX();
                pressY = e.getScreenY();
                startW = window.getWidth();
                startH = window.getHeight();
            }
        });
        // The release can come further than the last drag event (X11), so
        // it resizes too.
        EventHandler<MouseEvent> resize = e -> {
            e.consume();
            if (frame != null) {
                frame.drag(e.getScreenX(), e.getScreenY());
            } else if (window != null) {
                window.setWidth(Math.max(100, startW + e.getScreenX() - pressX));
                window.setHeight(Math.max(60, startH + e.getScreenY() - pressY));
            }
        };
        addEventHandler(MouseEvent.MOUSE_DRAGGED, resize);
        addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            resize.handle(e);
            if (frame != null) frame.endGesture();
            frame = null;
            window = null;
        });
    }

    static WindowFrame enclosingFrame(Node node) {
        for (Node n = node.getParent(); n != null; n = n.getParent()) {
            if (n instanceof WindowFrame f) return f;
        }
        return null;
    }

    @Override
    protected void layoutChildren() {
        for (Node child : getChildren()) {
            child.resizeRelocate(0, 0, child.prefWidth(-1), child.prefHeight(-1));
        }
    }

    @Override
    protected double computePrefWidth(double height) {
        return 13;
    }

    @Override
    protected double computePrefHeight(double width) {
        return 13;
    }
}
