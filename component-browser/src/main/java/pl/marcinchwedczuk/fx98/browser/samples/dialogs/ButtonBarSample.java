package pl.marcinchwedczuk.fx98.browser.samples.dialogs;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonBar.ButtonData;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.defaultLook;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;

public class ButtonBarSample implements ComponentSample {
    @Override
    public String name() {
        return "ButtonBar";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ButtonBar.class)
                .note("ButtonBar orders buttons by their ButtonData for the platform; "
                        + "the Windows order is OK, Cancel, Apply with Help on the right. fx98 uses "
                        + "the Windows order (and 75px buttons, 6px apart) on every OS when the bar "
                        + "keeps the platform's default order, so the tile for this OS's order shows "
                        + "Windows'; an Alert's buttons are centred, as in a message box.");

        page.states()
                .tile("Windows order", bar(ButtonBar.BUTTON_ORDER_WINDOWS))
                .tile("Disabled", disabled(bar(ButtonBar.BUTTON_ORDER_WINDOWS)));

        page.variants()
                .tile("macOS order", bar(ButtonBar.BUTTON_ORDER_MAC_OS))
                .tile("Linux order", bar(ButtonBar.BUTTON_ORDER_LINUX))
                .tile("Uniform sizes off", nonUniform(bar(ButtonBar.BUTTON_ORDER_WINDOWS)))
                .tile("Long label (all as wide)", longLabel())
                .tile("Long label, uniform sizes off", nonUniform(longLabel()));

        return page.build();
    }

    private static ButtonBar bar(String order) {
        ButtonBar bar = new ButtonBar(order);
        bar.getButtons().addAll(
                button("Help", ButtonData.HELP),
                button("Apply", ButtonData.APPLY),
                button("Cancel", ButtonData.CANCEL_CLOSE),
                defaultLook(button("OK", ButtonData.OK_DONE)));
        bar.setPrefWidth(380);
        return DialogTiles.withoutFocusGrab(bar);
    }

    /** As wide as its buttons need: nothing is cut off. */
    private static ButtonBar longLabel() {
        ButtonBar bar = new ButtonBar(ButtonBar.BUTTON_ORDER_WINDOWS);
        bar.getButtons().addAll(
                defaultLook(button("Save all the documents", ButtonData.YES)),
                button("Discard", ButtonData.NO),
                button("Cancel", ButtonData.CANCEL_CLOSE));
        return DialogTiles.withoutFocusGrab(bar);
    }

    private static Button button(String text, ButtonData data) {
        Button button = new Button(text);
        ButtonBar.setButtonData(button, data);
        return button;
    }

    private static ButtonBar nonUniform(ButtonBar bar) {
        bar.getButtons().forEach(button -> ButtonBar.setButtonUniformSize(button, false));
        return bar;
    }
}
