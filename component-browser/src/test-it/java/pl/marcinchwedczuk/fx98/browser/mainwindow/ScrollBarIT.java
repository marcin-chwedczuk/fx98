package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.css.PseudoClass;
import javafx.event.Event;
import javafx.event.EventType;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TextArea;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;

import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.assertThat;

public class ScrollBarIT {
    private static final PseudoClass PRESSED = PseudoClass.getPseudoClass("pressed");

    private Stage stage;
    private ScrollBar bar;

    @BeforeEach
    public void setup() throws Exception {
        FxToolkit.registerPrimaryStage();
        fx(() -> {
            Fx98Theme.install();
            TextArea area = new TextArea("A line of text\n".repeat(200));
            stage = new Stage();
            stage.setScene(new Scene(area, 300, 200));
            stage.show();
            return null;
        });
        WaitForAsyncUtils.waitForFxEvents();
        bar = fx(() -> stage.getScene().getRoot().lookupAll(".scroll-bar").stream()
                .map(ScrollBar.class::cast)
                .filter(b -> b.getOrientation() == Orientation.VERTICAL)
                .findFirst().orElseThrow());
    }

    @AfterEach
    public void cleanup() throws Exception {
        fx(() -> {
            stage.hide();
            Fx98Theme.uninstall();
            return null;
        });
        FxToolkit.cleanupStages();
    }

    /**
     * On macOS a release can say that the button is still down: JavaFX asks for
     * the button's state when it gets to the event, which can be after the next
     * press. Node.pressed then stays true.
     */
    @Test
    public void the_parts_are_drawn_released_after_a_release_that_says_the_button_is_down() {
        for (String part : new String[]{".track", ".increment-button", ".decrement-button"}) {
            Region node = fx(() -> (Region) bar.lookup(part));
            Object released = fx(node::getBackground);

            for (int click = 1; click <= 2; click++) {
                fire(node, MouseEvent.MOUSE_PRESSED, true);
                assertThat(isDrawnPressed(node)).as("%s held, click %d", part, click).isTrue();
                assertThat(fx(node::getBackground)).as("%s held, click %d", part, click).isNotEqualTo(released);

                fire(node, MouseEvent.MOUSE_RELEASED, true);
                assertThat(isDrawnPressed(node)).as("%s released, click %d", part, click).isFalse();
                assertThat(fx(node::getBackground)).as("%s released, click %d", part, click).isEqualTo(released);
            }
        }
    }

    @Test
    public void a_click_on_the_track_scrolls() {
        fire(fx(() -> bar.lookup(".track")), MouseEvent.MOUSE_PRESSED, true);
        fire(fx(() -> bar.lookup(".track")), MouseEvent.MOUSE_RELEASED, false);
        assertThat(fx(bar::getValue)).isGreaterThan(0);
    }

    private static boolean isDrawnPressed(Node node) {
        return fx(() -> node.getPseudoClassStates().contains(PRESSED));
    }

    /** Fires it in the middle of the node. */
    private static void fire(Node node, EventType<MouseEvent> type, boolean primaryDown) {
        fx(() -> {
            var b = node.getLayoutBounds();
            var scene = node.localToScene(b.getCenterX(), b.getCenterY());
            var screen = node.localToScreen(b.getCenterX(), b.getCenterY());
            Event.fireEvent(node, new MouseEvent(type, scene.getX(), scene.getY(), screen.getX(), screen.getY(),
                    MouseButton.PRIMARY, 1, false, false, false, false,
                    primaryDown, false, false, false, false, true, null));
            node.getScene().getRoot().applyCss();
            return null;
        });
    }

    private static <T> T fx(Callable<T> code) {
        return WaitForAsyncUtils.waitForAsyncFx(10_000, code);
    }
}
