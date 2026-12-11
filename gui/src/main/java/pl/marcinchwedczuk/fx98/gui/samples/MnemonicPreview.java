package pl.marcinchwedczuk.fx98.gui.samples;

import javafx.css.PseudoClass;
import javafx.geometry.Bounds;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Labeled;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * Shows a control's mnemonic underline, as while Alt is held.
 *
 * <p>JavaFX never creates the underline on macOS. There the underline is drawn
 * here instead, where the skin puts it on other platforms: under the mnemonic
 * letter, at the bottom of the text line, as a {@code .mnemonic-underline}
 * Line, so the theme's CSS styles it like the real one.
 */
public final class MnemonicPreview {
    private static final PseudoClass SHOW_MNEMONICS = PseudoClass.getPseudoClass("show-mnemonics");
    private static final boolean MAC = System.getProperty("os.name", "").toLowerCase().contains("mac");

    private MnemonicPreview() { }

    /** The control (text with a {@code _} before the mnemonic letter) with its underline shown. */
    public static Node showingMnemonics(Labeled control) {
        control.setMnemonicParsing(true);
        ForcedState.showingMnemonics(control);
        if (!MAC) {
            return control;
        }

        Line underline = new Line();
        underline.getStyleClass().setAll("mnemonic-underline");
        underline.setManaged(false);
        Group wrapper = new Group(control, underline) {
            @Override
            protected void layoutChildren() {
                super.layoutChildren();
                place(control, underline);
            }
        };
        // The theme shows the underline under :show-mnemonics (grey when disabled).
        wrapper.pseudoClassStateChanged(SHOW_MNEMONICS, true);
        wrapper.setDisable(control.isDisable());
        return wrapper;
    }

    /** Mirrors LabeledSkinBase: x after the letters before the mnemonic, y one text line below the text's top. */
    private static void place(Labeled control, Line underline) {
        Node node = control.lookup(".text");
        int index = control.getText() == null ? -1 : control.getText().indexOf('_');
        if (!(node instanceof Text text) || index < 0) {
            return;
        }
        String clean = text.getText();
        if (index >= clean.length()) {
            return;
        }
        Font font = text.getFont();
        double before = width(font, clean.substring(0, index));
        double letter = width(font, clean.substring(index, index + 1));
        Bounds bounds = text.getBoundsInParent();

        underline.setStartX(0);
        underline.setStartY(0);
        underline.setEndY(0);
        // Text-only labels get a 2px shorter line (as in the skin).
        underline.setEndX(control.getGraphic() == null ? letter - 2 : letter);
        underline.relocate(
                Math.round(control.getLayoutX() + bounds.getMinX() + before),
                Math.round(control.getLayoutY() + bounds.getMinY() + bounds.getHeight()));
    }

    private static double width(Font font, String s) {
        Text measure = new Text(s);
        measure.setFont(font);
        return measure.getLayoutBounds().getWidth();
    }
}
