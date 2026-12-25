package pl.marcinchwedczuk.fx98.browser.samples;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.util.Objects;

/**
 * Builds a preview page: a title, followed by sections of captioned tiles.
 *
 * <pre>{@code
 * SamplePage page = new SamplePage("Button", Button.class);
 * page.states()
 *     .tile("Normal", new Button("Button"))
 *     .tile("Hover", ForcedState.hovered(new Button("Button")));
 * page.interactive()
 *     .tile("Try me", new Button("Click"));
 * return page.build();
 * }</pre>
 */
public final class SamplePage {
    private final VBox root = new VBox();

    public SamplePage(String title, Class<?> componentClass) {
        root.getStyleClass().add("samplePage");
        root.getStylesheets().add(stylesheet());

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("sampleTitle");

        Label classLabel = new Label(componentClass.getName());
        classLabel.getStyleClass().add("sampleClass");

        root.getChildren().addAll(titleLabel, classLabel);
    }

    /** A short remark shown under the title, e.g. a limitation of the preview. */
    public SamplePage note(String text) {
        Label note = new Label(text);
        note.getStyleClass().add("sampleNote");
        note.setWrapText(true);
        root.getChildren().add(note);
        return this;
    }

    /**
     * Static tiles showing one state each. Tiles are frozen so the states
     * forced with {@link ForcedState} are not changed by the mouse or focus.
     */
    public Section states() {
        return section("States", true);
    }

    /** Another frozen section of states, e.g. for an editable variant of the control. */
    public Section states(String title) {
        return section(title, true);
    }

    /** Additional static tiles, e.g. with icons or long text. Also frozen. */
    public Section variants() {
        return section("Variants", true);
    }

    /**
     * Popup content shown inline (see {@link PopupPreview}). Live, so hover
     * effects inside the popup can be tried with the mouse.
     */
    public Section popups() {
        return section("Popup (shown inline)", false);
    }

    /** Live controls the user can click and type into. */
    public Section interactive() {
        return section("Interactive", false);
    }

    private Section section(String title, boolean frozen) {
        Label header = new Label(title);
        header.getStyleClass().add("sampleSectionHeader");

        FlowPane tiles = new FlowPane();
        tiles.getStyleClass().add("sampleSection");

        root.getChildren().addAll(header, tiles);
        return new Section(tiles, frozen);
    }

    public Node build() {
        return root;
    }

    private static String stylesheet() {
        return Objects.requireNonNull(SamplePage.class.getResource("SamplePage.css"),
                "SamplePage.css not found, was SCSS compiled?").toExternalForm();
    }

    public static final class Section {
        private final FlowPane tiles;
        private final boolean frozen;

        private Section(FlowPane tiles, boolean frozen) {
            this.tiles = tiles;
            this.frozen = frozen;
        }

        public Section tile(String caption, Node content) {
            if (frozen) {
                ForcedState.frozen(content);
            }

            Label captionLabel = new Label(caption);
            captionLabel.getStyleClass().add("sampleCaption");

            VBox tile = new VBox(captionLabel, content);
            tile.getStyleClass().add("sampleTile");
            tiles.getChildren().add(tile);
            return this;
        }
    }
}
