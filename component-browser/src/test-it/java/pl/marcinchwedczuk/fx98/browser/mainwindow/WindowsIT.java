package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxRobot;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.controls.CaptionButton;
import pl.marcinchwedczuk.fx98.controls.DialogWindow;
import pl.marcinchwedczuk.fx98.controls.FrameEvent;
import pl.marcinchwedczuk.fx98.controls.GroupBox;
import pl.marcinchwedczuk.fx98.controls.MdiDesktop;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;
import pl.marcinchwedczuk.fx98.controls.MessageBox;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;
import pl.marcinchwedczuk.fx98.theme.Fx98Theme;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;

/** The windows of the controls module on their own, without the component browser. */
public class WindowsIT {
    private static final String LONG_TEXT =
            "This program has performed an illegal operation and will be shut down. ".repeat(12).trim();

    private final FxRobot robot = new FxRobot();
    private final List<Throwable> fxErrors = new CopyOnWriteArrayList<>();
    private final List<Stage> stages = new ArrayList<>();
    private Thread.UncaughtExceptionHandler previousHandler;

    @BeforeEach
    public void setup() throws Exception {
        previousHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> fxErrors.add(error));
        FxToolkit.registerPrimaryStage();
        fx(Fx98Theme::install);
    }

    @AfterEach
    public void cleanup() throws Exception {
        fx(() -> {
            stages.forEach(Stage::hide);
            Fx98Theme.uninstall();
        });
        FxToolkit.cleanupStages();
        Thread.setDefaultUncaughtExceptionHandler(previousHandler);
        assertThat(fxErrors).as("exceptions on the FX thread").isEmpty();
    }

    // ---- Wrapped text ----

    @Test
    public void a_message_box_shows_the_whole_of_a_long_text() {
        MessageBox.Shown[] box = new MessageBox.Shown[1];
        fx(() -> {
            box[0] = MessageBox.create(null, LONG_TEXT, "fx98", MessageBox.Buttons.OK, null, 0);
            stages.add(box[0].dialog().getStage());
            box[0].dialog().show();
        });
        fx(() -> assertWholeText((Label) box[0].dialog().getRoot().lookup(".message-box-text")));
    }

    @Test
    public void a_decorated_dialog_and_a_decorated_stage_show_the_whole_of_a_long_text() {
        Alert[] alert = new Alert[1];
        fx(() -> {
            alert[0] = new Alert(Alert.AlertType.INFORMATION, LONG_TEXT, ButtonType.OK);
            WindowFrame.decorate(alert[0]);
            alert[0].show();
        });
        fx(() -> {
            assertWholeText((Label) alert[0].getDialogPane().lookup(".content"));
            alert[0].close();
        });

        Label label = wrapped(300);
        fx(() -> {
            Stage stage = stage();
            WindowFrame.decorate(stage, new VBox(label));
            stage.show();
        });
        fx(() -> assertWholeText(label));
    }

    @Test
    public void a_group_box_is_as_high_as_its_wrapped_text_needs() {
        Label label = wrapped(300);
        GroupBox box = new GroupBox("Details", label);
        Label narrow = new Label(LONG_TEXT);
        narrow.setWrapText(true);
        GroupBox narrowBox = new GroupBox("Narrower than the text likes", narrow);
        fx(() -> {
            VBox column = new VBox(box, narrowBox);
            column.setPrefWidth(320);
            Stage stage = stage();
            WindowFrame.decorate(stage, column);
            stage.show();
        });
        fx(() -> {
            assertWholeText(label);
            assertWholeText(narrow);
        });
    }

    // ---- Maximizing early ----

    @Test
    public void a_stage_maximized_before_it_shows_restores_to_its_own_size() {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        Stage[] sized = new Stage[2];
        WindowFrame[] frame = new WindowFrame[2];
        fx(() -> {
            // One with a size and a place set, one that leaves both to JavaFX.
            for (int i = 0; i < 2; i++) {
                sized[i] = stage();
                frame[i] = WindowFrame.decorate(sized[i], new StackPane(new Label("Some text in the window")));
            }
            sized[0].setX(40);
            sized[0].setY(50);
            sized[0].setWidth(320);
            sized[0].setHeight(210);
            for (int i = 0; i < 2; i++) {
                frame[i].maximize();
                sized[i].show();
            }
        });
        fx(() -> {
            for (int i = 0; i < 2; i++) {
                assertThat(sized[i].getWidth()).isEqualTo(screen.getWidth());
                assertThat(sized[i].getHeight()).isEqualTo(screen.getHeight());
                frame[i].restore();
            }
        });
        fx(() -> {
            assertThat(List.of(sized[0].getX(), sized[0].getY(), sized[0].getWidth(), sized[0].getHeight()))
                    .containsExactly(40.0, 50.0, 320.0, 210.0);

            assertThat(sized[1].getWidth()).isEqualTo(Math.ceil(frame[1].prefWidth(-1)));
            assertThat(sized[1].getHeight()).isEqualTo(Math.ceil(frame[1].prefHeight(-1)));
            assertThat(sized[1].getX()).as("centred")
                    .isEqualTo(Math.round(screen.getMinX() + (screen.getWidth() - sized[1].getWidth()) / 2));
            assertThat(sized[1].getY()).isBetween(screen.getMinY(), screen.getMaxY() - sized[1].getHeight());
        });
    }

    @Test
    public void a_scenes_own_size_comes_back_when_a_stage_was_maximized_before_it_showed() {
        Stage[] stage = new Stage[1];
        WindowFrame[] frame = new WindowFrame[1];
        fx(() -> {
            stage[0] = stage();
            stage[0].setScene(new Scene(new StackPane(), 333, 222));
            frame[0] = WindowFrame.decorate(stage[0], new Label("Text"));
            frame[0].maximize();
            stage[0].show();
        });
        fx(frame[0]::restore);
        fx(() -> assertThat(List.of(stage[0].getWidth(), stage[0].getHeight())).containsExactly(333.0, 222.0));
    }

    @Test
    public void an_mdi_child_maximized_as_soon_as_it_opens_restores_to_its_default_place() {
        MdiDesktop desktop = desktop();
        MdiWindow window = new MdiWindow("Document", new Label("Text"));
        fx(() -> {
            desktop.open(window);
            window.maximize();
        });
        fx(() -> {
            assertThat(window.getWidth()).as("maximized").isGreaterThan(500);
            window.restore();
        });
        fx(() -> {
            assertThat(window.isMaximized()).isFalse();
            assertThat(window.getWidth()).isBetween(100.0, desktop.getWidth() - 1);
            assertThat(window.getHeight()).isBetween(60.0, desktop.getHeight() - 1);
        });
    }

    // ---- Keyboard Move and Size ----

    @Test
    public void closing_an_mdi_child_during_a_keyboard_move_gives_the_keyboard_back() {
        MdiDesktop desktop = desktop();
        TextField left = new TextField();
        MdiWindow stays = new MdiWindow("Stays", left);
        MdiWindow closes = new MdiWindow("Closes", new TextField());
        fx(() -> {
            desktop.open(stays);
            desktop.open(closes);
        });
        startKeyboardMove(closes);
        fx(closes::close);
        fx(left::requestFocus);
        robot.write("abc");
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(left.getText()).isEqualTo("abc");
        robot.type(KeyCode.ESCAPE); // Threw for the closed window.
    }

    @Test
    public void hiding_a_window_during_a_keyboard_move_ends_the_move() {
        TextField field = new TextField();
        WindowFrame[] frame = new WindowFrame[1];
        Stage[] stage = new Stage[1];
        fx(() -> {
            stage[0] = stage();
            frame[0] = WindowFrame.decorate(stage[0], new VBox(field));
            stage[0].show();
        });
        startKeyboardMove(frame[0]);
        fx(stage[0]::hide);
        fx(stage[0]::show);
        fx(field::requestFocus);
        press(field, KeyCode.RIGHT);
        double x = stage[0].getX();
        press(field, KeyCode.RIGHT);
        assertThat(stage[0].getX()).as("the arrows don't move it any more").isEqualTo(x);
        robot.write("abc");
        WaitForAsyncUtils.waitForFxEvents();
        assertThat(field.getText()).isEqualTo("abc");
    }

    @Test
    public void a_keyboard_move_follows_the_arrows_and_esc_undoes_it() {
        MdiDesktop desktop = desktop();
        TextField field = new TextField();
        MdiWindow window = new MdiWindow("Moves", field);
        window.setBounds(100, 100, 200, 100);
        fx(() -> desktop.open(window));
        double x = window.getLayoutX();

        startKeyboardMove(window);
        press(field, KeyCode.RIGHT);
        press(field, KeyCode.RIGHT);
        assertThat(window.getLayoutX()).isEqualTo(x + 16);
        press(field, KeyCode.ESCAPE);
        assertThat(window.getLayoutX()).isEqualTo(x);

        startKeyboardMove(window);
        press(field, KeyCode.RIGHT);
        press(field, KeyCode.ENTER);
        press(field, KeyCode.RIGHT);
        assertThat(window.getLayoutX()).isEqualTo(x + 8);
    }

    // ---- Default and cancel buttons of MDI children ----

    @Test
    public void enter_and_esc_press_only_the_active_childs_buttons() {
        MdiDesktop desktop = desktop();
        List<String> pressed = new ArrayList<>();
        DialogChild a = new DialogChild("a", pressed, true);
        DialogChild b = new DialogChild("b", pressed, true);
        DialogChild plain = new DialogChild("plain", pressed, false);
        fx(() -> {
            desktop.open(a.window);
            desktop.open(b.window);
            desktop.open(plain.window);
        });

        press(plain.field, KeyCode.ENTER);
        press(plain.field, KeyCode.ESCAPE);
        assertThat(pressed).as("a window with no such buttons").isEmpty();

        fx(() -> desktop.activate(a.window));
        press(a.field, KeyCode.ENTER);
        press(a.field, KeyCode.ESCAPE);
        assertThat(pressed).containsExactly("a ok", "a cancel");
        pressed.clear();

        fx(() -> desktop.activate(b.window));
        press(b.field, KeyCode.ENTER);
        press(b.field, KeyCode.ESCAPE);
        assertThat(pressed).containsExactly("b ok", "b cancel");
        pressed.clear();

        // Closing the one JavaFX registered last left the other's keys dead.
        fx(b.window::close);
        fx(() -> desktop.activate(a.window));
        press(a.field, KeyCode.ENTER);
        press(a.field, KeyCode.ESCAPE);
        assertThat(pressed).containsExactly("a ok", "a cancel");
        pressed.clear();

        fx(() -> a.ok.setDisable(true));
        press(a.field, KeyCode.ENTER);
        assertThat(pressed).as("disabled").isEmpty();
    }

    @Test
    public void enter_outside_the_desktop_presses_the_applications_own_default_button() {
        List<String> pressed = new ArrayList<>();
        MdiDesktop desktop = new MdiDesktop();
        desktop.setPrefSize(500, 300);
        TextField outside = new TextField();
        Button apply = new Button("Apply");
        apply.setDefaultButton(true);
        apply.setOnAction(e -> pressed.add("application"));
        DialogChild child = new DialogChild("child", pressed, true);
        fx(() -> {
            Stage stage = stage();
            stage.setScene(new Scene(new VBox(outside, apply, desktop)));
            stage.show();
            desktop.open(child.window);
        });
        fx(outside::requestFocus);
        press(outside, KeyCode.ENTER);
        assertThat(pressed).containsExactly("application");
        pressed.clear();
        press(child.field, KeyCode.ENTER);
        assertThat(pressed).containsExactly("child ok");
    }

    // ---- Focus of a new MDI child ----

    @Test
    public void a_new_mdi_child_takes_the_focus_into_split_and_scroll_panes() {
        MdiDesktop desktop = desktop();
        TextField first = new TextField();
        TextField split = new TextField();
        TextField scrolled = new TextField();
        fx(() -> desktop.open(new MdiWindow("First", first)));
        assertThat(first.isFocused()).isTrue();

        fx(() -> desktop.open(new MdiWindow("Split", new SplitPane(new StackPane(split), new Label("Right")))));
        assertThat(split.isFocused()).as("inside a split pane").isTrue();

        ScrollPane pane = new ScrollPane(new VBox(scrolled));
        pane.setFocusTraversable(false);
        fx(() -> desktop.open(new MdiWindow("Scrolled", pane)));
        assertThat(scrolled.isFocused()).as("inside a scroll pane").isTrue();
    }

    // ---- Focus of a dialog ----

    @Test
    public void a_dialog_keeps_the_applications_initial_focus_and_shown_handler() {
        List<String> calls = new ArrayList<>();
        TextField first = new TextField();
        TextField second = new TextField();
        DialogWindow[] dialog = new DialogWindow[1];
        fx(() -> {
            dialog[0] = dialog(new VBox(first, second));
            dialog[0].getStage().setOnShown(e -> calls.add("shown"));
        });

        assertThat(focusWhenShown(dialog[0])).as("the first control").isSameAs(first);
        assertThat(calls).containsExactly("shown");
        fx(second::requestFocus);
        assertThat(focusWhenShown(dialog[0])).as("the one asked for").isSameAs(second);

        fx(() -> dialog[0].getStage().setOnShown(e -> second.requestFocus()));
        fx(first::requestFocus);
        assertThat(focusWhenShown(dialog[0])).as("asked for once shown").isSameAs(second);
    }

    @Test
    public void a_dialog_with_nothing_to_fill_in_focuses_its_default_button_each_time() {
        DialogWindow[] dialog = new DialogWindow[1];
        Button[] buttons = new Button[2];
        fx(() -> {
            dialog[0] = dialog(new Label("Really?"));
            buttons[0] = (Button) dialog[0].getButtonBar().getChildren().get(0);
            buttons[1] = (Button) dialog[0].getButtonBar().getChildren().get(1);
            dialog[0].setDefaultButton(buttons[1]);
        });
        assertThat(focusWhenShown(dialog[0])).isSameAs(buttons[1]);

        // The button that closed it last time has no say in the next one.
        fx(() -> dialog[0].getStage().setOnShown(e -> buttons[0].requestFocus()));
        assertThat(focusWhenShown(dialog[0])).isSameAs(buttons[0]);
        fx(() -> dialog[0].getStage().setOnShown(null));
        assertThat(focusWhenShown(dialog[0])).isSameAs(buttons[1]);
    }

    @Test
    public void a_message_box_focuses_its_default_button() {
        MessageBox.Shown[] box = new MessageBox.Shown[1];
        List<String> calls = new ArrayList<>();
        fx(() -> {
            box[0] = MessageBox.create(null, "Save?", "fx98", MessageBox.Buttons.YES_NO_CANCEL, null, 1);
            box[0].dialog().getStage().setOnShown(e -> calls.add("shown"));
        });
        for (int round = 0; round < 2; round++) {
            Node[] focused = new Node[1];
            fx(() -> {
                closeSoon(box[0].dialog(), focused);
                box[0].showAndWait();
            });
            assertThat(((Button) focused[0]).getText()).isEqualTo("_No");
        }
        assertThat(calls).as("the application's own handler").hasSize(2);
    }

    // ---- Frame events ----

    @Test
    public void added_close_and_help_handlers_run_and_can_keep_a_window_open() {
        MdiDesktop desktop = new MdiDesktop();
        desktop.setPrefSize(500, 300);
        MdiWindow child = new MdiWindow("Child", new TextField());
        List<String> calls = new ArrayList<>();
        boolean[] veto = { true };
        WindowFrame[] app = new WindowFrame[1];
        Stage[] stage = new Stage[1];
        fx(() -> {
            stage[0] = stage();
            app[0] = WindowFrame.decorate(stage[0], desktop);
            app[0].addEventFilter(FrameEvent.ANY, e -> calls.add("application filter"));
            app[0].addEventHandler(FrameEvent.CLOSE_REQUEST, e -> calls.add("application"));
            app[0].setOnCloseRequest(e -> calls.add("application property"));
            child.addEventFilter(FrameEvent.CLOSE_REQUEST, e -> calls.add("filter"));
            child.addEventHandler(FrameEvent.CLOSE_REQUEST, e -> {
                assertThat(e.getSource()).isSameAs(child);
                calls.add("handler");
                if (veto[0]) e.consume();
            });
            child.setOnCloseRequest(e -> calls.add("property"));
            child.addEventHandler(FrameEvent.HELP, e -> calls.add("help"));
            child.setOnHelp(e -> calls.add("help property"));
            stage[0].show();
            desktop.open(child);
        });

        fx(child::close);
        assertThat(calls).as("the child's only").containsExactly("filter", "handler", "property");
        assertThat(desktop.getWindows()).as("kept open").containsExactly(child);
        calls.clear();

        fx(() -> child.getCaptionButton(CaptionButton.Kind.HELP).fire());
        assertThat(calls).containsExactly("help", "help property");
        calls.clear();

        veto[0] = false;
        fx(() -> child.setOnCloseRequest(null));
        fx(child::close);
        assertThat(calls).containsExactly("filter", "handler");
        assertThat(desktop.getWindows()).isEmpty();
        calls.clear();

        fx(app[0]::close);
        assertThat(calls).containsExactly("application filter", "application", "application property");
        assertThat(stage[0].isShowing()).isFalse();
    }

    @Test
    public void an_added_handler_can_keep_a_dialog_open() {
        DialogWindow[] dialog = new DialogWindow[1];
        boolean[] veto = { true };
        fx(() -> {
            dialog[0] = dialog(new Label("Text"));
            dialog[0].getFrame().addEventHandler(FrameEvent.CLOSE_REQUEST, e -> {
                if (veto[0]) e.consume();
            });
            dialog[0].show();
        });
        fx(dialog[0].getFrame()::close);
        assertThat(dialog[0].getStage().isShowing()).isTrue();
        veto[0] = false;
        fx(dialog[0].getFrame()::close);
        assertThat(dialog[0].getStage().isShowing()).isFalse();
        assertThat(dialog[0].getResult()).contains(ButtonType.CANCEL);
    }

    // ---- Helpers ----

    /** An MDI child with a text field and, if asked, OK and Cancel buttons. */
    private static final class DialogChild {
        final TextField field = new TextField();
        final Button ok = new Button("OK");
        final Button cancel = new Button("Cancel");
        final MdiWindow window;

        DialogChild(String name, List<String> pressed, boolean buttons) {
            VBox content = new VBox(field);
            if (buttons) {
                ok.setDefaultButton(true);
                cancel.setCancelButton(true);
                ok.setOnAction(e -> pressed.add(name + " ok"));
                cancel.setOnAction(e -> pressed.add(name + " cancel"));
                content.getChildren().addAll(ok, cancel);
            }
            window = new MdiWindow(name, content);
        }
    }

    // ---- The stage's own settings ----

    @Test
    public void a_frame_keeps_its_title_when_the_stage_has_none() {
        fx(() -> {
            Stage stage = stage();
            WindowFrame frame = new WindowFrame("Mine", new Label("content"));
            WindowFrame.attach(stage, frame);
            assertThat(frame.getTitle()).isEqualTo("Mine");
            assertThat(stage.getTitle()).isEqualTo("Mine");
            stage.setTitle("New");
            assertThat(frame.getTitle()).isEqualTo("New");

            Stage titled = stage();
            titled.setTitle("The stage's");
            WindowFrame other = new WindowFrame("Mine", null);
            WindowFrame.attach(titled, other);
            assertThat(other.getTitle()).isEqualTo("The stage's");
        });
    }

    @Test
    public void a_frame_follows_the_stages_resizable() {
        fx(() -> {
            Stage stage = stage();
            stage.setResizable(false);
            WindowFrame frame = WindowFrame.decorate(stage, new Label("content"));
            assertThat(frame.isSizable()).isFalse();
            assertThat(frame.getCaptionButton(CaptionButton.Kind.MAXIMIZE).isDisabled()).isTrue();
            stage.setResizable(true);
            assertThat(frame.isSizable()).isTrue();
            assertThat(frame.getCaptionButton(CaptionButton.Kind.MAXIMIZE).isDisabled()).isFalse();
        });
    }

    @Test
    public void a_frame_follows_the_stages_maximized() {
        for (boolean beforeShowing : new boolean[]{true, false}) {
            for (boolean restoredByStage : new boolean[]{true, false}) {
                String name = "before showing " + beforeShowing + ", restored by the stage " + restoredByStage;
                Stage[] stage = new Stage[1];
                WindowFrame[] frame = new WindowFrame[1];
                fx(() -> {
                    stage[0] = stage();
                    frame[0] = WindowFrame.decorate(stage[0], new StackPane());
                    if (beforeShowing) stage[0].setMaximized(true);
                    ((Region) frame[0].getContent()).setPrefSize(300, 200);
                    stage[0].show();
                });
                double[] normal = new double[2];
                fx(() -> {
                    normal[0] = frame[0].prefWidth(-1);
                    if (!beforeShowing) {
                        normal[0] = stage[0].getWidth();
                        normal[1] = stage[0].getX();
                        stage[0].setMaximized(true);
                    }
                });
                fx(() -> {
                    assertThat(frame[0].isMaximized()).as(name).isTrue();
                    assertThat(stage[0].getWidth()).as(name).isEqualTo(Screen.getPrimary().getVisualBounds().getWidth());
                    if (restoredByStage) stage[0].setMaximized(false);
                    else frame[0].restore();
                });
                fx(() -> { });
                fx(() -> {
                    assertThat(frame[0].isMaximized()).as(name).isFalse();
                    assertThat(stage[0].isMaximized()).as(name).isFalse();
                    frame[0].applyCss();
                    if (beforeShowing) assertThat(stage[0].getWidth()).as(name).isBetween(300.0, 320.0);
                    else {
                        assertThat(stage[0].getWidth()).as(name).isEqualTo(normal[0]);
                        assertThat(stage[0].getX()).as(name).isEqualTo(normal[1]);
                    }
                    stage[0].hide();
                });
            }
        }
    }

    @Test
    public void a_stage_maximized_after_its_frame_was_restores_to_the_normal_size() {
        for (boolean restoredByStage : new boolean[]{true, false}) {
            Stage[] stage = new Stage[1];
            WindowFrame[] frame = new WindowFrame[1];
            fx(() -> {
                stage[0] = stage();
                frame[0] = WindowFrame.decorate(stage[0], new Label("content"));
                stage[0].setWidth(300);
                stage[0].setHeight(200);
                stage[0].show();
            });
            fx(frame[0]::maximize);
            fx(() -> stage[0].setMaximized(true));
            fx(() -> {
                if (restoredByStage) stage[0].setMaximized(false);
                else frame[0].restore();
            });
            fx(() -> { });
            fx(() -> {
                assertThat(frame[0].isMaximized()).isFalse();
                assertThat(stage[0].getWidth()).isEqualTo(300);
                assertThat(stage[0].getHeight()).isEqualTo(200);
                stage[0].hide();
            });
        }
    }

    @Test
    public void resizing_stops_at_the_stages_minimum_and_maximum_size() {
        Stage[] stage = new Stage[1];
        fx(() -> {
            stage[0] = stage();
            WindowFrame.decorate(stage[0], new StackPane());
            stage[0].setX(200);
            stage[0].setY(200);
            stage[0].setWidth(300);
            stage[0].setHeight(200);
            stage[0].setMinWidth(250);
            stage[0].setMaxWidth(350);
            stage[0].setMinHeight(150);
            stage[0].setMaxHeight(220);
            stage[0].show();
        });
        // By the left edge, whose other side must stay where it is.
        robot.drag(201.0, 300.0, MouseButton.PRIMARY).dropTo(401.0, 300.0);
        fx(() -> {
            assertThat(stage[0].getWidth()).isEqualTo(250);
            assertThat(stage[0].getX()).isEqualTo(250);
        });
        robot.drag(251.0, 300.0, MouseButton.PRIMARY).dropTo(51.0, 300.0);
        fx(() -> {
            assertThat(stage[0].getWidth()).isEqualTo(350);
            assertThat(stage[0].getX()).isEqualTo(150);
        });
        robot.drag(498.0, 398.0, MouseButton.PRIMARY).dropTo(600.0, 600.0);
        fx(() -> assertThat(stage[0].getHeight()).isEqualTo(220));
        robot.drag(498.0, 418.0, MouseButton.PRIMARY).dropTo(480.0, 210.0);
        fx(() -> assertThat(stage[0].getHeight()).isEqualTo(150));
    }

    // ---- Closing by the system ----

    @Test
    public void a_close_request_of_the_system_asks_the_frame_once() {
        List<String> calls = new ArrayList<>();
        Stage[] stage = new Stage[1];
        WindowFrame[] frame = new WindowFrame[1];
        boolean[] keepOpen = {true};
        fx(() -> {
            stage[0] = stage();
            frame[0] = WindowFrame.decorate(stage[0], new Label("content"));
            frame[0].setOnCloseRequest(e -> {
                calls.add("frame");
                if (keepOpen[0]) e.consume();
            });
            stage[0].setOnCloseRequest(e -> calls.add("stage"));
            stage[0].show();
        });
        fx(() -> systemClose(stage[0]));
        fx(() -> {
            assertThat(stage[0].isShowing()).isTrue();
            assertThat(calls).containsExactly("frame");
            calls.clear();
            keepOpen[0] = false;
            systemClose(stage[0]);
            assertThat(stage[0].isShowing()).isFalse();
            assertThat(calls).containsExactly("frame", "stage");

            calls.clear();
            stage[0].show();
            frame[0].close();
            assertThat(stage[0].isShowing()).isFalse();
            assertThat(calls).as("the frame's own close button").containsExactly("frame", "stage");

            calls.clear();
            stage[0].show();
            frame[0].setClosable(false);
            systemClose(stage[0]);
            assertThat(stage[0].isShowing()).as("not closable").isTrue();
            assertThat(calls).isEmpty();
        });
    }

    @Test
    public void a_second_close_request_doesnt_close_a_window_that_is_still_asking() {
        fx(() -> {
            Stage stage = stage();
            WindowFrame frame = WindowFrame.decorate(stage, new Label("content"));
            frame.setOnCloseRequest(e -> {
                // As from the event loop of a "Save changes?" box.
                systemClose(stage);
                assertThat(stage.isShowing()).isTrue();
                e.consume();
            });
            stage.show();
            frame.close();
            assertThat(stage.isShowing()).isTrue();
        });
    }

    @Test
    public void a_close_request_of_the_system_presses_a_dialogs_cancel_button() {
        boolean[] cancelled = new boolean[1];
        fx(() -> {
            DialogWindow dialog = dialog(new TextField());
            dialog.getButtonBar().getChildren().get(1).addEventHandler(ActionEvent.ACTION, e -> cancelled[0] = true);
            dialog.show();
            systemClose(dialog.getStage());
            assertThat(cancelled[0]).isTrue();
            assertThat(dialog.getStage().isShowing()).isFalse();
            assertThat(dialog.getResult()).contains(ButtonType.CANCEL);
        });
    }

    // ---- Decorating twice, empty dialogs, old answers ----

    @Test
    public void a_stage_decorated_again_has_the_keys_of_its_new_frame() {
        Stage[] stage = new Stage[1];
        WindowFrame[] frames = new WindowFrame[2];
        int[] asked = new int[2];
        fx(() -> {
            stage[0] = stage();
            stage[0].setTitle("Title");
            Label content = new Label("content");
            frames[0] = WindowFrame.decorate(stage[0], content);
            frames[1] = WindowFrame.decorate(stage[0], content);
            for (int i = 0; i < 2; i++) {
                int n = i;
                frames[i].setOnCloseRequest(e -> asked[n]++);
            }
            stage[0].show();
            stage[0].setTitle("Changed");
            assertThat(frames[1].getTitle()).isEqualTo("Changed");
            assertThat(frames[0].getTitle()).isEqualTo("Title");
            assertThat(frames[1].getContent()).isSameAs(content);
            Event.fireEvent(frames[1], new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.F4,
                    false, false, true, false));
            assertThat(asked).containsExactly(0, 1);
            assertThat(stage[0].isShowing()).isFalse();
            // Also once it has been shown.
            WindowFrame third = WindowFrame.decorate(stage[0], new Label("third"));
            stage[0].show();
            assertThat(stage[0].getScene().getRoot()).isSameAs(third);
        });
    }

    @Test
    public void a_dialog_decorated_again_keeps_its_frame_and_shows_again() {
        fx(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Text", ButtonType.OK);
            WindowFrame frame = WindowFrame.decorate(alert);
            assertThat(WindowFrame.decorate(alert)).isSameAs(frame);
            for (int i = 0; i < 2; i++) {
                alert.show();
                assertThat(frame.getContent()).isSameAs(alert.getDialogPane());
                assertThat(WindowFrame.decorate(alert)).isSameAs(frame);
                alert.close();
                assertThat(frame.getContent()).isNull();
            }
        });
    }

    @Test
    public void a_dialog_can_have_no_content() {
        fx(() -> {
            DialogWindow dialog = dialog(new Label("content"));
            dialog.setContent(null);
            assertThat(((StackPane) dialog.getRoot().getCenter()).getChildren()).isEmpty();
            dialog.show();
            dialog.close();
        });
    }

    @Test
    public void a_message_box_shown_again_forgets_its_last_answer() {
        fx(() -> {
            MessageBox.Shown box = MessageBox.create(null, "Text", "fx98", MessageBox.Buttons.YES_NO_CANCEL, null, 0);
            Stage stage = box.dialog().getStage();
            stages.add(stage);
            Platform.runLater(() -> ((Button) box.dialog().getButtonBar().getChildren().getFirst()).fire());
            assertThat(box.showAndWait()).isEqualTo(MessageBox.Result.YES);
            Platform.runLater(stage::hide);
            assertThat(box.showAndWait()).isEqualTo(MessageBox.Result.CANCEL);
        });
    }

    /** What JavaFX does when the task bar, the Dock or Cmd+Q closes a window. */
    private static void systemClose(Stage stage) {
        Event.fireEvent(stage, new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST));
    }

    private void fx(Runnable action) {
        robot.interact(action);
        WaitForAsyncUtils.waitForFxEvents();
    }

    private Stage stage() {
        Stage stage = new Stage();
        stages.add(stage);
        return stage;
    }

    private MdiDesktop desktop() {
        MdiDesktop desktop = new MdiDesktop();
        fx(() -> {
            Stage stage = stage();
            stage.setScene(new Scene(desktop, 600, 400));
            stage.show();
        });
        return desktop;
    }

    private DialogWindow dialog(Node content) {
        DialogWindow dialog = new DialogWindow(null, "Dialog");
        stages.add(dialog.getStage());
        dialog.setContent(content);
        dialog.addButton(ButtonType.OK);
        dialog.addButton(ButtonType.CANCEL);
        return dialog;
    }

    /** What has the focus after showAndWait() showed the dialog; closes it again. */
    private Node focusWhenShown(DialogWindow dialog) {
        Node[] focused = new Node[1];
        fx(() -> {
            closeSoon(dialog, focused);
            dialog.showAndWait();
        });
        return focused[0];
    }

    private static void closeSoon(DialogWindow dialog, Node[] focused) {
        Platform.runLater(() -> Platform.runLater(() -> {
            focused[0] = dialog.getStage().getScene().getFocusOwner();
            dialog.close();
        }));
    }

    private static Label wrapped(double width) {
        Label label = new Label(LONG_TEXT);
        label.setWrapText(true);
        label.setPrefWidth(width);
        return label;
    }

    private static void assertWholeText(Label label) {
        Text drawn = (Text) label.lookup(".text");
        assertThat(drawn.getText()).as("the text drawn").isEqualTo(LONG_TEXT);
        assertThat(drawn.getLayoutBounds().getHeight()).as("wrapped").isGreaterThan(20);
        for (Node n = label; n.getParent() instanceof Region parent; n = parent) {
            assertThat(n.getBoundsInParent().getMaxY()).as("bottom in " + parent)
                    .isLessThanOrEqualTo(parent.getHeight() + 0.5);
        }
        assertThat(drawn.getBoundsInParent().getMaxY()).isLessThanOrEqualTo(label.getHeight() + 0.5);
    }

    private void press(Node target, KeyCode code) {
        fx(() -> {
            target.requestFocus();
            Event.fireEvent(target, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, false, false, false));
        });
    }

    private void startKeyboardMove(WindowFrame frame) {
        fx(frame::showSystemMenu);
        fx(() -> {
            ContextMenu menu = Window.getWindows().stream()
                    .filter(w -> w instanceof ContextMenu && w.isShowing())
                    .map(ContextMenu.class::cast).findFirst().orElseThrow();
            MenuItem move = menu.getItems().stream().filter(i -> "_Move".equals(i.getText())).findFirst().orElseThrow();
            menu.hide();
            move.fire();
        });
    }
}
