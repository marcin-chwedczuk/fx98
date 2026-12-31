package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.MenuBar;
import javafx.scene.layout.BorderPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.controls.CaptionButton;
import pl.marcinchwedczuk.fx98.controls.MdiDesktop;
import pl.marcinchwedczuk.fx98.controls.MdiMenuBar;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.module.ModuleReader;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import static org.assertj.core.api.Assertions.assertThat;

/** What Scene Builder needs of the controls module (see docs/scene-builder.md). */
public class SceneBuilderIT {
    /** Part of a caption, not for use on its own; Scene Builder leaves it out. */
    private static final List<Class<?>> NOT_IMPORTED = List.of(CaptionButton.class);

    @BeforeAll
    public static void startJavaFx() throws Exception {
        FxToolkit.registerPrimaryStage();
    }

    /** Scene Builder's import does the same, also not on the JavaFX thread. */
    @Test
    public void every_control_can_be_created_from_an_empty_fxml_element() throws Exception {
        List<Class<?>> imported = new ArrayList<>();
        for (Class<?> c : publicControls()) {
            if (NOT_IMPORTED.contains(c)) continue;
            assertThat(load("<?import " + c.getName() + "?><" + c.getSimpleName() + "/>")).isExactlyInstanceOf(c);
            imported.add(c);
        }
        assertThat(imported).contains(MdiDesktop.class, MdiMenuBar.class, MdiWindow.class);
    }

    @Test
    public void the_library_templates_load() throws Exception {
        List<Path> templates;
        try (var files = Files.list(templatesDirectory())) {
            templates = files.filter(f -> f.toString().endsWith(".fxml")).toList();
        }
        assertThat(templates).isNotEmpty();
        for (Path template : templates) {
            assertThat(load(Files.readString(template))).as(template.toString()).isInstanceOf(Node.class);
        }
    }

    @Test
    public void an_mdi_menu_bar_made_in_fxml_shows_the_maximized_child() throws Exception {
        String fxml = Files.readString(templatesDirectory().resolve("MDI application.fxml"));
        BorderPane root = (BorderPane) load(fxml);
        MdiMenuBar bar = (MdiMenuBar) root.getTop();
        MdiDesktop desktop = (MdiDesktop) root.getCenter();
        assertThat(bar.getDesktop()).isSameAs(desktop);
        assertThat(bar.getMenuBar()).isNotNull();

        fx(() -> {
            new Scene(root);
            Node buttons = bar.lookup(".mdi-child-buttons");
            assertThat(buttons.isVisible()).isFalse();
            desktop.getWindows().getFirst().maximize();
            assertThat(buttons.isVisible()).isTrue();

            bar.setDesktop(null);
            assertThat(buttons.isVisible()).as("without its desktop").isFalse();
            bar.setDesktop(desktop);
            assertThat(buttons.isVisible()).as("with its desktop again").isTrue();

            MenuBar other = new MenuBar();
            bar.setMenuBar(other);
            assertThat(bar.getChildren().indexOf(other)).isEqualTo(1);
            assertThat(bar.getChildren()).hasSize(3);
            return null;
        });
    }

    private static List<Class<?>> publicControls() throws Exception {
        List<Class<?>> controls = new ArrayList<>();
        String prefix = MdiDesktop.class.getPackageName().replace('.', '/') + "/";
        var module = MdiDesktop.class.getModule();
        List<String> names;
        if (module.isNamed()) {
            try (ModuleReader reader = module.getLayer().configuration().findModule(module.getName())
                    .orElseThrow().reference().open()) {
                names = reader.list().toList();
            }
        } else {
            Path classes = Path.of(MdiDesktop.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            try (var fs = java.nio.file.FileSystems.newFileSystem(classes);
                 var files = Files.walk(fs.getPath("/"))) {
                names = files.map(f -> f.toString().substring(1)).toList();
            }
        }
        for (String name : names) {
            if (!name.startsWith(prefix) || !name.endsWith(".class") || name.contains("$")) continue;
            Class<?> c = Class.forName(name.substring(0, name.length() - 6).replace('/', '.'));
            if (Node.class.isAssignableFrom(c) && Modifier.isPublic(c.getModifiers())
                    && !Modifier.isAbstract(c.getModifiers())) controls.add(c);
        }
        return controls;
    }

    private static Path templatesDirectory() {
        Path here = Path.of("docs/scene-builder");
        return Files.isDirectory(here) ? here : Path.of("../docs/scene-builder");
    }

    private static Object load(String fxml) throws IOException {
        return new FXMLLoader().load(new ByteArrayInputStream(fxml.getBytes(StandardCharsets.UTF_8)));
    }

    private static <T> T fx(Callable<T> code) {
        return WaitForAsyncUtils.waitForAsyncFx(10_000, code);
    }
}
