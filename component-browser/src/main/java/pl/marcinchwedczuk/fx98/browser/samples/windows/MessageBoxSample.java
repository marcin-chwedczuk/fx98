package pl.marcinchwedczuk.fx98.browser.samples.windows;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.controls.MessageBox;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.detach;
import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.ownerOf;

public class MessageBoxSample implements ComponentSample {
    @Override
    public String name() {
        return "MessageBox";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), MessageBox.class)
                .note("Windows' MessageBox from the controls module: MessageBox.show(owner, text, caption, "
                        + "buttons, icon) waits and returns the answer. The first button is the default; Esc "
                        + "and the close button answer Cancel (they are disabled for Yes/No and "
                        + "Abort/Retry/Ignore); a button's letter presses it. The icons are placeholders.");

        page.states()
                .tile("Information, OK", inline("Notepad", "Cannot find \"fx98\".",
                        MessageBox.Buttons.OK, MessageBox.Icon.INFORMATION))
                .tile("Warning, Yes/No/Cancel", inline("Notepad",
                        "The text in the Untitled file has changed.\n\nDo you want to save the changes?",
                        MessageBox.Buttons.YES_NO_CANCEL, MessageBox.Icon.WARNING))
                .tile("Error, Abort/Retry/Ignore", inline("Error Copying File",
                        "Cannot copy file: The device is not ready.",
                        MessageBox.Buttons.ABORT_RETRY_IGNORE, MessageBox.Icon.ERROR))
                .tile("Question, Yes/No", inline("Confirm File Delete",
                        "Are you sure you want to send 'report.doc' to the Recycle Bin?",
                        MessageBox.Buttons.YES_NO, MessageBox.Icon.QUESTION))
                .tile("No icon, OK/Cancel", inline("fx98", "Click OK to continue.",
                        MessageBox.Buttons.OK_CANCEL, MessageBox.Icon.NONE));

        page.interactive()
                .tile("Open real message boxes", launchers());

        return page.build();
    }

    private static Node inline(String caption, String text, MessageBox.Buttons buttons, MessageBox.Icon icon) {
        MessageBox.Shown box = MessageBox.create(null, text, caption, buttons, MessageBox.createIcon(icon), 0);
        WindowFrame frame = box.dialog().getFrame();
        detach(frame);
        frame.setMaxSize(javafx.scene.layout.Region.USE_PREF_SIZE, javafx.scene.layout.Region.USE_PREF_SIZE);
        return frame;
    }

    private static Node launchers() {
        Label answer = new Label("Answer: (none yet)");
        FlowPane buttons = new FlowPane(6, 6);
        buttons.setPrefWrapLength(460);
        for (MessageBox.Buttons kind : MessageBox.Buttons.values()) {
            MessageBox.Icon icon = MessageBox.Icon.values()[kind.ordinal() % MessageBox.Icon.values().length];
            Button b = new Button(kind.name().replace('_', ' '));
            b.setMnemonicParsing(false);
            b.setOnAction(e -> {
                MessageBox.Result r = MessageBox.show(ownerOf(b),
                        "This message box has the " + kind + " buttons.", "fx98", kind, icon);
                answer.setText("Answer: " + r);
            });
            buttons.getChildren().add(b);
        }
        return new VBox(8, buttons, answer);
    }
}
