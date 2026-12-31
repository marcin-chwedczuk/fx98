package pl.marcinchwedczuk.fx98.controls;

import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.WindowEvent;

import java.util.Optional;

/**
 * A Windows 98 dialog box: a modal window with a fixed (3px) dialog frame, no
 * minimize or maximize button, the content and a row of 75x23 buttons at the
 * bottom right (or centred, for a message box).
 *
 * <p>Like Windows' dialog manager: Esc presses the cancel button (a button of
 * {@link ButtonData#CANCEL_CLOSE}), the close button and Alt+F4 do the same,
 * and Enter presses the focused button, or the default one (the first {@link
 * ButtonData#isDefaultButton() default} button) when no button has the focus.
 * A button closes the dialog with its type as the result, except
 * {@link ButtonData#APPLY}; consume its {@link ActionEvent} in an event
 * filter to keep the dialog open (for example when input is invalid).
 *
 * <p>When it opens, the first control of the content has the focus, or the
 * default button if there is none. To choose another node, call its {@link
 * Node#requestFocus()} before showing the dialog, or in the stage's {@code
 * onShown}.
 *
 * <p>The <b>?</b> button shows with {@link #setHelpButton(boolean)}; listen to
 * it with {@link WindowFrame#setOnHelp}.
 *
 * <p>Style classes: {@code dialog-window} on the frame's content, with
 * {@code dialog-content} and {@code dialog-buttons}.
 */
public class DialogWindow {
    private final Stage stage = new Stage();
    private final WindowFrame frame;
    private final BorderPane root = new BorderPane();
    private final StackPane contentHolder = new StackPane();
    private final HBox buttonBar = new HBox();
    private Button defaultButton;
    /** The button drawn as the default now: the focused one, or else {@link #defaultButton}. */
    private Button currentDefault;
    private Button cancelButton;
    private ButtonType result;
    /** The button that had the focus when the dialog was last hidden. */
    private Node focusedWhenHidden;

    public DialogWindow(Window owner, String title) {
        if (owner != null) {
            stage.initOwner(owner);
            stage.initModality(Modality.WINDOW_MODAL);
        } else {
            stage.initModality(Modality.APPLICATION_MODAL);
        }
        stage.setTitle(title == null ? "" : title);
        stage.setResizable(false);

        root.getStyleClass().add("dialog-window");
        contentHolder.getStyleClass().add("dialog-content");
        buttonBar.getStyleClass().add("dialog-buttons");
        root.setCenter(contentHolder);
        root.setBottom(buttonBar);

        frame = WindowFrame.decorate(stage, root);
        frame.setSizable(false);
        frame.setMinimizable(false);
        frame.setMaximizable(false);
        // The close button is Cancel.
        frame.setOnCloseRequest(e -> {
            // (Consumed: a handler the application added keeps it open.)
            if (cancelButton != null && !e.isConsumed()) {
                e.consume();
                cancelButton.fire();
            }
        });

        Scene scene = stage.getScene();
        ChangeListener<Node> focusListener = (obs, old, now) -> moveDefault(now);
        scene.focusOwnerProperty().addListener(focusListener);
        stage.addEventHandler(WindowEvent.WINDOW_HIDDEN, e ->
                focusedWhenHidden = scene.getFocusOwner() instanceof Button b && b.getParent() == buttonBar ? b : null);
    }

    public Stage getStage() {
        return stage;
    }

    public WindowFrame getFrame() {
        return frame;
    }

    /** The dialog's root pane (style class {@code dialog-window}), for extra style classes. */
    public BorderPane getRoot() {
        return root;
    }

    /** What the dialog shows above its buttons; null for nothing. */
    public void setContent(Node content) {
        if (content == null) contentHolder.getChildren().clear();
        else contentHolder.getChildren().setAll(content);
    }

    /** The button row. Its alignment (bottom right by default) can change; a message box centres it. */
    public HBox getButtonBar() {
        return buttonBar;
    }

    public void setHelpButton(boolean value) {
        frame.setHelpButton(value);
    }

    /** Adds a button for {@code type}, in the order called. */
    public Button addButton(ButtonType type) {
        Button button = new Button(type.getText());
        ButtonData data = type.getButtonData();
        if (data.isDefaultButton() && defaultButton == null) {
            setDefaultButton(button);
        }
        if (data == ButtonData.CANCEL_CLOSE && cancelButton == null) {
            cancelButton = button;
            button.setCancelButton(true);
        }
        button.setOnAction(e -> {
            if (data == ButtonData.APPLY) return;
            result = type;
            stage.close();
        });
        buttonBar.getChildren().add(button);
        return button;
    }

    /** Makes {@code button} the default one (pressed by Enter when no button has the focus). */
    public void setDefaultButton(Button button) {
        if (defaultButton != null) defaultButton.setDefaultButton(false);
        defaultButton = button;
        if (button != null) button.setDefaultButton(true);
        currentDefault = button;
    }

    /** Makes {@code button} the one Esc and the close button press. */
    public void setCancelButton(Button button) {
        if (cancelButton != null) cancelButton.setCancelButton(false);
        cancelButton = button;
        if (button != null) button.setCancelButton(true);
        frame.setClosable(button != null);
    }

    /** The focused push button is the default one while it has the focus, as on Windows. */
    private void moveDefault(Node focused) {
        Button target = focused instanceof Button b ? b : defaultButton;
        if (currentDefault != null && currentDefault != target) currentDefault.setDefaultButton(false);
        if (defaultButton != null && defaultButton != target) defaultButton.setDefaultButton(false);
        if (target != null) target.setDefaultButton(true);
        currentDefault = target;
    }

    /** Closes the dialog with no result (or the result given by a button). */
    public void close() {
        stage.close();
    }

    /** Shows the dialog, centred on its owner, and waits until it closes. */
    public Optional<ButtonType> showAndWait() {
        result = null;
        sizeAndCenter();
        chooseFocus();
        stage.showAndWait();
        return Optional.ofNullable(result);
    }

    /** Shows the dialog without waiting. */
    public void show() {
        result = null;
        sizeAndCenter();
        chooseFocus();
        stage.show();
    }

    /** Sets the initial focus, unless the application has: a button left over from the last time doesn't count. */
    private void chooseFocus() {
        Node owner = stage.getScene().getFocusOwner();
        if (owner != null && owner != focusedWhenHidden) return;
        Node first = MdiDesktop.firstFocusable(contentHolder);
        if (first == null) first = defaultButton;
        if (first != null) first.requestFocus();
    }

    public Optional<ButtonType> getResult() {
        return Optional.ofNullable(result);
    }

    private void sizeAndCenter() {
        frame.applyCss();
        double w = Math.ceil(frame.prefWidth(-1));
        double h = Math.ceil(frame.prefHeight(w));
        stage.setWidth(w);
        stage.setHeight(h);
        Window owner = stage.getOwner();
        Rectangle2D area = owner != null
                ? new Rectangle2D(owner.getX(), owner.getY(), owner.getWidth(), owner.getHeight())
                : Screen.getPrimary().getVisualBounds();
        stage.setX(Math.round(area.getMinX() + (area.getWidth() - w) / 2));
        stage.setY(Math.round(area.getMinY() + (area.getHeight() - h) / 2));
    }
}
