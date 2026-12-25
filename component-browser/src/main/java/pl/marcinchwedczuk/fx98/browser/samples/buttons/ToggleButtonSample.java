package pl.marcinchwedczuk.fx98.browser.samples.buttons;

import javafx.scene.Node;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;
import pl.marcinchwedczuk.fx98.browser.samples.MnemonicPreview;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.pressed;

public class ToggleButtonSample implements ComponentSample {
    @Override
    public String name() {
        return "ToggleButton";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ToggleButton.class);

        page.states()
                .tile("Unselected", toggle(false))
                .tile("Selected", toggle(true))
                .tile("Hover", hovered(toggle(false)))
                .tile("Hover selected", hovered(toggle(true)))
                .tile("Pressed", pressed(toggle(false)))
                .tile("Pressed selected", pressed(toggle(true)))
                .tile("Focused", focused(toggle(false)))
                .tile("Focused selected", focused(toggle(true)))
                .tile("Disabled", disabled(toggle(false)))
                .tile("Disabled selected", disabled(toggle(true)));

        page.states("Mnemonics (Alt held)")
                .tile("Mnemonic", mnemonic(toggle("_Bold", false)))
                .tile("Selected, mnemonic", mnemonic(toggle("_Italic", true)))
                .tile("Focused, mnemonic", mnemonic(focused(toggle("_Underline", false))))
                .tile("Pressed, mnemonic", mnemonic(pressed(toggle("_Wrap", false))))
                .tile("Disabled, mnemonic", mnemonic(disabled(toggle("_Strike", false))))
                .tile("Icon and mnemonic", mnemonic(new ToggleButton("_Bold", new FontIcon(FontAwesomeSolid.BOLD))));

        page.variants()
                .tile("With icon", new ToggleButton("Bold", new FontIcon(FontAwesomeSolid.BOLD)))
                .tile("Icon only, selected", iconToggle(FontAwesomeSolid.ITALIC, true));

        page.interactive()
                .tile("Toggle group (one selected)", alignmentGroup())
                .tile("Independent toggles", new HBox(2,
                        iconToggle(FontAwesomeSolid.BOLD, false),
                        iconToggle(FontAwesomeSolid.ITALIC, false),
                        iconToggle(FontAwesomeSolid.UNDERLINE, false)));

        return page.build();
    }

    private static ToggleButton toggle(boolean selected) {
        ToggleButton toggle = new ToggleButton("Toggle");
        toggle.setSelected(selected);
        return toggle;
    }

    private static ToggleButton toggle(String text, boolean selected) {
        ToggleButton toggle = new ToggleButton(text);
        toggle.setSelected(selected);
        return toggle;
    }

    private static Node mnemonic(ToggleButton toggle) {
        return MnemonicPreview.showingMnemonics(toggle);
    }

    private static ToggleButton iconToggle(FontAwesomeSolid icon, boolean selected) {
        ToggleButton toggle = new ToggleButton(null, new FontIcon(icon));
        toggle.setSelected(selected);
        return toggle;
    }

    private static Node alignmentGroup() {
        ToggleGroup group = new ToggleGroup();
        ToggleButton left = iconToggle(FontAwesomeSolid.ALIGN_LEFT, true);
        ToggleButton center = iconToggle(FontAwesomeSolid.ALIGN_CENTER, false);
        ToggleButton right = iconToggle(FontAwesomeSolid.ALIGN_RIGHT, false);
        group.getToggles().addAll(left, center, right);
        return new HBox(2, left, center, right);
    }
}
