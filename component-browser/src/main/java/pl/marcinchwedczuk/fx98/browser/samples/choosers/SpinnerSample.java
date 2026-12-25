package pl.marcinchwedczuk.fx98.browser.samples.choosers;

import javafx.scene.Node;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.layout.GridPane;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.FakeFocus;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focusedByMouse;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onPart;
import static pl.marcinchwedczuk.fx98.browser.samples.SampleControls.mnemonicLabel;

public class SpinnerSample implements ComponentSample {
    @Override
    public String name() {
        return "Spinner";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Spinner.class);

        page.states()
                .tile("Normal", spinner())
                .tile("Hover", hovered(spinner()))
                .tile("Up arrow hover", onPart(hovered(spinner()), ".increment-arrow-button", ForcedState::hovered))
                .tile("Up arrow pressed", arrowPressed(".increment-arrow-button"))
                .tile("Down arrow pressed", arrowPressed(".decrement-arrow-button"))
                .tile("Focused", focused(sized(new FakeFocus.FocusedSpinner(0, 100, 42))))
                .tile("Editable", editable(spinner()))
                .tile("Editable, focused", focused(editable(sized(new FakeFocus.FocusedSpinner(0, 100, 42)))))
                .tile("Disabled", disabled(spinner()));

        page.variants()
                .tile("Arrows right, horizontal (default: right, vertical)", arrows(Spinner.STYLE_CLASS_ARROWS_ON_RIGHT_HORIZONTAL))
                .tile("Arrows left, vertical", arrows(Spinner.STYLE_CLASS_ARROWS_ON_LEFT_VERTICAL))
                .tile("Arrows left, horizontal", arrows(Spinner.STYLE_CLASS_ARROWS_ON_LEFT_HORIZONTAL))
                .tile("Split, vertical", arrows(Spinner.STYLE_CLASS_SPLIT_ARROWS_VERTICAL))
                .tile("Split, horizontal", arrows(Spinner.STYLE_CLASS_SPLIT_ARROWS_HORIZONTAL));

        page.interactive()
                .tile("Integer, decimal and list spinners", interactiveSpinners());

        return page.build();
    }

    /** Pressing an arrow also focuses the spinner (and so its editor). */
    private static Spinner<Integer> arrowPressed(String arrow) {
        Spinner<Integer> spinner = focusedByMouse(hovered(sized(new FakeFocus.FocusedSpinner(0, 100, 42))));
        return onPart(spinner, arrow, part -> ForcedState.pressedPart(ForcedState.hovered(part)));
    }

    private static Spinner<Integer> spinner() {
        return sized(new Spinner<>(0, 100, 42));
    }

    private static <T extends Spinner<?>> T sized(T spinner) {
        spinner.setPrefWidth(90);
        return spinner;
    }

    private static <T extends Spinner<?>> T editable(T spinner) {
        spinner.setEditable(true);
        return spinner;
    }

    private static Spinner<Integer> arrows(String styleClass) {
        Spinner<Integer> spinner = spinner();
        spinner.getStyleClass().add(styleClass);
        return spinner;
    }

    private static Node interactiveSpinners() {
        Spinner<Integer> copies = editable(sized(new Spinner<>(1, 99, 1)));

        Spinner<Double> margin = editable(sized(new Spinner<>(0.0, 5.0, 1.0, 0.25)));

        Spinner<String> paper = sized(new Spinner<>());
        paper.setValueFactory(new SpinnerValueFactory.ListSpinnerValueFactory<>(
                ChoosersData.list("Letter", "Legal", "A4", "A5", "Envelope #10")));
        paper.getValueFactory().setWrapAround(true);
        paper.setPrefWidth(130);

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(6);
        grid.addRow(0, mnemonicLabel("_Number of copies:", copies), copies);
        grid.addRow(1, mnemonicLabel("_Margin (inches):", margin), margin);
        grid.addRow(2, mnemonicLabel("_Paper (wraps around):", paper), paper);
        return grid;
    }
}
