package pl.marcinchwedczuk.fx98.browser.demo;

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

import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.check;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.item;
import static pl.marcinchwedczuk.fx98.browser.demo.DemoMenus.menu;

/**
 * Windows' Calculator in its Standard view, look only: the display, the
 * memory column with its indicator box, Backspace, CE and C, and the keys
 * in blue (numbers and functions) and red (operators and memory), as
 * Windows colours them (measured on Windows Me, with a comma for the
 * decimal point as in the reference's locale). The keys do nothing; the
 * display keeps "0,".
 */
final class Calculator {
    static final String TITLE = "Calculator";
    static final double CLIENT_WIDTH = 254;
    static final double CLIENT_HEIGHT = 208;
    static final double MENU_HEIGHT = 19;
    static final double WIDTH = CLIENT_WIDTH + 6;
    static final double HEIGHT = CLIENT_HEIGHT + MENU_HEIGHT + 25;

    // Keys are 36x28, 39px apart; rows at Windows' rounding of dialog units.
    private static final double KEY_W = 36, KEY_H = 28, STEP_X = 39;
    private static final double MEMORY_X = 8, KEYS_X = 54, TOP_ROW_Y = 38;
    private static final double[] ROWS_Y = { 74, 107, 139, 172 };

    private Calculator() { }

    static MdiWindow create() {
        DialogPage keys = new DialogPage();
        keys.getStyleClass().add("calculator");
        keys.setPrefSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        keys.setMinSize(CLIENT_WIDTH, CLIENT_HEIGHT);
        keys.setMaxSize(CLIENT_WIDTH, CLIENT_HEIGHT);

        // The display: white, right-aligned, unchanged by typing.
        TextField display = new TextField("0,");
        display.getStyleClass().add("calculator-display");
        display.setAlignment(Pos.CENTER_RIGHT);
        display.setTextFormatter(new TextFormatter<String>(change -> change.isContentChange() ? null : change));
        display.setFocusTraversable(false);
        keys.at(display, MEMORY_X, 2, 239, 23);

        // The memory indicator (empty: nothing stored), then Backspace, CE, C.
        Region memory = new Region();
        memory.getStyleClass().add("memory-indicator");
        keys.at(memory, 12, 39, 27, 26);
        keys.at(key("Backspace", false), KEYS_X, TOP_ROW_Y, 63, KEY_H);
        keys.at(key("CE", false), 120, TOP_ROW_Y, 62, KEY_H);
        keys.at(key("C", false), 185, TOP_ROW_Y, 62, KEY_H);

        String[] memoryKeys = { "MC", "MR", "MS", "M+" };
        String[][] rows = {
                { "7", "8", "9", "/", "sqrt" },
                { "4", "5", "6", "*", "%" },
                { "1", "2", "3", "-", "1/x" },
                { "0", "+/-", ",", "+", "=" } };
        for (int r = 0; r < rows.length; r++) {
            double y = ROWS_Y[r];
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
