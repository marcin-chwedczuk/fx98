package pl.marcinchwedczuk.fx98.browser.samples.dialogs;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.dialogs.DialogTiles.inlineAfterFocusRequest;

public class TextInputDialogSample implements ComponentSample {
    @Override
    public String name() {
        return "TextInputDialog";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), TextInputDialog.class)
                .note("The inline text field is not focused; in a real dialog it has the focus.");

        page.states()
                .tile("Normal", inlineAfterFocusRequest(dialog(null)))
                .tile("With header", inlineAfterFocusRequest(dialog("Type the name of a program, folder or document.")));

        page.interactive()
                .tile("Open a real dialog", launcher());

        return page.build();
    }

    private static TextInputDialog dialog(String header) {
        TextInputDialog dialog = new TextInputDialog("notepad");
        dialog.setTitle("Run");
        dialog.setHeaderText(header);
        dialog.setContentText("Open:");
        return dialog;
    }

    private static Node launcher() {
        Label result = new Label();
        Button open = new Button("Run...");
        open.setOnAction(e -> DialogTiles.framed(dialog("Type the name of a program, folder or document.")).showAndWait()
                .ifPresent(text -> result.setText("Running: " + text)));
        return new HBox(8, open, result);
    }
}
