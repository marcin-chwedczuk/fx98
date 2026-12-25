package pl.marcinchwedczuk.fx98.browser.samples.buttons;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SplitMenuButton;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import java.util.List;
import java.util.function.Consumer;
import pl.marcinchwedczuk.fx98.browser.samples.MnemonicPreview;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onPart;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.pressed;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.showing;

public class SplitMenuButtonSample implements ComponentSample {
    @Override
    public String name() {
        return "SplitMenuButton";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), SplitMenuButton.class);

        page.states()
                .tile("Normal", splitButton())
                .tile("Hover (action part)", hoveredPart(".label"))
                .tile("Hover (arrow)", hoveredPart(".arrow-button"))
                .tile("Pressed (action part)", pressed(hoveredPart(".label")))
                .tile("Pressed (arrow)", pressedArrow())
                .tile("Showing (menu open)", showing(splitButton()))
                .tile("Focused", focused(splitButton()))
                .tile("Disabled", disabled(splitButton()));

        page.states("Mnemonics (Alt held)")
                .tile("Mnemonic", mnemonic(splitButton("_Save")))
                .tile("Mnemonic inside the text", mnemonic(splitButton("Save _As...")))
                .tile("Focused, mnemonic", mnemonic(focused(splitButton("_Print"))))
                .tile("Disabled, mnemonic", mnemonic(disabled(splitButton("_Send"))));

        SplitMenuButton withIcon = splitButton();
        withIcon.setText("Back");
        withIcon.setGraphic(new FontIcon(FontAwesomeSolid.ARROW_LEFT));
        page.variants()
                .tile("With icon", withIcon);

        page.interactive()
                .tile("Click the main part or the arrow", interactiveSplitButton());

        return page.build();
    }

    private static SplitMenuButton splitButton() {
        return splitButton("Save");
    }

    private static SplitMenuButton splitButton(String text) {
        SplitMenuButton button = new SplitMenuButton();
        button.setText(text);
        button.getItems().setAll(SampleMenuItems.create());
        return button;
    }

    private static Node mnemonic(SplitMenuButton button) {
        return MnemonicPreview.showingMnemonics(button);
    }

    /**
     * The pointer is over the control and over one of its two parts. Modena
     * styles the hover on the parts ({@code .label} and {@code .arrow-button}).
     */
    private static SplitMenuButton hoveredPart(String part) {
        return onPart(hovered(splitButton()), part, ForcedState::hovered);
    }

    /** Pressing the arrow opens the menu, so it is pressed and showing at the same time. */
    private static SplitMenuButton pressedArrow() {
        SplitMenuButton button = showing(hoveredPart(".arrow-button"));
        return onPart(button, ".arrow-button", ForcedState::pressedPart);
    }

    private static Node interactiveSplitButton() {
        Label status = new Label("Nothing clicked yet.");
        SplitMenuButton button = splitButton();
        button.setOnAction(e -> status.setText("Main action clicked"));
        onLeafItems(button.getItems(), item ->
                item.setOnAction(e -> status.setText("Menu item clicked: " + item.getText())));
        return new VBox(8, button, status);
    }

    /**
     * Handlers go on leaf items only. A submenu item's action event bubbles
     * up to its parent Menu, which would otherwise overwrite the status.
     */
    private static void onLeafItems(List<MenuItem> items, Consumer<MenuItem> action) {
        for (MenuItem item : items) {
            if (item instanceof Menu menu) {
                onLeafItems(menu.getItems(), action);
            } else {
                action.accept(item);
            }
        }
    }
}
