package pl.marcinchwedczuk.fx98.browser.samples;

import javafx.scene.Node;
import javafx.scene.control.Label;

/** Small helpers for building the live parts of sample pages. */
public final class SampleControls {
    private SampleControls() { }

    /**
     * A label whose underlined letter moves focus to {@code target}.
     * The shortcut is Alt+letter, or Cmd+letter on macOS, so avoid letters
     * used by editing shortcuts (A, C, V, X, Z) as they would be taken over.
     */
    public static Label mnemonicLabel(String text, Node target) {
        Label label = new Label(text);
        label.setMnemonicParsing(true);
        label.setLabelFor(target);
        return label;
    }
}
