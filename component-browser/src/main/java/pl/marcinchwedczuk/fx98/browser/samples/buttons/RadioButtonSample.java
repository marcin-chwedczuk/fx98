package pl.marcinchwedczuk.fx98.browser.samples.buttons;

import javafx.geometry.NodeOrientation;
import javafx.scene.Node;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;
import pl.marcinchwedczuk.fx98.browser.samples.MnemonicPreview;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.pressed;

public class RadioButtonSample implements ComponentSample {
    @Override
    public String name() {
        return "RadioButton";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), RadioButton.class);

        page.states()
                .tile("Unselected", radio(false))
                .tile("Selected", radio(true))
                .tile("Hover", hovered(radio(false)))
                .tile("Pressed", pressed(radio(false)))
                .tile("Pressed selected", pressed(radio(true)))
                .tile("Focused", focused(radio(false)))
                .tile("Focused selected", focused(radio(true)))
                .tile("Disabled", disabled(radio(false)))
                .tile("Disabled selected", disabled(radio(true)));

        page.states("Mnemonics (Alt held)")
                .tile("Mnemonic", mnemonic(radio("_Small", false)))
                .tile("Selected, mnemonic", mnemonic(radio("_Medium", true)))
                .tile("Mnemonic inside the text", mnemonic(radio("Extra _large", false)))
                .tile("Focused, mnemonic", mnemonic(focused(radio("_Restart the computer?", true))))
                .tile("Pressed, mnemonic", mnemonic(pressed(radio("_Shut down", false))))
                .tile("Disabled, mnemonic", mnemonic(disabled(radio("Stand _by", false))));

        RadioButton wrapped = new RadioButton("An option with a long label that wraps to the next line");
        wrapped.setWrapText(true);
        wrapped.setMaxWidth(160);
        page.variants()
                .tile("Wrapped text", wrapped)
                .tile("Right-to-left", rightToLeft(radio(true)));

        page.interactive()
                .tile("Toggle group", group("Small", "Medium", "Large"))
                .tile("Group with a disabled option", groupWithDisabled());

        return page.build();
    }

    private static RadioButton radio(boolean selected) {
        RadioButton radio = new RadioButton("Option");
        radio.setSelected(selected);
        return radio;
    }

    private static RadioButton radio(String text, boolean selected) {
        RadioButton radio = new RadioButton(text);
        radio.setSelected(selected);
        return radio;
    }

    private static Node mnemonic(RadioButton radio) {
        return MnemonicPreview.showingMnemonics(radio);
    }

    private static RadioButton rightToLeft(RadioButton radio) {
        radio.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        return radio;
    }

    private static VBox group(String... labels) {
        ToggleGroup group = new ToggleGroup();
        VBox box = new VBox(6);
        for (String label : labels) {
            RadioButton radio = new RadioButton(label);
            radio.setToggleGroup(group);
            box.getChildren().add(radio);
        }
        group.selectToggle(group.getToggles().get(0));
        return box;
    }

    private static Node groupWithDisabled() {
        VBox box = group("Floppy (A:)", "Hard disk (C:)", "CD-ROM (D:)");
        box.getChildren().get(2).setDisable(true);
        return box;
    }
}
