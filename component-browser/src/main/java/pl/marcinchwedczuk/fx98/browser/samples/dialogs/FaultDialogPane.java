package pl.marcinchwedczuk.fx98.browser.samples.dialogs;

import javafx.geometry.Insets;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Font;

/**
 * An error Alert's pane laid out like Windows 9x's "This program has
 * performed an illegal operation" box: the icon and the message, Close and
 * Details &gt;&gt; stacked on the right, and the details (a read-only,
 * fixed-pitch text box) under all of them once Details &gt;&gt; is pressed.
 * Details &gt;&gt; then stays disabled: the box can't be hidden again.
 *
 * <p>Set it with {@code alert.setDialogPane(...)}. The icon is the theme's
 * error icon (the pane has the classes {@code alert error}). The pane has no
 * button bar: its buttons are part of the content.
 */
final class FaultDialogPane extends DialogPane {
    /** Windows' box: Details &gt;&gt; 31px under Close, the details 14px under that. */
    private static final double DETAILS_BUTTON_GAP = 31;
    private static final double DETAILS_GAP = 14;
    private static final double MARGIN = 11;
    private static final double MESSAGE_WIDTH = 250;
    /** The theme's 75px minimum is for button bars; these buttons are in the content. */
    private static final double BUTTON_WIDTH = 75;

    private final Button closeButton;
    private final Button detailsButton = new Button("_Details >>");

    FaultDialogPane(String message, String details) {
        getStyleClass().addAll("alert", "error", "fault-dialog");
        getButtonTypes().add(ButtonType.CLOSE);

        Label text = new Label(message);
        text.setWrapText(true);
        text.setPrefWidth(MESSAGE_WIDTH);
        text.setMinHeight(Label.USE_PREF_SIZE);

        // Created by DialogPane, so it closes the dialog with CLOSE.
        closeButton = (Button) createButton(ButtonType.CLOSE);
        closeButton.setDefaultButton(true);

        closeButton.setMinWidth(BUTTON_WIDTH);
        detailsButton.setMinWidth(BUTTON_WIDTH);
        detailsButton.setOnAction(e -> setExpanded(true));
        detailsButton.disableProperty().bind(expandedProperty());

        GridPane content = new GridPane();
        content.add(text, 0, 0, 1, 2);
        content.add(closeButton, 1, 0);
        content.add(detailsButton, 1, 1);
        GridPane.setValignment(text, VPos.TOP);
        GridPane.setValignment(closeButton, VPos.TOP);
        GridPane.setMargin(text, new Insets(0, 2 * MARGIN, 0, 0));
        GridPane.setMargin(detailsButton, new Insets(DETAILS_BUTTON_GAP, 0, 0, 0));
        setContent(content);

        TextArea box = new TextArea(details);
        box.setEditable(false);
        box.setFocusTraversable(false);
        box.setFont(fixedPitchFont());
        box.setPrefRowCount(9);
        box.setPrefColumnCount(10);
        // DialogPane gives the expandable content the full width and no
        // button bar comes after it here, so the margins are the holder's.
        StackPane holder = new StackPane(box);
        holder.setPadding(new Insets(DETAILS_GAP - MARGIN, MARGIN, MARGIN, MARGIN));
        setExpandableContent(holder);
    }

    /** Courier New, as on Windows; JavaFX's monospaced font where it's missing (most Linux systems). */
    private static Font fixedPitchFont() {
        String family = Font.getFamilies().contains("Courier New") ? "Courier New" : "Monospaced";
        return Font.font(family, 12);
    }

    /** No button bar: Close and Details &gt;&gt; are in the content. */
    @Override
    protected Node createButtonBar() {
        return null;
    }

    Button getCloseButton() {
        return closeButton;
    }

    Button getDetailsButton() {
        return detailsButton;
    }
}
