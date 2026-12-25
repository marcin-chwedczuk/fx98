package pl.marcinchwedczuk.fx98.browser.samples.dialogs;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.CheckBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.dialogs.DialogTiles.inline;

public class DialogPaneSample implements ComponentSample {
    @Override
    public String name() {
        return "DialogPane";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), DialogPane.class)
                .note("A DialogPane is the content of every Dialog: an optional .header-panel "
                        + "(the Dialog sets :header or :no-header on the pane), a .content area and a .button-bar.");

        page.states()
                .tile("Content only", inline(dialog(null, false)))
                .tile("With header", inline(dialog("Display Properties", false)))
                .tile("Header with graphic", inline(dialog("Display Properties", true)))
                .tile("Disabled button", disabledApply(inline(dialog(null, false))));

        page.interactive()
                .tile("Open a real Dialog with this pane", launcher());

        return page.build();
    }

    /** Built through a Dialog: it sets the pane's :header and :no-header. */
    private static Dialog<ButtonType> dialog(String header, boolean graphic) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Display Properties");
        dialog.setHeaderText(header);
        if (graphic) {
            dialog.setGraphic(new FontIcon(FontAwesomeSolid.DESKTOP));
        }
        DialogPane pane = dialog.getDialogPane();
        pane.setContent(new VBox(8,
                new Label("Choose how your desktop looks."),
                new CheckBox("Show window contents while dragging")));
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL, ButtonType.APPLY);
        pane.setPrefWidth(320);
        return dialog;
    }

    private static Node launcher() {
        Label result = new Label();
        Button open = new Button("Display Properties...");
        open.setOnAction(e -> {
            DialogTiles.framed(dialog("Display Properties", true)).showAndWait().ifPresent(button -> result.setText("Closed with: " + button.getText()));
        });
        return new HBox(8, open, result);
    }

    private static DialogPane disabledApply(DialogPane pane) {
        disabled(pane.lookupButton(ButtonType.APPLY));
        return pane;
    }
}
