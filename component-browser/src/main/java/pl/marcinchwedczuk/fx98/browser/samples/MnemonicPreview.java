package pl.marcinchwedczuk.fx98.browser.samples;

import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.control.Labeled;
import javafx.scene.control.SkinBase;
import javafx.scene.shape.Line;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/**
 * Shows a control's mnemonic underline, as while Alt is held.
 *
 * <p>The skin draws the underline as a {@code .mnemonic-underline} Line, a
 * child of the labeled that draws the text (in a menu button, its inner
 * label; in a titled pane, the pane, not its title region), shown by the theme while that labeled is {@code :show-mnemonics}.
 * This forces that state on it.
 *
 * <p>JavaFX never creates the underline on macOS. There this adds the Line
 * itself, to the same labeled's skin and where the skin puts it on other
 * platforms (under the mnemonic letter, at the bottom of the text line), so
 * the theme's CSS styles it like the real one.
 */
public final class MnemonicPreview {
    private static final boolean MAC = System.getProperty("os.name", "").toLowerCase().contains("mac");

    private MnemonicPreview() { }

    /** The control (text with a {@code _} before the mnemonic letter), with its underline shown. */
    public static <T extends Labeled> T showingMnemonics(T control) {
        control.setMnemonicParsing(true);
        ForcedState.showingMnemonics(control);

        Line underline = new Line();
        underline.getStyleClass().setAll("mnemonic-underline");
        underline.setManaged(false);
        // After each layout pass: the skin may have rebuilt its children.
        control.needsLayoutProperty().addListener((obs, was, needsLayout) -> {
            if (!needsLayout) {
                update(control, underline);
            }
        });
        // Already laid out (a menu bar's buttons are when the bar's skin is
        // set): now, a later layout may not come.
        if (control.getSkin() != null && !control.isNeedsLayout()) {
            update(control, underline);
        }
        return control;
    }

    private static void update(Labeled control, Line underline) {
        String raw = control.getText();
        int index = raw == null ? -1 : raw.indexOf('_');
        if (index < 0 || index + 1 >= raw.length()) {
            return;
        }
        String clean = raw.substring(0, index) + raw.substring(index + 1);
        // The control's own text, not one in its graphic or content.
        Text text = control.lookupAll(".text").stream()
                .filter(node -> node instanceof Text t && clean.equals(t.getText()))
                .map(Text.class::cast)
                .findFirst().orElse(null);
        Labeled owner = text == null ? null : ownerOf(text);
        if (owner == null) {
            return;
        }
        ForcedState.showingMnemonics(owner);
        if (!MAC || !(owner.getSkin() instanceof SkinBase<?> skin)) {
            return;
        }
        if (!skin.getChildren().contains(underline)) {
            skin.getChildren().add(underline);
        }
        place(owner, text, clean, index, underline);
    }

    /** Mirrors LabeledSkinBase: x after the letters before the mnemonic, y one text line below the text's top. */
    private static void place(Labeled owner, Text text, String clean, int index, Line underline) {
        Font font = text.getFont();
        double before = width(font, clean.substring(0, index));
        double letter = width(font, clean.substring(index, index + 1));
        Bounds bounds = owner.sceneToLocal(text.localToScene(text.getLayoutBounds()));

        underline.setStartX(0);
        underline.setStartY(0);
        underline.setEndY(0);
        // Text-only labels get a 2px shorter line (as in the skin).
        underline.setEndX(owner.getGraphic() == null ? letter - 2 : letter);
        underline.relocate(
                Math.round(bounds.getMinX() + before),
                Math.round(bounds.getMinY() + bounds.getHeight()));
    }

    /** The nearest labeled above the text: the one whose skin holds it. */
    private static Labeled ownerOf(Node text) {
        for (Node node = text.getParent(); node != null; node = node.getParent()) {
            if (node instanceof Labeled labeled) {
                return labeled;
            }
        }
        return null;
    }

    private static double width(Font font, String s) {
        Text measure = new Text(s);
        measure.setFont(font);
        return measure.getLayoutBounds().getWidth();
    }
}
