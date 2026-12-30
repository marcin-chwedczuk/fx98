package pl.marcinchwedczuk.fx98.browser.snapshots;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.transform.Transform;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentCatalog;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentGroup;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Renders every sample page with the fx98 theme, to see what a change to the
 * theme does to all of them. Not a test: {@code snapshots.sh} runs it, once
 * before a change and once after it, and the second run reports the pages
 * that differ (see {@link SnapshotDiff}). The name doesn't end in IT, so the
 * normal test run leaves it out.
 *
 * <p>System properties: {@code snapshots.mode} is {@code before} or
 * {@code after}; {@code snapshots.pages} names the pages to render, separated
 * by commas (all of them when empty).
 */
public class PageSnapshots {
    private static final Path OUTPUT = Path.of("target", "page-snapshots");

    private static final double PAGE_WIDTH = 1000;
    /** Two image pixels per px, as on a HiDPI screen: half-pixel shifts show too. */
    private static final double SCALE = 2;

    private static final int FRAMES_BEFORE_CAPTURE = 3;
    /** A page is ready when this many captures in a row are the same... */
    private static final int STABLE_CAPTURES = 4;
    private static final long CAPTURE_INTERVAL_MS = 60;
    /** ...which charts and sliders take a while to reach (their labels fade in). */
    private static final long STABLE_TIMEOUT_MS = 5_000;

    /** Tiles that never look the same twice, by page: hidden, leaving their space empty. */
    private static final Map<String, Set<String>> CHANGING_TILES = Map.of(
            "ProgressBar", Set.of("Indeterminate"),
            "ProgressIndicator", Set.of("Indeterminate", "Large indeterminate"),
            "DatePicker", Set.of("Current month (today is marked)"));

    /** Text fields drawn as focused blink their caret: none is shown. */
    private static final String NO_CARET = "data:text/css,.text-input{-fx-display-caret:false;}";

    /** CSS warnings and exceptions; {@link #page} is being rendered when they come. */
    private final List<String> problems = new CopyOnWriteArrayList<>();
    private volatile String page = "(start)";

    @Test
    public void render() throws Exception {
        String mode = System.getProperty("snapshots.mode", "");
        assertThat(mode).as("snapshots.mode").isIn("before", "after");
        boolean after = mode.equals("after");
        List<ComponentSample> samples = chosenSamples(System.getProperty("snapshots.pages", ""));

        Path before = OUTPUT.resolve("before");
        if (after) assertThat(before).as("snapshots to compare with: run './snapshots.sh before' first").isDirectory();
        Path folder = OUTPUT.resolve(mode);
        SnapshotDiff.deleteImages(folder);
        Files.createDirectories(folder);

        renderAll(samples, folder);

        String report = after
                ? SnapshotDiff.compare(before, folder, OUTPUT.resolve("diff"), samples.size() < ComponentCatalog.count())
                : "Rendered " + samples.size() + " pages to " + folder.toAbsolutePath() + "\n";
        if (!problems.isEmpty()) {
            report += "\nProblems while rendering:\n  " + String.join("\n  ", problems) + "\n";
        }
        Files.writeString(OUTPUT.resolve("report.txt"), report);
        assertThat(problems).as("problems while rendering").isEmpty();
    }

    private static List<ComponentSample> chosenSamples(String names) {
        List<ComponentSample> all = new ArrayList<>();
        for (ComponentGroup group : ComponentGroup.values()) all.addAll(ComponentCatalog.samplesOf(group));
        assertThat(all).extracting(ComponentSample::name).as("page names (they name the files)").doesNotHaveDuplicates();

        Set<String> chosen = Arrays.stream(names.split(",")).map(String::strip).filter(n -> !n.isEmpty())
                .collect(Collectors.toCollection(() -> new TreeSet<>(String.CASE_INSENSITIVE_ORDER)));
        if (chosen.isEmpty()) return all;
        List<ComponentSample> samples = all.stream().filter(s -> chosen.contains(s.name())).toList();
        samples.forEach(s -> chosen.remove(s.name()));
        assertThat(chosen).as("no such sample page: " + String.join(", ", chosen)).isEmpty();
        return samples;
    }

    private void renderAll(List<ComponentSample> samples, Path folder) throws Exception {
        Handler cssWarnings = new Handler() {
            @Override public void publish(LogRecord record) {
                problems.add(page + ": " + record.getLevel() + ": " + record.getMessage());
            }
            @Override public void flush() { }
            @Override public void close() { }
        };
        Logger cssLogger = Logger.getLogger("javafx.css");
        Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> problems.add(page + ": " + error));
        cssLogger.addHandler(cssWarnings);
        // Writing the images takes longer than rendering them.
        try (ExecutorService writers = Executors.newFixedThreadPool(3)) {
            List<Future<Boolean>> written = new ArrayList<>();
            Stage stage = FxToolkit.registerPrimaryStage();
            onFxThread(() -> {
                Fx98Theme.install();
                return null;
            });
            for (ComponentSample sample : samples) {
                page = sample.name();
                BufferedImage image = render(stage, sample).toImage();
                Path file = folder.resolve(sample.name() + ".png");
                written.add(writers.submit(() -> ImageIO.write(image, "png", file.toFile())));
            }
            for (Future<Boolean> image : written) assertThat(image.get()).as("image written").isTrue();
            FxToolkit.cleanupStages();
        } finally {
            cssLogger.removeHandler(cssWarnings);
            Thread.setDefaultUncaughtExceptionHandler(previous);
        }
    }

    private Capture render(Stage stage, ComponentSample sample) throws Exception {
        Node content = onFxThread(() -> {
            Node preview = sample.createPreview();
            hideChangingTiles(sample.name(), preview);
            // As in the browser: a page in a scroll pane, as wide as it, added
            // once something else has the focus. (Text fields drop their
            // selection whenever the focus moves in their scene.)
            ScrollPane scroll = new ScrollPane();
            scroll.setFitToWidth(true);
            Scene scene = new Scene(scroll, PAGE_WIDTH, 700);
            scene.getStylesheets().add(NO_CARET);
            stage.setScene(scene);
            stage.show();
            scroll.requestFocus();
            scroll.setContent(preview);
            return preview;
        });

        // Frames first: pages add some nodes with Platform.runLater, and a
        // snapshot taken before a frame has laid those out can leave them at
        // size 0 (dialog panes).
        waitForFrames(content.getScene(), FRAMES_BEFORE_CAPTURE);

        Capture last = null;
        int same = 0;
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(STABLE_TIMEOUT_MS);
        while (System.nanoTime() < deadline) {
            WaitForAsyncUtils.waitForFxEvents();
            Capture image = onFxThread(() -> capture(content));
            same = image.sameAs(last) ? same + 1 : 1;
            last = image;
            if (same == STABLE_CAPTURES) return last;
            Thread.sleep(CAPTURE_INTERVAL_MS);
        }
        problems.add(sample.name() + ": still changing after " + STABLE_TIMEOUT_MS
                + "ms; if a tile never stops moving, add it to CHANGING_TILES");
        return last;
    }

    /** Waits until the scene was laid out {@code count} times, as part of a frame. */
    private static void waitForFrames(Scene scene, int count) throws Exception {
        for (int i = 0; i < count; i++) {
            WaitForAsyncUtils.waitForFxEvents();
            CountDownLatch frame = new CountDownLatch(1);
            Runnable listener = frame::countDown;
            onFxThread(() -> {
                scene.addPostLayoutPulseListener(listener);
                Platform.requestNextPulse();
                return null;
            });
            assertThat(frame.await(10, TimeUnit.SECONDS)).as("a frame was drawn").isTrue();
            onFxThread(() -> {
                scene.removePostLayoutPulseListener(listener);
                return null;
            });
        }
    }

    private static Capture capture(Node node) {
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setTransform(Transform.scale(SCALE, SCALE));
        WritableImage image = node.snapshot(parameters, null);
        int w = (int) image.getWidth();
        int h = (int) image.getHeight();
        int[] pixels = new int[w * h];
        image.getPixelReader().getPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), pixels, 0, w);
        return new Capture(w, h, pixels);
    }

    private record Capture(int width, int height, int[] pixels) {
        boolean sameAs(Capture other) {
            return other != null && width == other.width && height == other.height
                    && Arrays.equals(pixels, other.pixels);
        }

        BufferedImage toImage() {
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
            image.setRGB(0, 0, width, height, pixels, 0, width);
            return image;
        }
    }

    private void hideChangingTiles(String pageName, Node preview) {
        Map<String, Node> tiles = new HashMap<>();
        collectTiles(preview, tiles);
        for (String caption : CHANGING_TILES.getOrDefault(pageName, Set.of())) {
            Node tile = tiles.get(caption);
            if (tile == null) problems.add(pageName + ": no tile '" + caption + "' any more; update CHANGING_TILES");
            else tile.setVisible(false);
        }
    }

    /** The page's tiles by caption (see SamplePage). */
    private static void collectTiles(Node node, Map<String, Node> tiles) {
        if (!(node instanceof Parent parent)) return;
        for (Node child : parent.getChildrenUnmodifiable()) {
            if (child instanceof Label label && label.getStyleClass().contains("sampleCaption")) {
                tiles.put(label.getText(), parent);
            }
            collectTiles(child, tiles);
        }
    }

    private static <T> T onFxThread(Callable<T> action) throws Exception {
        assertThat(Platform.isFxApplicationThread()).isFalse();
        return WaitForAsyncUtils.asyncFx(action).get(30, TimeUnit.SECONDS);
    }
}
