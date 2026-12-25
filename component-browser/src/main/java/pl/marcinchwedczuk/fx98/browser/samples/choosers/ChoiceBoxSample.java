package pl.marcinchwedczuk.fx98.browser.samples.choosers;

import javafx.scene.Node;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.PopupPreview;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import java.util.ArrayList;
import java.util.List;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focusedByMouse;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.showing;

public class ChoiceBoxSample implements ComponentSample {
    private static final String[] ITEMS = { "Small icons", "Large icons", "List", "Details" };

    @Override
    public String name() {
        return "ChoiceBox";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ChoiceBox.class);

        page.states()
                .tile("Normal", choiceBox())
                .tile("No selection", new ChoiceBox<>(ChoosersData.list(ITEMS)))
                .tile("Hover", hovered(choiceBox()))
                .tile("Pressed (mouse held)", ForcedState.pressedPart(hovered(choiceBox())))
                .tile("Showing (popup open)", focusedByMouse(showing(choiceBox())))
                .tile("Focused", focused(choiceBox()))
                .tile("Disabled", disabled(choiceBox()));

        page.popups()
                .tile("Popup with a separator, \"Details\" selected", choicePopup());

        page.interactive()
                .tile("View", interactiveChoiceBox());

        return page.build();
    }

    private static ChoiceBox<String> choiceBox() {
        ChoiceBox<String> box = new ChoiceBox<>(ChoosersData.list(ITEMS));
        box.getSelectionModel().select("Details");
        return box;
    }

    /**
     * ChoiceBoxSkin keeps its popup private, so the popup is rebuilt the way
     * the skin builds it: a ContextMenu of RadioMenuItems with the
     * "choice-box-menu-item" id, styled as a child of the choice box.
     */
    private static Node choicePopup() {
        ToggleGroup group = new ToggleGroup();
        List<MenuItem> items = new ArrayList<>();
        for (String text : ITEMS) {
            if (text.equals("List")) {
                // ChoiceBox turns a Separator item into a SeparatorMenuItem.
                items.add(new SeparatorMenuItem());
            }
            RadioMenuItem item = new RadioMenuItem(text);
            item.setId("choice-box-menu-item");
            item.setMnemonicParsing(false);
            item.setToggleGroup(group);
            item.setSelected(text.equals("Details"));
            items.add(item);
        }
        return PopupPreview.contextMenu(new ChoiceBox<>(), items, menu -> menu.setId("choice-box-popup-menu"));
    }

    private static Node interactiveChoiceBox() {
        ChoiceBox<String> box = choiceBox();
        Label status = new Label();
        status.textProperty().bind(box.valueProperty().map(v -> "Selected: " + v));
        return new VBox(8, box, status);
    }
}
