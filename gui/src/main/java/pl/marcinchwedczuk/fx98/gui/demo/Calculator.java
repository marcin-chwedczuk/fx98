package pl.marcinchwedczuk.fx98.gui.demo;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;

import static pl.marcinchwedczuk.fx98.gui.demo.DemoMenus.check;
import static pl.marcinchwedczuk.fx98.gui.demo.DemoMenus.item;
import static pl.marcinchwedczuk.fx98.gui.demo.DemoMenus.menu;

/**
 * Windows' Calculator in its Standard view, look only: the display, the
 * memory column with its indicator box, Backspace, CE and C, and the keys
 * in blue (numbers and functions) and red (operators and memory), as
 * Windows colours them. The keys do nothing; the display keeps "0.".
 */
final class Calculator {
    static final String TITLE = "Calculator";
    static final double CLIENT_WIDTH = 260;
    static final double CLIENT_HEIGHT = 206;
    static final double MENU_HEIGHT = 19;
    static final double WIDTH = CLIENT_WIDTH + 6;
    static final double HEIGHT = CLIENT_HEIGHT + MENU_HEIGHT + 25;

    // Keys are 36x29 on a 39x33 grid; the memory column stands apart.
    private static final double KEY_W = 36, KEY_H = 29, STEP_X = 39, STEP_Y = 33;
    private static final double MEMORY_X = 11, KEYS_X = 57, TOP_ROW_Y = 36;

    private Calculator() { }

    static MdiWindow create() {
        DialogPage keys = new DialogPage();
        keys.getStyleClass().add("calculator");
        keys.setPrefSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        keys.setMinSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        keys.setMaxSize(CLIENT_WIDTH, CLIENT_HEIGHT);

        // The display: white, right-aligned, unchanged by typing.
        TextField display = new TextField("0.");
        display.getStyleClass().add("calculator-display");
        display.setAlignment(Pos.CENTER_RIGHT);
        display.setTextFormatter(new TextFormatter<String>(change -> change.isContentChange() ? null : change));
        display.setFocusTraversable(false);
        keys.at(display, MEMORY_X, 6, KEYS_X + 4 * STEP_X + KEY_W - MEMORY_X, 21);

        // The memory indicator (empty: nothing stored), then Backspace, CE, C.
        Region memory = new Region();
        memory.getStyleClass().add("memory-indicator");
        keys.at(memory, MEMORY_X + 3, TOP_ROW_Y + 2, KEY_W - 6, KEY_H - 4);
        double wide = (4 * STEP_X + KEY_W - 2 * 3) / 3;
        String[] top = { "Backspace", "CE", "C" };
        for (int i = 0; i < top.length; i++) {
            keys.at(key(top[i], false), KEYS_X + i * (wide + 3), TOP_ROW_Y, wide, KEY_H);
        }

        String[] memoryKeys = { "MC", "MR", "MS", "M+" };
        String[][] rows = {
                { "7", "8", "9", "/", "sqrt" },
                { "4", "5", "6", "*", "%" },
                { "1", "2", "3", "-", "1/x" },
                { "0", "+/-", ".", "+", "=" } };
        for (int r = 0; r < rows.length; r++) {
            double y = TOP_ROW_Y + (r + 1) * STEP_Y;
            keys.at(key(memoryKeys[r], false), MEMORY_X, y, KEY_W, KEY_H);
            for (int c = 0; c < rows[r].length; c++) {
                String text = rows[r][c];
                boolean blue = c < 3 || c == 4 && !text.equals("=");
                keys.at(key(text, blue), KEYS_X + c * STEP_X, y, KEY_W, KEY_H);
            }
        }

        MdiWindow window = new MdiWindow(TITLE, new BorderPane(keys, menuBar(), null, null, null));
        window.setIcon(DialogIcons.calculator16().icon());
        window.setSizable(false);
        window.setMaximizable(false);
        window.setBounds(120, 90, WIDTH, HEIGHT);
        return window;
    }

    private static Button key(String text, boolean blue) {
        Button key = new Button(text);
        key.getStyleClass().add(blue ? "blue-key" : "red-key");
        key.setFocusTraversable(false);
        return key;
    }

    private static MenuBar menuBar() {
        ToggleGroup view = new ToggleGroup();
        RadioMenuItem scientific = new RadioMenuItem("S_cientific");
        RadioMenuItem standard = new RadioMenuItem("S_tandard");
        for (RadioMenuItem item : new RadioMenuItem[] { scientific, standard }) {
            item.setMnemonicParsing(true);
            item.setToggleGroup(view);
        }
        standard.setSelected(true);
        Menu edit = menu("_Edit", item("_Copy", "Ctrl+C"), item("_Paste", "Ctrl+V"));
        Menu viewMenu = menu("_View", scientific, standard, new SeparatorMenuItem(), check("_Digit grouping", false));
        Menu help = menu("_Help", item("_Help Topics"), new SeparatorMenuItem(), item("_About Calculator"));
        return MenuMnemonics.alwaysShown(new MenuBar(edit, viewMenu, help));
    }
}
