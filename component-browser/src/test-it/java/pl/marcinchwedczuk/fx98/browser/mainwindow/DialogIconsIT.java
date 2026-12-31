package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.paint.Color;
import javafx.scene.transform.Transform;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.controls.MessageBox;
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;

import java.util.Map;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/** The icons of message boxes and of JavaFX's dialogs. */
public class DialogIconsIT {
    private static final Predicate<Color> WHITE = c -> c.getOpacity() == 1 && c.getRed() > 0.9 && c.getGreen() > 0.9 && c.getBlue() > 0.9;
    private static final Predicate<Color> BLUE = c -> c.getOpacity() == 1 && c.getBlue() > 0.9 && c.getRed() < 0.5;
    private static final Predicate<Color> RED = c -> c.getOpacity() == 1 && c.getRed() > 0.9 && c.getGreen() < 0.5;

    /** The icon and the name of the theme's image of it. */
    private static final Map<MessageBox.Icon, String> ICONS = Map.of(
            MessageBox.Icon.ERROR, "error",
            MessageBox.Icon.WARNING, "warning",
            MessageBox.Icon.INFORMATION, "information",
            MessageBox.Icon.QUESTION, "confirmation");

    @BeforeAll
    public static void startJavaFx() throws Exception {
        FxToolkit.registerPrimaryStage();
    }

    @Test
    public void the_glyphs_are_in_the_middle_of_their_bubbles() {
        ICONS.forEach((icon, name) -> {
            if (icon == MessageBox.Icon.WARNING) return; // a triangle
            boolean error = icon == MessageBox.Icon.ERROR;
            Predicate<Color> glyph = error ? WHITE : BLUE;
            Predicate<Color> bubble = error ? RED : WHITE;
            assertCentred(drawn(icon, 4), glyph, bubble, icon + " drawn");
            assertCentred(themeImage(name, "@2x"), glyph, bubble, name + "@2x.png");
        });
    }

    @Test
    public void the_icons_are_32_pixels() {
        ICONS.forEach((icon, name) -> {
            var bounds = WaitForAsyncUtils.waitForAsyncFx(10_000, () -> MessageBox.createIcon(icon).getLayoutBounds());
            assertThat(new Rectangle2D(bounds.getMinX(), bounds.getMinY(), bounds.getWidth(), bounds.getHeight()))
                    .as(icon.name()).isEqualTo(new Rectangle2D(0, 0, 32, 32));
            assertThat(themeImage(name, "").getWidth()).as(name).isEqualTo(32);
            assertThat(themeImage(name, "@2x").getWidth()).as(name + "@2x").isEqualTo(64);
        });
    }

    /** The bubble is measured in the rows and columns the glyph is in: its tail is to the left of them. */
    private static void assertCentred(Image image, Predicate<Color> glyph, Predicate<Color> bubble, String name) {
        double scale = image.getWidth() / 32;
        int size = (int) image.getWidth();
        double[] g = extent(image, glyph, 0, 0, size, size);
        int midX = (int) ((g[0] + g[1]) / 2), midY = (int) ((g[2] + g[3]) / 2);
        double[] row = extent(image, glyph.or(bubble), 0, midY, size, midY + 1);
        double[] column = extent(image, glyph.or(bubble), midX, 0, midX + 1, size);
        assertThat((g[0] + g[1]) / 2 / scale).as(name + ": middle, x").isCloseTo((row[0] + row[1]) / 2 / scale, within(0.6));
        assertThat((g[2] + g[3]) / 2 / scale).as(name + ": middle, y").isCloseTo((column[2] + column[3]) / 2 / scale, within(0.6));
    }

    /** The left, right, top and bottom edge of the pixels that match, in a part of the image. */
    private static double[] extent(Image image, Predicate<Color> matches, int x0, int y0, int x1, int y1) {
        PixelReader pixels = image.getPixelReader();
        double[] e = {Double.MAX_VALUE, -1, Double.MAX_VALUE, -1};
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) {
                if (!matches.test(pixels.getColor(x, y))) continue;
                e[0] = Math.min(e[0], x);
                e[1] = Math.max(e[1], x + 1);
                e[2] = Math.min(e[2], y);
                e[3] = Math.max(e[3], y + 1);
            }
        }
        assertThat(e[1]).as("something is drawn").isPositive();
        return e;
    }

    private static Image drawn(MessageBox.Icon icon, int scale) {
        return WaitForAsyncUtils.waitForAsyncFx(10_000, () -> {
            Node node = MessageBox.createIcon(icon);
            new Scene(new Group(node));
            SnapshotParameters parameters = new SnapshotParameters();
            parameters.setFill(Color.TRANSPARENT);
            parameters.setTransform(Transform.scale(scale, scale));
            parameters.setViewport(new Rectangle2D(0, 0, 32 * scale, 32 * scale));
            return node.snapshot(parameters, null);
        });
    }

    private static Image themeImage(String name, String suffix) {
        return new Image(Fx98Theme.stylesheet().replace("fx98.css", "images/dialog-" + name + suffix + ".png"));
    }
}
