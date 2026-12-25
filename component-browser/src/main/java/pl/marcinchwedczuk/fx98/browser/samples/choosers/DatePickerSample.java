package pl.marcinchwedczuk.fx98.browser.samples.choosers;

import javafx.scene.Node;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.skin.DatePickerSkin;
import javafx.scene.layout.VBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.FakeFocus;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.PopupPreview;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import java.time.LocalDate;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focusedByMouse;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.hovered;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onPart;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.showing;

public class DatePickerSample implements ComponentSample {
    /** Windows 2000 release date. */
    private static final LocalDate DATE = LocalDate.of(2000, 2, 17);

    @Override
    public String name() {
        return "DatePicker";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), DatePicker.class);

        page.states()
                .tile("Normal", picker())
                .tile("Prompt text", withPrompt(new DatePicker()))
                .tile("Hover", hovered(picker()))
                .tile("Arrow hover", onPart(hovered(picker()), ".arrow-button", ForcedState::hovered))
                .tile("Arrow pressed", onPart(focusedByMouse(showing(hovered(picker()))), ".arrow-button",
                        arrow -> ForcedState.pressedPart(ForcedState.hovered(arrow))))
                .tile("Showing (popup open)", focusedByMouse(showing(picker())))
                .tile("Focused", focused(withDate(new FakeFocus.FocusedDatePicker())))
                .tile("Read-only editor", readOnly(picker()))
                .tile("Disabled", disabled(picker()));

        page.popups()
                .tile("Calendar (hover the days)", calendar(DATE, false))
                .tile("Calendar with week numbers", calendar(DATE, true))
                .tile("Current month (today is marked)", calendar(LocalDate.now(), false));

        page.interactive()
                .tile("Pick a date or type one", interactivePicker());

        return page.build();
    }

    private static DatePicker picker() {
        return withDate(new DatePicker());
    }

    private static <T extends DatePicker> T withDate(T picker) {
        picker.setValue(DATE);
        return picker;
    }

    private static DatePicker withPrompt(DatePicker picker) {
        picker.setPromptText("Pick a date");
        return picker;
    }

    private static DatePicker readOnly(DatePicker picker) {
        picker.setEditable(false);
        return picker;
    }

    /** The skin's real calendar, shown inline. */
    private static Node calendar(LocalDate date, boolean weekNumbers) {
        DatePicker picker = new DatePicker(date);
        picker.setShowWeekNumbers(weekNumbers);
        DatePickerSkin skin = new DatePickerSkin(picker);
        return PopupPreview.popup(picker, "combo-box-popup", skin.getPopupContent());
    }

    private static Node interactivePicker() {
        DatePicker picker = picker();
        Label status = new Label();
        status.textProperty().bind(picker.valueProperty().map(d -> "Date: " + d).orElse("No date"));
        return new VBox(8, picker, status);
    }
}
