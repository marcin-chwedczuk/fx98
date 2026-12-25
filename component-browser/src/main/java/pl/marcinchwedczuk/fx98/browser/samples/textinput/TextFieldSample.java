package pl.marcinchwedczuk.fx98.browser.samples.textinput;

import javafx.geometry.NodeOrientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.GridPane;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.FakeFocus;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.SampleControls.mnemonicLabel;

public class TextFieldSample implements ComponentSample {
    @Override
    public String name() {
        return "TextField";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), TextField.class);

        new TextInputStates(
                () -> sized(new TextField()),
                () -> sized(new FakeFocus.FocusedTextField()),
                "C:\\WINNT\\system32").addTo(page.states());

        TextField rightAligned = field();
        rightAligned.setText("1,024.00");
        rightAligned.setAlignment(Pos.CENTER_RIGHT);

        TextField overflowing = field();
        overflowing.setText("A text that is much longer than the field can show");

        TextField rtl = field();
        rtl.setText("Right-to-left");
        rtl.setNodeOrientation(NodeOrientation.RIGHT_TO_LEFT);

        page.variants()
                .tile("Right-aligned", rightAligned)
                .tile("Text longer than the field", overflowing)
                .tile("Right-to-left", rtl);

        page.interactive()
                .tile("Form (Alt + underlined letter jumps to a field; Cmd on macOS)", form());

        return page.build();
    }

    private static TextField field() {
        return sized(new TextField());
    }

    private static TextField sized(TextField field) {
        field.setPrefColumnCount(12);
        return field;
    }

    private static Node form() {
        TextField name = new TextField();
        name.setPromptText("Your name");

        TextField port = new TextField("8080");
        // Digits only.
        port.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,5}") ? change : null));

        TextField computer = TextInputStates.readOnly(new TextField("WORKSTATION-01"));

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(6);
        grid.addRow(0, mnemonicLabel("_Name:", name), name);
        grid.addRow(1, mnemonicLabel("P_ort (digits only):", port), port);
        grid.addRow(2, mnemonicLabel("Co_mputer (read-only):", computer), computer);
        return grid;
    }
}
