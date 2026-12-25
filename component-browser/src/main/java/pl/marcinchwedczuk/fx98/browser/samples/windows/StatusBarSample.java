package pl.marcinchwedczuk.fx98.browser.samples.windows;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import pl.marcinchwedczuk.fx98.controls.StatusBar;
import pl.marcinchwedczuk.fx98.controls.StatusBarPane;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.explorerStatusBar;
import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.inlineFrame;
import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.menu;
import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.windowIcon;

public class StatusBarSample implements ComponentSample {
    @Override
    public String name() {
        return "StatusBar";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), StatusBar.class)
                .note("Sunken panes and a size grip from the controls module. Panes take their preferred "
                        + "width; panes that grow share the rest. Simple text shows one pane across the bar. "
                        + "The grip resizes the enclosing WindowFrame (or the stage), and hides while the "
                        + "window is maximized or not resizable.");

        page.states()
                .tile("Explorer's panes", sized(explorerStatusBar()))
                .tile("Simple text", sized(simple()))
                .tile("Without grip", sized(noGrip()))
                .tile("In a window", inWindow());

        page.interactive()
                .tile("Resize a real window by its grip", openButton());

        return page.build();
    }

    private static Node sized(StatusBar bar) {
        bar.setPrefWidth(420);
        return bar;
    }

    private static StatusBar simple() {
        StatusBar bar = new StatusBar(new StatusBarPane("Hidden"));
        bar.setSimpleText("Opens a new window for the current folder.");
        return bar;
    }

    private static StatusBar noGrip() {
        StatusBarPane a = new StatusBarPane("Ln 1, Col 1");
        a.setGrow(true);
        StatusBar bar = new StatusBar(a, new StatusBarPane("NUM"), new StatusBarPane("INS"));
        bar.setSizeGripVisible(false);
        return bar;
    }

    private static Node inWindow() {
        StackPane client = new StackPane(new Label("Client area"));
        client.setStyle("-fx-background-color: white;");
        BorderPane content = new BorderPane(client);
        content.setBottom(explorerStatusBar());
        WindowFrame f = new WindowFrame("My Documents", content);
        f.setIcon(windowIcon());
        return inlineFrame(f, 480, 140);
    }

    private static Node openButton() {
        Button open = new Button("_Open a window with a status bar");
        open.setOnAction(e -> {
            Stage stage = new Stage();
            stage.setTitle("Status bar");
            StatusBar bar = explorerStatusBar();
            CheckBox simple = new CheckBox("_Simple text (as while a menu is open)");
            simple.selectedProperty().addListener((obs, old, now) ->
                    bar.setSimpleText(now ? "Opens the selected item." : null));
            MenuItem item = new MenuItem("_Open");
            MenuBar menuBar = new MenuBar(menu("_File", item));
            // Explorer shows the highlighted menu item's help in simple mode.
            menuBar.getMenus().getFirst().setOnShown(ev -> bar.setSimpleText("Opens the selected item."));
            menuBar.getMenus().getFirst().setOnHidden(ev -> bar.setSimpleText(simple.isSelected() ? "Opens the selected item." : null));
            BorderPane center = new BorderPane();
            center.setTop(simple);
            BorderPane.setMargin(simple, new Insets(11));
            BorderPane content = new BorderPane(center);
            content.setTop(menuBar);
            content.setBottom(bar);
            WindowFrame frame = WindowFrame.decorate(stage, content);
            frame.setIcon(windowIcon());
            stage.setWidth(480);
            stage.setHeight(260);
            stage.show();
        });
        return open;
    }
}
