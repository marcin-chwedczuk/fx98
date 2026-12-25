package pl.marcinchwedczuk.fx98.browser.samples.containers;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focusedByMouse;

public class ScrollPaneSample implements ComponentSample {
    private static final String TEXT = String.join("\n",
            "Windows 2000 Professional", "Setup is copying files...", "C:\\WINNT\\system32\\drivers",
            "C:\\WINNT\\Fonts", "C:\\Program Files\\Internet Explorer", "C:\\Program Files\\Outlook Express",
            "C:\\Documents and Settings\\All Users", "C:\\Documents and Settings\\Administrator",
            "C:\\Inetpub\\wwwroot", "Setup will now restart your computer.");

    @Override
    public String name() {
        return "ScrollPane";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ScrollPane.class)
                .note("Where the two scroll bars meet, ScrollPane draws a .corner region.");

        page.states()
                .tile("Both scroll bars (corner)", scroll(true))
                .tile("Vertical scroll bar only", fitToWidth(scroll(true)))
                .tile("Content fits, no scroll bars", scroll(false))
                .tile("Scrolled to the end", scrolledToEnd(scroll(true)))
                // A ScrollPane is not traversable: only a click focuses it.
                .tile("Focused (clicked)", focusedByMouse(scroll(true)))
                .tile("Disabled", disabled(scroll(true)));

        page.variants()
                .tile("Scroll bars always shown", alwaysShown(scroll(false)));

        ScrollPane live = scroll(true);
        live.setPannable(true);
        live.setPrefSize(300, 140);
        page.interactive()
                .tile("Scroll, or drag the content to pan", live);

        return page.build();
    }

    private static ScrollPane scroll(boolean bigContent) {
        Label content = new Label(bigContent ? TEXT : "Short text");
        ScrollPane scroll = new ScrollPane(content);
        scroll.setPrefSize(180, 100);
        return scroll;
    }

    private static ScrollPane fitToWidth(ScrollPane scroll) {
        scroll.setFitToWidth(true);
        ((Label) scroll.getContent()).setWrapText(true);
        return scroll;
    }

    private static ScrollPane scrolledToEnd(ScrollPane scroll) {
        scroll.setHvalue(1);
        scroll.setVvalue(1);
        return scroll;
    }

    private static ScrollPane alwaysShown(ScrollPane scroll) {
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.ALWAYS);
        return scroll;
    }
}
