package pl.marcinchwedczuk.fx98.gui.samples.buttons;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.gui.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.defaultLook;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.focusedByMouse;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.pressedWithKeyboard;
import static pl.marcinchwedczuk.fx98.gui.samples.MnemonicPreview.showingMnemonics;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.pressed;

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
                .tile("Default, cancel and regular buttons", dialogButtons());

        return page.build();
    }

    private static Button button() {
        return new Button("Button");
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
