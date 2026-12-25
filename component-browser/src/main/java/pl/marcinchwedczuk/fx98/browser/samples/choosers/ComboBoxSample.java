package pl.marcinchwedczuk.fx98.browser.samples.choosers;

import javafx.beans.binding.Bindings;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.skin.ComboBoxListViewSkin;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.FakeFocus;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.PopupPreview;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import java.util.Arrays;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focusedByMouse;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onPart;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.showing;
import static pl.marcinchwedczuk.fx98.browser.samples.choosers.ChoosersData.FONTS;

public class ComboBoxSample implements ComponentSample {
    @Override
    public String name() {
        return "ComboBox";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ComboBox.class);

        page.states()
                .tile("Normal", combo(false))
                .tile("Prompt text", withPrompt(new ComboBox<>(ChoosersData.list(FONTS))))
                .tile("Hover", hovered(combo(false)))
                .tile("Showing (popup open)", opened(combo(false)))
                .tile("Focused", focused(combo(false)))
                .tile("Disabled", disabled(combo(false)));

        page.states("Editable")
                .tile("Normal", combo(true))
                .tile("Prompt text", withPrompt(editable(new ComboBox<>(ChoosersData.list(FONTS)))))
                .tile("Hover", hovered(combo(true)))
                .tile("Arrow hover", onPart(hovered(combo(true)), ".arrow-button", ForcedState::hovered))
                .tile("Arrow pressed (mouse held)", armed(onPart(hovered(combo(true)), ".arrow-button",
                        arrow -> ForcedState.pressedPart(ForcedState.hovered(arrow)))))
                .tile("Showing (popup open)", opened(combo(true)))
                .tile("Focused", focused(editable(selectTahoma(new FakeFocus.FocusedComboBox<>(FONTS)))))
                .tile("Disabled", disabled(combo(true)));

        page.popups()
                .tile("List, \"Tahoma\" selected (hover the items)", popup(FONTS.length))
                .tile("Short list", popup(3))
                .tile("Empty list (placeholder)", popup(0));

        page.interactive()
                .tile("Non-editable and editable", interactiveCombos());

        return page.build();
    }

    private static ComboBox<String> combo(boolean editable) {
        ComboBox<String> combo = selectTahoma(new ComboBox<>(ChoosersData.list(FONTS)));
        return editable ? editable(combo) : combo;
    }

    /** Opening the popup also focuses the control. */
    private static <T extends ComboBox<String>> T opened(T combo) {
        return focusedByMouse(showing(combo));
    }

    private static <T extends ComboBox<String>> T selectTahoma(T combo) {
        combo.getSelectionModel().select("Tahoma");
        return combo;
    }

    private static <T extends ComboBox<String>> T editable(T combo) {
        combo.setEditable(true);
        return combo;
    }

    private static <T extends ComboBox<String>> T withPrompt(T combo) {
        combo.setPromptText("Choose a font");
        return combo;
    }

    /** The skin's real popup list, shown inline. */
    private static Node popup(int itemCount) {
        ComboBox<String> combo = new ComboBox<>(ChoosersData.list(Arrays.copyOf(FONTS, itemCount)));
        combo.setPlaceholder(new Label("No fonts installed"));
        // The popup is at least as wide as its combo box; this one is never laid out, so size it here.
        combo.resize(160, 25);
        if (itemCount > 3) {
            combo.getSelectionModel().select("Tahoma");
        }
        ComboBoxListViewSkin<String> skin = new ComboBoxListViewSkin<>(combo);
        return PopupPreview.popup(combo, "combo-box-popup", skin.getPopupContent());
    }

    private static Node interactiveCombos() {
        ComboBox<String> fonts = combo(false);
        ComboBox<String> size = new ComboBox<>(ChoosersData.list("8", "9", "10", "11", "12", "14", "16"));
        size.setEditable(true);
        size.setValue("10");
        size.setPrefWidth(70);

        Label status = new Label();
        status.textProperty().bind(Bindings.createStringBinding(
                () -> "Font: " + fonts.getValue() + ", " + size.getValue() + " pt",
                fonts.valueProperty(), size.valueProperty()));
        return new VBox(8, new HBox(6, fonts, size), status);
    }

    /** Arms the combo, as a mouse press on its arrow does: the arrow is drawn pushed. */
    private static <T extends ComboBox<?>> T armed(T combo) {
        combo.arm();
        return combo;
    }
}
