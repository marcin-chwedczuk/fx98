package pl.marcinchwedczuk.fx98.browser.samples.windows;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pl.marcinchwedczuk.fx98.controls.CaptionButton;
import pl.marcinchwedczuk.fx98.controls.MessageBox;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.explorerContent;
import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.inlineFrame;
import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.ownerOf;
import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.windowIcon;

public class WindowFrameSample implements ComponentSample {
    @Override
    public String name() {
        return "WindowFrame";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), WindowFrame.class)
                .note("A window's frame and caption, from the controls module. WindowFrame.decorate(stage, "
                        + "content) puts it on a transparent stage (no native title bar, rounded corners "
                        + "or shadow). Drag the caption to move, the edges to resize; double-click the "
                        + "caption to maximize; click the icon (or Alt+Space) for the system menu; Alt+F4 "
                        + "closes. The ? button shows only on windows without minimize and maximize buttons.");

        page.states()
                .tile("Active, sizable", frame("My Documents", true, f -> { }))
                .tile("Inactive", frame("My Documents", false, f -> { }))
                .tile("Dialog frame with ?", dialogFrame())
                .tile("Maximize not allowed", frame("Calculator", true, f -> {
                    f.setSizable(false);
                    f.setMaximizable(false);
                }))
                .tile("Close disabled", frame("Copying...", true, f -> {
                    f.setMinimizable(false);
                    f.setMaximizable(false);
                    f.setClosable(false);
                    f.setIcon(null);
                }))
                .tile("Long title", frame("A window with a title much too long to fit its caption", true, f -> { }))
                .tile("Close pressed", frame("Pressed", true, f ->
                        ForcedState.pressed(f.getCaptionButton(CaptionButton.Kind.CLOSE))))
                .tile("Minimize pressed (inactive)", frame("Pressed", false, f ->
                        ForcedState.pressed(f.getCaptionButton(CaptionButton.Kind.MINIMIZE))));

        page.interactive()
                .tile("Open real windows", launchers());

        return page.build();
    }

    private static WindowFrame frame(String title, boolean active, java.util.function.Consumer<WindowFrame> setup) {
        Label body = new Label("Client area");
        StackPane content = new StackPane(body);
        content.setStyle("-fx-background-color: white;");
        WindowFrame f = new WindowFrame(title, content);
        f.setIcon(windowIcon());
        f.setActive(active);
        setup.accept(f);
        return inlineFrame(f, 260, 110);
    }

    private static WindowFrame dialogFrame() {
        Label body = new Label("Fi_nd what:");
        VBox content = new VBox(body);
        content.setPadding(new Insets(11));
        WindowFrame f = new WindowFrame("Find", content);
        f.setSizable(false);
        f.setMinimizable(false);
        f.setMaximizable(false);
        f.setHelpButton(true);
        return inlineFrame(f, 260, 110);
    }

    private static Node launchers() {
        Button explorer = new Button("_Explorer window");
        explorer.setOnAction(e -> openExplorer(ownerOf(explorer)));

        Button fixed = new Button("_Fixed-size window");
        fixed.setOnAction(e -> openFixed());

        Button help = new Button("Window with _? button");
        help.setOnAction(e -> openHelpWindow());

        FlowPane buttons = new FlowPane(6, 6, explorer, fixed, help);
        buttons.setPrefWrapLength(420);
        return buttons;
    }

    static void openExplorer(javafx.stage.Window owner) {
        Stage stage = new Stage();
        stage.setTitle("My Documents");
        BorderPane content = explorerContent(true);
        WindowFrame frame = WindowFrame.decorate(stage, content);
        frame.setIcon(windowIcon());
        stage.setWidth(640);
        stage.setHeight(440);
        stage.show();
    }

    private static void openFixed() {
        Stage stage = new Stage();
        stage.setTitle("Fixed size");
        CheckBox check = new CheckBox("_Always on top");
        check.selectedProperty().addListener((obs, old, now) -> stage.setAlwaysOnTop(now));
        VBox content = new VBox(8, new Label("This window has a dialog frame: it can't be resized or maximized."), check);
        content.setPadding(new Insets(11));
        WindowFrame frame = WindowFrame.decorate(stage, content);
        frame.setIcon(windowIcon());
        frame.setSizable(false);
        frame.setMaximizable(false);
        stage.setWidth(380);
        stage.setHeight(130);
        stage.show();
    }

    private static void openHelpWindow() {
        Stage stage = new Stage();
        stage.setTitle("Display Properties");
        TextArea log = new TextArea();
        log.setEditable(false);
        log.setPrefRowCount(5);
        VBox content = new VBox(8, new Label("Click the ? button in the caption."), log);
        content.setPadding(new Insets(11));
        WindowFrame frame = WindowFrame.decorate(stage, content);
        frame.setSizable(false);
        frame.setMinimizable(false);
        frame.setMaximizable(false);
        frame.setHelpButton(true);
        frame.setOnHelp(e -> log.appendText("Help requested\n"));
        frame.setOnCloseRequest(e -> {
            if (MessageBox.show(stage, "Close this window?", "Display Properties",
                    MessageBox.Buttons.YES_NO, MessageBox.Icon.QUESTION) != MessageBox.Result.YES) {
                e.consume();
            }
        });
        stage.setWidth(360);
        stage.setHeight(200);
        stage.show();
    }
}
