package pl.marcinchwedczuk.fx98.gui.samples.containers;

import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Separator;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToolBar;
import javafx.scene.control.Tooltip;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.gui.samples.ForcedState;
import pl.marcinchwedczuk.fx98.gui.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.onDescendant;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.pressed;

public class ToolBarSample implements ComponentSample {
    @Override
    public String name() {
        return "ToolBar";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ToolBar.class)
                .note("Windows 2000 toolbar buttons are flat: they show a raised edge only under the "
                        + "mouse and look pushed in while pressed or toggled on. They never show focus, "
                        + "but JavaFX toolbar buttons take it, so the theme must hide it under .tool-bar. "
                        + "Vertical separators in a toolbar come from modena's "
                        + ".tool-bar > .container > .separator rule; a full theme must repeat it.");

        page.states()
                .tile("Normal", toolBar(-1, -1))
                .tile("Button hover", toolBar(1, -1))
                .tile("Button pressed", toolBar(-1, 1))
                .tile("Toggled button hover", onDescendant(toolBar(-1, -1), ".toggle-button",
                        ForcedState::hovered))
                .tile("Disabled button", disabledButton(toolBar(-1, -1), 2))
                .tile("Too narrow (overflow button)", narrow(toolBar(-1, -1)))
                .tile("Overflow button hover", onDescendant(narrow(toolBar(-1, -1)),
                        ".tool-bar-overflow-button", ForcedState::hovered))
                .tile("Disabled", disabled(toolBar(-1, -1)));

        page.variants()
                .tile("Vertical", vertical(toolBar(-1, -1)))
                .tile("Buttons with text", textButtons())
                .tile("With a combo box", withCombo());

        page.interactive()
                .tile("Explorer toolbar", explorerBar());

        return page.build();
    }

    /**
     * Back, Forward, Up | Cut, Copy, Paste | Folders (toggle, on).
     *
     * @param hoverIndex   button to show hovered, or -1
     * @param pressedIndex button to show pressed, or -1
     */
    private static ToolBar toolBar(int hoverIndex, int pressedIndex) {
        Button[] buttons = {
                icon(FontAwesomeSolid.ARROW_LEFT), icon(FontAwesomeSolid.ARROW_RIGHT), icon(FontAwesomeSolid.LEVEL_UP_ALT),
                icon(FontAwesomeSolid.CUT), icon(FontAwesomeSolid.COPY), icon(FontAwesomeSolid.PASTE)
        };
        if (hoverIndex >= 0) {
            hovered(buttons[hoverIndex]);
        }
        if (pressedIndex >= 0) {
            pressed(buttons[pressedIndex]);
        }
        ToggleButton folders = new ToggleButton(null, new FontIcon(FontAwesomeSolid.FOLDER));
        folders.setSelected(true);
        return new ToolBar(buttons[0], buttons[1], buttons[2], new Separator(),
                buttons[3], buttons[4], buttons[5], new Separator(), folders);
    }

    private static Button icon(FontAwesomeSolid icon) {
        return new Button(null, new FontIcon(icon));
    }

    private static ToolBar disabledButton(ToolBar bar, int index) {
        bar.getItems().get(index).setDisable(true);
        return bar;
    }

    private static ToolBar narrow(ToolBar bar) {
        bar.setPrefWidth(150);
        bar.setMaxWidth(150);
        return bar;
    }

    private static ToolBar vertical(ToolBar bar) {
        bar.setOrientation(Orientation.VERTICAL);
        return bar;
    }

    private static ToolBar textButtons() {
        return new ToolBar(
                new Button("Back", new FontIcon(FontAwesomeSolid.ARROW_LEFT)),
                new Button("Search", new FontIcon(FontAwesomeSolid.SEARCH)),
                new Separator(),
                new Button("History", new FontIcon(FontAwesomeSolid.HISTORY)));
    }

    private static ToolBar withCombo() {
        ComboBox<String> address = new ComboBox<>();
        address.getItems().addAll("C:\\", "C:\\WINNT", "C:\\Program Files");
        address.getSelectionModel().select(1);
        address.setEditable(true);
        address.setPrefWidth(150);
        return new ToolBar(new Button("Address"), address, new Button("Go"));
    }

    private static Node explorerBar() {
        ToolBar bar = toolBar(-1, -1);
        String[] tips = { "Back", "Forward", "Up", "Cut", "Copy", "Paste" };
        for (int i = 0; i < tips.length; i++) {
            ((Button) bar.getItems().get(i < 3 ? i : i + 1)).setTooltip(new Tooltip(tips[i]));
        }
        return bar;
    }
}
