package pl.marcinchwedczuk.fx98.browser.demo;

import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.stage.Stage;
import pl.marcinchwedczuk.fx98.controls.MdiDesktop;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;

import java.util.Objects;

/**
 * A simulated OpenSails (Windows Me) desktop, to compare the theme with the
 * real thing side by side: an 800x600 desktop (an {@link MdiDesktop} in
 * desktop mode) with a {@link Taskbar}. Look only, no logic.
 */
public final class DemoDesktop {
    /** The simulated screen, the size of a Windows Me desktop in a PCjs machine. */
    public static final double SCREEN_WIDTH = 800;
    public static final double SCREEN_HEIGHT = 600;

    private final Stage stage = new Stage();
    private final MdiDesktop desktop = new MdiDesktop();
    /** System-modal dialogs (Shut Down): over the whole screen, which is dimmed. */
    private final MdiDesktop systemModal = new MdiDesktop();
    private final ContextMenu desktopMenu;
    private final Taskbar taskbar;

    private DemoDesktop() {
        desktop.setDesktopMode(true);
        desktopMenu = MenuMnemonics.alwaysShown(DemoMenus.desktopMenu(this::openDisplayProperties));
        ContextMenu startMenu = MenuMnemonics.alwaysShown(DemoMenus.startMenu(new DemoMenus.StartActions(
                this::openDisplayProperties, this::openWordPad, this::openExplorer,
                this::openCalculator, this::openPaint, this::openRun, this::openShutDown)));
        taskbar = new Taskbar(startMenu);

        // Right-clicks on the desktop itself, not on its windows. Windows opens
        // the menu when the button comes up; Shift+F10 opens it from the keyboard.
        desktop.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> {
            if (e.getButton() == MouseButton.SECONDARY && e.getTarget() == desktop) {
                desktopMenu.show(desktop, e.getScreenX(), e.getScreenY());
                e.consume();
            }
        });
        desktop.addEventHandler(ContextMenuEvent.CONTEXT_MENU_REQUESTED, e -> {
            if (e.isKeyboardTrigger() && e.getTarget() == desktop) {
                desktopMenu.show(desktop, e.getScreenX(), e.getScreenY());
            }
            e.consume();
        });

        BorderPane desktopAndTaskbar = new BorderPane(desktop);
        desktopAndTaskbar.setBottom(taskbar);

        // Windows Me dims the screen behind Shut Down: every other pixel black.
        systemModal.setDesktopMode(true);
        Region dimmer = new Region();
        dimmer.setBackground(new Background(new BackgroundFill(ditherBlack(), null, null)));
        StackPane modalLayer = new StackPane(dimmer, systemModal);
        modalLayer.getStyleClass().add("system-modal-layer");
        modalLayer.setVisible(false);
        systemModal.getWindows().addListener((ListChangeListener<MdiWindow>) c ->
                modalLayer.setVisible(!systemModal.getWindows().isEmpty()));

        StackPane screen = new StackPane(desktopAndTaskbar, modalLayer);
        screen.getStyleClass().add("demo-screen");
        screen.getStylesheets().add(Objects.requireNonNull(
                DemoDesktop.class.getResource("DemoDesktop.css"), "DemoDesktop.css not found, was SCSS compiled?")
                .toExternalForm());
        screen.setPrefSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        screen.setMinSize(SCREEN_WIDTH, SCREEN_HEIGHT);
        screen.setMaxSize(SCREEN_WIDTH, SCREEN_HEIGHT);

        stage.setTitle("OpenSails Desktop");
        WindowFrame frame = WindowFrame.decorate(stage, screen);
        frame.setIcon(SailsLogo.create(16));
        frame.setSizable(false);
        frame.setMaximizable(false);
        MenuDismissal.install(stage.getScene(), desktopMenu, startMenu);
    }

    /** Opens a new demo desktop window. */
    public static DemoDesktop open() {
        DemoDesktop demo = new DemoDesktop();
        demo.stage.sizeToScene();
        demo.stage.show();
        return demo;
    }

    public Stage getStage() {
        return stage;
    }

    public MdiDesktop getDesktop() {
        return desktop;
    }

    public ContextMenu getDesktopMenu() {
        return desktopMenu;
    }

    public Taskbar getTaskbar() {
        return taskbar;
    }

    /** Opens Display Properties, or brings the open one to the front. */
    private void openDisplayProperties() {
        openOnce("Display Properties", () -> DisplayProperties.create(desktop.getWidth(), desktop.getHeight()));
    }

    /** Opens Explorer on C:, or brings the open one to the front. */
    private void openExplorer() {
        openOnce(Explorer.TITLE, Explorer::create);
    }

    /** Opens Calculator, or brings the open one to the front. */
    private void openCalculator() {
        openOnce(Calculator.TITLE, Calculator::create);
    }

    /** Opens Paint, or brings the open one to the front. */
    private void openPaint() {
        openOnce(Paint.TITLE, Paint::create);
    }

    /** Opens the Run dialog, or brings the open one to the front. */
    private void openRun() {
        openOnce(RunDialog.TITLE, () -> RunDialog.create(desktop.getHeight()));
    }

    /** Opens the Shut Down dialog over the dimmed screen, or brings the open one to the front. */
    private void openShutDown() {
        if (systemModal.getWindows().isEmpty()) {
            systemModal.open(ShutDownDialog.create(SCREEN_WIDTH, SCREEN_HEIGHT));
        } else {
            systemModal.activate(systemModal.getWindows().getFirst());
        }
    }

    /** A 2x2 pattern: black where x + y is odd, clear elsewhere. */
    private static ImagePattern ditherBlack() {
        WritableImage image = new WritableImage(2, 2);
        image.getPixelWriter().setColor(1, 0, Color.BLACK);
        image.getPixelWriter().setColor(0, 1, Color.BLACK);
        return new ImagePattern(image, 0, 0, 2, 2, false);
    }

    private void openOnce(String title, java.util.function.Supplier<MdiWindow> create) {
        for (MdiWindow w : desktop.getWindows()) {
            if (title.equals(w.getTitle())) {
                desktop.activate(w);
                return;
            }
        }
        desktop.open(create.get());
    }

    /** Opens WordPad, or brings the open one to the front. */
    private void openWordPad() {
        openOnce(WordPad.TITLE, WordPad::create);
    }

    Node root() {
        return stage.getScene().getRoot();
    }
}
