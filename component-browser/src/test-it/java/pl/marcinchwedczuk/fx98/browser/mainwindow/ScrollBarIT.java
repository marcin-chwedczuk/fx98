package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.event.Event;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.TextArea;
import javafx.scene.image.PixelReader;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/** Scroll bars follow the mouse like Windows' (user32 scroll.c). */
public class ScrollBarIT {
    private static final PseudoClass PRESSED = PseudoClass.getPseudoClass("pressed");

    private final FxRobot robot = new FxRobot();
    private Stage stage;
    private ScrollBar bar;

    @BeforeEach
    public void setup() throws Exception {
        FxToolkit.registerPrimaryStage();
        fx(() -> {
            Fx98Theme.install();
            return null;
        });
    }

    @AfterEach
    public void cleanup() throws Exception {
        robot.release(MouseButton.PRIMARY);
        robot.release(MouseButton.SECONDARY);
        fx(() -> {
            stage.hide();
            Fx98Theme.uninstall();
            return null;
        });
        FxToolkit.cleanupStages();
    }

    @Test
    public void the_track_is_dark_and_scrolls_only_while_the_pointer_is_on_it() {
        show(textArea());
        leaveAndComeBack(0.85);
    }

    @Test
    public void the_track_of_a_list_is_dark_and_scrolls_only_while_the_pointer_is_on_it() {
        show(new ListView<>(FXCollections.observableArrayList(IntStream.range(0, 5000).boxed().toList())));
        leaveAndComeBack(0.85);
    }

    @Test
    public void the_track_of_a_horizontal_scroll_bar_is_dark_and_scrolls_only_while_the_pointer_is_on_it() {
        show(plainBar(Orientation.HORIZONTAL));
        leaveAndComeBack(0.85);
    }

    @Test
    public void an_arrow_button_is_pressed_and_scrolls_only_while_the_pointer_is_on_it() {
        show(plainBar(Orientation.VERTICAL));
        leaveAndComeBack(0.99);
    }

    private void leaveAndComeBack(double along) {
        robot.moveTo(at(along, 0));
        assertHeld(false);

        robot.press(MouseButton.PRIMARY);
        assertHeld(true);
        assertScrolls(true);

        for (int beside : new int[]{-60, 400}) {
            robot.moveTo(at(along, beside));
            assertHeld(false);
            assertScrolls(false);

            double before = fx(bar::getValue);
            robot.moveTo(at(along, 0));
            assertHeld(true);
            assertThat(fx(bar::getValue)).as("scrolls at once").isGreaterThan(before);
        }

        robot.moveTo(at(along, -60));
        robot.release(MouseButton.PRIMARY);
        robot.moveTo(at(along, 0));
        assertHeld(false);
        assertScrolls(false);
    }

    @Test
    public void only_the_track_between_the_thumb_and_the_arrow_is_dark() {
        show(textArea());
        for (double along : new double[]{0.1, 0.9}) {
            fx(() -> {
                bar.setValue((bar.getMin() + bar.getMax()) / 2);
                return null;
            });
            robot.moveTo(at(along, 0));
            robot.press(MouseButton.PRIMARY);
            boolean[] dark = fx(() -> {
                stage.getScene().getRoot().applyCss();
                Bounds thumb = part("thumb").getBoundsInParent();
                return new boolean[]{isDark(18, thumb.getMinY() - 1),
                        isDark(thumb.getMaxY() + 1, bar.getHeight() - 18)};
            });
            robot.release(MouseButton.PRIMARY);
            assertThat(dark).as("above, below the thumb; pressed at " + along)
                    .containsExactly(along < 0.5, along > 0.5);
        }
    }

    @Test
    public void paging_stops_when_the_thumb_gets_to_the_pointer() {
        show(textArea());
        robot.moveTo(at(0.5, 0));
        robot.press(MouseButton.PRIMARY);
        waitUntil(() -> !isHeld());
        assertScrolls(false);
        Bounds thumb = fx(() -> part("thumb").getBoundsInParent());
        double pointer = fx(() -> bar.getHeight() * 0.5);
        assertThat(pointer).isBetween(thumb.getMinY() - 1, thumb.getMaxY() + 1);

        // Further down the track it goes on, to there.
        robot.moveTo(at(0.85, 0));
        waitUntil(() -> part("thumb").getBoundsInParent().getMaxY() >= bar.getHeight() * 0.85 - 1);
        waitUntil(() -> !isHeld());
    }

    @Test
    public void the_thumb_goes_back_while_the_pointer_is_far_from_the_scroll_bar() {
        for (Orientation orientation : Orientation.values()) {
            if (stage != null) fx(() -> {
                stage.hide();
                return null;
            });
            show(plainBar(orientation));
            fx(() -> {
                bar.setValue(500);
                return null;
            });
            robot.moveTo(at(0.5, 0));
            robot.press(MouseButton.PRIMARY);
            robot.moveTo(at(0.7, 0));
            double dragged = fx(bar::getValue);
            assertThat(dragged).isGreaterThan(550);

            // The scroll bar is 16px wide, the pointer in its middle: 8 + 8 * 16.
            robot.moveTo(at(0.7, 130));
            assertThat(fx(bar::getValue)).as("still near").isEqualTo(dragged);
            robot.moveTo(at(0.7, 145));
            assertThat(fx(bar::getValue)).as("far").isEqualTo(500);
            robot.moveTo(at(0.7, 0));
            assertThat(fx(bar::getValue)).as("back").isEqualTo(dragged);

            robot.moveTo(at(0.7, 145));
            robot.release(MouseButton.PRIMARY);
            assertThat(fx(bar::getValue)).as("released far away").isEqualTo(500);
        }
    }

    @Test
    public void other_mouse_buttons_do_not_scroll() {
        show(plainBar(Orientation.VERTICAL));
        fx(() -> {
            bar.setValue(500);
            return null;
        });
        for (double along : new double[]{0.01, 0.1, 0.5, 0.9, 0.99}) {
            robot.moveTo(at(along, 0));
            robot.press(MouseButton.SECONDARY);
            robot.moveTo(at(along * 0.9, 0));
            assertHeld(false);
            robot.release(MouseButton.SECONDARY);
            assertThat(fx(bar::getValue)).as("at " + along).isEqualTo(500);
        }
    }

    @Test
    public void scrolling_stops_when_the_scroll_bar_goes_away_or_its_window_loses_the_focus() {
        show(plainBar(Orientation.VERTICAL));
        Runnable[] stop = {() -> bar.setDisable(true), () -> bar.setVisible(false),
                () -> bar.getParent().setVisible(false)};
        for (Runnable change : stop) {
            robot.moveTo(at(0.99, 0));
            robot.press(MouseButton.PRIMARY);
            assertHeld(true);
            fx(() -> {
                change.run();
                return null;
            });
            waitUntil(() -> !isHeld());
            assertScrolls(false);
            robot.release(MouseButton.PRIMARY);
            fx(() -> {
                bar.setDisable(false);
                bar.setVisible(true);
                bar.getParent().setVisible(true);
                return null;
            });
            assertScrolls(false);
        }

        robot.moveTo(at(0.99, 0));
        robot.press(MouseButton.PRIMARY);
        assertHeld(true);
        // Headless windows keep the focus; tell this one what macOS would.
        fx(() -> {
            var window = Class.forName("com.sun.glass.ui.Window");
            var notifyFocus = window.getDeclaredMethod("notifyFocus", int.class);
            notifyFocus.setAccessible(true);
            int focusLost = Class.forName("com.sun.glass.events.WindowEvent").getField("FOCUS_LOST").getInt(null);
            for (Object w : (Iterable<?>) window.getMethod("getWindows").invoke(null)) {
                notifyFocus.invoke(w, focusLost);
            }
            return null;
        });
        waitUntil(() -> !stage.isFocused());
        assertHeld(false);
        assertScrolls(false);
    }

    /**
     * On macOS a release can say that the button is still down: JavaFX asks for
     * the button's state when it gets to the event, which can be after the next
     * press. Node.pressed then stays true.
     */
    @Test
    public void a_release_that_says_the_button_is_down_is_a_release() {
        show(textArea());
        for (double along : new double[]{0.85, 0.99, 0.01}) {
            robot.moveTo(at(along, 0));
            robot.press(MouseButton.PRIMARY);
            assertHeld(true);
            fx(() -> {
                Node part = part(along == 0.85 ? "track" : along == 0.99 ? "increment-button" : "decrement-button");
                Bounds b = part.getLayoutBounds();
                Point2D scene = part.localToScene(b.getCenterX(), b.getCenterY());
                Point2D screen = part.localToScreen(b.getCenterX(), b.getCenterY());
                Event.fireEvent(part, new MouseEvent(MouseEvent.MOUSE_RELEASED,
                        scene.getX(), scene.getY(), screen.getX(), screen.getY(),
                        MouseButton.PRIMARY, 1, false, false, false, false,
                        true, false, false, false, false, true, null));
                return null;
            });
            assertHeld(false);
            assertScrolls(false);
            robot.release(MouseButton.PRIMARY);
        }
    }

    private static TextArea textArea() {
        return new TextArea("A line of text\n".repeat(1000));
    }

    private static ScrollBar plainBar(Orientation orientation) {
        ScrollBar bar = new ScrollBar();
        bar.setOrientation(orientation);
        bar.setMax(1000);
        bar.setVisibleAmount(100);
        bar.setBlockIncrement(10);
        return bar;
    }

    private void show(Region content) {
        fx(() -> {
            StackPane root = new StackPane(content);
            root.setPadding(new Insets(20));
            stage = new Stage();
            stage.setX(200);
            stage.setY(100);
            stage.setScene(new Scene(root, 340, 340));
            stage.show();
            stage.requestFocus();
            return null;
        });
        WaitForAsyncUtils.waitForFxEvents();
        bar = fx(() -> content instanceof ScrollBar b ? b : content.lookupAll(".scroll-bar").stream()
                .map(ScrollBar.class::cast)
                .filter(b -> b.getOrientation() == Orientation.VERTICAL && b.isVisible())
                .findFirst().orElseThrow());
    }

    /** On the screen; {@code along} is a part of the scroll bar's length, {@code beside} pixels off its middle. */
    private Point2D at(double along, double beside) {
        return fx(() -> bar.getOrientation() == Orientation.VERTICAL
                ? bar.localToScreen(bar.getWidth() / 2 + beside, bar.getHeight() * along)
                : bar.localToScreen(bar.getWidth() * along, bar.getHeight() / 2 + beside));
    }

    private Node part(String styleClass) {
        return bar.lookup("." + styleClass);
    }

    /** Whether some part of the scroll bar is drawn held. */
    private boolean isHeld() {
        return part("track-pressed").isVisible()
                || part("increment-button").getPseudoClassStates().contains(PRESSED)
                || part("decrement-button").getPseudoClassStates().contains(PRESSED);
    }

    private void assertHeld(boolean held) {
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(fx(this::isHeld)).as("drawn held").isEqualTo(held);
    }

    private void assertScrolls(boolean scrolls) {
        double before = fx(bar::getValue);
        if (scrolls) {
            waitUntil(() -> bar.getValue() > before);
        } else {
            WaitForAsyncUtils.sleep(400, TimeUnit.MILLISECONDS);
            assertThat(fx(bar::getValue)).as("value").isEqualTo(before);
        }
    }

    /** Whether there is black between the two heights of a vertical scroll bar. */
    private boolean isDark(double fromY, double toY) {
        PixelReader pixels = bar.snapshot(null, null).getPixelReader();
        for (int y = (int) Math.ceil(fromY); y < toY; y++) {
            for (int x = 6; x <= 7; x++) {
                if (pixels.getColor(x, y).getBrightness() < 0.15) return true;
            }
        }
        return false;
    }

    private static void waitUntil(Callable<Boolean> condition) {
        try {
            WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> fx(condition));
        } catch (Exception e) {
            throw new AssertionError("timed out", e);
        }
    }

    private static <T> T fx(Callable<T> code) {
        return WaitForAsyncUtils.waitForAsyncFx(10_000, code);
    }
}
