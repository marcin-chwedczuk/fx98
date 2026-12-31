package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.css.PseudoClass;
import javafx.application.Application;
import javafx.css.Styleable;
import javafx.scene.control.Labeled;
import javafx.scene.effect.DropShadow;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.WritableImage;
import javafx.scene.transform.Transform;
import javafx.scene.text.Font;
import java.util.ArrayList;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import javafx.scene.Node;
import javafx.scene.paint.ImagePattern;
import javafx.scene.input.MouseButton;
import javafx.geometry.Bounds;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TabPane;
import javafx.scene.control.IndexedCell;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Labeled;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuBar;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.control.skin.TableColumnHeader;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.shape.Path;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;
import org.kordamp.ikonli.javafx.FontIcon;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.browser.App;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentCatalog;
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentGroup;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Modality;
import javafx.stage.WindowEvent;
import javafx.event.Event;
import pl.marcinchwedczuk.fx98.controls.CaptionButton;
import pl.marcinchwedczuk.fx98.controls.MdiDesktop;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ToggleButton;
import javafx.scene.shape.Shape;
import javafx.scene.paint.Color;
import javafx.scene.control.Tab;
import javafx.scene.control.ColorPicker;
import java.util.function.Supplier;
import javafx.scene.control.ToolBar;
import java.util.function.Function;
import javafx.scene.control.TreeCell;
import static org.assertj.core.api.Assertions.assertThat;

public class MainWindowIT {
    private final FxRobot robot = new FxRobot();

    /** Exceptions thrown on the FX thread, e.g. while a page is laid out or styled. */
    private final List<Throwable> fxErrors = new CopyOnWriteArrayList<>();

    private Thread.UncaughtExceptionHandler previousHandler;

    @BeforeEach
    public void setup() throws Exception {
        // Installed before launch, so errors during start-up are caught too.
        previousHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> fxErrors.add(error));
        // Tests start on Modena and never change the user's remembered theme.
        System.setProperty("fx98.theme", "modena");
        ApplicationTest.launch(App.class);
    }

    @AfterEach
    public void cleanup() throws TimeoutException {
        WaitForAsyncUtils.waitForFxEvents();
        FxToolkit.cleanupStages();
        Thread.setDefaultUncaughtExceptionHandler(previousHandler);
        assertThat(fxErrors).as("exceptions on the FX thread").isEmpty();
    }

    @Test
    public void fx98_theme_draws_push_buttons_like_windows_2000() {
        robot.clickOn("Switch to fx98");
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(Application.getUserAgentStylesheet()).endsWith("fx98.css");
        assertThat(robot.lookup("Switch to Modena").tryQuery()).isPresent();

        select(tree(), sampleItem(ComponentGroup.BUTTONS, "Button"));

        Region normal = (Region) tileContent("Normal");
        assertThat(fillColors(normal)).containsExactly("0x404040ff", "0xffffffff", "0x808080ff", "0xd4d0c8ff", "0xd4d0c8ff");
        assertThat(normal.getHeight()).as("standard push button height").isEqualTo(23);
        if (Font.getFamilies().contains("Tahoma")) {
            assertThat(((Labeled) normal).getFont().getFamily()).isEqualTo("Tahoma");
        }

        assertThat(fillColors((Region) tileContent("Default")).get(0)).as("black frame").isEqualTo("0x000000ff");
        assertThat(fillColors((Region) tileContent("Focused (mouse, no cue)")).get(0))
                .as("only the default button is framed").isEqualTo("0x404040ff");

        Region pressed = (Region) tileContent("Pressed (mouse)");
        assertThat(fillColors(pressed)).containsExactly("0x000000ff", "0x808080ff", "0xd4d0c8ff");
        assertThat(pressed.lookup(".text").getLayoutX() - normal.lookup(".text").getLayoutX())
                .as("text pushed in").isEqualTo(1);
        assertThat(pressed.getHeight()).as("same size when pressed").isEqualTo(normal.getHeight());

        Region focused = (Region) tileContent("Focused (keyboard)");
        assertThat(focusRectColor(focused)).isEqualTo("0x000000ff");
        // The focus rectangle's top edge (row 4) alternates black and face pixels.
        WritableImage image = snapshot(focused);
        List<String> row = new ArrayList<>();
        for (int x = 6; x < 12; x++) {
            row.add(image.getPixelReader().getColor(x, 4).toString());
        }
        assertThat(row).containsExactly("0x000000ff", "0xd4d0c8ff", "0x000000ff", "0xd4d0c8ff", "0x000000ff", "0xd4d0c8ff");
        assertThat(focusRectColor((Region) tileContent("Focused (mouse, no cue)"))).isEqualTo("0x00000000");

        Region disabled = (Region) tileContent("Disabled");
        assertThat(disabled.lookup(".text").getEffect()).isInstanceOf(DropShadow.class);

        robot.clickOn("Switch to Modena");
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(fillColors((Region) tileContent("Normal")).get(0)).isNotEqualTo("0x404040ff");
        assertThat(Application.getUserAgentStylesheet()).isNotEqualTo(Fx98Theme.stylesheet());
    }

    @Test
    public void fx98_theme_sizes_check_boxes_radios_and_scroll_bars_like_windows() {
        robot.clickOn("Switch to fx98");

        select(tree(), sampleItem(ComponentGroup.BUTTONS, "CheckBox"));
        Region check = (Region) tileContent("Checked");
        Region box = (Region) check.lookup(".box");
        assertThat(box.getWidth()).isEqualTo(13);
        assertThat(box.getHeight()).isEqualTo(13);
        assertThat(box.getLayoutX()).as("box at the left edge").isEqualTo(0);
        assertThat(check.lookup(".text").getBoundsInParent().getMinX()).as("label 5px after the box").isEqualTo(18);
        Region mark = (Region) check.lookup(".mark");
        assertThat(mark.getBackground().getFills().get(0).getFill().toString()).isEqualTo("0x000000ff");

        select(tree(), sampleItem(ComponentGroup.BUTTONS, "RadioButton"));
        Region radio = (Region) tileContent("Selected").lookup(".radio");
        assertThat(radio.getWidth()).isEqualTo(12);
        assertThat(radio.getHeight()).isEqualTo(12);

        select(tree(), sampleItem(ComponentGroup.BUTTONS, "ToggleButton"));
        Region toggled = (Region) tileContent("Selected");
        assertThat(fillColors(toggled).get(0)).as("sunken: the lit outer edge is drawn first (bottom-right)").isEqualTo("0xffffffff");

        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "ScrollBar"));
        Region bar = (Region) tileContent("Normal");
        assertThat(bar.getHeight()).isEqualTo(16);
        Region thumb = (Region) bar.lookup(".thumb");
        Region track = (Region) bar.lookup(".track");
        // Sample the track away from the thumb: a 1px checkerboard of white and face.
        WritableImage image = snapshot(bar);
        double x = thumb.getBoundsInParent().getMaxX() + 4;
        String a = image.getPixelReader().getColor((int) x, 6).toString();
        String b = image.getPixelReader().getColor((int) x + 1, 6).toString();
        String c = image.getPixelReader().getColor((int) x + 1, 7).toString();
        assertThat(List.of(a, b)).containsExactlyInAnyOrder("0xffffffff", "0xd4d0c8ff");
        assertThat(c).isEqualTo(a);
        assertThat(track.getWidth()).isGreaterThan(0);

        // On a 2x (Retina) screen each dither square is a clean 2x2 block.
        WritableImage image2x = snapshot(bar, 2);
        int x2 = (int) x * 2;
        String p00 = image2x.getPixelReader().getColor(x2, 12).toString();
        assertThat(image2x.getPixelReader().getColor(x2 + 1, 12).toString()).isEqualTo(p00);
        assertThat(image2x.getPixelReader().getColor(x2, 13).toString()).isEqualTo(p00);
        assertThat(image2x.getPixelReader().getColor(x2 + 2, 12).toString()).isNotEqualTo(p00);
        assertThat(List.of(p00)).containsAnyOf("0xffffffff", "0xd4d0c8ff");

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_sizes_fields_choosers_sliders_and_progress_bars_like_windows() {
        robot.clickOn("Switch to fx98");

        select(tree(), sampleItem(ComponentGroup.TEXT_INPUT, "TextField"));
        Region field = (Region) tileContent("With text");
        assertThat(field.getHeight()).as("edit control height").isEqualTo(21);
        assertThat(countPixels(snapshot(tileContent("Selected text")), "0x0a246aff"))
                .as("selection hidden without focus").isZero();
        assertThat(countPixels(snapshot(tileContent("Selected text, focused")), "0x0a246aff"))
                .as("selection shown with focus").isGreaterThan(20);

        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "ComboBox"));
        Region combo = (Region) tileContent("Normal");
        assertThat(combo.getHeight()).isEqualTo(21);
        assertThat(((Region) combo.lookup(".arrow-button")).getWidth()).isEqualTo(16);
        Region focusedCombo = (Region) tileContent("Focused");
        Region valueCell = (Region) ((Parent) focusedCombo).getChildrenUnmodifiable().stream()
                .filter(child -> child.getStyleClass().contains("list-cell")).findFirst().orElseThrow();
        assertThat(fillColors(valueCell)).containsExactly("0x0a246aff");
        Node valueText = valueCell.lookup(".text");
        assertThat(valueText.localToScene(valueText.getLayoutBounds()).getMinX()
                - focusedCombo.localToScene(focusedCombo.getLayoutBounds()).getMinX())
                .as("value text x (user32 combo.c)").isEqualTo(4);

        select(tree(), sampleItem(ComponentGroup.VALUE_AND_PROGRESS, "Slider"));
        Region thumb = (Region) robot.lookup(".slider .thumb").match(MainWindowIT::isInsidePreview).query();
        assertThat(List.of(thumb.getWidth(), thumb.getHeight())).containsAnyOf(11.0, 21.0);

        select(tree(), sampleItem(ComponentGroup.VALUE_AND_PROGRESS, "ProgressBar"));
        Region bar = (Region) tileContent("50 %");
        assertThat(bar.getHeight()).isEqualTo(16);
        WritableImage image = snapshot(bar);
        // Blocks: 8px of highlight, then a 2px gap of face, starting 2px in.
        List<String> row = new ArrayList<>();
        for (int x = 2; x < 14; x++) {
            row.add(image.getPixelReader().getColor(x, 8).toString());
        }
        assertThat(row).containsExactly(
                "0x0a246aff", "0x0a246aff", "0x0a246aff", "0x0a246aff", "0x0a246aff", "0x0a246aff",
                "0x0a246aff", "0x0a246aff", "0xd4d0c8ff", "0xd4d0c8ff", "0x0a246aff", "0x0a246aff");

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_draws_lists_trees_and_tables_like_windows() {
        robot.clickOn("Switch to fx98");

        select(tree(), sampleItem(ComponentGroup.LISTS_TREES_AND_TABLES, "ListView"));
        Region focusedRow = selectedCell(tileContent("Selection, list focused"), ".list-cell");
        assertThat(fillColors(focusedRow)).as("highlighted with focus").containsExactly("0x0a246aff");
        assertThat(((Labeled) focusedRow).getTextFill().toString()).isEqualTo("0xffffffff");
        assertThat(focusedRow.getHeight()).as("list box row: the text height").isEqualTo(13);
        Region unfocusedRow = selectedCell(tileContent("Selection, list not focused"), ".list-cell");
        assertThat(fillColors(unfocusedRow)).as("still highlighted without focus").containsExactly("0x0a246aff");

        select(tree(), sampleItem(ComponentGroup.LISTS_TREES_AND_TABLES, "TreeView"));
        Region box = (Region) robot.lookup(".tree-disclosure-node > .arrow").match(MainWindowIT::isInsidePreview).query();
        assertThat(List.of(box.getWidth(), box.getHeight())).as("expand box").containsExactly(9.0, 9.0);
        Region treeRow = (Region) box.getParent().getParent();
        assertThat(treeRow.getHeight()).as("tree row").isEqualTo(16);
        Bounds rowBounds = treeRow.localToScene(treeRow.getLayoutBounds());
        assertThat(box.localToScene(box.getLayoutBounds()).getMinX() - rowBounds.getMinX()).as("expand box x").isEqualTo(5);
        assertThat(box.localToScene(box.getLayoutBounds()).getMinY() - rowBounds.getMinY()).as("expand box y").isEqualTo(4);
        // Only the text highlighted (the skin's text box); dotted lines.
        TreeCell<?> selectedRow = treeRows((TreeView<?>) tileContent("Selection, tree focused")).stream()
                .filter(TreeCell::isSelected).findFirst().orElseThrow();
        assertThat(selectedRow.getSkin().getClass().getSimpleName()).isEqualTo("Fx98TreeCellSkin");
        assertThat(selectedRow.getBackground() == null || selectedRow.getBackground().getFills().stream()
                .allMatch(f -> f.getFill().equals(javafx.scene.paint.Color.TRANSPARENT))).as("row not highlighted").isTrue();
        assertThat(fillColors((Region) selectedRow.lookup(".text-box"))).as("text highlighted").containsExactly("0x0a246aff");
        assertThat(((javafx.scene.shape.Path) selectedRow.lookup(".tree-lines")).getElements()).as("dotted lines").isNotEmpty();

        select(tree(), sampleItem(ComponentGroup.LISTS_TREES_AND_TABLES, "TableView"));
        Region header = (Region) firstColumnHeader(tileContent("Selection, table focused"));
        assertThat(header.getHeight()).as("header height").isEqualTo(17);
        Region tableRow = selectedCell(tileContent("Selection, table focused"), ".table-row-cell");
        assertThat(fillColors(tableRow)).containsExactly("0x0a246aff");
        assertThat(tableRow.getHeight()).as("report view row: text + 1").isEqualTo(14);

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_sizes_menus_and_tabs_like_windows() {
        robot.clickOn("Switch to fx98");

        select(tree(), sampleItem(ComponentGroup.MENUS, "MenuItem"));
        Region menuContent = (Region) tileContent("Normal").lookup(".context-menu");
        assertThat(menuContent.getHeight()).as("inline menu is not collapsed").isGreaterThan(40);
        Region item = (Region) tileContent("Normal").lookup(".menu-item");
        assertThat(item.getHeight()).as("menu item height").isEqualTo(17);
        Region highlighted = (Region) tileContent("Highlighted (hover)").lookupAll(".menu-item").stream()
                .filter(node -> hasPseudoClass(node, "focused")).findFirst().orElseThrow();
        assertThat(fillColors(highlighted)).containsExactly("0x0a246aff");

        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "TabPane"));
        List<Region> tabs = tileContent("First tab selected").lookupAll(".tab").stream()
                .map(Region.class::cast).toList();
        // Windows Me: tabs 18px, the selected one 2px taller and over the panel's line.
        assertThat(tabs.get(0).getHeight()).as("tab row height").isEqualTo(21);
        assertThat(tabs.get(0).getBackground().getFills().get(0).getInsets().getLeft())
                .as("selected tab reaches 2px over the previous one").isEqualTo(-4);

        // The tabs' edges reach out of their boxes, so they must not be
        // clipped to them (the default skin's clip cut off every left edge),
        // and the selected tab is drawn over its neighbours.
        List<Region> middle = tileContent("Middle tab selected").lookupAll(".tab").stream()
                .map(Region.class::cast).toList();
        assertThat(middle).allSatisfy(tab -> assertThat(tab.getClip()).isNull());
        assertThat(middle.get(1).getViewOrder()).isLessThan(middle.get(0).getViewOrder());
        assertThat(middle.get(1).getViewOrder()).isLessThan(middle.get(2).getViewOrder());
        assertThat(middle.get(1).getBackground().getFills().get(0).getInsets().getRight())
                .as("selected tab reaches over the next one").isEqualTo(0);
        assertThat(middle.get(0).getBackground().getFills().get(4).getInsets().getLeft())
                .as("unselected tab's left edge, 2px left of its box").isEqualTo(-2);

        // Bottom tabs: the panel's bottom edge (grey, then #404040) runs under
        // the unselected tabs; the selected tab covers it and joins the panel.
        TabPane bottom = (TabPane) tileContent("Tabs at the bottom");
        Region area = (Region) bottom.lookup(".tab-header-area");
        int edgeY = (int) area.getBoundsInParent().getMinY();
        WritableImage image = snapshot(bottom);
        Bounds paneBounds = bottom.localToScene(bottom.getLayoutBounds());
        List<Node> bottomTabs = List.copyOf(bottom.lookupAll(".tab"));
        Node selectedTab = bottomTabs.stream().filter(tab -> hasPseudoClass(tab, "selected")).findFirst().orElseThrow();
        Node otherTab = bottomTabs.stream().filter(tab -> !hasPseudoClass(tab, "selected")).findFirst().orElseThrow();
        int selectedX = (int) (selectedTab.localToScene(selectedTab.getLayoutBounds()).getCenterX() - paneBounds.getMinX());
        int otherX = (int) (otherTab.localToScene(otherTab.getLayoutBounds()).getCenterX() - paneBounds.getMinX());
        assertThat(List.of(pixel(image, otherX, edgeY), pixel(image, otherX, edgeY + 1)))
                .as("panel edge under an unselected tab").containsExactly("0x808080ff", "0x404040ff");
        assertThat(List.of(pixel(image, selectedX, edgeY), pixel(image, selectedX, edgeY + 1)))
                .as("selected tab joins the panel").containsExactly("0xd4d0c8ff", "0xd4d0c8ff");

        robot.clickOn("Switch to Modena");
    }

    private static Region selectedCell(Node control, String selector) {
        return (Region) control.lookupAll(selector).stream()
                .filter(cell -> hasPseudoClass(cell, "selected") && hasPseudoClass(cell, "filled"))
                .findFirst().orElseThrow(() -> new AssertionError("No selected " + selector));
    }

    @Test
    public void fx98_theme_draws_mnemonic_underlines_like_windows() {
        robot.clickOn("Switch to fx98");

        select(tree(), sampleItem(ComponentGroup.BUTTONS, "Button"));
        Node tile = tileContent("Mnemonic");
        Region button = (Region) (tile instanceof Button ? tile : ((Parent) tile).lookup(".button"));
        Node underline = tile.lookup(".mnemonic-underline");
        Bounds buttonBounds = button.localToScene(button.getLayoutBounds());
        Bounds lineBounds = underline.localToScene(underline.getBoundsInLocal());
        assertThat(button.getHeight()).isEqualTo(23);
        assertThat(lineBounds.getMinY() - buttonBounds.getMinY()).as("underline row").isEqualTo(16);
        assertThat(lineBounds.getHeight()).as("1px thick").isEqualTo(1);
        assertThat(((javafx.scene.shape.Shape) underline).getStroke().toString()).isEqualTo("0x000000ff");

        // Every control with text can show one: it is a child of the labeled
        // that draws the text, shown with the theme's colours.
        Object[][] controls = {
            {ComponentGroup.BUTTONS, "CheckBox", "0x000000ff"},
            {ComponentGroup.BUTTONS, "RadioButton", "0x000000ff"},
            {ComponentGroup.BUTTONS, "ToggleButton", "0x000000ff"},
            {ComponentGroup.BUTTONS, "Hyperlink", "0x0000ffff"},
            {ComponentGroup.BUTTONS, "MenuButton", "0x000000ff"},
            {ComponentGroup.BUTTONS, "SplitMenuButton", "0x000000ff"},
            {ComponentGroup.CONTAINERS_AND_SCROLLING, "TitledPane", "0x000000ff"},
        };
        for (Object[] page : controls) {
            select(tree(), sampleItem((ComponentGroup) page[0], (String) page[1]));
            Node line = tileContent("Mnemonic").lookup(".mnemonic-underline");
            assertThat(line).as(page[1] + " underline").isNotNull();
            assertThat(((javafx.scene.shape.Shape) line).getStroke().toString()).as(page[1] + " underline colour").isEqualTo(page[2]);
            assertThat(line.localToScene(line.getBoundsInLocal()).getHeight()).as(page[1] + " 1px thick").isEqualTo(1);
            Node disabled = tileContent("Disabled, mnemonic").lookup(".mnemonic-underline");
            assertThat(((javafx.scene.shape.Shape) disabled).getStroke().toString()).as(page[1] + " disabled colour").isEqualTo("0x808080ff");
        }

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_drops_choice_box_lists_under_the_field() {
        robot.clickOn("Switch to fx98");

        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "ChoiceBox"));
        Node tile = tileContent("View");
        ChoiceBox<?> choiceBox = (ChoiceBox<?>) (tile instanceof ChoiceBox ? tile : tile.lookup(".choice-box"));
        robot.interact(choiceBox::show);
        WaitForAsyncUtils.waitForFxEvents();
        try {
            ContextMenu menu = javafx.stage.Window.getWindows().stream()
                    .filter(window -> window instanceof ContextMenu m && m.getOwnerNode() == choiceBox)
                    .map(ContextMenu.class::cast)
                    .findFirst().orElseThrow();
            Node list = menu.getSkin().getNode();
            // The default skin sizes the field from the list: the widened list
            // must not widen the field (which would widen the list...).
            double fieldWidth = choiceBox.getWidth();
            for (int i = 0; i < 3; i++) {
                WaitForAsyncUtils.waitForFxEvents();
            }
            assertThat(choiceBox.getWidth()).as("field keeps its width while open").isEqualTo(fieldWidth);
            Bounds field = choiceBox.localToScreen(choiceBox.getLayoutBounds());
            Bounds dropDown = list.localToScreen(list.getLayoutBounds());
            assertThat(dropDown.getMinX()).as("left edges level").isEqualTo(field.getMinX());
            assertThat(dropDown.getMinY()).as("directly under the field").isEqualTo(field.getMaxY());
            assertThat(dropDown.getWidth()).as("at least as wide as the field").isGreaterThanOrEqualTo(field.getWidth());
        } finally {
            robot.interact(choiceBox::hide);
        }

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_pushes_drop_down_arrows_only_while_pressed() {
        robot.clickOn("Switch to fx98");

        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "ChoiceBox"));
        Node tile = tileContent("View");
        ChoiceBox<?> choiceBox = (ChoiceBox<?>) (tile instanceof ChoiceBox ? tile : tile.lookup(".choice-box"));
        Region arrowButton = (Region) choiceBox.lookup(".open-button");
        double upTop = arrowButton.getPadding().getTop();
        try {
            robot.moveTo(choiceBox).press(MouseButton.PRIMARY);
            WaitForAsyncUtils.waitForFxEvents();
            assertThat(arrowButton.getPadding().getTop()).as("pushed while held").isEqualTo(upTop + 1);

            robot.release(MouseButton.PRIMARY);
            WaitForAsyncUtils.waitForFxEvents();
            assertThat(choiceBox.isShowing()).as("list open after the click").isTrue();
            assertThat(arrowButton.getPadding().getTop()).as("up again while the list is open").isEqualTo(upTop);
        } finally {
            robot.interact(choiceBox::hide);
        }

        // Combo boxes: the same, armed by the press.
        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "ComboBox"));
        ComboBox<?> combo = (ComboBox<?>) tileContent("Non-editable and editable").lookup(".combo-box");
        Region comboArrow = (Region) combo.lookup(".arrow-button");
        double comboUpTop = comboArrow.getPadding().getTop();
        scrollIntoView(combo);
        try {
            robot.moveTo(combo).press(MouseButton.PRIMARY);
            WaitForAsyncUtils.waitForFxEvents();
            assertThat(comboArrow.getPadding().getTop()).as("combo pushed while held").isEqualTo(comboUpTop + 1);

            robot.release(MouseButton.PRIMARY);
            WaitForAsyncUtils.waitForFxEvents();
            assertThat(combo.isShowing()).as("combo list open after the click").isTrue();
            assertThat(comboArrow.getPadding().getTop()).as("combo up again while open").isEqualTo(comboUpTop);
        } finally {
            robot.interact(combo::hide);
        }

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_draws_tool_bar_split_buttons_like_internet_explorer() {
        robot.clickOn("Switch to fx98");

        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "ToolBar"));
        // Menu open: the action part stays raised, the 13px arrow part is pushed in.
        SplitMenuButton open = (SplitMenuButton) tileContent("Split button menu open").lookup(".split-menu-button");
        Region action = (Region) open.lookup(".label");
        Region arrow = (Region) open.lookup(".arrow-button");
        assertThat(arrow.getWidth()).as("arrow part width").isEqualTo(13);
        assertThat(fillColors(action)).as("action part raised").startsWith("0x808080ff", "0xffffffff");
        assertThat(fillColors(arrow)).as("arrow part pushed in").startsWith("0xffffffff", "0x808080ff");

        // Pressing the action part pushes in the whole button, arrow part too.
        SplitMenuButton pressed = (SplitMenuButton) tileContent("Split button pressed (action part)")
                .lookup(".split-menu-button");
        assertThat(fillColors((Region) pressed.lookup(".label"))).as("pressed action part").startsWith("0xffffffff", "0x808080ff");
        assertThat(fillColors((Region) pressed.lookup(".arrow-button"))).as("its arrow part").startsWith("0xffffffff", "0x808080ff");

        // Its menu drops under the button, level with its left edge. (The tile
        // near the top of the page: JavaFX keeps menus on screen, so one opened
        // near the bottom of the small headless screen is moved up.)
        SplitMenuButton back = (SplitMenuButton) tileContent("Split button (Internet Explorer)")
                .lookup(".split-menu-button");
        robot.interact(back::show);
        WaitForAsyncUtils.waitForFxEvents();
        try {
            ContextMenu menu = javafx.stage.Window.getWindows().stream()
                    .filter(window -> window instanceof ContextMenu m && m.getOwnerNode() == back)
                    .map(ContextMenu.class::cast)
                    .findFirst().orElseThrow();
            Node list = menu.getSkin().getNode();
            Bounds button = back.localToScreen(back.getLayoutBounds());
            Bounds dropDown = list.localToScreen(list.getLayoutBounds());
            assertThat(dropDown.getMinX()).as("left edges level").isEqualTo(button.getMinX());
            assertThat(dropDown.getMinY()).as("directly under the button").isEqualTo(button.getMaxY());
        } finally {
            robot.interact(back::hide);
        }

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_presses_buttons_without_focus_inside_out() {
        robot.clickOn("Switch to fx98");

        select(tree(), sampleItem(ComponentGroup.BUTTONS, "Button"));
        // Focused (as a click leaves it): the black frame and a flat grey line.
        assertThat(fillColors((Region) tileContent("Pressed (mouse)")))
                .startsWith("0x000000ff", "0x808080ff", "0xd4d0c8ff");
        // Without the focus: the button's edge turned inside out.
        assertThat(fillColors((Region) tileContent("Pressed, no focus (Calculator)")))
                .startsWith("0xffffffff", "0x404040ff", "0xd4d0c8ff", "0x808080ff", "0xd4d0c8ff");

        // The live keys: held down, they stay unfocused and draw inside out.
        Button seven = (Button) tileContent("Calculator keys (they never take the focus)").lookupAll(".button").stream()
                .filter(node -> "7".equals(((Button) node).getText())).findFirst().orElseThrow();
        scrollIntoView(seven);
        robot.moveTo(seven).press(MouseButton.PRIMARY);
        WaitForAsyncUtils.waitForFxEvents();
        try {
            assertThat(seven.isFocused()).as("key focused").isFalse();
            assertThat(fillColors(seven)).startsWith("0xffffffff", "0x404040ff");
        } finally {
            robot.release(MouseButton.PRIMARY);
        }
        WaitForAsyncUtils.waitForFxEvents();
        TextField display = (TextField) tileContent("Calculator keys (they never take the focus)").lookup(".text-field");
        assertThat(display.getText()).isEqualTo("7.");

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_draws_toggles_arrow_buttons_and_slider_thumbs_like_windows() {
        robot.clickOn("Switch to fx98");

        // Push-like check boxes never get the black frame: held down they are
        // inside out; held down while on, they keep the sunken dithered look.
        select(tree(), sampleItem(ComponentGroup.BUTTONS, "ToggleButton"));
        assertThat(fillColors((Region) tileContent("Pressed"))).as("pressed toggle")
                .startsWith("0xffffffff", "0x404040ff", "0xd4d0c8ff", "0x808080ff", "0xd4d0c8ff");
        assertThat(fillColors((Region) tileContent("Pressed selected"))).as("pressed selected toggle")
                .startsWith("0xffffffff", "0x404040ff", "0xd4d0c8ff", "0x808080ff");
        assertThat(fillColors((Region) tileContent("Pressed selected"))).hasSizeGreaterThan(5);   // the dither

        // Drop-down arrows are scroll arrows: EDGE_RAISED, the white line inside.
        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "ComboBox"));
        Region arrow = (Region) tileContent("Normal").lookup(".arrow-button");
        assertThat(fillColors(arrow)).startsWith("0x404040ff", "0xd4d0c8ff", "0x808080ff", "0xffffffff");

        // Slider thumbs point at the ticks, with the push button's soft edge
        // (the white line outside), as in Windows Me's Mouse Properties.
        // W white, D dark shadow, g shadow, . face (and the inner light
        // line, the face's colour on Me); blanks are the tile behind.
        select(tree(), sampleItem(ComponentGroup.VALUE_AND_PROGRESS, "Slider"));
        List<String> normal = new ArrayList<>(List.of("WWWWWWWWWWD"));
        for (int i = 0; i < 15; i++) normal.add("W........gD");
        normal.addAll(List.of(" W......gD ", "  W....gD  ", "   W..gD   ", "    WgD    ", "     D     "));
        assertThat(thumbPixels(tileContent("Ticks"), normal)).as("thumb").isEqualTo(normal);
        // Disabled (and dragged), the face inside the light line is dithered.
        List<String> disabled = new ArrayList<>(List.of("WWWWWWWWWWD", "W........gD"));
        for (int i = 0; i < 7; i++) disabled.addAll(List.of("W.W.W.W.WgD", "W..W.W.W.gD"));
        disabled.addAll(List.of(" W..W.W.gD ", "  W..W.gD  ", "   W..gD   ", "    WgD    ", "     D     "));
        assertThat(thumbPixels(tileContent("Ticks, disabled"), disabled)).as("disabled thumb").isEqualTo(disabled);

        // The channel runs the thumb's whole way, 8px in from both ends
        // (comctl32), and the point is over a tick, on whole pixels.
        for (String tile : List.of("Ticks, thumb at minimum", "Ticks, thumb at maximum")) {
            Region slider = (Region) tileContent(tile);
            Region track = (Region) slider.lookup(".track");
            Region thumb = (Region) slider.lookup(".thumb");
            Bounds trackBounds = track.getBoundsInParent();
            Bounds thumbBounds = thumb.getBoundsInParent();
            assertThat(List.of(trackBounds.getMinX(), slider.getWidth() - trackBounds.getMaxX())).as(tile + " channel ends")
                    .containsExactly(8.0, 8.0);
            double thumbX = tile.endsWith("minimum") ? trackBounds.getMinX() : trackBounds.getMaxX() - thumbBounds.getWidth();
            assertThat(thumbBounds.getMinX()).as(tile + " thumb").isEqualTo(thumbX);
            WritableImage image = snapshot(slider);
            // Ticks 2px long, 1px below the point (Windows Me), all alike.
            int tip = (int) thumbBounds.getMinX() + 5;
            int tipRow = (int) thumbBounds.getMaxY() - 1;
            assertThat(List.of(pixel(image, tip, tipRow + 1), pixel(image, tip, tipRow + 2),
                    pixel(image, tip, tipRow + 3), pixel(image, tip, tipRow + 4)))
                    .as(tile + " tick under the point").containsExactly("0xffffffff", "0x404040ff", "0x404040ff", "0xffffffff");
            assertThat(List.of(pixel(image, tip - 1, tipRow + 2), pixel(image, tip + 1, tipRow + 2)))
                    .as(tile + " beside the tick").containsExactly("0xffffffff", "0xffffffff");
            long tickColumns = java.util.stream.IntStream.range(0, (int) slider.getWidth())
                    .filter(x -> pixel(image, x, tipRow + 2).equals("0x404040ff")).count();
            long tickBottoms = java.util.stream.IntStream.range(0, (int) slider.getWidth())
                    .filter(x -> pixel(image, x, tipRow + 3).equals("0x404040ff")).count();
            assertThat(tickBottoms).as(tile + " ticks all alike").isEqualTo(tickColumns).isGreaterThan(10);
        }

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_lays_out_menus_like_windows() {
        robot.clickOn("Switch to fx98");

        // The menu bar is 19px: a 1px top row and 18px items.
        select(tree(), sampleItem(ComponentGroup.MENUS, "MenuBar"));
        Region bar = (Region) tileContent("Normal");
        Region item = (Region) bar.lookup(".menu-button");
        assertThat(bar.getHeight()).as("menu bar").isEqualTo(19);
        assertThat(item.getHeight()).as("menu bar item").isEqualTo(18);

        // Popup items (Windows Me): text 21px in, the check mark at x 3..9 of
        // the item, a 22px right margin holding the submenu arrow 6px from the edge.
        select(tree(), sampleItem(ComponentGroup.MENUS, "Menu"));
        Region row = (Region) tileContent("Submenu, highlighted").lookup(".menu");
        Node label = row.lookup(".label");
        Node arrow = row.lookup(".arrow");
        Bounds rowBounds = row.localToScene(row.getLayoutBounds());
        assertThat(label.localToScene(label.getLayoutBounds()).getMinX() - rowBounds.getMinX()).as("text x").isEqualTo(21);
        assertThat(rowBounds.getMaxX() - arrow.localToScene(arrow.getLayoutBounds()).getMaxX()).as("arrow from the edge").isEqualTo(6);

        select(tree(), sampleItem(ComponentGroup.MENUS, "CheckMenuItem"));
        Region checkRow = (Region) tileContent("Highlighted, checked").lookup(".check-menu-item");
        Node check = checkRow.lookup(".check");
        assertThat(check.localToScene(check.getLayoutBounds()).getMinX()
                - checkRow.localToScene(checkRow.getLayoutBounds()).getMinX()).as("check x").isEqualTo(3);

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_draws_tool_bar_details_like_windows() {
        robot.clickOn("Switch to fx98");
        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "ToolBar"));

        // Explorer's etched divider along the top, no other edges.
        assertThat(fillColors((Region) tileContent("Normal")))
                .containsExactly("0x808080ff", "0xffffffff", "0xd4d0c8ff");

        // Toggled on: a 1px face ring between the edge and the dither.
        Region toggled = (Region) tileContent("Normal").lookup(".toggle-button");
        assertThat(fillColors(toggled).subList(0, 4)).containsExactly(
                "0xffffffff", "0x808080ff", "0xd4d0c8ff", "0xd4d0c8ff");
        assertThat(toggled.getBackground().getFills().get(4).getFill()).isInstanceOf(ImagePattern.class);
        assertThat(toggled.getBackground().getFills().get(4).getInsets().getTop()).as("dither inset").isEqualTo(2);

        // The chevron: 10px wide, as tall as the icon buttons, inside the bar.
        Node tile = tileContent("Overflow button pressed");
        Region chevron = (Region) tile.lookup(".tool-bar-overflow-button");
        assertThat(List.of(chevron.getWidth(), chevron.getHeight())).containsExactly(10.0, 22.0);
        Bounds bar = tile.localToScene(tile.getLayoutBounds());
        assertThat(chevron.localToScene(chevron.getLayoutBounds()).getMaxY()).isLessThan(bar.getMaxY());
        assertThat(fillColors(chevron)).as("pushed in").containsExactly("0xffffffff", "0x808080ff", "0xd4d0c8ff");

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void switching_the_theme_gives_open_controls_the_themes_skins() {
        // Opened under Modena: JavaFX's own skins.
        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "TabPane"));
        robot.clickOn("Switch to fx98");

        TabPane pane = (TabPane) tileContent("First tab selected");
        assertThat(pane.getSkin().getClass().getSimpleName()).isEqualTo("Fx98TabPaneSkin");
        assertThat(pane.lookupAll(".tab")).allSatisfy(tab -> assertThat(tab.getClip()).isNull());

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void the_selected_tab_stays_on_top_after_clicks() {
        robot.clickOn("Switch to fx98");
        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "TabPane"));
        TabPane pane = (TabPane) tileContent("System Properties");
        scrollIntoView(pane);

        // Clicks as a person makes them, with layout passes between the press
        // and the release (the pane lets tabs be dragged to reorder them, so
        // a press starts a drag).
        for (int index : new int[] {0, 1, 2, 1}) {
            Node label = List.copyOf(pane.lookupAll(".tab-label")).get(index);
            robot.moveTo(label).press(MouseButton.PRIMARY);
            WaitForAsyncUtils.waitForFxEvents();
            robot.release(MouseButton.PRIMARY);
            WaitForAsyncUtils.waitForFxEvents();

            List<Node> tabs = List.copyOf(pane.lookupAll(".tab"));
            Node selected = tabs.get(index);
            assertThat(hasPseudoClass(selected, "selected")).isTrue();
            assertThat(tabs).filteredOn(tab -> tab != selected).allSatisfy(tab -> assertThat(selected.getViewOrder())
                    .as("the selected tab is drawn over the others").isLessThan(tab.getViewOrder()));
        }

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_draws_window_captions_like_windows() {
        robot.clickOn("Switch to fx98");
        select(tree(), sampleItem(ComponentGroup.WINDOWS, "WindowFrame"));
        // A dialog frame (3px) whose maximize button is greyed; 260px wide.
        WindowFrame frame = (WindowFrame) tileContent("Maximize not allowed");
        scrollIntoView(frame);
        WritableImage image = snapshot(frame);

        assertThat(pixel(image, 0, 0)).as("the frame's outer lit line").isEqualTo("0xd4d0c8ff");
        assertThat(pixel(image, 1, 1)).as("the frame's inner lit line").isEqualTo("0xffffffff");
        assertThat(pixel(image, 3, 4)).as("the active caption's start colour").isEqualTo("0x0a246aff");
        // The close button: 16x14, 2px from the caption's top and right.
        assertThat(pixel(image, 239, 5)).as("close button highlight").isEqualTo("0xffffffff");
        assertThat(pixel(image, 254, 18)).as("close button outer shadow").isEqualTo("0x404040ff");
        assertThat(pixel(image, 243, 8)).as("close glyph").isEqualTo("0x000000ff");
        // Minimize and maximize touch; maximize stands 2px from close.
        assertThat(pixel(image, 220, 18)).as("maximize button's bottom right").isEqualTo("0x404040ff");
        assertThat(pixel(image, 237, 10)).as("caption between maximize and close").isNotEqualTo("0xd4d0c8ff");
        // The greyed maximize glyph, with its white copy 1px right and down.
        assertThat(pixel(image, 224, 7)).as("greyed glyph").isEqualTo("0x808080ff");
        assertThat(pixel(image, 233, 9)).as("greyed glyph's white copy").isEqualTo("0xffffffff");
        // The 1px face line under the 18px caption.
        assertThat(pixel(image, 100, 21)).isEqualTo("0xd4d0c8ff");

        robot.clickOn("Switch to Modena");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void tree_lines_follow_a_restyled_expand_box() {
        robot.clickOn("Switch to fx98");
        WaitForAsyncUtils.waitForFxEvents();
        // No root shown: the first row, a leaf, is laid out before any row
        // with a box has measured the box's centre.
        TreeView<String>[] holder = new TreeView[1];
        Stage[] window = new Stage[1];
        robot.interact(() -> {
            TreeItem<String> root = new TreeItem<>("Root");
            root.setExpanded(true);
            TreeItem<String> folder = new TreeItem<>("Folder");
            folder.setExpanded(true);
            for (int i = 0; i < 3; i++) folder.getChildren().add(new TreeItem<>("Leaf " + i));
            root.getChildren().addAll(new TreeItem<>("Top leaf"), folder, new TreeItem<>("Last"));
            holder[0] = new TreeView<>(root);
            holder[0].setShowRoot(false);
            window[0] = new Stage();
            window[0].setScene(new javafx.scene.Scene(holder[0], 200, 200));
            window[0].show();
        });
        WaitForAsyncUtils.waitForFxEvents();
        TreeView<String> tree = holder[0];

        // Every row's top-level vertical line runs through the folder's box.
        Runnable assertLinesThroughTheBox = () -> robot.interact(() -> {
            TreeCell<?> folderRow = treeRows(tree).stream().filter(r -> "Folder".equals(r.getItem())).findFirst().orElseThrow();
            Region box = (Region) folderRow.lookup(".tree-disclosure-node");
            Region arrow = (Region) box.getChildrenUnmodifiable().getFirst();
            double centre = box.getLayoutX() + arrow.getLayoutX() + Math.floor(arrow.getWidth() / 2);
            for (TreeCell<?> row : treeRows(tree)) {
                java.util.Map<Double, Integer> dotsAt = new java.util.HashMap<>();
                for (javafx.scene.shape.PathElement e : ((javafx.scene.shape.Path) row.lookup(".tree-lines")).getElements()) {
                    if (e instanceof javafx.scene.shape.MoveTo dot) dotsAt.merge(Math.floor(dot.getX()), 1, Integer::sum);
                }
                double firstLine = dotsAt.entrySet().stream().filter(x -> x.getValue() > 1)
                        .mapToDouble(java.util.Map.Entry::getKey).min().orElseThrow();
                assertThat(firstLine).as(row.getItem() + "'s line").isEqualTo(centre);
            }
        });
        assertLinesThroughTheBox.run();

        // A wider box: its centre moves 2px right.
        robot.interact(() -> tree.getScene().getStylesheets().add(
                "data:text/css,.tree-cell%20%3E%20.tree-disclosure-node%20%7B%20-fx-padding%3A%204px%206px%200%205px%3B%20%7D"));
        WaitForAsyncUtils.waitForFxEvents();
        assertLinesThroughTheBox.run();

        robot.interact(window[0]::close);
        robot.clickOn("Switch to Modena");
    }

    @Test
    @SuppressWarnings("unchecked")
    public void tree_lines_stay_on_one_checkerboard_with_rows_of_different_heights() {
        robot.clickOn("Switch to fx98");
        WaitForAsyncUtils.waitForFxEvents();
        // Rows of 16, 19, 21 and 24px (taller graphics), a tree of folders
        // and their items.
        TreeView<String>[] holder = new TreeView[1];
        javafx.scene.shape.Rectangle[] growing = new javafx.scene.shape.Rectangle[1];
        Stage[] window = new Stage[1];
        robot.interact(() -> {
            TreeItem<String> root = new TreeItem<>("Root");
            root.setExpanded(true);
            for (int i = 0; i < 12; i++) {
                TreeItem<String> folder = new TreeItem<>("Folder " + i);
                if (i % 3 == 1) folder.setGraphic(new javafx.scene.shape.Rectangle(8, 21));
                if (i % 5 == 2) folder.setGraphic(new javafx.scene.shape.Rectangle(8, 24));
                if (i == 4) folder.setGraphic(growing[0] = new javafx.scene.shape.Rectangle(8, 12));
                folder.setExpanded(i % 2 == 0);
                for (int j = 0; j < 3; j++) {
                    TreeItem<String> leaf = new TreeItem<>("Item " + i + "." + j);
                    if (j == 1 && i % 4 == 0) leaf.setGraphic(new javafx.scene.shape.Rectangle(8, 19));
                    folder.getChildren().add(leaf);
                }
                root.getChildren().add(folder);
            }
            holder[0] = new TreeView<>(root);
            window[0] = new Stage();
            window[0].setScene(new javafx.scene.Scene(holder[0], 260, 300));
            window[0].show();
        });
        WaitForAsyncUtils.waitForFxEvents();
        TreeView<String> tree = holder[0];

        // comctl32 draws the lines with a checkerboard brush: every dot's
        // x + y in the tree has the same parity, so the rows' dots meet up.
        java.util.function.Supplier<Integer> paritiesFound = () -> {
            java.util.Set<Long> found = new java.util.HashSet<>();
            robot.interact(() -> {
                for (TreeCell<?> row : treeRows(tree)) {
                    for (javafx.scene.shape.PathElement e : ((javafx.scene.shape.Path) row.lookup(".tree-lines")).getElements()) {
                        if (e instanceof javafx.scene.shape.MoveTo dot) {
                            found.add((long) (Math.floor(dot.getX() + row.getLayoutX()) + Math.floor(dot.getY() + row.getLayoutY())) & 1);
                        }
                    }
                }
            });
            return found.size();
        };
        assertThat(treeRows(tree).stream().map(r -> Math.round(r.getHeight())).distinct().count())
                .as("row heights").isEqualTo(4);
        assertThat(paritiesFound.get()).as("one checkerboard").isEqualTo(1);

        // Scrolling moves the dots with their rows.
        java.util.Map<Object, String> dotsBefore = new java.util.HashMap<>();
        robot.interact(() -> treeRows(tree).forEach(r -> dotsBefore.put(r.getTreeItem(),
                ((javafx.scene.shape.Path) r.lookup(".tree-lines")).getElements().toString())));
        robot.interact(() -> ((javafx.scene.control.skin.VirtualFlow<?>) tree.lookup(".virtual-flow")).scrollPixels(3));
        WaitForAsyncUtils.waitForFxEvents();
        robot.interact(() -> treeRows(tree).stream().filter(r -> dotsBefore.containsKey(r.getTreeItem())).forEach(r ->
                assertThat(((javafx.scene.shape.Path) r.lookup(".tree-lines")).getElements().toString())
                        .as(r.getItem() + " dots after scrolling").isEqualTo(dotsBefore.get(r.getTreeItem()))));
        assertThat(paritiesFound.get()).as("one checkerboard after scrolling").isEqualTo(1);

        // A row growing to an odd height moves the rows below onto the other parity.
        robot.interact(() -> growing[0].setHeight(23));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(paritiesFound.get()).as("one checkerboard after a row grew").isEqualTo(1);

        robot.interact(window[0]::close);
        robot.clickOn("Switch to Modena");
    }

    @Test
    public void tree_rows_keep_their_indent_when_the_tree_loses_the_focus() {
        robot.clickOn("Switch to fx98");
        select(tree(), sampleItem(ComponentGroup.WINDOWS, "WindowFrame"));
        Node open = robot.lookup("_Explorer window").query();
        scrollIntoView(open);
        robot.clickOn(open);
        WaitForAsyncUtils.waitForFxEvents();
        Stage stage = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && "My Documents".equals(s.getTitle()))
                .map(Stage.class::cast).findFirst().orElseThrow();
        TreeView<?> folders = (TreeView<?>) stage.getScene().getRoot().lookup(".tree-view");
        // Some window managers (Xfce) place and focus a new window a moment
        // after it shows; a click before that can miss.
        try {
            WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, stage::isFocused);
        } catch (java.util.concurrent.TimeoutException e) {
            throw new AssertionError("The Explorer window never got the focus", e);
        }
        WaitForAsyncUtils.waitForFxEvents();

        // Collapsing and expanding makes rows in new states; clicking the list
        // then takes the focus from the tree. JavaFX shares the computed
        // styles of a state between rows, and a row styled before its skin
        // existed had left -fx-indent out of them: the leaf rows fell back to
        // a 10px indent.
        for (int i = 0; i < 4; i++) {
            TreeCell<?> docs = treeRows(folders).stream().filter(c -> "My Documents".equals(c.getItem())).findFirst().orElseThrow();
            TreeItem<?> item = docs.getTreeItem();
            boolean expanded = item.isExpanded();
            robot.clickOn(docs.lookup(".tree-disclosure-node"));
            WaitForAsyncUtils.waitForFxEvents();
            assertThat(item.isExpanded()).as("click " + (i + 1) + " toggles My Documents").isNotEqualTo(expanded);
        }
        robot.clickOn(stage.getScene().getRoot().lookup(".list-view"));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(folders.isFocused()).isFalse();

        List<TreeCell<?>> rows = treeRows(folders);
        assertThat(rows).hasSize(7);
        for (TreeCell<?> row : rows) {
            int level = folders.getTreeItemLevel((TreeItem) row.getTreeItem());
            assertThat(row.lookup(".text").getBoundsInParent().getMinX())
                    .as(row.getItem() + " text").isEqualTo(21.0 + 19.0 * level);
        }

        robot.interact(stage::close);
        robot.clickOn("Switch to Modena");
    }

    @Test
    public void a_decorated_window_maximizes_restores_and_closes() {
        robot.clickOn("Switch to fx98");
        select(tree(), sampleItem(ComponentGroup.WINDOWS, "WindowFrame"));
        Node open = robot.lookup("_Explorer window").query();
        scrollIntoView(open);
        robot.clickOn(open);
        WaitForAsyncUtils.waitForFxEvents();

        Stage stage = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && "My Documents".equals(s.getTitle()))
                .map(Stage.class::cast).findFirst().orElseThrow();
        WindowFrame frame = (WindowFrame) stage.getScene().getRoot();
        assertThat(stage.getStyle()).isEqualTo(StageStyle.TRANSPARENT);
        assertThat(frame.getTitle()).isEqualTo("My Documents");

        // The resize cursor goes once the mouse moves inside, though the
        // tree and list there consume their mouse moves.
        Bounds edges = frame.localToScreen(frame.getLayoutBounds());
        double midY = edges.getMinY() + edges.getHeight() / 2;
        for (double[] path : new double[][] { {edges.getMinX() + 1, edges.getMinX() + 30}, {edges.getMaxX() - 2, edges.getMaxX() - 30} }) {
            robot.moveTo(new Point2D(path[0], midY));
            WaitForAsyncUtils.waitForFxEvents();
            assertThat(frame.getCursor()).isIn(javafx.scene.Cursor.W_RESIZE, javafx.scene.Cursor.E_RESIZE);
            robot.moveTo(new Point2D(path[1], midY));
            WaitForAsyncUtils.waitForFxEvents();
            assertThat(frame.getCursor()).as("cursor inside").isNull();
        }

        double width = stage.getWidth();
        robot.clickOn(frame.getCaptionButton(CaptionButton.Kind.MAXIMIZE));
        WaitForAsyncUtils.waitForFxEvents();
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        assertThat(frame.isMaximized()).isTrue();
        assertThat(stage.getWidth()).isEqualTo(screen.getWidth());
        assertThat(frame.getCaptionButton(CaptionButton.Kind.MAXIMIZE).getKind()).isEqualTo(CaptionButton.Kind.RESTORE);
        assertThat(frame.lookup(".size-grip").isVisible()).as("no size grip while maximized").isFalse();

        robot.clickOn(frame.getCaptionButton(CaptionButton.Kind.MAXIMIZE));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(frame.isMaximized()).isFalse();
        assertThat(stage.getWidth()).isEqualTo(width);

        // Drag the right edge 30px wider.
        Bounds b = frame.localToScreen(frame.getLayoutBounds());
        robot.moveTo(new Point2D(b.getMaxX() - 2, b.getMinY() + b.getHeight() / 2))
                .press(MouseButton.PRIMARY).moveBy(30, 0).release(MouseButton.PRIMARY);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(stage.getWidth()).isEqualTo(width + 30);

        // The status bar's size grip resizes the window too.
        double height = stage.getHeight();
        robot.drag(frame.lookup(".size-grip")).moveBy(-20, 15).release(MouseButton.PRIMARY);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(stage.getWidth()).isEqualTo(width + 10);
        assertThat(stage.getHeight()).isEqualTo(height + 15);

        robot.clickOn(frame.getCaptionButton(CaptionButton.Kind.CLOSE));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(stage.isShowing()).isFalse();

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void closing_a_decorated_window_runs_all_close_request_handlers() {
        robot.clickOn("Switch to fx98");
        List<String> calls = new CopyOnWriteArrayList<>();
        boolean[] veto = { true };
        Stage[] stage = new Stage[1];
        WindowFrame[] frame = new WindowFrame[1];
        robot.interact(() -> {
            stage[0] = new Stage();
            stage[0].setTitle("Unsaved");
            frame[0] = WindowFrame.decorate(stage[0], new Label("Some unsaved text in a window"));
            frame[0].setOnCloseRequest(e -> calls.add("frame"));
            stage[0].addEventFilter(WindowEvent.WINDOW_CLOSE_REQUEST, e -> calls.add("filter"));
            stage[0].addEventHandler(WindowEvent.WINDOW_CLOSE_REQUEST, e -> {
                calls.add("handler");
                if (veto[0]) e.consume();
            });
            stage[0].setOnCloseRequest(e -> calls.add("property"));
            stage[0].addEventHandler(WindowEvent.WINDOW_HIDDEN, e -> calls.add("hidden"));
            stage[0].show();
        });
        WaitForAsyncUtils.waitForFxEvents();

        robot.clickOn(frame[0].getCaptionButton(CaptionButton.Kind.CLOSE));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(stage[0].isShowing()).as("an added handler keeps the window open").isTrue();
        assertThat(calls).startsWith("frame", "filter")
                .containsExactlyInAnyOrder("frame", "filter", "handler", "property");

        // Delivered directly: a window manager may keep Alt+F4 for itself.
        calls.clear();
        robot.interact(() -> Event.fireEvent(frame[0], new KeyEvent(KeyEvent.KEY_PRESSED, "", "",
                KeyCode.F4, false, false, true, false)));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(stage[0].isShowing()).as("also with Alt+F4").isTrue();
        assertThat(calls).containsExactlyInAnyOrder("frame", "filter", "handler", "property");

        calls.clear();
        veto[0] = false;
        robot.clickOn(frame[0].getCaptionButton(CaptionButton.Kind.CLOSE));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(stage[0].isShowing()).isFalse();
        assertThat(calls).endsWith("hidden")
                .containsExactlyInAnyOrder("frame", "filter", "handler", "property", "hidden");

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void a_maximized_mdi_child_merges_into_the_application() {
        robot.clickOn("Switch to fx98");
        select(tree(), sampleItem(ComponentGroup.WINDOWS, "MdiDesktop"));
        WindowFrame app = (WindowFrame) tileContent("An MDI application inline (its own caption buttons do nothing here)");
        scrollIntoView(app);
        MdiDesktop desktop = (MdiDesktop) app.lookup(".mdi-desktop");
        MdiWindow first = desktop.getWindows().get(0);
        MdiWindow last = desktop.getWindows().get(2);
        assertThat(desktop.getActiveWindow()).isSameAs(last);
        assertThat(last.isActive()).isTrue();
        assertThat(first.isActive()).isFalse();

        // Minimizing the active child activates the next one.
        robot.clickOn(last.getCaptionButton(CaptionButton.Kind.MINIMIZE));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(last.isMinimized()).isTrue();
        assertThat(desktop.getActiveWindow()).isNotSameAs(last);
        assertThat(last.getHeight()).as("a minimized child is just a caption").isLessThan(30);

        MdiWindow active = desktop.getActiveWindow();
        robot.clickOn(active.getCaptionButton(CaptionButton.Kind.MAXIMIZE));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(desktop.getMaximizedWindow()).isSameAs(active);
        assertThat(app.getTitle()).isEqualTo("MDI Editor - [" + active.getTitle() + "]");
        assertThat(app.lookup(".mdi-child-buttons").isVisible()).isTrue();
        assertThat(active.lookup(".title-bar").isVisible()).as("the child's caption is merged").isFalse();
        assertThat(active.getWidth()).isEqualTo(desktop.getWidth() - 4);

        robot.clickOn(app.lookup(".mdi-child-buttons .restore"));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(desktop.getMaximizedWindow()).isNull();
        assertThat(app.getTitle()).isEqualTo("MDI Editor");
        assertThat(app.lookup(".mdi-child-buttons").isVisible()).isFalse();

        // Ctrl+F4 closes the active child. Some desktops keep Ctrl+F4 for
        // themselves (Xfce: workspace 4), so if the keys never reach the
        // window, the key event is delivered to it directly.
        int before = desktop.getWindows().size();
        boolean[] arrived = new boolean[1];
        javafx.event.EventHandler<javafx.scene.input.KeyEvent> spy = e -> {
            if (e.getCode() == KeyCode.F4 && e.isControlDown()) arrived[0] = true;
        };
        javafx.scene.Scene scene = app.getScene();
        robot.interact(() -> scene.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, spy));
        robot.press(KeyCode.CONTROL).press(KeyCode.F4).release(KeyCode.F4).release(KeyCode.CONTROL);
        WaitForAsyncUtils.waitForFxEvents();
        robot.interact(() -> scene.removeEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, spy));
        if (!arrived[0]) {
            robot.interact(() -> {
                Node target = scene.getFocusOwner() != null ? scene.getFocusOwner() : scene.getRoot();
                javafx.event.Event.fireEvent(target, new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED,
                        "", "", KeyCode.F4, false, true, false, false));
            });
            WaitForAsyncUtils.waitForFxEvents();
        }
        assertThat(desktop.getWindows()).hasSize(before - 1).doesNotContain(active);

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void a_message_box_answers_with_a_buttons_letter() {
        robot.clickOn("Switch to fx98");
        select(tree(), sampleItem(ComponentGroup.WINDOWS, "MessageBox"));
        Node open = robot.lookup("YES NO CANCEL").query();
        scrollIntoView(open);
        robot.clickOn(open);
        WaitForAsyncUtils.waitForFxEvents();
        Stage box = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && s.isShowing() && "fx98".equals(s.getTitle()))
                .map(Stage.class::cast).findFirst().orElseThrow();
        assertThat(box.getModality()).isEqualTo(Modality.WINDOW_MODAL);
        WindowFrame frame = (WindowFrame) box.getScene().getRoot();
        assertThat(frame.getCaptionButton(CaptionButton.Kind.MINIMIZE).isVisible()).isFalse();
        assertThat(frame.getCaptionButton(CaptionButton.Kind.CLOSE).isDisabled()).isFalse();

        robot.type(KeyCode.N);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(box.isShowing()).isFalse();
        assertThat(robot.lookup("Answer: NO").tryQuery()).isPresent();

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void esc_and_the_close_button_cancel_a_dialog_and_enter_confirms_it() {
        robot.clickOn("Switch to fx98");
        select(tree(), sampleItem(ComponentGroup.WINDOWS, "DialogWindow"));
        Node open = robot.lookup("_Options...").query();
        scrollIntoView(open);

        robot.clickOn(open);
        WaitForAsyncUtils.waitForFxEvents();
        robot.type(KeyCode.ESCAPE);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(robot.lookup("Result: Cancel").tryQuery()).isPresent();

        robot.clickOn(open);
        WaitForAsyncUtils.waitForFxEvents();
        Stage dialog = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && s.isShowing() && "Options".equals(s.getTitle()))
                .map(Stage.class::cast).findFirst().orElseThrow();
        WindowFrame frame = (WindowFrame) dialog.getScene().getRoot();
        assertThat(frame.isSizable()).isFalse();
        assertThat(frame.getCaptionButton(CaptionButton.Kind.MAXIMIZE).isVisible()).isFalse();
        robot.type(KeyCode.ENTER);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(robot.lookup("Result: OK").tryQuery()).as("Enter presses the default button").isPresent();

        robot.clickOn(open);
        WaitForAsyncUtils.waitForFxEvents();
        Stage again = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && s.isShowing() && "Options".equals(s.getTitle()))
                .map(Stage.class::cast).findFirst().orElseThrow();
        robot.clickOn(((WindowFrame) again.getScene().getRoot()).getCaptionButton(CaptionButton.Kind.CLOSE));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(again.isShowing()).isFalse();
        assertThat(robot.lookup("Result: Cancel").tryQuery()).isPresent();

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void the_browser_wears_the_fx98_frame_and_keeps_its_page_across_theme_switches() {
        // (TestFX's own first stage is undecorated, so the Modena check comes last.)
        select(tree(), sampleItem(ComponentGroup.WINDOWS, "StatusBar"));
        robot.clickOn("Switch to fx98");
        WaitForAsyncUtils.waitForFxEvents();
        Stage stage = browserStage();
        assertThat(stage.getStyle()).isEqualTo(StageStyle.TRANSPARENT);
        WindowFrame frame = (WindowFrame) stage.getScene().getRoot();
        assertThat(frame.getTitle()).isEqualTo("fx98 Component Browser");
        assertThat(tree().getSelectionModel().getSelectedItem().getValue().toString()).isEqualTo("StatusBar");
        assertThat(robot.lookup(".status-bar-pane").queryAll()).anySatisfy(pane ->
                assertThat(((Labeled) pane).getText()).isEqualTo("StatusBar (Windows & MDI)"));

        robot.clickOn("Switch to Modena");
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(browserStage().getStyle()).isEqualTo(StageStyle.DECORATED);
        assertThat(tree().getSelectionModel().getSelectedItem().getValue().toString()).isEqualTo("StatusBar");
    }

    /** The one showing browser window (switching themes replaces it). */
    private Stage browserStage() {
        List<Stage> stages = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && s.isShowing() && "fx98 Component Browser".equals(s.getTitle()))
                .map(Stage.class::cast).toList();
        assertThat(stages).hasSize(1);
        return stages.get(0);
    }

    @Test
    public void the_demo_desktop_opens_with_fx98_and_shows_the_desktop_menu() {
        assertThat(robot.lookup("Demo desktop...").queryButton().isDisabled()).as("Modena: no demo").isTrue();
        robot.clickOn("Switch to fx98");
        robot.clickOn("Demo desktop...");
        WaitForAsyncUtils.waitForFxEvents();

        Stage demo = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && s.isShowing() && "OpenSails Desktop".equals(s.getTitle()))
                .map(Stage.class::cast).findFirst().orElseThrow();
        Parent screen = (Parent) ((WindowFrame) demo.getScene().getRoot()).getContent();
        assertThat(screen.getLayoutBounds().getWidth()).isEqualTo(800);
        assertThat(screen.getLayoutBounds().getHeight()).isEqualTo(600);
        Region taskbar = (Region) screen.lookup(".taskbar");
        assertThat(taskbar.getHeight()).isEqualTo(28);

        // The desktop menu opens when the right button comes up, as on Windows.
        robot.moveTo(screen.lookup(".mdi-desktop")).clickOn(MouseButton.SECONDARY);
        WaitForAsyncUtils.waitForFxEvents();
        ContextMenu menu = (ContextMenu) robot.listTargetWindows().stream()
                .filter(w -> w instanceof ContextMenu c && c.isShowing()).findFirst().orElseThrow();
        assertThat(menu.getItems()).extracting(MenuItem::getText).containsExactly(
                "Active _Desktop", null, "Arrange _Icons", "_Line Up Icons", "R_efresh", null,
                "_Paste", "Paste _Shortcut", null, "Ne_w", null, "P_roperties");
        assertThat(menu.getItems().get(6).isDisable()).as("Paste").isTrue();

        // As in Windows Me, the mnemonics are underlined without Alt.
        Node underline = menu.getScene().getRoot().lookup(".mnemonic-underline");
        assertThat(underline).as("underline").isNotNull();
        assertThat(((Shape) underline).getStroke()).isNotEqualTo(Color.TRANSPARENT);

        // A right-click elsewhere on the desktop only closes the menu.
        robot.moveBy(-150, -150).clickOn(MouseButton.SECONDARY);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(menu.isShowing()).as("closed by a right-click").isFalse();
        robot.clickOn(MouseButton.SECONDARY);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(menu.isShowing()).as("reopened").isTrue();
        robot.type(KeyCode.ESCAPE);

        // The Sails button stays in while its menu is open; clicking it again closes it.
        ToggleButton sails = (ToggleButton) screen.lookup(".start-button");
        robot.clickOn(sails);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(sails.isSelected()).isTrue();

        // Like Windows Me's Start menu: a 21px band down the left, 32px rows.
        ContextMenu startMenu = (ContextMenu) robot.listTargetWindows().stream()
                .filter(w -> w instanceof ContextMenu c && c.isShowing()).findFirst().orElseThrow();
        Region strip = (Region) startMenu.getScene().getRoot().lookup(".start-menu-strip");
        assertThat(strip.getWidth()).as("band").isEqualTo(21);
        Region row = (Region) startMenu.getScene().getRoot().lookup(".menu-item");
        assertThat(row.getHeight()).as("row").isEqualTo(32);
        assertThat(row.localToScene(row.getLayoutBounds()).getMinX()).as("rows after the band").isEqualTo(24);

        robot.clickOn(sails);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(sails.isSelected()).isFalse();
        assertThat(anyMenuShowing()).as("Sails menu closed").isFalse();

        robot.interact(demo::close);
        robot.clickOn("Switch to Modena");
    }

    private boolean anyMenuShowing() {
        return robot.listTargetWindows().stream().anyMatch(w -> w instanceof ContextMenu && w.isShowing());
    }

    @Test
    public void the_demo_opens_display_properties_from_the_desktop_menu() {
        robot.clickOn("Switch to fx98");
        robot.clickOn("Demo desktop...");
        WaitForAsyncUtils.waitForFxEvents();
        Stage demo = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && s.isShowing() && "OpenSails Desktop".equals(s.getTitle()))
                .map(Stage.class::cast).findFirst().orElseThrow();
        Parent screen = (Parent) ((WindowFrame) demo.getScene().getRoot()).getContent();
        robot.moveTo(screen.lookup(".mdi-desktop")).moveBy(-300, -200).clickOn(MouseButton.SECONDARY);
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn("Properties");
        WaitForAsyncUtils.waitForFxEvents();

        // A fixed dialog frame of Windows Me's size, with ? and close only.
        WindowFrame dialog = (WindowFrame) screen.lookup(".mdi-window");
        assertThat(dialog.getTitle()).isEqualTo("Display Properties");
        assertThat(dialog.getWidth()).isEqualTo(404);
        assertThat(dialog.getHeight()).isEqualTo(448);
        assertThat(dialog.isSizable() || dialog.isMinimizable() || dialog.isMaximizable()).isFalse();
        assertThat(dialog.isHelpButton()).isTrue();

        // Six pages; controls where Windows Me puts them (dialog client coordinates).
        TabPane tabs = (TabPane) dialog.lookup(".tab-pane");
        assertThat(tabs.getTabs()).extracting(Tab::getText).containsExactly(
                "Background", "Screen Saver", "Appearance", "Effects", "Web", "Settings");
        Node client = dialog.getContent();
        Button browse = (Button) tabs.getTabs().get(0).getContent().lookup(".button");
        Bounds b = client.sceneToLocal(browse.localToScene(browse.getLayoutBounds()));
        assertThat(List.of(b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()))
                .as("Browse...").containsExactly(303.0, 260.0, 75.0, 23.0);
        Node selectedTab = tabs.lookup(".tab:selected");
        assertThat(client.sceneToLocal(selectedTab.localToScene(selectedTab.getLayoutBounds())).getMinY())
                .as("selected tab top").isEqualTo(7);

        // The colour button: a 22x13 swatch; pressed, the swatch and the arrow
        // move 1px down and right together; open, the button is back up.
        robot.interact(() -> tabs.getSelectionModel().select(2));
        WaitForAsyncUtils.waitForFxEvents();
        ColorPicker picker = (ColorPicker) tabs.getTabs().get(2).getContent().lookup(".color-picker");
        Node swatch = picker.lookup(".picker-color-rect");
        Node arrow = picker.lookup(".arrow-button > .arrow");
        Supplier<List<Double>> parts = () -> {
            Bounds sw = picker.sceneToLocal(swatch.localToScene(swatch.getLayoutBounds()));
            Bounds ar = picker.sceneToLocal(arrow.localToScene(arrow.getLayoutBounds()));
            return List.of(sw.getMinX(), sw.getMinY(), sw.getWidth(), sw.getHeight(), ar.getMinX(), ar.getMinY());
        };
        assertThat(parts.get()).as("at rest").containsExactly(5.0, 4.0, 22.0, 13.0, 33.0, 9.0);
        robot.interact(picker::arm);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(parts.get()).as("pressed").containsExactly(6.0, 5.0, 22.0, 13.0, 34.0, 10.0);
        robot.interact(() -> { picker.show(); picker.disarm(); });
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(parts.get()).as("open").containsExactly(5.0, 4.0, 22.0, 13.0, 33.0, 9.0);
        robot.interact(picker::hide);
        WaitForAsyncUtils.waitForFxEvents();

        // OK closes it (the dialog's own: the Appearance preview has one too).
        Button ok = ((Parent) client).getChildrenUnmodifiable().stream()
                .filter(n -> n instanceof Button bt && "OK".equals(bt.getText()))
                .map(Button.class::cast).findFirst().orElseThrow();
        robot.clickOn(ok);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(screen.lookup(".mdi-window")).isNull();

        robot.interact(demo::close);
        robot.clickOn("Switch to Modena");
    }

    @Test
    public void the_demo_opens_wordpad_from_the_sails_menu() {
        robot.clickOn("Switch to fx98");
        robot.clickOn("Demo desktop...");
        WaitForAsyncUtils.waitForFxEvents();
        Stage demo = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && s.isShowing() && "OpenSails Desktop".equals(s.getTitle()))
                .map(Stage.class::cast).findFirst().orElseThrow();
        Parent screen = (Parent) ((WindowFrame) demo.getScene().getRoot()).getContent();

        // Sails > Programs > Accessories > WordPad.
        robot.clickOn(screen.lookup(".start-button"));
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn(menuRow("Programs"));
        WaitForAsyncUtils.waitForFxEvents();
        Node accessories = menuRow("Accessories");
        robot.clickOn(accessories);
        WaitForAsyncUtils.waitForFxEvents();
        // Across into the submenu, then down inside it (crossing other rows would close it).
        Bounds row = menuRow("WordPad").localToScreen(menuRow("WordPad").getLayoutBounds());
        robot.moveTo(new Point2D(row.getCenterX(),
                accessories.localToScreen(accessories.getLayoutBounds()).getCenterY()));
        robot.moveTo(new Point2D(row.getCenterX(), row.getCenterY()));
        robot.clickOn(MouseButton.PRIMARY);
        WaitForAsyncUtils.waitForFxEvents();

        WindowFrame wordPad = (WindowFrame) screen.lookup(".mdi-window");
        assertThat(wordPad.getTitle()).isEqualTo("Document - WordPad");
        assertThat(List.of(wordPad.getLayoutX(), wordPad.getLayoutY(), wordPad.getWidth(), wordPad.getHeight()))
                .containsExactly(4.0, 6.0, 768.0, 537.0);

        // Windows Me's measurements, in the window's coordinates.
        Function<Node, Bounds> in = n -> wordPad.sceneToLocal(n.localToScene(n.getLayoutBounds()));
        Node file = wordPad.lookup(".menu-bar > .container > .menu-button .text");
        assertThat(in.apply(file).getMinX()).as("File's text, 6px into the bar").isBetween(9.0, 11.0);

        List<ToolBar> bars = wordPad.lookupAll(".tool-bar.docked").stream().map(ToolBar.class::cast).toList();
        assertThat(bars).hasSize(2);
        Bounds standard = in.apply(bars.get(0));
        assertThat(List.of(standard.getMinY(), standard.getWidth(), standard.getHeight()))
                .as("toolbar band").containsExactly(42.0, 299.0, 30.0);
        Button newButton = (Button) bars.get(0).getItems().get(0);
        Bounds b = in.apply(newButton);
        assertThat(List.of(b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight()))
                .as("New").containsExactly(10.0, 47.0, 23.0, 22.0);
        assertThat(bars.get(0).getItems().stream().filter(Node::isDisabled).count())
                .as("Find, Cut, Copy, Paste and Undo greyed").isEqualTo(5);
        Bounds format = in.apply(bars.get(1));
        assertThat(List.of(format.getMinY(), format.getWidth())).as("format bar band").containsExactly(72.0, 520.0);
        Node fontBox = bars.get(1).getItems().get(0);
        assertThat(in.apply(fontBox).getMinY()).as("font box at the buttons' top").isEqualTo(77);
        ToggleButton alignLeft = (ToggleButton) bars.get(1).getItems().stream()
                .filter(n -> n instanceof ToggleButton t && t.getToggleGroup() != null).findFirst().orElseThrow();
        assertThat(alignLeft.isSelected()).isTrue();

        List<Bounds> panes = wordPad.lookupAll(".status-bar-pane").stream()
                .filter(Node::isVisible).map(in).toList();
        assertThat(panes.stream().map(p -> List.of(p.getMinX(), p.getMinY(), p.getWidth(), p.getHeight())).toList())
                .as("status panes").containsExactly(
                        List.of(4.0, 517.0, 680.0, 16.0),
                        List.of(686.0, 517.0, 27.0, 16.0),
                        List.of(715.0, 517.0, 31.0, 16.0),
                        List.of(748.0, 517.0, 16.0, 16.0));

        robot.interact(demo::close);
        robot.clickOn("Switch to Modena");
    }

    @Test
    public void the_demo_opens_explorer_from_the_sails_menu() {
        robot.clickOn("Switch to fx98");
        robot.clickOn("Demo desktop...");
        WaitForAsyncUtils.waitForFxEvents();
        Stage demo = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && s.isShowing() && "OpenSails Desktop".equals(s.getTitle()))
                .map(Stage.class::cast).findFirst().orElseThrow();
        Parent screen = (Parent) ((WindowFrame) demo.getScene().getRoot()).getContent();

        // Sails > Programs > Accessories > OpenSails Explorer.
        robot.clickOn(screen.lookup(".start-button"));
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn(menuRow("Programs"));
        WaitForAsyncUtils.waitForFxEvents();
        Node accessories = menuRow("Accessories");
        robot.clickOn(accessories);
        WaitForAsyncUtils.waitForFxEvents();
        Bounds row = menuRow("OpenSails Explorer").localToScreen(menuRow("OpenSails Explorer").getLayoutBounds());
        robot.moveTo(new Point2D(row.getCenterX(),
                accessories.localToScreen(accessories.getLayoutBounds()).getCenterY()));
        robot.moveTo(new Point2D(row.getCenterX(), row.getCenterY()));
        robot.clickOn(MouseButton.PRIMARY);
        WaitForAsyncUtils.waitForFxEvents();

        WindowFrame explorer = (WindowFrame) screen.lookup(".mdi-window");
        assertThat(explorer.getTitle()).isEqualTo("C:\\");
        assertThat(explorer.lookup(".tree-view").isFocused()).as("folder tree focused").isTrue();
        assertThat(List.of(explorer.getLayoutX(), explorer.getLayoutY(), explorer.getWidth(), explorer.getHeight()))
                .containsExactly(5.0, 8.0, 745.0, 549.0);
        Function<Node, Bounds> in = n -> explorer.sceneToLocal(n.localToScene(n.getLayoutBounds()));

        // Windows Me's rebar: three 22px rows between 2px etched lines, a
        // gripper 2px into each band, the logo band 38px at the end of the first.
        List<Bounds> bands = explorer.lookupAll(".rebar-band").stream().map(in).toList();
        assertThat(bands.stream().map(b -> List.of(b.getMinY(), b.getHeight())).toList()).containsExactly(
                List.of(25.0, 22.0), List.of(25.0, 22.0), List.of(49.0, 22.0), List.of(73.0, 22.0));
        assertThat(List.of(bands.get(1).getMinX(), bands.get(1).getWidth())).as("logo band").containsExactly(701.0, 38.0);
        Bounds gripper = in.apply(explorer.lookup(".rebar-band > .gripper"));
        assertThat(List.of(gripper.getMinX(), gripper.getMinY(), gripper.getWidth(), gripper.getHeight()))
                .containsExactly(8.0, 27.0, 3.0, 18.0);
        Node file = explorer.lookup(".rebar-band .menu-bar > .container > .menu-button .text");
        assertThat(in.apply(file).getMinX()).as("File, 8px into its button").isBetween(23.0, 25.0);
        Bounds folders = in.apply(explorer.lookup(".rebar-band .toggle-button"));
        assertThat(folders.getHeight()).as("toolbar button: 16px image + 6").isEqualTo(22);

        // The Folders bar and the tree: Desktop without a box, My Computer's
        // children a level in, WIN (C:) selected.
        Bounds bar = in.apply(explorer.lookup(".folders-bar"));
        assertThat(List.of(bar.getMinX(), bar.getMinY(), bar.getWidth())).containsExactly(4.0, 100.0, 200.0);
        @SuppressWarnings("unchecked")
        TreeView<String> tree = (TreeView<String>) explorer.lookup(".tree-view");
        assertThat(tree.getSelectionModel().getSelectedItem().getValue()).isEqualTo("WIN (C:)");
        // Windows Me's pixels: Desktop without a box, level 1's box 4px into
        // the tree and 4px down its row, only the selected text highlighted.
        List<TreeCell<?>> cells = treeRows(tree);
        assertThat(cells.getFirst().lookup(".tree-disclosure-node").isVisible()).as("Desktop's box").isFalse();
        Node myDocumentsBox = cells.get(1).lookup(".tree-disclosure-node > .arrow");
        assertThat(List.of(in.apply(myDocumentsBox).getMinX(), in.apply(myDocumentsBox).getMinY() - in.apply(cells.get(1)).getMinY()))
                .as("level 1 box").containsExactly(10.0, 4.0);
        TreeCell<?> drive = cells.stream().filter(c -> "WIN (C:)".equals(c.getItem())).findFirst().orElseThrow();
        assertThat(fillColors((Region) drive.lookup(".text-box"))).as("highlight").containsExactly("0x0a246aff");
        assertTreeRowsAtTheirLevels(tree);

        // Expanding folders reuses rows (two are named My Documents): every
        // row's icon and lines still at its own level.
        for (String folder : List.of("My Documents", "Program Files")) {
            TreeCell<?> folderRow = treeRows(tree).stream()
                    .filter(c -> folder.equals(c.getItem()) && "WIN (C:)".equals(c.getTreeItem().getParent().getValue()))
                    .findFirst().orElseThrow();
            robot.clickOn(folderRow.lookup(".tree-disclosure-node"));
            WaitForAsyncUtils.waitForFxEvents();
        }
        assertThat(treeRows(tree).stream().map(c -> (Object) c.getItem()).toList()).contains("My Music", "Accessories");
        assertTreeRowsAtTheirLevels(tree);

        // Collapsing and expanding again: the lines stay on the box centres
        // (a box measured before its first layout put them 2px right).
        for (int i = 0; i < 3; i++) {
            TreeCell<?> driveRow = treeRows(tree).stream().filter(c -> "WIN (C:)".equals(c.getItem())).findFirst().orElseThrow();
            robot.clickOn(driveRow.lookup(".tree-disclosure-node"));
            WaitForAsyncUtils.waitForFxEvents();
            assertTreeRowsAtTheirLevels(tree);
        }

        // The status bar: Explorer's three panes.
        assertThat(explorer.lookupAll(".status-bar-pane").stream().filter(Node::isVisible)
                .map(p -> ((Labeled) p).getText()).toList())
                .containsExactly("21 object(s) (Disk free space: 15,1 GB)", "1,21 MB", "My Computer");

        // Folders off, then Views > Details: the folder in a table beside the
        // web view's panel, at Windows Me's pixels.
        robot.clickOn(explorer.lookupAll(".toggle-button").stream()
                .filter(b -> "Folders".equals(((Labeled) b).getText())).findFirst().orElseThrow());
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(explorer.lookup(".folders-bar")).as("Folders bar hidden").isNull();
        robot.clickOn(explorer.lookup(".views-button"));
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn(menuRow("Details"));
        WaitForAsyncUtils.waitForFxEvents();
        javafx.scene.control.TableView<?> table = (javafx.scene.control.TableView<?>) explorer.lookup(".file-list");
        assertThat(table.isFocused()).as("table focused").isTrue();
        Bounds tableBounds = in.apply(table);
        assertThat(List.of(tableBounds.getMinX(), tableBounds.getMinY())).containsExactly(206.0, 102.0);
        assertThat(table.getColumns().stream().map(c -> List.<Object>of(c.getText(), c.getWidth())).toList()).containsExactly(
                List.of("Name", 120.0), List.of("Size", 96.0), List.of("Type", 120.0), List.of("Modified", 120.0));
        assertThat(table.getItems()).hasSize(22);
        Node nameHeader = explorer.lookup(".file-list .column-header .label .text");
        assertThat(in.apply(nameHeader).getMinX()).as("header text 6px in").isBetween(212.0, 213.0);

        // Choosing CONFIG.BAK: only its name highlighted, 17px rows from 121;
        // the panel and the status bar describe it.
        Labeled config = (Labeled) table.lookupAll(".name-text").stream()
                .filter(l -> "CONFIG.BAK".equals(((Labeled) l).getText())).findFirst().orElseThrow();
        robot.clickOn(config);
        WaitForAsyncUtils.waitForFxEvents();
        Bounds box = in.apply(config);
        assertThat(List.of(box.getMinX(), box.getMinY(), box.getHeight())).containsExactly(224.0, 291.0, 17.0);
        assertThat(fillColors((Region) config)).as("name highlighted").containsExactly("0x0a246aff");
        assertThat(fillColors((Region) config.getParent().getParent().getParent())).as("row not highlighted")
                .doesNotContain("0x0a246aff");
        assertThat(explorer.lookupAll(".item-name").stream().map(l -> ((Labeled) l).getText()).toList())
                .containsExactly("CONFIG.BAK");
        assertThat(explorer.lookupAll(".label").stream().map(l -> ((Labeled) l).getText()).toList())
                .contains("BAK File", "Modified: 2024-06-17 18:10", "Size: 0 KB", "Attributes: (normal)");
        assertThat(explorer.lookupAll(".status-bar-pane").stream().filter(Node::isVisible)
                .map(p -> ((Labeled) p).getText()).toList())
                .containsExactly("Type: BAK File Size: 0 bytes", "0 bytes", "My Computer");

        robot.interact(demo::close);
        robot.clickOn("Switch to Modena");
    }

    // TODO: enable on CI again once Linux has the theme's font (fx98 2.0, a
    // bundled Tahoma). The CI runs on Linux, which has no Tahoma: the wider
    // fallback font cuts the Calculator's "Backspace" key text short.
    @Test
    @DisabledIfEnvironmentVariable(named = "CI", matches = "true",
            disabledReason = "Linux has no Tahoma; the Calculator's Backspace text doesn't fit")
    public void the_demo_opens_run_shut_down_and_calculator_from_the_sails_menu() {
        robot.clickOn("Switch to fx98");
        robot.clickOn("Demo desktop...");
        WaitForAsyncUtils.waitForFxEvents();
        Stage demo = robot.listTargetWindows().stream()
                .filter(w -> w instanceof Stage s && s.isShowing() && "OpenSails Desktop".equals(s.getTitle()))
                .map(Stage.class::cast).findFirst().orElseThrow();
        Parent screen = (Parent) ((WindowFrame) demo.getScene().getRoot()).getContent();
        Function<String, WindowFrame> window = title -> screen.lookupAll(".mdi-window").stream()
                .map(WindowFrame.class::cast).filter(w -> title.equals(w.getTitle())).findFirst().orElseThrow();
        Function<WindowFrame, List<Double>> bounds = w -> List.of(w.getLayoutX(), w.getLayoutY(), w.getWidth(), w.getHeight());

        // Run: at the bottom left above the taskbar, the Open box focused.
        robot.clickOn(screen.lookup(".start-button"));
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn(menuRow("Run..."));
        WaitForAsyncUtils.waitForFxEvents();
        WindowFrame run = window.apply("Run");
        assertThat(bounds.apply(run)).containsExactly(12.0, 397.0, 347.0, 163.0);
        assertThat(run.lookup(".combo-box").isFocusWithin()).as("Open box focused").isTrue();
        assertThat(((ComboBox<?>) run.lookup(".combo-box")).getEditor().getSelectedText()).as("last command selected").isEqualTo("calc");
        assertThat(run.lookupAll(".button").stream().map(b -> ((Labeled) b).getText()).toList())
                .contains("OK", "Cancel", "_Browse...");
        robot.clickOn(run.lookupAll(".button").stream().filter(b -> "Cancel".equals(((Labeled) b).getText())).findFirst().orElseThrow());
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(screen.lookupAll(".mdi-window")).as("Cancel closes Run").isEmpty();

        // Shut Down: centred on the dimmed screen; the description follows the choice.
        robot.clickOn(screen.lookup(".start-button"));
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn(menuRow("Shut Down..."));
        WaitForAsyncUtils.waitForFxEvents();
        WindowFrame shutDown = window.apply("Shut Down OpenSails");
        assertThat(bounds.apply(shutDown)).containsExactly(239.0, 204.0, 323.0, 192.0);
        Node dimmed = screen.lookup(".system-modal-layer");
        assertThat(dimmed.isVisible()).as("screen dimmed").isTrue();
        @SuppressWarnings("unchecked")
        ComboBox<String> action = (ComboBox<String>) shutDown.lookup(".combo-box");
        assertThat(action.getValue()).isEqualTo("Shut down");
        assertThat(action.isFocused()).as("choice focused").isTrue();
        robot.interact(() -> action.setValue("Restart"));
        assertThat(shutDown.lookupAll(".label").stream().map(l -> ((Labeled) l).getText()).toList())
                .contains("Ends your session, shuts down OpenSails, and starts OpenSails again.");
        robot.clickOn(shutDown.lookupAll(".button").stream().filter(b -> "Cancel".equals(((Labeled) b).getText())).findFirst().orElseThrow());
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(dimmed.isVisible()).as("screen back after Cancel").isFalse();

        // Calculator (Programs > Accessories): 27 keys, coloured as Windows does.
        robot.clickOn(screen.lookup(".start-button"));
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn(menuRow("Programs"));
        WaitForAsyncUtils.waitForFxEvents();
        Node accessories = menuRow("Accessories");
        robot.clickOn(accessories);
        WaitForAsyncUtils.waitForFxEvents();
        Bounds row = menuRow("Calculator").localToScreen(menuRow("Calculator").getLayoutBounds());
        robot.moveTo(new Point2D(row.getCenterX(), accessories.localToScreen(accessories.getLayoutBounds()).getCenterY()));
        robot.moveTo(new Point2D(row.getCenterX(), row.getCenterY()));
        robot.clickOn(MouseButton.PRIMARY);
        WaitForAsyncUtils.waitForFxEvents();
        WindowFrame calculator = window.apply("Calculator");
        assertThat(bounds.apply(calculator)).containsExactly(120.0, 90.0, 260.0, 252.0);
        Function<String, Labeled> key = text -> calculator.lookupAll(".button").stream().map(Labeled.class::cast)
                .filter(b -> text.equals(b.getText())).findFirst().orElseThrow();
        assertThat(List.of(calculator.lookupAll(".blue-key").size(), calculator.lookupAll(".red-key").size()))
                .as("blue and red keys").containsExactly(15, 12);
        assertThat(List.of(key.apply("7").getTextFill(), key.apply("sqrt").getTextFill()))
                .as("numbers and functions").containsOnly(javafx.scene.paint.Color.BLUE);
        assertThat(List.of(key.apply("MC").getTextFill(), key.apply("+").getTextFill(), key.apply("=").getTextFill(),
                key.apply("Backspace").getTextFill())).as("operators and memory").containsOnly(javafx.scene.paint.Color.RED);
        Region backspace = (Region) key.apply("Backspace");
        assertThat(List.of(backspace.getWidth(), backspace.getHeight())).containsExactly(63.0, 28.0);
        assertThat(key.apply(",").getTextFill()).as("decimal comma").isEqualTo(javafx.scene.paint.Color.BLUE);
        assertThat(((Labeled) backspace).lookup(".text") instanceof javafx.scene.text.Text t && t.getText().equals("Backspace"))
                .as("Backspace not cut short").isTrue();

        // Paint (Programs > Accessories): sixteen tools, the pencil chosen,
        // 28 colours, the picture's three active handles, menus with mnemonics.
        robot.clickOn(screen.lookup(".start-button"));
        WaitForAsyncUtils.waitForFxEvents();
        robot.clickOn(menuRow("Programs"));
        WaitForAsyncUtils.waitForFxEvents();
        Node paintAccessories = menuRow("Accessories");
        robot.clickOn(paintAccessories);
        WaitForAsyncUtils.waitForFxEvents();
        Bounds paintRow = menuRow("Paint").localToScreen(menuRow("Paint").getLayoutBounds());
        robot.moveTo(new Point2D(paintRow.getCenterX(), paintAccessories.localToScreen(paintAccessories.getLayoutBounds()).getCenterY()));
        robot.moveTo(new Point2D(paintRow.getCenterX(), paintRow.getCenterY()));
        robot.clickOn(MouseButton.PRIMARY);
        WaitForAsyncUtils.waitForFxEvents();
        WindowFrame paint = window.apply("untitled - Paint");
        assertThat(bounds.apply(paint)).containsExactly(16.0, 10.0, 760.0, 548.0);
        List<javafx.scene.control.ToggleButton> tools = paint.lookupAll(".tool").stream()
                .map(javafx.scene.control.ToggleButton.class::cast).toList();
        assertThat(tools).hasSize(16);
        assertThat(tools.stream().filter(javafx.scene.control.ToggleButton::isSelected).map(tools::indexOf).toList())
                .as("the pencil chosen").containsExactly(6);
        assertThat(List.of(tools.get(0).getWidth(), tools.get(0).getHeight())).containsExactly(25.0, 25.0);
        assertThat(paint.lookupAll(".color-well")).hasSize(28);
        assertThat(paint.lookupAll(".picture-handle.active")).hasSize(3);
        Region picture = (Region) paint.lookup(".paint-picture");
        assertThat(List.of(picture.getWidth(), picture.getHeight())).containsExactly(470.0, 342.0);
        assertThat(paint.lookupAll(".status-bar-pane").stream().map(p -> ((Labeled) p).getText()).toList())
                .contains("For Help, click Help Topics on the Help Menu.");
        assertThat(paint.lookupAll(".menu-bar .mnemonic-underline")).as("menu mnemonics shown").hasSize(6);

        robot.interact(demo::close);
        robot.clickOn("Switch to Modena");
    }

    /** A tree's rows with items, top to bottom. */
    private static List<TreeCell<?>> treeRows(TreeView<?> tree) {
        return tree.lookupAll(".tree-cell").stream()
                .<TreeCell<?>>map(c -> (TreeCell<?>) c)
                .filter(c -> !c.isEmpty() && c.isVisible())
                .sorted(java.util.Comparator.comparingInt(TreeCell::getIndex))
                .toList();
    }

    /**
     * In Explorer's folder tree (no-root-lines, icons): each row shows the
     * item at its index, its icon at its level's column (Windows Me), and
     * dotted lines up to the icon from level 1 on.
     */
    private static void assertTreeRowsAtTheirLevels(TreeView<?> tree) {
        // Each column's box centre, from its column's start: the same on every row with a box.
        java.util.Set<Double> boxCentres = new java.util.HashSet<>();
        for (TreeCell<?> row : treeRows(tree)) {
            Node arrow = row.lookup(".tree-disclosure-node > .arrow");
            if (arrow != null && arrow.getParent().isVisible() && arrow.getParent().getParent() == row) {
                int level = tree.getTreeItemLevel((TreeItem) row.getTreeItem());
                Bounds a = row.sceneToLocal(arrow.localToScene(arrow.getLayoutBounds()));
                boxCentres.add(a.getMinX() + Math.floor(a.getWidth() / 2) - 19.0 * (level - 1));
            }
        }
        assertThat(boxCentres).as("box centres in their columns").hasSize(1);
        double centre = boxCentres.iterator().next();
        for (TreeCell<?> row : treeRows(tree)) {
            int level = tree.getTreeItemLevel((TreeItem) row.getTreeItem());
            String what = row.getItem() + " (level " + level + ")";
            assertThat(row.getTreeItem()).as(what).isSameAs(tree.getTreeItem(row.getIndex()));
            double iconX = row.getGraphic().getBoundsInParent().getMinX();
            assertThat(iconX).as(what + " icon").isEqualTo(19.0 * level);
            javafx.scene.shape.Path lines = (javafx.scene.shape.Path) row.lookup(".tree-lines");
            if (level == 0) {
                assertThat(lines.getElements()).as(what + " lines").isEmpty();
            } else {
                assertThat(lines.getElements()).as(what + " lines").isNotEmpty();
                assertThat(lines.getBoundsInParent().getMaxX()).as(what + " lines' end").isBetween(iconX - 2, iconX + 0.5);
                // The vertical lines (several dots at one x) run through the box centres.
                java.util.Map<Double, Long> dotsAtX = lines.getElements().stream()
                        .filter(e -> e instanceof javafx.scene.shape.MoveTo)
                        .collect(java.util.stream.Collectors.groupingBy(
                                e -> ((javafx.scene.shape.MoveTo) e).getX(), java.util.stream.Collectors.counting()));
                java.util.Set<Double> columns = new java.util.HashSet<>();
                for (int c = 1; c <= level; c++) columns.add(19.0 * (c - 1) + centre);
                dotsAtX.forEach((x, n) -> {
                    if (n > 1) assertThat(columns).as(what + " vertical line at x " + x).contains(x);
                });
            }
        }
    }

    /** A showing menu's row with the given text (mnemonic marks ignored). */
    private static Node menuRow(String text) {
        return javafx.stage.Window.getWindows().stream()
                .filter(w -> w instanceof ContextMenu && w.isShowing())
                .flatMap(w -> w.getScene().getRoot().lookupAll(".menu-item").stream())
                .filter(n -> n.lookupAll(".label").stream()
                        .anyMatch(l -> l instanceof Label label && text.equals(label.getText().replace("_", ""))))
                .findFirst().orElseThrow(() -> new AssertionError("No menu row " + text));
    }

    @Test
    public void every_page_styles_cleanly_with_the_fx98_theme() {
        java.util.logging.Logger cssLogger = java.util.logging.Logger.getLogger("javafx.css");
        List<String> warnings = new CopyOnWriteArrayList<>();
        Handler handler = new Handler() {
            @Override public void publish(LogRecord record) {
                warnings.add(record.getLevel() + ": " + record.getMessage());
            }
            @Override public void flush() { }
            @Override public void close() { }
        };
        cssLogger.addHandler(handler);
        try {
            robot.clickOn("Switch to fx98");
            for (ComponentGroup group : ComponentGroup.values()) {
                for (var sample : ComponentCatalog.samplesOf(group)) {
                    select(tree(), sampleItem(group, sample.name()));
                    WaitForAsyncUtils.waitForFxEvents();
                }
            }
            robot.clickOn("Switch to Modena");
        } finally {
            cssLogger.removeHandler(handler);
        }
        assertThat(warnings).as("CSS warnings").isEmpty();
    }

    private static int countPixels(WritableImage image, String color) {
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (image.getPixelReader().getColor(x, y).toString().equals(color)) {
                    count++;
                }
            }
        }
        return count;
    }

    private WritableImage snapshot(Node node) {
        return snapshot(node, 1);
    }

    private WritableImage snapshot(Node node, double scale) {
        WritableImage[] image = new WritableImage[1];
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setTransform(Transform.scale(scale, scale));
        robot.interact(() -> image[0] = node.snapshot(parameters, null));
        return image[0];
    }

    /**
     * The slider's thumb, pixel by pixel: W, D, g and . for the edge and
     * face colours, ? for others; blank where {@code expected} has a blank
     * (pixels that may be anything).
     */
    private List<String> thumbPixels(Node slider, List<String> expected) {
        Node thumb = slider.lookup(".thumb");
        WritableImage image = snapshot(slider);
        Bounds[] bounds = new Bounds[1];
        robot.interact(() -> bounds[0] = slider.sceneToLocal(thumb.localToScene(thumb.getLayoutBounds())));
        Bounds b = bounds[0];
        Bounds inImage = slider.getLayoutBounds();
        List<String> rows = new ArrayList<>();
        for (int y = 0; y < (int) b.getHeight(); y++) {
            StringBuilder row = new StringBuilder();
            for (int x = 0; x < (int) b.getWidth(); x++) {
                int argb = image.getPixelReader().getArgb((int) (b.getMinX() - inImage.getMinX()) + x,
                        (int) (b.getMinY() - inImage.getMinY()) + y) & 0xffffff;
                boolean anything = y < expected.size() && x < expected.get(y).length() && expected.get(y).charAt(x) == ' ';
                row.append(anything ? ' ' : switch (argb) {
                    case 0xffffff -> 'W';
                    case 0x404040 -> 'D';
                    case 0x808080 -> 'g';
                    case 0xd4d0c8 -> '.';
                    default -> '?';
                });
            }
            rows.add(row.toString());
        }
        return rows;
    }

    private static String pixel(WritableImage image, int x, int y) {
        return image.getPixelReader().getColor(x, y).toString();
    }

    private static List<String> fillColors(Region region) {
        return region.getBackground().getFills().stream().map(fill -> fill.getFill().toString()).toList();
    }

    private static String focusRectColor(Region region) {
        return region.getBorder().getStrokes().get(0).getTopStroke().toString();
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

                // No sample may take keyboard focus away from the browser.
                Node focusOwner = tree.getScene().getFocusOwner();
                assertThat(focusOwner == null || !isInsidePreview(focusOwner))
                        .as("focus owner %s after showing %s", focusOwner, sampleItem.getValue()).isTrue();

                // Inline popups must be laid out, not left at size 0.
                Set<Node> popups = new HashSet<>(robot.lookup(".combo-box-popup > *").queryAll());
                popups.addAll(robot.lookup(".context-menu").queryAll());
                assertThat(popups).as("inline popups of " + sampleItem.getValue())
                        .allSatisfy(popup -> assertThat(popup.getLayoutBounds().getWidth()).isPositive());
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

        Node apply = tileContent("Default, cancel and regular buttons").lookupAll(".button").stream()
                .filter(node -> "Apply".equals(((Button) node).getText())).findFirst().orElseThrow();
        scrollIntoView(apply);
        robot.clickOn(apply);
        // Off macOS (and on Windows) Enter presses the focused button, so
        // with Apply focused it would press Apply: no button has the focus.
        robot.interact(() -> apply.getScene().getRoot().requestFocus());
        assertThat(apply.getScene().getFocusOwner()).as("focus owner").isNotInstanceOf(Button.class);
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

    @Test
    public void text_input_states_are_set_up() {
        for (String name : List.of("TextField", "PasswordField", "TextArea")) {
            select(tree(), sampleItem(ComponentGroup.TEXT_INPUT, name));

            TextInputControl selectedFocused = (TextInputControl) tileContent("Selected text, focused");
            assertThat(selectedFocused.getSelection().getLength()).as(name).isPositive();
            assertThat(hasPseudoClass(selectedFocused, "focused")).as(name).isTrue();
            // Skins draw caret and selection only for a really focused control.
            assertThat(selectedFocused.isFocused()).as(name).isTrue();
            assertThat(tileContent("With text").isFocused()).as(name).isFalse();
            assertThat(hasVisibleSelectionHighlight(selectedFocused)).as(name).isTrue();

            assertThat(((TextInputControl) tileContent("Read-only")).isEditable()).as(name).isFalse();
            assertThat(hasPseudoClass(tileContent("Read-only"), "readonly")).as(name).isTrue();
            assertThat(((TextInputControl) tileContent("Prompt text")).getPromptText()).as(name).isNotEmpty();
        }
    }

    @Test
    public void interactive_text_field_accepts_typing() {
        select(tree(), sampleItem(ComponentGroup.TEXT_INPUT, "TextField"));

        TextField name = robot.lookup(".text-field").queryAll().stream()
                .map(TextField.class::cast)
                .filter(field -> "Your name".equals(field.getPromptText()) && !field.isMouseTransparent())
                .findFirst().orElseThrow();
        // The form may be below the fold, so focus it directly instead of clicking.
        robot.interact(name::requestFocus);
        robot.write("Marcin");
        WaitForAsyncUtils.waitForFxEvents();

        assertThat(name.getText()).isEqualTo("Marcin");
        assertThat(name.isFocused()).isTrue();
        assertThat(name.getScene().getFocusOwner()).isSameAs(name);
    }

    @Test
    public void chooser_popups_are_shown_inline() {
        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "ComboBox"));
        ListView<?> list = (ListView<?>) robot.lookup(".combo-box-popup > .list-view").query();
        assertThat(list.getSelectionModel().getSelectedItem()).isEqualTo("Tahoma");
        assertThat(list.getParent().getParent().getStyleClass()).contains("combo-box", "combo-box-base");
        assertThat(hasPseudoClass(list.getParent().getParent(), "showing")).isTrue();
        assertThat(hasPseudoClass(list, "focused")).isTrue();
        assertThat(list.getWidth()).isGreaterThanOrEqualTo(160);

        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "ChoiceBox"));
        // Same CSS chain as a real popup: choice box > context menu > content.
        Node menuContent = robot.lookup(".context-menu").query();
        assertThat(menuContent.getStyleableParent()).isInstanceOf(ContextMenu.class);
        assertThat(menuContent.getStyleableParent().getStyleableParent().getStyleClass())
                .contains("choice-box");
        assertThat(menuContent.getId()).isEqualTo("choice-box-popup-menu");

        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "ColorPicker"));
        assertThat(robot.lookup(".combo-box-popup > .color-palette-region > .color-palette").tryQuery()).isPresent();

        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "DatePicker"));
        assertThat(robot.lookup(".combo-box-popup > .date-picker-popup").queryAll()).hasSize(3);
        assertThat(robot.lookup(".today").tryQuery()).isPresent();
    }

    @Test
    public void focused_chooser_tiles_pass_focus_to_their_editor() {
        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "Spinner"));
        Spinner<?> spinner = (Spinner<?>) tileContent("Editable, focused");
        assertThat(spinner.isFocused()).isTrue();
        assertThat(spinner.getEditor().isFocused()).isTrue();
        assertThat(hasPseudoClass(part((Parent) tileContent("Up arrow pressed"), "increment-arrow-button"),
                "pressed")).isTrue();

        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "ComboBox"));
        ComboBox<?> editable = (ComboBox<?>) robot.lookup(".sampleTile").queryAll().stream()
                .map(tile -> ((VBox) tile).getChildren().get(1))
                .filter(node -> node instanceof ComboBox<?> c && c.isEditable() && c.isFocused())
                .findFirst().orElseThrow();
        assertThat(editable.getEditor().isFocused()).isTrue();
    }

    @Test
    public void fx98_theme_draws_a_non_collapsible_titled_pane_as_a_group_box() {
        robot.clickOn("Switch to fx98");
        WaitForAsyncUtils.waitForFxEvents();
        // Side by side with the controls module's GroupBox: the same frame,
        // title and content places.
        javafx.scene.control.TitledPane[] pane = new javafx.scene.control.TitledPane[1];
        pl.marcinchwedczuk.fx98.controls.GroupBox[] box = new pl.marcinchwedczuk.fx98.controls.GroupBox[1];
        Stage[] window = new Stage[1];
        robot.interact(() -> {
            box[0] = new pl.marcinchwedczuk.fx98.controls.GroupBox("Startup and Recovery", new Label("System startup"));
            pane[0] = new javafx.scene.control.TitledPane("Startup and Recovery", new Label("System startup"));
            pane[0].setCollapsible(false);
            javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(10, box[0], pane[0]);
            row.setFillHeight(false);
            box[0].setPrefWidth(180);
            pane[0].setPrefWidth(180);
            window[0] = new Stage();
            window[0].setScene(new javafx.scene.Scene(row, 400, 120));
            window[0].show();
        });
        WaitForAsyncUtils.waitForFxEvents();

        java.util.function.Function<Region, List<Object>> geometry = control -> {
            List<Object> parts = new ArrayList<>();
            robot.interact(() -> {
                Node title = control.lookup(".title");
                Node text = title.lookup(".text");
                Node frame = control.lookup(".frame");
                Node content = control instanceof javafx.scene.control.TitledPane tp ? tp.getContent() : ((pl.marcinchwedczuk.fx98.controls.GroupBox) control).getContent();
                Bounds t = control.sceneToLocal(text.localToScene(text.getLayoutBounds()));
                Bounds f = control.sceneToLocal(frame.localToScene(frame.getLayoutBounds()));
                Bounds c = control.sceneToLocal(content.localToScene(content.getLayoutBounds()));
                parts.addAll(List.of("text", t.getMinX(), t.getMinY(), "frame", f.getMinX(), f.getMinY(), f.getWidth(), f.getHeight(),
                        "content", c.getMinX(), c.getMinY(), "size", control.getWidth(), control.getHeight()));
            });
            return parts;
        };
        assertThat(geometry.apply(pane[0])).as("group box TitledPane").isEqualTo(geometry.apply(box[0]));
        assertThat(geometry.apply(pane[0])).as("text and frame").startsWith("text", 8.0, 0.0, "frame", 0.0, 7.0);
        assertThat(hasPseudoClass(pane[0], "group-box")).isTrue();
        assertThat(pane[0].isFocusTraversable()).as("focus traversable").isFalse();

        // Collapsible again: the title bar; and back: the group box, the text
        // not moved by the arrow (gone, but its room kept by TitledPaneSkin).
        robot.interact(() -> pane[0].setCollapsible(true));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(hasPseudoClass(pane[0], "group-box")).isFalse();
        assertThat(pane[0].lookup(".frame").isVisible()).isFalse();
        robot.interact(() -> pane[0].setCollapsible(false));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(geometry.apply(pane[0])).as("group box again").isEqualTo(geometry.apply(box[0]));

        robot.interact(window[0]::close);
        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_theme_lays_out_button_bars_like_windows() {
        robot.clickOn("Switch to fx98");

        // Windows' order on every OS (a bar with the platform's default
        // order), 75px buttons 6px apart, right-aligned.
        select(tree(), sampleItem(ComponentGroup.DIALOGS, "ButtonBar"));
        for (String tile : List.of("Windows order", "Uniform sizes off")) {
            Region bar = (Region) tileContent(tile);
            List<String> buttons = new ArrayList<>();
            robot.interact(() -> {
                List<Node> sorted = new ArrayList<>(bar.lookupAll(".button"));
                sorted.sort(java.util.Comparator.comparingDouble(b -> b.localToScene(b.getLayoutBounds()).getMinX()));
                for (Node b : sorted) {
                    Bounds bb = bar.sceneToLocal(b.localToScene(b.getLayoutBounds()));
                    buttons.add(((Button) b).getText() + " " + (int) bb.getMinX() + " " + (int) bb.getWidth());
                }
            });
            assertThat(buttons).as(tile).containsExactly("OK 62 75", "Cancel 143 75", "Apply 224 75", "Help 305 75");
        }
        // An order the application chose is kept: another OS's order (this
        // OS's own is its default, which fx98 replaces with Windows').
        boolean onLinux = System.getProperty("os.name").toLowerCase().contains("linux");
        String chosenTile = onLinux ? "macOS order" : "Linux order";
        String chosenOrder = onLinux ? javafx.scene.control.ButtonBar.BUTTON_ORDER_MAC_OS : javafx.scene.control.ButtonBar.BUTTON_ORDER_LINUX;
        Region chosen = (Region) tileContent(chosenTile);
        robot.interact(() -> assertThat(((javafx.scene.control.ButtonBar) chosen).getButtonOrder()).isEqualTo(chosenOrder));
        assertThat(chosen.lookupAll(".button").stream()
                .sorted(java.util.Comparator.comparingDouble(b -> b.localToScene(b.getLayoutBounds()).getMinX()))
                .map(b -> ((Button) b).getText()).toList()).as(chosenTile)
                .containsExactlyElementsOf(onLinux ? List.of("Help", "Cancel", "OK", "Apply") : List.of("Help", "Apply", "Cancel", "OK"));

        // A message box (Alert) centres its buttons.
        select(tree(), sampleItem(ComponentGroup.DIALOGS, "Alert"));
        Region alertBar = (Region) tileContent("Confirmation").lookup(".button-bar");
        robot.interact(() -> {
            List<Node> buttons = new ArrayList<>(alertBar.lookupAll(".button"));
            buttons.sort(java.util.Comparator.comparingDouble(b -> b.localToScene(b.getLayoutBounds()).getMinX()));
            Bounds bar = alertBar.localToScene(alertBar.getLayoutBounds());
            Bounds first = buttons.getFirst().localToScene(buttons.getFirst().getLayoutBounds());
            Bounds last = buttons.getLast().localToScene(buttons.getLast().getLayoutBounds());
            assertThat(buttons.stream().map(b -> ((Button) b).getText()).toList()).containsExactly("OK", "Cancel");
            assertThat(Math.abs((first.getMinX() - bar.getMinX()) - (bar.getMaxX() - last.getMaxX())))
                    .as("left and right margins").isLessThanOrEqualTo(1);
        });

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_dialog_buttons_grow_with_their_labels() {
        robot.clickOn("Switch to fx98");
        String longLabel = "Save all the documents";

        // On the page: all as wide as the longest label, or each as its own.
        select(tree(), sampleItem(ComponentGroup.DIALOGS, "ButtonBar"));
        robot.interact(() -> {
            List<Button> uniform = buttonsOf(tileContent("Long label (all as wide)"));
            assertThat(uniform).hasSize(3).allSatisfy(MainWindowIT::assertWholeLabel);
            assertThat(uniform).extracting(Button::getWidth).containsOnly(uniform.getFirst().getWidth());
            assertThat(uniform.getFirst().getWidth()).isGreaterThan(75);

            List<Button> own = buttonsOf(tileContent("Long label, uniform sizes off"));
            assertThat(own).hasSize(3).allSatisfy(MainWindowIT::assertWholeLabel);
            assertThat(own).filteredOn(b -> !b.getText().equals(longLabel)).hasSize(2)
                    .extracting(Button::getWidth).containsOnly(75.0);
        });

        // In a real dialog, narrow enough that the buttons decide its width;
        // also buttons added while it shows, and labels shorter than 75px.
        javafx.scene.control.Alert[] alert = new javafx.scene.control.Alert[1];
        robot.interact(() -> {
            alert[0] = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.NONE, "Quit?",
                    new javafx.scene.control.ButtonType(longLabel, javafx.scene.control.ButtonBar.ButtonData.YES),
                    new javafx.scene.control.ButtonType("No", javafx.scene.control.ButtonBar.ButtonData.NO),
                    javafx.scene.control.ButtonType.CANCEL);
            alert[0].show();
        });
        WaitForAsyncUtils.waitForFxEvents();
        robot.interact(() -> {
            List<Button> buttons = buttonsOf(alert[0].getDialogPane());
            assertThat(buttons).hasSize(3).allSatisfy(MainWindowIT::assertWholeLabel);
            assertThat(buttons).extracting(Button::getWidth).containsOnly(buttons.getFirst().getWidth());
            Region bar = (Region) alert[0].getDialogPane().lookup(".button-bar");
            assertThat(buttons).allSatisfy(b -> {
                Bounds inBar = bar.sceneToLocal(b.localToScene(b.getLayoutBounds()));
                assertThat(inBar.getMinX()).as("left").isGreaterThanOrEqualTo(0);
                assertThat(inBar.getMaxX()).as("right").isLessThanOrEqualTo(bar.getWidth());
            });
        });
        robot.interact(() -> {
            alert[0].getDialogPane().getButtonTypes().setAll(
                    javafx.scene.control.ButtonType.OK, javafx.scene.control.ButtonType.CANCEL);
        });
        WaitForAsyncUtils.waitForFxEvents();
        robot.interact(() -> {
            assertThat(buttonsOf(alert[0].getDialogPane())).hasSize(2)
                    .extracting(Button::getWidth).as("short labels").containsOnly(75.0);
            alert[0].getDialogPane().getButtonTypes().setAll(
                    new javafx.scene.control.ButtonType(longLabel, javafx.scene.control.ButtonBar.ButtonData.OK_DONE));
        });
        WaitForAsyncUtils.waitForFxEvents();
        robot.interact(() -> {
            assertThat(buttonsOf(alert[0].getDialogPane())).as("added while showing").hasSize(1)
                    .allSatisfy(MainWindowIT::assertWholeLabel);
            alert[0].close();
        });
        robot.clickOn("Switch to Modena");
    }

    private static List<Button> buttonsOf(Node bar) {
        return bar.lookupAll(".button").stream().map(Button.class::cast).toList();
    }

    /** The label is drawn whole, without an ellipsis. */
    private static void assertWholeLabel(Labeled button) {
        String drawn = button.getChildrenUnmodifiable().stream()
                .filter(javafx.scene.text.Text.class::isInstance)
                .map(n -> ((javafx.scene.text.Text) n).getText()).findFirst().orElse(null);
        assertThat(drawn).as("the text drawn on a " + button.getWidth() + "px button").isEqualTo(button.getText());
    }

    @Test
    public void window_frame_decorates_a_javafx_dialog_each_time_it_shows() {
        robot.clickOn("Switch to fx98");
        javafx.scene.control.Alert[] alert = new javafx.scene.control.Alert[1];
        pl.marcinchwedczuk.fx98.controls.WindowFrame[] frame = new pl.marcinchwedczuk.fx98.controls.WindowFrame[1];
        robot.interact(() -> {
            alert[0] = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR, "Explorer has caused an error.");
            alert[0].setTitle("Explorer");
            alert[0].setHeaderText(null);
            javafx.scene.control.TextArea details = new javafx.scene.control.TextArea("EXPLORER caused an invalid page fault.");
            details.setPrefRowCount(2);
            alert[0].getDialogPane().setExpandableContent(details);
            frame[0] = pl.marcinchwedczuk.fx98.controls.WindowFrame.decorate(alert[0]);
        });
        Stage stage = (Stage) alert[0].getDialogPane().getScene().getWindow();
        assertThat(stage.getStyle()).as("no shadow").isEqualTo(javafx.stage.StageStyle.TRANSPARENT);

        for (int round = 0; round < 2; round++) {
            robot.interact(alert[0]::show);
            WaitForAsyncUtils.waitForFxEvents();
            robot.interact(() -> {
                assertThat(stage.getScene().getRoot()).isSameAs(frame[0]);
                assertThat(frame[0].getContent()).isSameAs(alert[0].getDialogPane());
                assertThat(frame[0].getTitle()).isEqualTo("Explorer");
                assertThat(stage.getWidth()).as("stage fits the frame")
                        .isEqualTo(frame[0].prefWidth(-1));
            });
            if (round == 0) {
                // The details box: an 11px margin, its whole bevel inside.
                robot.interact(() -> alert[0].getDialogPane().setExpanded(true));
                WaitForAsyncUtils.waitForFxEvents();
                robot.interact(() -> {
                    Region details = (Region) alert[0].getDialogPane().getExpandableContent();
                    Region text = (Region) details.lookup(".scroll-pane");
                    Bounds b = details.sceneToLocal(text.localToScene(text.getLayoutBounds()));
                    assertThat(List.of(b.getMinX(), b.getMinY(), details.getWidth() - b.getMaxX(), details.getHeight() - b.getMaxY()))
                            .containsExactly(13.0, 2.0, 13.0, 2.0);
                    assertThat(stage.getHeight()).as("stage grew with the details")
                            .isEqualTo(frame[0].prefHeight(-1));
                });
                robot.interact(frame[0]::close);
            } else {
                robot.interact(alert[0]::close);
            }
            WaitForAsyncUtils.waitForFxEvents();
            assertThat(stage.isShowing()).isFalse();
            assertThat(frame[0].getContent()).as("pane let go").isNull();
        }
        robot.clickOn("Switch to Modena");
    }

    @Test
    public void illegal_operation_alert_is_laid_out_like_windows_9x() {
        robot.clickOn("Switch to fx98");
        select(tree(), sampleItem(ComponentGroup.DIALOGS, "Alert"));
        for (boolean shown : new boolean[] { false, true }) {
            Region pane = (Region) tileContent(shown ? "Illegal operation (details shown)" : "Illegal operation (details hidden)");
            robot.interact(() -> {
                java.util.Map<String, Bounds> buttons = new java.util.HashMap<>();
                for (Node b : pane.lookupAll(".button")) {
                    buttons.put(((Button) b).getText(), pane.sceneToLocal(b.localToScene(b.getLayoutBounds())));
                }
                Bounds close = buttons.get("Close");
                Bounds details = buttons.get("_Details >>");
                // Stacked on the right, 75x23, Details >> 31px under Close.
                assertThat(List.of(close.getWidth(), close.getHeight(), details.getWidth(), details.getMinX()))
                        .containsExactly(75.0, 23.0, 75.0, close.getMinX());
                assertThat(pane.getWidth() - close.getMaxX()).as("right margin").isEqualTo(11.0);
                assertThat(close.getMinY()).as("top margin").isEqualTo(11.0);
                assertThat(details.getMinY() - close.getMaxY()).isEqualTo(31.0);
                Node detailsButton = pane.lookupAll(".button").stream().filter(b -> ((Button) b).getText().startsWith("_Details")).findFirst().orElseThrow();
                assertThat(detailsButton.isDisabled()).as("Details >> disabled once shown").isEqualTo(shown);
                Node box = pane.lookup(".text-area");
                assertThat(box.getParent().isVisible()).as("details shown").isEqualTo(shown);
                if (shown) {
                    Bounds b = pane.sceneToLocal(box.localToScene(box.getLayoutBounds()));
                    assertThat(List.of(b.getMinX(), b.getMinY() - details.getMaxY(), pane.getWidth() - b.getMaxX()))
                            .containsExactly(11.0, 14.0, 11.0);
                    // Courier New where installed; a fixed-pitch font anyway.
                    javafx.scene.text.Font font = ((javafx.scene.control.TextArea) box).getFont();
                    java.util.function.Function<String, Double> width = str -> {
                        javafx.scene.text.Text t = new javafx.scene.text.Text(str);
                        t.setFont(font);
                        return t.getLayoutBounds().getWidth();
                    };
                    assertThat(width.apply("iiiiiiiiii")).as("fixed pitch").isEqualTo(width.apply("WWWWWWWWWW"));
                    if (javafx.scene.text.Font.getFamilies().contains("Courier New")) {
                        assertThat(font.getFamily()).isEqualTo("Courier New");
                    }
                }
            });
        }
        robot.clickOn("Switch to Modena");
    }

    @Test
    public void fx98_color_picker_palette_picks_the_swatch_under_the_mouse() {
        robot.clickOn("Switch to fx98");
        select(tree(), sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "ColorPicker"));
        javafx.scene.control.ColorPicker picker = (javafx.scene.control.ColorPicker)
                tileContent("Pick a colour").lookup(".color-picker");
        scrollIntoView(picker);
        // Only the swatch: no colour name, before and after a pick.
        double buttonWidth = picker.getWidth();
        assertThat(picker.lookup(".color-picker-label > .text") == null
                || !picker.lookup(".color-picker-label > .text").isVisible()).as("no colour name").isTrue();
        robot.clickOn(picker);
        WaitForAsyncUtils.waitForFxEvents();
        javafx.stage.Window popup = robot.listTargetWindows().stream()
                .filter(w -> w instanceof javafx.stage.PopupWindow && w.isShowing() && w.getScene().getRoot().lookup(".color-palette") != null)
                .findFirst().orElseThrow();
        Node palette = popup.getScene().getRoot().lookup(".color-palette");
        assertThat(palette.lookup(".hyperlink").isVisible()).as("no Custom Color...").isFalse();
        List<Node> squares = new ArrayList<>(palette.lookup("#ColorCustomizerColorGrid").lookupAll(".color-square"));
        robot.interact(() -> {
            Bounds first = squares.get(0).localToScreen(squares.get(0).getLayoutBounds());
            Bounds next = squares.get(1).localToScreen(squares.get(1).getLayoutBounds());
            Bounds below = squares.get(12).localToScreen(squares.get(12).getLayoutBounds());
            // 16px apart, as ColorPalette maps a drag to a swatch.
            assertThat(List.of(first.getWidth(), next.getMinX() - first.getMinX(), below.getMinY() - first.getMinY()))
                    .containsExactly(15.0, 16.0, 16.0);
            assertThat(palette.localToScreen(palette.getLayoutBounds()).getMinX()).as("opens at the left edge")
                    .isEqualTo(picker.localToScreen(picker.getLayoutBounds()).getMinX());
        });

        // A click that moves 2px still picks the swatch it began on.
        Node target = squares.get(2 * 12 + 6);
        Object expected = ((javafx.scene.shape.Rectangle) target.lookup(".color-rect")).getFill();
        Bounds tb = target.localToScreen(target.getLayoutBounds());
        robot.moveTo(new Point2D(tb.getCenterX(), tb.getCenterY()));
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(target.isFocused()).as("the swatch under the mouse is focused (framed)").isTrue();
        assertThat(palette.getParent().lookup(".hover-square").isVisible()).as("no hover square").isFalse();
        robot.press(MouseButton.PRIMARY).moveBy(2, 2).release(MouseButton.PRIMARY);
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(picker.getValue()).isEqualTo(expected);
        assertThat(popup.isShowing()).isFalse();
        assertThat(picker.getWidth()).as("the button keeps its width").isEqualTo(buttonWidth);

        // Inline, hovering a swatch doesn't stretch the tile.
        Node inline = tileContent("Palette (hover a colour)");
        scrollIntoView(inline);
        double width = inline.getLayoutBounds().getWidth();
        robot.moveTo(inline.lookup("#ColorCustomizerColorGrid").lookupAll(".color-square").stream().skip(30).findFirst().orElseThrow());
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(inline.getLayoutBounds().getWidth()).isEqualTo(width);

        robot.clickOn("Switch to Modena");
    }

    @Test
    public void slider_thumb_gets_forced_states() {
        select(tree(), sampleItem(ComponentGroup.VALUE_AND_PROGRESS, "Slider"));

        Node thumb = part((Parent) tileContent("Thumb pressed (dragging)"), "thumb");
        assertThat(hasPseudoClass(thumb, "pressed")).isTrue();
        // Dragging focuses the slider (with the mouse, so no focus cue).
        assertThat(hasPseudoClass(tileContent("Thumb pressed (dragging)"), "focused")).isTrue();
        assertThat(hasPseudoClass(tileContent("Thumb pressed (dragging)"), "focus-visible")).isFalse();
        assertThat(hasPseudoClass(part((Parent) tileContent("Thumb hover"), "thumb"), "hover")).isTrue();
        assertThat(hasPseudoClass(tileContent("Thumb hover"), "hover")).isTrue();
    }

    @Test
    public void simulated_progress_runs_and_stops_with_the_page() throws TimeoutException {
        select(tree(), sampleItem(ComponentGroup.VALUE_AND_PROGRESS, "ProgressBar"));

        ProgressBar bar = robot.lookup(".progress-bar").queryAll().stream()
                .map(ProgressBar.class::cast)
                .filter(b -> b.progressProperty().isBound())
                .findFirst().orElseThrow();
        Button start = robot.lookup(".button").queryAll().stream()
                .map(Button.class::cast)
                .filter(b -> "_Start".equals(b.getText()))
                .findFirst().orElseThrow();

        robot.interact(start::fire);
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS, () -> bar.getProgress() > 0);

        // Leaving the page stops the animation.
        select(tree(), sampleItem(ComponentGroup.VALUE_AND_PROGRESS, "Slider"));
        double afterLeaving = bar.getProgress();
        WaitForAsyncUtils.sleep(300, TimeUnit.MILLISECONDS);
        assertThat(bar.getProgress()).isEqualTo(afterLeaving);
    }

    @Test
    public void list_like_controls_show_hover_and_editing_rows() throws TimeoutException {
        select(tree(), sampleItem(ComponentGroup.LISTS_TREES_AND_TABLES, "ListView"));
        ListView<?> hoverList = (ListView<?>) tileContent("Hover row");
        assertThat(cellsWithPseudoClass(hoverList, ".list-cell", "hover")).containsExactly(1);

        ListView<?> editingList = (ListView<?>) tileContent("Editing a cell");
        TextField editor = (TextField) editingList.lookup(".text-field-list-cell .text-field");
        assertThat(editor).isNotNull();
        assertThat(editor.isFocused()).isTrue();
        assertThat(editor.getSelectedText()).isEqualTo(editor.getText());

        select(tree(), sampleItem(ComponentGroup.LISTS_TREES_AND_TABLES, "TableView"));
        TableView<?> hoverTable = (TableView<?>) tileContent("Hover row");
        assertThat(cellsWithPseudoClass(hoverTable, ".table-row-cell", "hover")).containsExactly(1);

        // Column headers exist only after layout, so their state is forced after a pulse.
        Node pressedTable = tileContent("Column header pressed");
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
                () -> hasPseudoClass(firstColumnHeader(pressedTable), "pressed"));
        assertThat(firstColumnHeader(pressedTable).getLayoutBounds().getWidth()).isPositive();
        assertThat(hasPseudoClass(firstColumnHeader(tileContent("Selection, table not focused")), "pressed"))
                .isFalse();
        assertThat(hasPseudoClass(pressedTable, "focused")).isTrue();

        // While a cell is edited, the editor has focus, not the list.
        assertThat(hasPseudoClass(editingList, "focused")).isFalse();
    }

    @Test
    public void tab_never_moves_focus_into_frozen_tiles() {
        for (TreeItem<Object> item : List.of(
                sampleItem(ComponentGroup.LISTS_TREES_AND_TABLES, "ListView"),
                sampleItem(ComponentGroup.LISTS_TREES_AND_TABLES, "TreeView"),
                sampleItem(ComponentGroup.LISTS_TREES_AND_TABLES, "TableView"),
                sampleItem(ComponentGroup.CHOOSERS_AND_PICKERS, "Spinner"))) {
            String name = String.valueOf(item.getValue());
            select(tree(), item);
            robot.interact(() -> tree().requestFocus());
            for (int i = 0; i < 40; i++) {
                robot.type(KeyCode.TAB);
                Node owner = tree().getScene().getFocusOwner();
                assertThat(owner == null || !isInsideFrozenTile(owner))
                        .as("%s: Tab #%d moved focus into a frozen tile: %s", name, i + 1, owner).isTrue();
            }
        }
    }

    @Test
    public void nothing_in_a_frozen_tile_is_focus_traversable_on_any_page() {
        for (ComponentGroup group : ComponentGroup.values()) {
            for (var sample : ComponentCatalog.samplesOf(group)) {
                select(tree(), sampleItem(group, sample.name()));
                WaitForAsyncUtils.waitForFxEvents();
                List<Node> traversable = robot.lookup(node -> node.isFocusTraversable()
                        && isInsidePreview(node) && isInsideFrozenTile(node)).queryAll().stream().toList();
                assertThat(traversable).as("traversable nodes in frozen tiles of " + sample.name()).isEmpty();
            }
        }
    }

    @Test
    public void menu_rows_get_highlight_and_submenu_states() throws TimeoutException {
        select(tree(), sampleItem(ComponentGroup.MENUS, "MenuItem"));
        Node highlighted = tileContent("Highlighted (hover)");
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
                () -> hasPseudoClass(highlighted.lookup("#copy"), "focused"));
        assertThat(highlighted.lookup("#copy").getStyleClass()).contains("menu-item");
        assertThat(highlighted.lookupAll(".menu-item").stream()
                .filter(row -> hasPseudoClass(row, "focused"))).hasSize(1);

        Node mnemonics = tileContent("Mnemonics shown (Alt held)");
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
                () -> hasPseudoClass(mnemonics.lookup("#paste > .label"), "show-mnemonics"));

        select(tree(), sampleItem(ComponentGroup.MENUS, "Menu"));
        Node open = tileContent("Submenu, open");
        // An open submenu's row is selected (not :showing) and has the "showing" style class.
        WaitForAsyncUtils.waitFor(5, TimeUnit.SECONDS,
                () -> hasPseudoClass(open.lookup("#send-to"), "selected"));
        assertThat(open.lookup("#send-to").getStyleClass()).contains("showing");
        assertThat(open.lookupAll(".context-menu").stream().filter(n -> n instanceof Region)).hasSize(2);
    }

    @Test
    public void menu_bar_dropdown_has_the_css_ancestors_of_a_real_one() throws TimeoutException {
        select(tree(), sampleItem(ComponentGroup.MENUS, "MenuBar"));

        // Only the live bar is a real MenuBar: real ones listen to keys on the whole window.
        assertThat(robot.lookup(".menu-bar").queryAll().stream().filter(n -> n instanceof MenuBar)).hasSize(1);

        List<Node> buttons = List.copyOf(
                tileContent("\"File\" highlighted (hover, Alt or F10)").lookupAll(".menu-bar > .container > .menu-button"));
        assertThat(buttons).hasSize(4);
        assertThat(hasPseudoClass(buttons.get(0), "hover")).isTrue();
        assertThat(hasPseudoClass(buttons.get(1), "hover")).isFalse();

        Node fileOpen = tileContent("\"File\" menu open, \"Recent Files\" highlighted");
        Node dropdown = fileOpen.lookupAll(".context-menu").stream()
                .filter(node -> node instanceof Region).findFirst().orElseThrow();
        Styleable owner = dropdown.getStyleableParent().getStyleableParent();
        assertThat(owner.getStyleClass()).contains("menu-button", "menu");
        assertThat(hasPseudoClass((Node) owner, "showing")).isTrue();
        assertThat(hasPseudoClass((Node) owner, "focused")).isFalse();
        assertThat(owner.getStyleableParent().getStyleClass()).contains("container");
        assertThat(owner.getStyleableParent().getStyleableParent().getStyleClass()).contains("menu-bar");
    }

    @Test
    public void container_parts_get_forced_states() throws TimeoutException {
        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "TabPane"));
        Node tabs = tileContent("Unselected tab hover");
        WaitForAsyncUtils.waitForFxEvents();
        List<Node> headers = List.copyOf(tabs.lookupAll(".tab"));
        assertThat(headers).hasSize(3);
        assertThat(hasPseudoClass(headers.get(1), "hover")).isTrue();
        assertThat(hasPseudoClass(headers.get(1), "selected")).isFalse();
        Node close = tileContent("Close button hover");
        assertThat(hasPseudoClass(close.lookup(".tab-close-button"), "hover")).isTrue();
        assertThat(hasPseudoClass(close.lookup(".tab"), "hover")).isTrue();

        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "Pagination"));
        List<Node> pages = List.copyOf(tileContent("Page button hover").lookupAll(".number-button"));
        assertThat(pages).hasSizeGreaterThan(2);
        assertThat(hasPseudoClass(pages.get(2), "hover")).isTrue();
        assertThat(hasPseudoClass(pages.get(1), "hover")).isFalse();

        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "SplitPane"));
        assertThat(hasPseudoClass(part((Parent) tileContent("Divider hover"), "split-pane-divider"),
                "hover")).isTrue();

        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "ScrollBar"));
        assertThat(hasPseudoClass(part((Parent) tileContent("Arrow button pressed"), "increment-button"),
                "pressed")).isTrue();
        assertThat(hasPseudoClass(part((Parent) tileContent("Thumb pressed (dragging)"), "thumb"),
                "pressed")).isTrue();

        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "TitledPane"));
        assertThat(hasPseudoClass(part((Parent) tileContent("Title hover"), "title"), "hover")).isTrue();

        select(tree(), sampleItem(ComponentGroup.CONTAINERS_AND_SCROLLING, "ToolBar"));
        Node narrow = tileContent("Too narrow (overflow button)");
        assertThat(narrow.lookup(".tool-bar-overflow-button").isVisible()).isTrue();
    }

    @Test
    public void inline_dialog_panes_have_no_window_wide_default_or_cancel_buttons() {
        for (String page : List.of("Alert", "DialogPane", "ChoiceDialog", "TextInputDialog", "ButtonBar")) {
            select(tree(), sampleItem(ComponentGroup.DIALOGS, page));
            List<Button> buttons = robot.lookup(".button")
                    .match(node -> isInsidePreview(node) && isInsideFrozenTile(node)).queryAllAs(Button.class)
                    .stream().toList();
            assertThat(buttons).as(page).isNotEmpty();
            assertThat(buttons).as(page).noneMatch(b -> b.isDefaultButton() || b.isCancelButton());
            assertThat(buttons).as(page).anyMatch(b -> hasPseudoClass(b, "default"));
        }

        select(tree(), sampleItem(ComponentGroup.DIALOGS, "Alert"));
        Node error = tileContent("Error");
        assertThat(error.getStyleClass()).contains("dialog-pane", "alert", "error");

        select(tree(), sampleItem(ComponentGroup.DIALOGS, "DialogPane"));
        assertThat(hasPseudoClass(tileContent("With header"), "header")).isTrue();
        assertThat(hasPseudoClass(tileContent("Content only"), "no-header")).isTrue();
    }

    @Test
    public void tooltips_and_charts_render_inline() {
        select(tree(), sampleItem(ComponentGroup.LABELS_AND_DECORATION, "Tooltip"));
        Node tip = tileContent("Short");
        assertThat(tip.getStyleClass()).contains("tooltip");
        assertThat(tip.getLayoutBounds().getWidth()).isGreaterThan(0);
        assertThat(((Label) tip).fontProperty().isBound()).as("theme fonts must reach it").isFalse();

        select(tree(), sampleItem(ComponentGroup.LABELS_AND_DECORATION, "Label"));
        assertThat(robot.lookup(".label").queryAllAs(Label.class).stream()
                .filter(label -> isInsideFrozenTile(label) && label.getLabelFor() != null))
                .as("frozen labels with labelFor register window-wide mnemonics").isEmpty();

        select(tree(), sampleItem(ComponentGroup.CHARTS, "BarChart"));
        // Legend symbols are .chart-bar too.
        assertThat(tileContent("Normal").lookupAll(".chart-bar").stream()
                .filter(bar -> !isInsideLegend(bar))).hasSize(12);
        select(tree(), sampleItem(ComponentGroup.CHARTS, "PieChart"));
        assertThat(tileContent("Normal").lookupAll(".chart-pie").stream()
                .filter(slice -> !isInsideLegend(slice))).hasSize(4);
    }

    private static boolean isInsideLegend(Node node) {
        for (Node n = node; n != null; n = n.getParent()) {
            if (n.getStyleClass().contains("chart-legend")) {
                return true;
            }
        }
        return false;
    }

    private TreeView<Object> tree() {
        @SuppressWarnings("unchecked")
        TreeView<Object> tree = robot.lookup(".tree-view").queryAs(TreeView.class);
        return tree;
    }

    private void select(TreeView<Object> tree, TreeItem<Object> item) {
        robot.interact(() -> {
            tree.getSelectionModel().select(item);
            // Run CSS and layout now rather than waiting for a pulse.
            tree.getScene().getRoot().applyCss();
            tree.getScene().getRoot().layout();
        });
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

    /** Scrolls the sample page so that the node (e.g. in the interactive section at the bottom) is visible. */
    private void scrollIntoView(Node node) {
        robot.interact(() -> {
            for (Node n = node.getParent(); n != null; n = n.getParent()) {
                if (n instanceof javafx.scene.control.ScrollPane scroll) {
                    double contentHeight = scroll.getContent().getLayoutBounds().getHeight();
                    double viewport = scroll.getViewportBounds().getHeight();
                    double y = scroll.getContent().sceneToLocal(node.localToScene(0, 0)).getY();
                    scroll.setVvalue(Math.min(1, Math.max(0, (y - 20) / Math.max(1, contentHeight - viewport))));
                    break;
                }
            }
        });
        WaitForAsyncUtils.waitForFxEvents();
    }

    private Node tileContent(String caption) {
        Optional<Node> content = robot.lookup(".sampleTile").queryAll().stream()
                .map(VBox.class::cast)
                .filter(tile -> ((Labeled) tile.getChildren().get(0)).getText().equals(caption))
                .map(tile -> tile.getChildren().get(1))
                .findFirst();
        return content.orElseThrow(() -> new AssertionError("No tile: " + caption));
    }

    /** The skin draws the selection as a filled Path with no stroke. */
    private static boolean hasVisibleSelectionHighlight(Node control) {
        return control.lookupAll("*").stream()
                .filter(node -> node instanceof Path)
                .map(Path.class::cast)
                .anyMatch(path -> path.getStroke() == null && path.isVisible()
                        && !path.getElements().isEmpty());
    }

    private static Node part(Parent control, String styleClass) {
        return control.getChildrenUnmodifiable().stream()
                .filter(child -> child.getStyleClass().contains(styleClass))
                .findFirst().orElseThrow(() -> new AssertionError("No part ." + styleClass));
    }

    /** Indices of the filled cells of a virtualized control that have a pseudo-class. */
    private static List<Integer> cellsWithPseudoClass(Node control, String cellSelector, String pseudoClass) {
        return control.lookupAll(cellSelector).stream()
                .map(IndexedCell.class::cast)
                .filter(cell -> !cell.isEmpty() && cell.isVisible() && hasPseudoClass(cell, pseudoClass))
                .map(IndexedCell::getIndex)
                .toList();
    }

    private static Node firstColumnHeader(Node table) {
        return table.lookupAll(".column-header").stream()
                .filter(node -> node instanceof TableColumnHeader header && header.getTableColumn() != null)
                .findFirst().orElseThrow();
    }

    /** Frozen tile content is mouse transparent, unlike live tiles. */
    private static boolean isInsideFrozenTile(Node node) {
        for (Node n = node; n != null; n = n.getParent()) {
            if (n.isMouseTransparent() && n.getParent() != null
                    && n.getParent().getStyleClass().contains("sampleTile")) {
                return true;
            }
        }
        return false;
    }

    private static boolean isInsidePreview(Node node) {
        for (Node n = node; n != null; n = n.getParent()) {
            if (n.getStyleClass().contains("previewScroll")) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasPseudoClass(Node node, String name) {
        return node.getPseudoClassStates().contains(PseudoClass.getPseudoClass(name));
    }
}
