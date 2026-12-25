package pl.marcinchwedczuk.fx98.browser.samples.dialogs;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.dialogs.DialogTiles.inlineAfterFocusRequest;

public class ChoiceDialogSample implements ComponentSample {
    @Override
    public String name() {
        return "ChoiceDialog";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ChoiceDialog.class);

        page.states()
                .tile("Normal", inlineAfterFocusRequest(dialog("Choose a screen resolution:")))
                .tile("With header", inlineAfterFocusRequest(withHeader(dialog("Resolution:"))));

        page.interactive()
                .tile("Open a real dialog", launcher());

        return page.build();
    }

    private static ChoiceDialog<String> dialog(String content) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("800 by 600 pixels",
                "640 by 480 pixels", "800 by 600 pixels", "1024 by 768 pixels");
        dialog.setTitle("Display Properties");
        dialog.setHeaderText(null);
        dialog.setContentText(content);
        return dialog;
    }

    private static ChoiceDialog<String> withHeader(ChoiceDialog<String> dialog) {
        dialog.setHeaderText("Settings");
        return dialog;
    }

    private static Node launcher() {
        Label result = new Label();
        Button open = new Button("Change resolution...");
        open.setOnAction(e -> DialogTiles.framed(dialog("Choose a screen resolution:")).showAndWait()
                .ifPresent(choice -> result.setText("Chosen: " + choice)));
        return new HBox(8, open, result);
    }
}
