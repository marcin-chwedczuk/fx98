package pl.marcinchwedczuk.fx98.browser.samples.buttons;

import javafx.scene.Node;
import javafx.scene.control.Hyperlink;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;
import pl.marcinchwedczuk.fx98.browser.samples.MnemonicPreview;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.pressed;

public class HyperlinkSample implements ComponentSample {
    @Override
    public String name() {
        return "Hyperlink";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Hyperlink.class);

        page.states()
                .tile("Normal", link(false))
                .tile("Visited", link(true))
                .tile("Hover", hovered(link(false)))
                .tile("Hover visited", hovered(link(true)))
                .tile("Pressed", pressed(link(false)))
                .tile("Pressed visited", pressed(link(true)))
                .tile("Focused", focused(link(false)))
                .tile("Focused visited", focused(link(true)))
                .tile("Disabled", disabled(link(false)));

        page.states("Mnemonics (Alt held)")
                .tile("Mnemonic", mnemonic(new Hyperlink("_Control Panel")))
                .tile("Mnemonic inside the text", mnemonic(new Hyperlink("Release _notes")))
                .tile("Focused, mnemonic", mnemonic(focused(new Hyperlink("_Help topics"))))
                .tile("Disabled, mnemonic", mnemonic(disabled(new Hyperlink("_Details"))));

        page.variants()
                .tile("With icon", new Hyperlink("Help topics", new FontIcon(FontAwesomeSolid.QUESTION_CIRCLE)));

        page.interactive()
                .tile("Links in text (become visited when clicked)", linksInText());

        return page.build();
    }

    private static Hyperlink link(boolean visited) {
        Hyperlink link = new Hyperlink("Hyperlink");
        link.setVisited(visited);
        return link;
    }

    private static Node mnemonic(Hyperlink link) {
        return MnemonicPreview.showingMnemonics(link);
    }

    private static Node linksInText() {
        TextFlow text = new TextFlow(
                new Text("Open the "),
                new Hyperlink("Control Panel"),
                new Text(" or read the "),
                new Hyperlink("release notes"),
                new Text("."));
        text.setPrefWidth(320);
        return text;
    }
}
