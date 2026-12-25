package pl.marcinchwedczuk.fx98.browser.samples.containers;

import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.StackPane;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focusedByMouse;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onDescendant;

public class TabPaneSample implements ComponentSample {
    private static final String[] TABS = { "General", "Hardware", "Advanced" };

    @Override
    public String name() {
        return "TabPane";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), TabPane.class)
                .note("In Windows 2000 the selected tab is raised and joins the page below it; "
                        + "the focused tab shows a dotted rectangle around its text, only after the keyboard "
                        + "was used. CSS limits: .focus-indicator covers the whole tab (icon and close "
                        + "button too), and the overflow control is a menu button, not spin arrows.");

        page.states()
                .tile("First tab selected", tabs(0))
                .tile("Middle tab selected", tabs(1))
                .tile("Unselected tab hover", onDescendant(tabs(0), ".tab", 1, ForcedState::hovered))
                .tile("Focused (keyboard)", focused(tabs(1)))
                .tile("Focused (mouse, no cue)", focusedByMouse(tabs(1)))
                .tile("Focused, tabs at the bottom", focused(side(tabs(1), Side.BOTTOM)))
                .tile("Disabled tab", disabledTab(tabs(0), 2))
                .tile("Disabled", disabled(tabs(1)));

        page.states("Closable tabs")
                .tile("Close buttons", closable(tabs(0)))
                // The pointer over the close button is also over its tab.
                .tile("Close button hover", onDescendant(
                        onDescendant(closable(tabs(0)), ".tab", 0, ForcedState::hovered),
                        ".tab-close-button", ForcedState::hovered));

        page.variants()
                .tile("Tabs at the bottom", side(tabs(0), Side.BOTTOM))
                .tile("Tabs on the left", side(tabs(0), Side.LEFT))
                .tile("Tabs on the right", side(tabs(0), Side.RIGHT))
                .tile("Tabs with icons", withIcons(tabs(0)))
                .tile("Too many tabs (overflow menu)", overflowing())
                .tile("Floating style", floating(tabs(0)));

        page.interactive()
                .tile("System Properties", interactive());

        return page.build();
    }

    private static TabPane tabs(int selected) {
        TabPane pane = new TabPane();
        for (String text : TABS) {
            Tab tab = new Tab(text, page(text + " settings"));
            tab.setClosable(false);
            pane.getTabs().add(tab);
        }
        pane.getSelectionModel().select(selected);
        pane.setPrefSize(260, 110);
        return pane;
    }

    private static Node page(String text) {
        StackPane content = new StackPane(new Label(text));
        content.setMinSize(0, 0);
        return content;
    }

    private static TabPane disabledTab(TabPane pane, int index) {
        pane.getTabs().get(index).setDisable(true);
        return pane;
    }

    private static TabPane closable(TabPane pane) {
        pane.getTabs().forEach(tab -> tab.setClosable(true));
        pane.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);
        return pane;
    }

    private static TabPane side(TabPane pane, Side side) {
        pane.setSide(side);
        if (side.isVertical()) {
            // Tall enough for all three tabs.
            pane.setPrefSize(260, 200);
        }
        return pane;
    }

    private static TabPane withIcons(TabPane pane) {
        FontAwesomeSolid[] icons = { FontAwesomeSolid.DESKTOP, FontAwesomeSolid.HDD, FontAwesomeSolid.COGS };
        for (int i = 0; i < icons.length; i++) {
            pane.getTabs().get(i).setGraphic(new FontIcon(icons[i]));
        }
        return pane;
    }

    private static TabPane overflowing() {
        TabPane pane = tabs(0);
        for (String text : new String[] { "Network", "User Profiles", "Remote", "Updates" }) {
            Tab tab = new Tab(text, page(text));
            tab.setClosable(false);
            pane.getTabs().add(tab);
        }
        return pane;
    }

    private static TabPane floating(TabPane pane) {
        pane.getStyleClass().add(TabPane.STYLE_CLASS_FLOATING);
        return pane;
    }

    private static Node interactive() {
        TabPane pane = closable(tabs(0));
        pane.setPrefSize(380, 160);
        pane.setTabClosingPolicy(TabPane.TabClosingPolicy.SELECTED_TAB);
        pane.setTabDragPolicy(TabPane.TabDragPolicy.REORDER);
        return pane;
    }
}
