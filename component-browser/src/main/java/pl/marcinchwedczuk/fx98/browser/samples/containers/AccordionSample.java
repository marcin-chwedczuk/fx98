package pl.marcinchwedczuk.fx98.browser.samples.containers;

import javafx.scene.Node;
import javafx.scene.control.Accordion;
import javafx.scene.control.Label;
import javafx.scene.control.TitledPane;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;

public class AccordionSample implements ComponentSample {
    private static final String[] PANES = { "Display", "Sounds and Multimedia", "Mouse" };

    @Override
    public String name() {
        return "Accordion";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Accordion.class);

        page.states()
                .tile("First pane expanded", accordion(0))
                .tile("Last pane expanded", accordion(2))
                .tile("All collapsed", accordion(-1))
                .tile("Middle pane focused", focusedPane(accordion(-1), 1))
                .tile("Disabled", disabled(accordion(0)));

        Accordion live = accordion(0);
        live.getPanes().forEach(pane -> pane.setAnimated(true));
        page.interactive()
                .tile("Control Panel sections", live);

        return page.build();
    }

    private static Accordion accordion(int expanded) {
        Accordion accordion = new Accordion();
        for (String title : PANES) {
            TitledPane pane = new TitledPane(title, new Label(title + " options"));
            pane.setAnimated(false);
            accordion.getPanes().add(pane);
        }
        if (expanded >= 0) {
            accordion.setExpandedPane(accordion.getPanes().get(expanded));
        }
        accordion.setPrefWidth(220);
        return accordion;
    }

    private static Accordion focusedPane(Accordion accordion, int index) {
        focused(accordion.getPanes().get(index));
        return accordion;
    }
}
