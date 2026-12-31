package pl.marcinchwedczuk.fx98.controls;

import javafx.geometry.Rectangle2D;

/**
 * What a {@link WindowFrame} lives in: a top-level stage or an MDI desktop.
 * Bounds are in the host's coordinates (screen for a stage, the desktop for an
 * MDI child); a drag works in screen deltas, which are the same in both.
 */
interface FrameHost {
    /**
     * Where the window is. Parts not known yet are NaN (a stage that hasn't been
     * shown); null when the host hasn't placed the window at all.
     */
    Rectangle2D bounds();

    /** Moves and sizes the window; NaN parts get the window's own size and a place chosen by the host. */
    void setBounds(double x, double y, double width, double height);

    /** Where a maximized window goes. */
    Rectangle2D maximizedBounds();

    void minimize(WindowFrame frame);

    /** Brings a minimized window back (MDI only; a stage comes back by itself). */
    void restoreFromMinimized(WindowFrame frame);

    /** Closes the window; the close request was already accepted. */
    void close(WindowFrame frame);

    void activate(WindowFrame frame);

    /** The close shortcut shown in the system menu: Alt+F4, or Ctrl+F4 in MDI. */
    String closeShortcut();

    /** Whether a maximized window keeps its caption (a stage does; an MDI child merges it into the menu bar). */
    default boolean captionWhenMaximized() {
        return true;
    }

    /** A maximized frame lays itself out (the desktop fills it) instead of moving. */
    default void maximizedChanged(WindowFrame frame) { }
}
