package pl.marcinchwedczuk.fx98.theme.skins;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.skin.ScrollBarSkin;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

/**
 * A scroll bar whose track and arrow buttons are {@code :pressed} exactly from
 * the press of the mouse button to its release.
 *
 * <p>JavaFX sets {@code :pressed} from {@link MouseEvent#isPrimaryButtonDown()}.
 * On macOS that is the button's state when JavaFX gets to the event, not when
 * the event happened, so a release can say that the button is down, and the
 * track then stayed black.
 *
 * <p>Set by the fx98 stylesheet ({@code -fx-skin}).
 */
public class Fx98ScrollBarSkin extends ScrollBarSkin {
    private static final PseudoClass PRESSED = PseudoClass.getPseudoClass("pressed");

    public Fx98ScrollBarSkin(ScrollBar bar) {
        super(bar);
        for (Node part : getChildren()) {
            if (part.getStyleClass().contains("track")
                    || part.getStyleClass().contains("increment-button")
                    || part.getStyleClass().contains("decrement-button")) {
                // These run after JavaFX has set the state.
                part.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> setPressed(part, e, true));
                part.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> setPressed(part, e, false));
            }
        }
    }

    private static void setPressed(Node part, MouseEvent e, boolean pressed) {
        if (e.getButton() == MouseButton.PRIMARY) part.pseudoClassStateChanged(PRESSED, pressed);
    }
}
