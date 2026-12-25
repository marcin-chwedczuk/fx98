package pl.marcinchwedczuk.fx98.browser.samples.buttons;

import javafx.geometry.NodeOrientation;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;
import pl.marcinchwedczuk.fx98.browser.samples.MnemonicPreview;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.pressed;

public class CheckBoxSample implements ComponentSample {
    private enum Check { UNCHECKED, CHECKED, INDETERMINATE }

    @Override
    public String name() {
        return "CheckBox";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), CheckBox.class);

        page.states()
                .tile("Unchecked", check(Check.UNCHECKED))
                .tile("Checked", check(Check.CHECKED))
                .tile("Indeterminate", check(Check.INDETERMINATE))
                .tile("Hover", hovered(check(Check.UNCHECKED)))
                .tile("Pressed", pressed(check(Check.UNCHECKED)))
                .tile("Pressed checked", pressed(check(Check.CHECKED)))
                .tile("Pressed indeterminate", pressed(check(Check.INDETERMINATE)))
                .tile("Focused", focused(check(Check.UNCHECKED)))
                .tile("Focused checked", focused(check(Check.CHECKED)))
                .tile("Disabled", disabled(check(Check.UNCHECKED)))
                .tile("Disabled checked", disabled(check(Check.CHECKED)))
                .tile("Disabled indeterminate", disabled(check(Check.INDETERMINATE)));

        page.states("Mnemonics (Alt held)")
                .tile("Mnemonic", mnemonic(check("_Read-only", false)))
                .tile("Mnemonic inside the text", mnemonic(check("Show _hidden files", true)))
                .tile("Focused, mnemonic", mnemonic(focused(check("_Word wrap", true))))
                .tile("Pressed, mnemonic", mnemonic(pressed(check("_Archive", false))))
                .tile("Disabled, mnemonic", mnemonic(disabled(check("_Compress", false))))
                .tile("Disabled checked, mnemonic", mnemonic(disabled(check("_Encrypt", true))));

        CheckBox wrapped = new CheckBox("A check box with a long label that wraps to the next line");
        wrapped.setWrapText(true);
        wrapped.setMaxWidth(160);
        page.variants()
                .tile("Wrapped text", wrapped)
                .tile("No label, focused", focused(unlabeled()))
                .tile("Right-to-left", rightToLeft(check(Check.CHECKED)));

        page.interactive()
                .tile("Two-state", twoState())
                .tile("Three-state (click to cycle)", threeState());

        return page.build();
    }

    private static CheckBox check(Check state) {
        CheckBox check = new CheckBox("Check box");
        check.setAllowIndeterminate(state == Check.INDETERMINATE);
        check.setSelected(state == Check.CHECKED);
        check.setIndeterminate(state == Check.INDETERMINATE);
        return check;
    }

    private static CheckBox check(String text, boolean selected) {
        CheckBox check = new CheckBox(text);
        check.setSelected(selected);
        return check;
    }

    private static Node mnemonic(CheckBox check) {
        return MnemonicPreview.showingMnemonics(check);
    }

    private static CheckBox unlabeled() {
        CheckBox check = new CheckBox();
        check.setSelected(true);
        return check;
    }

    private static CheckBox rightToLeft(CheckBox check) {
        check.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        return check;
    }

    private static Node twoState() {
        CheckBox hidden = new CheckBox("Show hidden files");
        CheckBox extensions = new CheckBox("Hide file extensions");
        extensions.setSelected(true);
        return new VBox(6, hidden, extensions);
    }

    private static Node threeState() {
        CheckBox check = new CheckBox("Read-only");
        check.setAllowIndeterminate(true);
        check.setIndeterminate(true);

        Label state = new Label();
        Runnable update = () -> state.setText("State: " +
                (check.isIndeterminate() ? "indeterminate" : check.isSelected() ? "checked" : "unchecked"));
        check.selectedProperty().addListener((obs, o, n) -> update.run());
        check.indeterminateProperty().addListener((obs, o, n) -> update.run());
        update.run();

        return new VBox(6, check, state);
    }
}
