package pl.marcinchwedczuk.fx98.browser.samples.windows;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import pl.marcinchwedczuk.fx98.controls.DialogWindow;
import pl.marcinchwedczuk.fx98.controls.GroupBox;
import pl.marcinchwedczuk.fx98.controls.MessageBox;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.detach;
import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.ownerOf;

public class DialogWindowSample implements ComponentSample {
    @Override
    public String name() {
        return "DialogWindow";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), DialogWindow.class)
                .note("A modal dialog box from the controls module: a 3px dialog frame, the content and "
                        + "75x23 buttons at the bottom right. Esc and the close button press Cancel; Enter "
                        + "presses the focused button or else the default one. The ? button (optional) "
                        + "calls the frame's onHelp handler.");

        page.states()
                .tile("Find (buttons in the content, with ?)", inline(find(null)))
                .tile("OK / Cancel / Apply", inline(options(null)));

        page.interactive()
                .tile("Open real dialogs", launchers());

        return page.build();
    }

    private static Node inline(DialogWindow dialog) {
        WindowFrame frame = dialog.getFrame();
        detach(frame);
        frame.setMaxSize(javafx.scene.layout.Region.USE_PREF_SIZE, javafx.scene.layout.Region.USE_PREF_SIZE);
        return frame;
    }

    /** Notepad's Find: its buttons are part of the content, so the button row stays empty. */
    static DialogWindow find(Window owner) {
        DialogWindow dialog = new DialogWindow(owner, "Find");
        dialog.setHelpButton(true);

        TextField what = new TextField();
        what.setPrefColumnCount(18);
        Label whatLabel = new Label("Fi_nd what:");
        whatLabel.setLabelFor(what);
        whatLabel.setMnemonicParsing(true);
        HBox whatRow = new HBox(8, whatLabel, what);
        whatRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(what, Priority.ALWAYS);

        ToggleGroup direction = new ToggleGroup();
        RadioButton up = new RadioButton("_Up");
        RadioButton down = new RadioButton("_Down");
        up.setToggleGroup(direction);
        down.setToggleGroup(direction);
        down.setSelected(true);
        GroupBox dirBox = new GroupBox("Direction", new HBox(8, up, down));

        CheckBox matchCase = new CheckBox("Match _case");
        HBox bottom = new HBox(16, matchCase, dirBox);
        bottom.setAlignment(Pos.BOTTOM_LEFT);

        Button findNext = new Button("_Find Next");
        findNext.disableProperty().bind(what.textProperty().isEmpty());
        findNext.setOnAction(e -> MessageBox.show(dialog.getStage(),
                "Cannot find \"" + what.getText() + "\"", "Notepad", MessageBox.Buttons.OK,
                MessageBox.Icon.INFORMATION));
        Button cancel = new Button("Cancel");
        cancel.setOnAction(e -> dialog.close());
        findNext.setMinWidth(75);
        cancel.setMinWidth(75);
        VBox buttons = new VBox(6, findNext, cancel);

        VBox left = new VBox(12, whatRow, bottom);
        HBox content = new HBox(11, left, buttons);
        dialog.setContent(content);
        dialog.setCancelButton(cancel);
        dialog.setDefaultButton(findNext);
        dialog.getButtonBar().setManaged(false);
        dialog.getButtonBar().setVisible(false);
        dialog.getFrame().setOnHelp(e -> MessageBox.show(dialog.getStage(),
                "Help was requested. (fx98 leaves help to the application.)", "Find",
                MessageBox.Buttons.OK, MessageBox.Icon.INFORMATION));
        return dialog;
    }

    static DialogWindow options(Window owner) {
        DialogWindow dialog = new DialogWindow(owner, "Options");
        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        TextField name = new TextField("Untitled");
        Label nameLabel = new Label("File _name:");
        nameLabel.setMnemonicParsing(true);
        nameLabel.setLabelFor(name);
        grid.addRow(0, nameLabel, name);
        grid.add(new CheckBox("_Save automatically"), 1, 1);
        grid.setPadding(new Insets(0, 0, 4, 0));
        dialog.setContent(grid);
        dialog.addButton(ButtonType.OK);
        dialog.addButton(ButtonType.CANCEL);
        Button apply = dialog.addButton(ButtonType.APPLY);
        apply.setText("_Apply");
        return dialog;
    }

    private static Node launchers() {
        Label result = new Label("Result: (none yet)");
        Button find = new Button("_Find...");
        find.setOnAction(e -> find(ownerOf(find)).showAndWait());
        Button options = new Button("_Options...");
        options.setOnAction(e -> result.setText("Result: " + options(ownerOf(options)).showAndWait()
                .map(ButtonType::getText).orElse("(closed)")));
        HBox buttons = new HBox(6, find, options);
        return new VBox(8, buttons, result);
    }

}
