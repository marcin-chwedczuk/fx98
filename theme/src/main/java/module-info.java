/** The fx98 theme: a JavaFX user agent stylesheet with the classic Windows 2000/Me look. */
module pl.marcinchwedczuk.fx98.theme {
    requires transitive javafx.graphics;
    requires transitive javafx.controls;

    exports pl.marcinchwedczuk.fx98.theme;
    // Skins the stylesheet sets with -fx-skin (JavaFX creates them reflectively).
    exports pl.marcinchwedczuk.fx98.theme.skins;
}
