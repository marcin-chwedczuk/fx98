package pl.marcinchwedczuk.fx98.browser.samples.textinput;

import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.FakeFocus;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;

public class TextAreaSample implements ComponentSample {
    private static final String SHORT_TEXT = "Dear user,\nthe quick brown fox\njumps over the lazy dog.";

    private static final String LONG_TEXT = """
            [boot loader]
            timeout=30
            default=multi(0)disk(0)rdisk(0)partition(1)\\WINNT
            [operating systems]
            multi(0)disk(0)rdisk(0)partition(1)\\WINNT="Microsoft Windows 2000 Professional" /fastdetect
            C:\\="Microsoft Windows"
            ; This line is long enough to need a horizontal scroll bar when word wrap is off.
            ; More lines to need a vertical scroll bar.
            ; Line 9
            ; Line 10
            ; Line 11
            ; Line 12
            """;

    @Override
    public String name() {
        return "TextArea";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), TextArea.class);

        new TextInputStates(
                () -> sized(new TextArea()),
                () -> sized(new FakeFocus.FocusedTextArea()),
                SHORT_TEXT).addTo(page.states());

        TextArea wrapped = area();
        wrapped.setText(LONG_TEXT);
        wrapped.setWrapText(true);

        page.variants()
                .tile("Scroll bars", scrollingArea())
                .tile("Word wrap", wrapped)
                .tile("Scroll bars, focused", focused(withLongText(sized(new FakeFocus.FocusedTextArea()))))
                .tile("Scroll bars, read-only", TextInputStates.readOnly(scrollingArea()))
                .tile("Scroll bars, disabled", disabled(scrollingArea()))
                .tile("Monospaced font", monospaced(scrollingArea()));

        page.interactive()
                .tile("Editor", editor());

        return page.build();
    }

    private static TextArea area() {
        return sized(new TextArea());
    }

    private static TextArea sized(TextArea area) {
        area.setPrefColumnCount(18);
        area.setPrefRowCount(4);
        return area;
    }

    private static TextArea scrollingArea() {
        return withLongText(area());
    }

    private static TextArea withLongText(TextArea area) {
        area.setText(LONG_TEXT);
        return area;
    }

    private static TextArea monospaced(TextArea area) {
        area.setStyle("-fx-font-family: monospace;");
        return area;
    }

    private static Node editor() {
        TextArea area = new TextArea(LONG_TEXT);
        area.setPrefColumnCount(40);
        area.setPrefRowCount(10);

        CheckBox wordWrap = new CheckBox("_Word wrap");
        area.wrapTextProperty().bind(wordWrap.selectedProperty());

        CheckBox readOnly = new CheckBox("_Read-only");
        area.editableProperty().bind(readOnly.selectedProperty().not());

        return new VBox(6, area, wordWrap, readOnly);
    }
}
