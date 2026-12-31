package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/** Application CSS written for Modena uses its colour names. */
public class ModenaColoursIT {
    /** What Modena sets on .root that isn't a colour name of its own. */
    private static final Set<String> PROPERTIES =
            Set.of("-fx-background-color", "-fx-background-radius", "-fx-background-insets", "-fx-padding");

    @Test
    public void every_colour_name_of_modena_is_a_colour_in_fx98() throws Exception {
        FxToolkit.registerPrimaryStage();
        Set<String> names = modenaNames();
        assertThat(names).contains("-fx-body-color", "-fx-outer-border", "CHART_COLOR_1", "CHART_COLOR_8_TRANS_70");

        List<String> missing = new ArrayList<>();
        WaitForAsyncUtils.waitForAsyncFx(10_000, () -> {
            Fx98Theme.install();
            try {
                VBox root = new VBox();
                new Scene(root);
                for (String name : names) {
                    Region region = new Region();
                    region.setId(name);
                    region.setStyle("-fx-background-color: " + name + ";");
                    root.getChildren().add(region);
                }
                root.applyCss();
                for (var node : root.getChildren()) {
                    var background = ((Region) node).getBackground();
                    if (background == null || background.getFills().isEmpty()) missing.add(node.getId());
                }
            } finally {
                Fx98Theme.uninstall();
            }
        });
        assertThat(missing).isEmpty();
    }

    private static Set<String> modenaNames() throws IOException {
        String css;
        try (var in = Button.class.getResourceAsStream("/com/sun/javafx/scene/control/skin/modena/modena.css")) {
            css = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        css = css.replaceAll("(?s)/\\*.*?\\*/", "");
        Matcher root = Pattern.compile("(?s)\\.root\\s*\\{(.*?)\\n\\}").matcher(css);
        assertThat(root.find()).isTrue();
        Set<String> names = new TreeSet<>();
        Matcher name = Pattern.compile("(?m)^\\s*(-fx-[\\w-]+|CHART_\\w+)\\s*:").matcher(root.group(1));
        while (name.find()) if (!PROPERTIES.contains(name.group(1))) names.add(name.group(1));
        return names;
    }
}
