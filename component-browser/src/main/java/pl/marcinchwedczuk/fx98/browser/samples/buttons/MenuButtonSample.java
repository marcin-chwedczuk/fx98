package pl.marcinchwedczuk.fx98.browser.samples.buttons;

import javafx.geometry.NodeOrientation;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.MenuButton;
import javafx.scene.layout.HBox;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;
import pl.marcinchwedczuk.fx98.browser.samples.MnemonicPreview;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.showing;

public class MenuButtonSample implements ComponentSample {
    @Override
    public String name() {
        return "MenuButton";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), MenuButton.class);

        page.states()
                .tile("Normal", menuButton())
                .tile("Hover", hovered(menuButton()))
                .tile("Showing (menu open)", showing(menuButton()))
                .tile("Showing + focused", focused(showing(menuButton())))
                .tile("Focused", focused(menuButton()))
                .tile("Disabled", disabled(menuButton()));

        page.states("Mnemonics (Alt held)")
                .tile("Mnemonic", mnemonic(withItems(new MenuButton("_Tools"))))
                .tile("Mnemonic inside the text", mnemonic(withItems(new MenuButton("Send _to"))))
                .tile("Focused, mnemonic", mnemonic(focused(withItems(new MenuButton("_View")))))
                .tile("Disabled, mnemonic", mnemonic(disabled(withItems(new MenuButton("_Format")))))
                .tile("Icon and mnemonic", mnemonic(withItems(new MenuButton("_Settings", new FontIcon(FontAwesomeSolid.COG)))));

        page.variants()
                .tile("With icon", withIcon())
                .tile("Arrow for popup on the right", popupSide(Side.RIGHT, "Send to"))
                .tile("Right-to-left", rightToLeft(menuButton()));

        page.interactive()
                .tile("Popup below and to the right", new HBox(8,
                        withItems(new MenuButton("File")),
                        popupSide(Side.RIGHT, "Send to")));

        return page.build();
    }

    private static MenuButton menuButton() {
        return withItems(new MenuButton("Menu"));
    }

    private static MenuButton withIcon() {
        return withItems(new MenuButton("Settings", new FontIcon(FontAwesomeSolid.COG)));
    }

    private static MenuButton popupSide(Side side, String text) {
        MenuButton button = withItems(new MenuButton(text));
        button.setPopupSide(side);
        return button;
    }

    private static MenuButton rightToLeft(MenuButton button) {
        button.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);
        return button;
    }

    private static Node mnemonic(MenuButton button) {
        return MnemonicPreview.showingMnemonics(button);
    }

    private static MenuButton withItems(MenuButton button) {
        button.getItems().setAll(SampleMenuItems.create());
        return button;
    }
}
