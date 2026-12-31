package pl.marcinchwedczuk.fx98.browser.mainwindow;

import javafx.beans.property.ObjectProperty;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testfx.api.FxToolkit;
import org.testfx.util.WaitForAsyncUtils;
import pl.marcinchwedczuk.fx98.controls.GroupBox;
import pl.marcinchwedczuk.fx98.controls.MdiDesktop;
import pl.marcinchwedczuk.fx98.controls.MdiWindow;
import pl.marcinchwedczuk.fx98.controls.Rebar;
import pl.marcinchwedczuk.fx98.controls.RebarBand;
import pl.marcinchwedczuk.fx98.controls.StatusBar;
import pl.marcinchwedczuk.fx98.controls.StatusBarPane;
import pl.marcinchwedczuk.fx98.controls.WindowFrame;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;

/** The containers are panes: what is done to their children reaches their content, panes, bands and windows. */
public class ContainersIT {
    @BeforeAll
    public static void startJavaFx() throws Exception {
        FxToolkit.registerPrimaryStage();
    }

    @Test
    public void containers_with_one_content_take_it_from_their_children() {
        fx(() -> {
            GroupBox box = new GroupBox();
            RebarBand band = new RebarBand();
            WindowFrame frame = new WindowFrame();
            MdiWindow child = new MdiWindow();
            assertFollows(box, box::contentProperty);
            assertFollows(band, band::contentProperty);
            assertFollows(frame, frame::contentProperty);
            assertFollows(child, child::contentProperty);
            return null;
        });
    }

    private static void assertFollows(Pane pane, Supplier<ObjectProperty<Node>> content) {
        String name = pane.getClass().getSimpleName();
        List<Node> parts = List.copyOf(pane.getChildren());
        assertThat(parts).as(name).isNotEmpty();
        Button first = new Button("first"), second = new Button("second"), third = new Button("third");

        pane.getChildren().add(first);
        assertThat(content.get().get()).as(name).isSameAs(first);
        pane.getChildren().add(0, second);
        assertThat(content.get().get()).as(name + ": the newest").isSameAs(second);
        assertThat(pane.getChildren()).as(name).doesNotContain(first).hasSize(parts.size() + 1);
        content.get().set(third);
        assertThat(pane.getChildren()).as(name).contains(third).doesNotContain(second);
        third.toFront();
        third.toBack();
        assertThat(content.get().get()).as(name + ": reordered").isSameAs(third);

        Pane elsewhere = new Pane(third);
        assertThat(third.getParent()).isSameAs(elsewhere);
        assertThat(content.get().get()).as(name + ": moved away").isNull();

        pane.getChildren().add(first);
        pane.getChildren().clear();
        assertThat(content.get().get()).as(name + ": cleared").isNull();
        assertThat(pane.getChildren()).as(name + ": its own parts stay").containsExactlyElementsOf(parts);
        pane.getChildren().addAll(first, second);
        assertThat(content.get().get()).as(name).isSameAs(second);
        assertThat(first.getParent()).as(name).isNull();
    }

    /** Nobody asks for the content or the panes here: the layout is enough. */
    @Test
    public void children_added_while_showing_are_laid_out() {
        fx(() -> {
            GroupBox box = new GroupBox("Title", new Button("old"));
            StatusBar bar = new StatusBar(new StatusBarPane("a"));
            MdiDesktop desktop = new MdiDesktop();
            VBox root = new VBox(box, bar, desktop);
            new Scene(root, 400, 300);
            root.applyCss();
            root.layout();
            Button added = new Button("new"), inPane = new Button("pane"), inWindow = new Button("window");
            box.getChildren().add(added);
            bar.getChildren().add(inPane);
            desktop.getChildren().add(inWindow);
            for (int i = 0; i < 2; i++) {
                root.applyCss();
                root.layout();
            }
            assertThat(box.getChildrenUnmodifiable()).hasSize(3).contains(added);
            assertThat(added.getWidth()).isPositive();
            assertThat(inPane.getParent()).isInstanceOf(StatusBarPane.class);
            assertThat(inWindow.getParent()).isInstanceOf(MdiWindow.class);
            assertThat(inWindow.getWidth()).isPositive();
            return null;
        });
    }

    @Test
    public void content_moves_between_frames() {
        fx(() -> {
            Label content = new Label("content");
            WindowFrame a = new WindowFrame("a", content);
            WindowFrame b = new WindowFrame("b", content);
            assertThat(a.getContent()).isNull();
            assertThat(b.getContent()).isSameAs(content);
            assertThat(content.getParent()).isSameAs(b);
            assertThat(content.getClip()).isNotNull();
            return null;
        });
    }

    @Test
    public void a_status_bar_takes_panes_from_its_children() {
        fx(() -> {
            StatusBarPane a = new StatusBarPane("a"), b = new StatusBarPane("b");
            StatusBar bar = new StatusBar(a);
            Button button = new Button("in a pane of its own");
            bar.getChildren().add(b);
            bar.getChildren().add(1, button);
            assertThat(bar.getPanes()).hasSize(3).startsWith(a).endsWith(b);
            assertThat(bar.getPanes().get(1).getGraphic()).isSameAs(button);
            assertThat(bar.getChildren()).hasSize(4).contains(bar.getSizeGrip());

            bar.setSimpleText("simple");
            assertThat(bar.getPanes()).hasSize(3);
            StatusBarPane c = new StatusBarPane("c");
            bar.getChildren().add(c);
            assertThat(bar.getPanes()).hasSize(4).endsWith(c);
            bar.setSimpleText(null);
            assertThat(bar.getChildren()).hasSize(5).contains(a, b, c);

            bar.getChildren().remove(b);
            assertThat(bar.getPanes()).hasSize(3).doesNotContain(b);
            bar.setDisable(true);
            assertThat(bar.getSizeGrip().isDisabled()).isTrue();
            assertThat(c.isDisabled()).isTrue();
            bar.getChildren().clear();
            assertThat(bar.getPanes()).isEmpty();
            assertThat(bar.getChildren()).containsExactly(bar.getSizeGrip());
            return null;
        });
    }

    @Test
    public void a_rebar_takes_bands_from_its_children() {
        fx(() -> {
            RebarBand a = new RebarBand("a", null), b = new RebarBand("b", null);
            Rebar bar = new Rebar(a);
            Button button = new Button("in a band of its own");
            bar.getChildren().addAll(b, button);
            assertThat(bar.getBands()).hasSize(3).startsWith(a, b);
            assertThat(bar.getBands().get(2).getContent()).isSameAs(button);
            assertThat(bar.getChildren().stream().filter(n -> n.getStyleClass().contains("rebar-divider"))).hasSize(2);
            bar.getChildren().remove(b);
            assertThat(bar.getBands()).hasSize(2).doesNotContain(b);
            assertThat(bar.getChildren().stream().filter(n -> n.getStyleClass().contains("rebar-divider"))).hasSize(1);
            return null;
        });
    }

    @Test
    public void a_desktop_opens_and_closes_windows_through_its_children() {
        fx(() -> {
            MdiDesktop desktop = new MdiDesktop();
            MdiWindow a = new MdiWindow("a", null), b = new MdiWindow("b", null);
            Button button = new Button("in a window of its own");
            desktop.getChildren().addAll(a, b);
            desktop.getChildren().add(button);
            assertThat(desktop.getWindows()).hasSize(3).startsWith(a, b);
            MdiWindow own = desktop.getWindows().get(2);
            assertThat(own.getContent()).isSameAs(button);
            assertThat(a.getDesktop()).isSameAs(desktop);
            assertThat(desktop.getActiveWindow()).isSameAs(own);

            a.toFront();
            b.toBack();
            desktop.activate(a);
            desktop.activateNext();
            assertThat(desktop.getWindows()).as("reordering closes nothing").containsExactly(a, b, own);
            assertThat(desktop.getChildren()).containsExactlyInAnyOrder(a, b, own);

            desktop.getChildren().remove(b);
            assertThat(desktop.getWindows()).containsExactly(a, own);
            assertThat(b.getDesktop()).isNull();

            MdiDesktop other = new MdiDesktop();
            other.getChildren().add(a);
            assertThat(desktop.getWindows()).containsExactly(own);
            assertThat(other.getWindows()).containsExactly(a);
            assertThat(a.getDesktop()).isSameAs(other);

            desktop.getWindows().setAll(b, own);
            assertThat(desktop.getChildren()).containsExactlyInAnyOrder(b, own);
            desktop.getChildren().clear();
            assertThat(desktop.getWindows()).isEmpty();
            return null;
        });
    }

    @Test
    public void opening_an_open_window_activates_it() {
        fx(() -> {
            MdiDesktop desktop = new MdiDesktop();
            MdiWindow a = new MdiWindow("a", null), b = new MdiWindow("b", null);
            desktop.open(a);
            desktop.open(b);
            desktop.open(a);
            assertThat(desktop.getWindows()).containsExactly(a, b);
            assertThat(desktop.getActiveWindow()).isSameAs(a);
            b.minimize();
            desktop.open(b);
            assertThat(b.isMinimized()).isFalse();
            assertThat(desktop.getActiveWindow()).isSameAs(b);
            return null;
        });
    }

    private static <T> T fx(Callable<T> code) {
        return WaitForAsyncUtils.waitForAsyncFx(10_000, code);
    }
}
