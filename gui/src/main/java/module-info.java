module pl.marcinchwedczuk.fx98.gui {
    requires pl.marcinchwedczuk.fx98.domain;

    requires javafx.controls;
    requires javafx.fxml;

    exports pl.marcinchwedczuk.fx98.gui;
    exports pl.marcinchwedczuk.fx98.gui.mainwindow;

    // Allow @FXML injection to private fields.
    opens pl.marcinchwedczuk.fx98.gui.mainwindow;
}