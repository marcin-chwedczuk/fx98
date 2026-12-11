package pl.marcinchwedczuk.fx98.gui.samples.textinput;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;
import pl.marcinchwedczuk.fx98.gui.samples.SamplePage;

import java.util.function.Supplier;

import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.gui.samples.ForcedState.hovered;

/**
 * States shared by all text input controls.
 *
 * <p>Text skins draw the caret and the selection based on the control's real
 * {@code focused} property, not on the {@code :focused} pseudo-class. So the
 * focused tiles use subclasses that mark themselves as focused (see
 * {@link FakeFocus}), the same trick JavaFX uses for the editor of a ComboBox.
 */
final class TextInputStates {
    private final Supplier<? extends TextInputControl> factory;
    private final Supplier<? extends TextInputControl> focusedFactory;
    private final String sampleText;

    /**
     * @param factory        creates an empty control, sized for a tile
     * @param focusedFactory the same, but the control reports itself as focused
     * @param sampleText     text used by the "with text" states
     */
    TextInputStates(Supplier<? extends TextInputControl> factory,
                    Supplier<? extends TextInputControl> focusedFactory,
                    String sampleText) {
        this.factory = factory;
        this.focusedFactory = focusedFactory;
        this.sampleText = sampleText;
    }

    void addTo(SamplePage.Section states) {
        states
                .tile("Empty", create(factory, null))
                .tile("With text", create(factory, sampleText))
                .tile("Prompt text", withPrompt(factory))
                .tile("Hover", hovered(create(factory, sampleText)))
                .tile("Focused", focused(create(focusedFactory, sampleText)))
                .tile("Focused, prompt text", focused(withPrompt(focusedFactory)))
                .tile("Selected text", selected(create(factory, sampleText)))
                .tile("Selected text, focused", focused(selected(create(focusedFactory, sampleText))))
                .tile("Read-only", readOnly(create(factory, sampleText)))
                .tile("Read-only, focused", focused(readOnly(create(focusedFactory, sampleText))))
                .tile("Disabled", disabled(create(factory, null)))
                .tile("Disabled with text", disabled(create(factory, sampleText)));
    }

    private static TextInputControl create(Supplier<? extends TextInputControl> factory, String text) {
        TextInputControl control = factory.get();
        if (text != null) {
            control.setText(text);
            // Caret at the end, like after typing.
            control.end();
        }
        return control;
    }

    private static TextInputControl withPrompt(Supplier<? extends TextInputControl> factory) {
        TextInputControl control = factory.get();
        control.setPromptText("Prompt text");
        return control;
    }

    /** Selects a few characters in the middle of the text. */
    static <T extends TextInputControl> T selected(T control) {
        int length = control.getLength();
        control.selectRange(Math.min(2, length), Math.min(9, length));
        return control;
    }

    static <T extends TextInputControl> T readOnly(T control) {
        control.setEditable(false);
        return control;
    }

    /**
     * A label whose underlined letter moves focus to {@code target}.
     * The shortcut is Alt+letter, or Cmd+letter on macOS, so avoid letters
     * used by editing shortcuts (A, C, V, X, Z) as they would be taken over.
     */
    static Label mnemonicLabel(String text, Node target) {
        Label label = new Label(text);
        label.setMnemonicParsing(true);
        label.setLabelFor(target);
        return label;
    }

    /**
     * Marks a text control as focused without taking keyboard focus from the
     * rest of the window. {@link javafx.scene.Node#setFocused} is protected,
     * hence one tiny subclass per control.
     */
    static final class FakeFocus {
        private FakeFocus() { }

        static final class TextField extends javafx.scene.control.TextField {
            TextField() {
                setFocused(true);
            }
        }

        static final class PasswordField extends javafx.scene.control.PasswordField {
            PasswordField() {
                setFocused(true);
            }
        }

        static final class TextArea extends javafx.scene.control.TextArea {
            TextArea() {
                setFocused(true);
            }
        }
    }
}
