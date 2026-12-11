package pl.marcinchwedczuk.fx98.gui.samples.labels;

import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.gui.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.gui.samples.SampleControls;
import pl.marcinchwedczuk.fx98.gui.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.showingMnemonics;

public class LabelSample implements ComponentSample {
    @Override
    public String name() {
        return "Label";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Label.class)
                .note("Windows 2000 draws disabled text embossed: grey text with a white copy "
                        + "one pixel down and to the right. JavaFX never underlines mnemonics on macOS, "
                        + "so there the mnemonic tiles look like plain text. The static mnemonic labels "
                        + "have no labelFor target: a target would register Alt+key for the whole window.");

        page.states()
                .tile("Normal", new Label("Folder options"))
                .tile("Disabled", disabled(new Label("Folder options")))
                .tile("Disabled with its field", disabled(mnemonic(false)))
                .tile("Mnemonic", mnemonic(false))
                .tile("Mnemonic shown (Alt held)", mnemonic(true));

        page.variants()
                .tile("With icon", withIcon(ContentDisplay.LEFT))
                .tile("Icon on top", withIcon(ContentDisplay.TOP))
                .tile("Icon, disabled", disabled(withIcon(ContentDisplay.LEFT)))
                .tile("Wrapped text", wrapped())
                .tile("Truncated (ellipsis)", truncated(OverrunStyle.ELLIPSIS))
                .tile("Truncated (center, path)", truncated(OverrunStyle.CENTER_ELLIPSIS))
                .tile("Bold", styled("-fx-font-weight: bold;"))
                .tile("Larger font", styled("-fx-font-size: 1.5em;"));

        page.interactive()
                .tile("Alt+N focuses the field (not on macOS)", liveMnemonic());

        return page.build();
    }

    /** A mnemonic label, without labelFor: see the page note. */
    private static Node mnemonic(boolean shown) {
        TextField field = new TextField();
        field.setPrefColumnCount(8);
        Label label = new Label("_Name:");
        label.setMnemonicParsing(true);
        if (shown) {
            showingMnemonics(label);
        }
        return new HBox(6, label, field);
    }

    private static Node liveMnemonic() {
        TextField target = new TextField();
        target.setPrefColumnCount(8);
        return new HBox(6, SampleControls.mnemonicLabel("_Name:", target), target);
    }

    private static Label withIcon(ContentDisplay display) {
        Label label = new Label("My Computer", new FontIcon(FontAwesomeSolid.DESKTOP));
        label.setContentDisplay(display);
        return label;
    }

    private static Label wrapped() {
        Label label = new Label("Windows needs to restart your computer before the new settings take effect.");
        label.setWrapText(true);
        label.setPrefWidth(180);
        return label;
    }

    private static Label truncated(OverrunStyle style) {
        Label label = new Label("C:\\Documents and Settings\\Administrator\\My Documents\\report.doc");
        label.setTextOverrun(style);
        label.setPrefWidth(180);
        label.setMaxWidth(180);
        return label;
    }

    private static Label styled(String style) {
        Label label = new Label("Welcome to Windows");
        label.setStyle(style);
        return label;
    }
}
