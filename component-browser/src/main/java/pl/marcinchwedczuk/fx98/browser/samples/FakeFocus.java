package pl.marcinchwedczuk.fx98.browser.samples;

import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controls that report themselves as focused without taking keyboard focus
 * from the window.
 *
 * <p>Some skins react to the real {@code focused} property rather than to the
 * {@code :focused} pseudo-class: text skins draw the caret and selection only
 * for a focused control, and ComboBox/Spinner/DatePicker pass focus on to
 * their editor. JavaFX's own ComboBox editor uses the same trick
 * ({@code FakeFocusTextField}). {@link javafx.scene.Node#setFocused} is
 * protected, hence one tiny subclass per control.
 *
 * <p>Focus is set once the skin is installed, because some skins only react
 * to focus changes, not to the state at creation time.
 *
 * <p>Side effect: ancestors of a fake-focused control report
 * {@code :focus-within} while it is shown.
 */
public final class FakeFocus {
    private FakeFocus() { }

    private static void focusWhenSkinned(Control control, Runnable setFocused) {
        control.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                setFocused.run();
            }
        });
    }

    public static final class FocusedTextField extends TextField {
        public FocusedTextField() {
            focusWhenSkinned(this, () -> setFocused(true));
        }
    }

    public static final class FocusedPasswordField extends PasswordField {
        public FocusedPasswordField() {
            focusWhenSkinned(this, () -> setFocused(true));
        }
    }

    public static final class FocusedTextArea extends TextArea {
        public FocusedTextArea() {
            focusWhenSkinned(this, () -> setFocused(true));
        }
    }

    public static final class FocusedComboBox<T> extends ComboBox<T> {
        @SafeVarargs
        public FocusedComboBox(T... items) {
            super(FXCollections.observableArrayList(items));
            focusWhenSkinned(this, () -> setFocused(true));
        }
    }

    public static final class FocusedSpinner extends Spinner<Integer> {
        public FocusedSpinner(int min, int max, int initial) {
            super(min, max, initial);
            focusWhenSkinned(this, () -> setFocused(true));
        }
    }

    public static final class FocusedDatePicker extends DatePicker {
        public FocusedDatePicker() {
            focusWhenSkinned(this, () -> setFocused(true));
        }
    }
}
