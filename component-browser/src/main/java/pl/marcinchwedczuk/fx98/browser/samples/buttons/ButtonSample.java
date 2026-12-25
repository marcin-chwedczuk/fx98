package pl.marcinchwedczuk.fx98.browser.samples.buttons;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.defaultLook;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focusedByMouse;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.pressedWithKeyboard;
import static pl.marcinchwedczuk.fx98.browser.samples.MnemonicPreview.showingMnemonics;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.pressed;

public class ButtonSample implements ComponentSample {
    @Override
    public String name() {
        return "Button";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Button.class);

        page.states()
                .tile("Normal", button())
                .tile("Hover", hovered(button()))
                .tile("Pressed (mouse)", pressed(button()))
                .tile("Pressed (Space key)", pressedWithKeyboard(button()))
                .tile("Pressed, no focus (Calculator)", pressedWithoutFocus(button()))
                .tile("Focused (keyboard)", focused(button()))
                .tile("Focused (mouse, no cue)", focusedByMouse(button()))
                .tile("Default", defaultLook(button()))
                .tile("Default + focused", focused(defaultLook(button())))
                .tile("Disabled", disabled(button()))
                .tile("Disabled default", disabled(defaultLook(button())));

        Button iconOnly = new Button(null, new FontIcon(FontAwesomeSolid.TRASH));
        Button iconTop = new Button("Print", new FontIcon(FontAwesomeSolid.PRINT));
        iconTop.setContentDisplay(ContentDisplay.TOP);
        Button multiLine = new Button("A button with a long label that wraps");
        multiLine.setWrapText(true);
        multiLine.setMaxWidth(140);
        Button truncated = new Button("A label too long to fit");
        truncated.setMaxWidth(100);

        page.variants()
                .tile("With icon", new Button("Open", new FontIcon(FontAwesomeSolid.FOLDER_OPEN)))
                .tile("Icon only", iconOnly)
                .tile("Icon on top", iconTop)
                .tile("Wrapped text", multiLine)
                .tile("Truncated text", truncated)
                .tile("Disabled with icon", disabled(new Button("Open", new FontIcon(FontAwesomeSolid.FOLDER_OPEN))));

        Button saveAs = new Button("Save _As...");
        page.states("Mnemonics (Alt held)")
                .tile("Mnemonic", showingMnemonics(new Button("_Save")))
                .tile("Mnemonic inside the text", showingMnemonics(saveAs))
                .tile("Default, mnemonic", showingMnemonics(defaultLook(new Button("_Yes"))))
                .tile("Focused, mnemonic", showingMnemonics(focused(new Button("_No"))))
                .tile("Pressed, mnemonic", showingMnemonics(pressed(new Button("_Cancel"))))
                .tile("Disabled, mnemonic", showingMnemonics(disabled(new Button("_Delete"))))
                .tile("Icon and mnemonic", showingMnemonics(new Button("_Open", new FontIcon(FontAwesomeSolid.FOLDER_OPEN))))
                .tile("Mnemonic on a descender letter", showingMnemonics(new Button("_Quit")));

        page.interactive()
                .tile("Default, cancel and regular buttons", dialogButtons())
                .tile("Calculator keys (they never take the focus)", calculatorKeys());

        return page.build();
    }

    private static Button button() {
        return new Button("Button");
    }

    /**
     * Mouse button held down on a button that doesn't take the focus: armed,
     * pressed and hovered, without the black frame of a focused button.
     */
    private static Button pressedWithoutFocus(Button button) {
        button.setFocusTraversable(false);
        button.arm();
        return hovered((Button) ForcedState.pressedPart(button));
    }

    /** Calculator's keypad: its buttons hand the focus back, so they press without the black frame. */
    private static Node calculatorKeys() {
        TextField display = new TextField();
        display.setEditable(false);
        display.setAlignment(Pos.CENTER_RIGHT);
        display.setPrefColumnCount(12);

        // The digits typed so far; Calculator shows whole numbers with a trailing point.
        StringBuilder entry = new StringBuilder("0");
        Runnable show = () -> display.setText(entry.indexOf(".") >= 0 ? entry.toString() : entry + ".");
        show.run();

        GridPane keys = new GridPane(4, 4);
        String[][] rows = { {"7", "8", "9"}, {"4", "5", "6"}, {"1", "2", "3"}, {"0", ".", "C"} };
        for (int r = 0; r < rows.length; r++) {
            for (int c = 0; c < rows[r].length; c++) {
                String key = rows[r][c];
                Button button = new Button(key);
                button.setFocusTraversable(false);
                button.setPrefSize(36, 29);
                button.setOnAction(e -> {
                    if (key.equals("C")) {
                        entry.replace(0, entry.length(), "0");
                    } else if (key.equals(".")) {
                        if (entry.indexOf(".") < 0) {
                            entry.append('.');
                        }
                    } else if (entry.toString().equals("0")) {
                        entry.replace(0, 1, key);
                    } else {
                        entry.append(key);
                    }
                    show.run();
                });
                keys.add(button, c, r);
            }
        }
        return new VBox(6, display, keys);
    }

    private static Node dialogButtons() {
        Label status = new Label("Click a button, or press Enter / Esc.");

        Button ok = new Button("OK");
        ok.setDefaultButton(true);
        ok.setOnAction(e -> status.setText("OK clicked"));

        Button cancel = new Button("Cancel");
        cancel.setCancelButton(true);
        cancel.setOnAction(e -> status.setText("Cancel clicked"));

        Button apply = new Button("Apply");
        apply.setOnAction(e -> status.setText("Apply clicked"));

        HBox buttons = new HBox(6, ok, cancel, apply);
        return new VBox(8, buttons, status);
    }
}
