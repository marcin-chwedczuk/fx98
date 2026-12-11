package pl.marcinchwedczuk.fx98.gui.mainwindow;

import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kordamp.ikonli.javafx.FontIcon;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationTest;
import pl.marcinchwedczuk.fx98.gui.App;

import java.util.List;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;

public class MainWindowIT {
    private final FxRobot robot = new FxRobot();

    @BeforeEach
    public void setup() throws Exception {
        ApplicationTest.launch(App.class);
    }

    @AfterEach
    public void cleanup() throws TimeoutException {
        FxToolkit.cleanupStages();
    }

    @Test
    public void component_tree_lists_all_groups() {
        TreeView<?> tree = robot.lookup(".tree-view").queryAs(TreeView.class);

        List<Object> groups = tree.getRoot().getChildren().stream()
                .map(TreeItem::getValue)
                .map(Object.class::cast)
                .toList();

        assertThat(groups).containsExactly((Object[]) ComponentGroup.values());
        assertThat(tree.getRoot().getChildren())
                .allMatch(TreeItem::isLeaf, "groups have no components yet");
        assertThat(tree.getRoot().getChildren())
                .allMatch(item -> item.getGraphic() instanceof FontIcon icon
                        && icon.getIconCode() == ((ComponentGroup) item.getValue()).icon(),
                        "every group shows its icon");

        assertThat(robot.lookup(".previewPlaceholder").queryLabeled().getText())
                .isEqualTo("Select a component to preview it.");
    }
}
