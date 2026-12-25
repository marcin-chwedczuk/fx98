package pl.marcinchwedczuk.fx98.browser.samples.windows;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pl.marcinchwedczuk.fx98.controls.MdiDesktop;
import pl.marcinchwedczuk.fx98.controls.MdiMenuBar;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;
import pl.marcinchwedczuk.fx98.controls.StatusBar;
import pl.marcinchwedczuk.fx98.controls.StatusBarPane;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.documentIcon;
import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.inlineFrame;
import static pl.marcinchwedczuk.fx98.browser.samples.windows.WindowSamples.windowIcon;

public class MdiDesktopSample implements ComponentSample {
    @Override
    public String name() {
        return "MdiDesktop";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), MdiDesktop.class)
                .note("A multiple-document interface: child windows clipped to the grey workspace. "
                        + "Maximize a child to merge it into the application (its icon and buttons move to "
                        + "the menu bar, its title into the caption). Ctrl+F6 switches children, Ctrl+F4 "
                        + "closes one, Alt+- opens a child's system menu. The Window menu cascades, tiles "
                        + "and lists the children.");

        page.interactive()
                .tile("An MDI application inline (its own caption buttons do nothing here)", inlineApp())
                .tile("In a real window", openButton());

        return page.build();
    }

    private static Node inlineApp() {
        WindowFrame frame = new WindowFrame();
        frame.setIcon(windowIcon());
        frame.setContent(mdiApp(frame));
        return inlineFrame(frame, 640, 420);
    }

    private static Node openButton() {
        Button open = new Button("_Open the MDI application");
        open.setOnAction(e -> {
            Stage stage = new Stage();
            WindowFrame frame = WindowFrame.decorate(stage, null);
            frame.setIcon(windowIcon());
            frame.setContent(mdiApp(frame));
            stage.setWidth(700);
            stage.setHeight(500);
            stage.show();
        });
        return open;
    }

    /** A little MDI editor: the frame's title follows a maximized child. */
    static Node mdiApp(WindowFrame frame) {
        MdiDesktop desktop = new MdiDesktop();
        int[] counter = {0};

        MenuItem newItem = new MenuItem("_New");
        newItem.setAccelerator(KeyCombination.valueOf("Shortcut+N"));
        newItem.setOnAction(e -> openDocument(desktop, ++counter[0]));
        MenuItem closeItem = new MenuItem("_Close");
        closeItem.setOnAction(e -> {
            if (desktop.getActiveWindow() != null) desktop.getActiveWindow().close();
        });
        Menu file = new Menu("_File", null, newItem, closeItem);

        MenuItem cascade = new MenuItem("_Cascade");
        cascade.setOnAction(e -> desktop.cascade());
        MenuItem tile = new MenuItem("_Tile");
        tile.setOnAction(e -> desktop.tileVertically());
        MenuItem tileH = new MenuItem("Tile _Horizontally");
        tileH.setOnAction(e -> desktop.tileHorizontally());
        MenuItem arrange = new MenuItem("_Arrange Icons");
        arrange.setOnAction(e -> desktop.arrangeIcons());
        Menu window = new Menu("_Window", null, cascade, tile, tileH, arrange);
        desktop.installWindowList(window);

        Menu help = new Menu("_Help", null, new MenuItem("_About"));
        MenuBar menuBar = new MenuBar(file, new Menu("_Edit", null, new MenuItem("_Undo"),
                new SeparatorMenuItem(), new MenuItem("Cu_t")), window, help);

        StatusBarPane status = new StatusBarPane("Ready");
        status.setGrow(true);
        StatusBarPane count = new StatusBarPane();
        count.setPrefWidth(90);
        count.textProperty().bind(javafx.beans.binding.Bindings.size(desktop.getWindows()).asString("%d window(s)"));
        StatusBar statusBar = new StatusBar(status, count);

        frame.titleProperty().bind(desktop.titleWithMaximizedWindow(new SimpleStringProperty("MDI Editor")));

        BorderPane app = new BorderPane(desktop);
        app.setTop(new VBox(new MdiMenuBar(desktop, menuBar)));
        app.setBottom(statusBar);

        for (int i = 0; i < 3; i++) openDocument(desktop, ++counter[0]);
        return app;
    }

    private static void openDocument(MdiDesktop desktop, int n) {
        TextArea text = new TextArea("Document " + n + "\n");
        MdiWindow w = new MdiWindow("Document" + n, text);
        w.setIcon(documentIcon());
        if (n == 3) w.setOnCloseRequest(e -> text.appendText("(closing Document3)\n"));
        desktop.open(w);
    }
}
