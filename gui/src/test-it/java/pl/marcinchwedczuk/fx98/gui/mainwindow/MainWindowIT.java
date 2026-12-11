package pl.marcinchwedczuk.fx98.gui.mainwindow;

import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Labeled;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.kordamp.ikonli.javafx.FontIcon;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.gui.App;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentCatalog;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentGroup;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentSample;

import java.util.List;
import java.util.Optional;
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
    public void component_tree_lists_all_groups_with_their_samples() {
        TreeView<Object> tree = tree();

        List<Object> groups = tree.getRoot().getChildren().stream()
                .map(TreeItem::getValue)
                .toList();
        assertThat(groups).containsExactly((Object[]) ComponentGroup.values());

        for (TreeItem<Object> groupItem : tree.getRoot().getChildren()) {
            ComponentGroup group = (ComponentGroup) groupItem.getValue();

            assertThat(groupItem.getGraphic())
                    .isInstanceOfSatisfying(FontIcon.class,
                            icon -> assertThat(icon.getIconCode()).isEqualTo(group.icon()));

            List<String> sampleNames = groupItem.getChildren().stream()
                    .map(item -> item.getValue().toString())
                    .toList();
            List<String> expected = ComponentCatalog.samplesOf(group).stream()
                    .map(ComponentSample::name)
                    .toList();
            assertThat(sampleNames).as(group.displayName()).isEqualTo(expected);
        }

        assertThat(sampleNamesOf(ComponentGroup.BUTTONS)).containsExactly(
                "Button", "ToggleButton", "RadioButton", "CheckBox",
                "Hyperlink", "MenuButton", "SplitMenuButton");

        assertThat(robot.lookup(".previewPlaceholder").queryLabeled().getText())
                .isEqualTo("Select a component in the tree to preview it.");
    }

    @Test
    public void selecting_each_sample_shows_its_preview_page() {
        TreeView<Object> tree = tree();

        for (TreeItem<Object> groupItem : tree.getRoot().getChildren()) {
            for (TreeItem<Object> sampleItem : groupItem.getChildren()) {
                select(tree, sampleItem);

                Labeled title = robot.lookup(".sampleTitle").queryLabeled();
                assertThat(title.getText()).isEqualTo(sampleItem.getValue().toString());
                assertThat(robot.lookup(".sampleTile").queryAll()).isNotEmpty();
            }
        }

        select(tree, groupItem(ComponentGroup.BUTTONS));
        assertThat(robot.lookup(".previewPlaceholder").tryQuery()).isPresent();
    }

    @Test
    public void forced_states_survive_being_shown() {
        TreeView<Object> tree = tree();
        select(tree, sampleItem(ComponentGroup.BUTTONS, "Button"));

        assertThat(tileContent("Hover")).satisfies(node -> {
            assertThat(hasPseudoClass(node, "hover")).isTrue();
            assertThat(node.isMouseTransparent()).isTrue();
            assertThat(node.isFocusTraversable()).isFalse();
        });
        assertThat(hasPseudoClass(tileContent("Pressed (mouse)"), "armed")).isTrue();
        assertThat(hasPseudoClass(tileContent("Focused (keyboard)"), "focus-visible")).isTrue();
        assertThat(hasPseudoClass(tileContent("Focused (mouse, no cue)"), "focus-visible")).isFalse();
        assertThat(hasPseudoClass(tileContent("Default"), "default")).isTrue();
        assertThat(tileContent("Disabled").isDisabled()).isTrue();

        // Mouse movement, clicks and focus changes must not alter frozen tiles.
        robot.moveTo(tileContent("Normal"));
        robot.clickOn(tileContent("Hover"));
        robot.moveTo(tileContent("Focused (keyboard)"));
        robot.clickOn(tileContent("Focused (keyboard)"));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(hasPseudoClass(tileContent("Normal"), "hover")).isFalse();
        assertThat(hasPseudoClass(tileContent("Hover"), "hover")).isTrue();
        assertThat(hasPseudoClass(tileContent("Focused (keyboard)"), "focused")).isTrue();
        assertThat(tileContent("Focused (keyboard)").isFocused()).isFalse();

        // Interactive tiles must stay clickable.
        Node interactive = tileContent("Default, cancel and regular buttons");
        assertThat(interactive.isMouseTransparent()).isFalse();
    }

    @Test
    public void frozen_default_buttons_do_not_steal_enter_from_live_ones() {
        select(tree(), sampleItem(ComponentGroup.BUTTONS, "Button"));

        robot.clickOn("Apply");
        robot.type(KeyCode.ENTER);
        WaitForAsyncUtils.waitForFxEvents();

        assertThat(robot.lookup("OK clicked").tryQuery()).isPresent();
    }

    @Test
    public void split_menu_button_parts_get_forced_states() {
        select(tree(), sampleItem(ComponentGroup.BUTTONS, "SplitMenuButton"));

        Parent hoverArrow = (Parent) tileContent("Hover (arrow)");
        assertThat(hasPseudoClass(part(hoverArrow, "arrow-button"), "hover")).isTrue();
        assertThat(hasPseudoClass(part(hoverArrow, "label"), "hover")).isFalse();

        Parent hoverLabel = (Parent) tileContent("Hover (action part)");
        assertThat(hasPseudoClass(part(hoverLabel, "label"), "hover")).isTrue();

        Parent pressedArrow = (Parent) tileContent("Pressed (arrow)");
        assertThat(hasPseudoClass(part(pressedArrow, "arrow-button"), "pressed")).isTrue();
        assertThat(hasPseudoClass(pressedArrow, "showing")).isTrue();
    }

    private TreeView<Object> tree() {
        @SuppressWarnings("unchecked")
        TreeView<Object> tree = robot.lookup(".tree-view").queryAs(TreeView.class);
        return tree;
    }

    private void select(TreeView<Object> tree, TreeItem<Object> item) {
        robot.interact(() -> tree.getSelectionModel().select(item));
        WaitForAsyncUtils.waitForFxEvents();
    }

    private TreeItem<Object> groupItem(ComponentGroup group) {
        return tree().getRoot().getChildren().stream()
                .filter(item -> item.getValue() == group)
                .findFirst().orElseThrow();
    }

    private TreeItem<Object> sampleItem(ComponentGroup group, String name) {
        return groupItem(group).getChildren().stream()
                .filter(item -> item.getValue().toString().equals(name))
                .findFirst().orElseThrow();
    }

    private List<String> sampleNamesOf(ComponentGroup group) {
        return groupItem(group).getChildren().stream()
                .map(item -> item.getValue().toString())
                .toList();
    }

    private Node tileContent(String caption) {
        Optional<Node> content = robot.lookup(".sampleTile").queryAll().stream()
                .map(VBox.class::cast)
                .filter(tile -> ((Labeled) tile.getChildren().get(0)).getText().equals(caption))
                .map(tile -> tile.getChildren().get(1))
                .findFirst();
        return content.orElseThrow(() -> new AssertionError("No tile: " + caption));
    }

    private static Node part(Parent control, String styleClass) {
        return control.getChildrenUnmodifiable().stream()
                .filter(child -> child.getStyleClass().contains(styleClass))
                .findFirst().orElseThrow(() -> new AssertionError("No part ." + styleClass));
    }

    private static boolean hasPseudoClass(Node node, String name) {
        return node.getPseudoClassStates().contains(PseudoClass.getPseudoClass(name));
    }
}
