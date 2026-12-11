package pl.marcinchwedczuk.fx98.gui.samples.containers;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.gui.samples.ForcedState;
import pl.marcinchwedczuk.fx98.gui.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.onPart;

public class TitledPaneSample implements ComponentSample {
    @Override
    public String name() {
        return "TitledPane";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), TitledPane.class)
                .note("Windows 2000 has no collapsible panes; its closest relative is the group box "
                        + "(a titled frame), which a non-collapsible TitledPane can imitate.");

        page.states()
                .tile("Expanded", pane(true))
                .tile("Collapsed", pane(false))
                .tile("Title hover", onPart(pane(true), ".title", ForcedState::hovered))
                .tile("Title pressed", onPart(ForcedState.focusedByMouse(pane(true)), ".title",
                        node -> ForcedState.pressedPart(ForcedState.hovered(node))))
                .tile("Focused (keyboard)", focused(pane(true)))
                .tile("Not collapsible (group box)", notCollapsible(pane(true)))
                .tile("Disabled", disabled(pane(true)));

        TitledPane withIcon = pane(true);
        withIcon.setGraphic(new FontIcon(FontAwesomeSolid.COGS));
        page.variants()
                .tile("With icon", withIcon);

        TitledPane live = pane(true);
        live.setAnimated(true);
        page.interactive()
                .tile("Click the title to collapse/expand (animated)", live);

        return page.build();
    }

    private static TitledPane pane(boolean expanded) {
        TitledPane pane = new TitledPane("Startup and Recovery", new Label("System startup\nDefault operating system"));
        pane.setAnimated(false);
        pane.setExpanded(expanded);
        pane.setPrefWidth(220);
        return pane;
    }

    private static TitledPane notCollapsible(TitledPane pane) {
        pane.setCollapsible(false);
        return pane;
    }
}
