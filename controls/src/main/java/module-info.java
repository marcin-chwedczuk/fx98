/**
 * Windows 98 controls that JavaFX lacks: window frames with a caption (for
 * top-level windows and MDI children), an MDI workspace, a status bar with a
 * size grip, message boxes and dialogs, a rebar (Explorer's bands) and tree
 * cells with Windows' dotted lines. They only add behaviour and style
 * classes; the fx98 theme draws them.
 */
module pl.marcinchwedczuk.fx98.controls {
    requires transitive javafx.graphics;
    requires transitive javafx.controls;

    exports pl.marcinchwedczuk.fx98.controls;
}
