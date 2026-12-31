package pl.marcinchwedczuk.fx98.controls;

import javafx.event.Event;
import javafx.event.EventType;

/**
 * An event of a {@link WindowFrame}: a request to close it, or a click on its
 * <b>?</b> (help) caption button.
 *
 * <p>Consume a {@link #CLOSE_REQUEST} to keep the window open.
 *
 * <p>Listen with {@link WindowFrame#setOnCloseRequest} and {@link
 * WindowFrame#setOnHelp}, or with event handlers and filters added to the
 * frame. Like a stage's window events, these go to their window only: they
 * don't bubble to its parents, so the frame around an {@link MdiDesktop} gets
 * its own close requests, not its children's.
 */
public class FrameEvent extends Event {
    public static final EventType<FrameEvent> ANY = new EventType<>(Event.ANY, "FX98_FRAME");

    /** The user asked to close the window (close button, system menu, Alt+F4 or Ctrl+F4). */
    public static final EventType<FrameEvent> CLOSE_REQUEST = new EventType<>(ANY, "FX98_FRAME_CLOSE_REQUEST");

    /** The user clicked the <b>?</b> caption button. */
    public static final EventType<FrameEvent> HELP = new EventType<>(ANY, "FX98_FRAME_HELP");

    public FrameEvent(WindowFrame source, EventType<FrameEvent> type) {
        super(source, source, type);
    }

    @Override
    public WindowFrame getSource() {
        return (WindowFrame) super.getSource();
    }
}
