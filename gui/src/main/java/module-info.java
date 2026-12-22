module pl.marcinchwedczuk.fx98.gui {
    requires pl.marcinchwedczuk.fx98.domain;
    requires pl.marcinchwedczuk.fx98.theme;
    requires pl.marcinchwedczuk.fx98.controls;

    requires javafx.controls;
    requires javafx.fxml;
    requires java.prefs;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome6;

    exports pl.marcinchwedczuk.fx98.gui;
    exports pl.marcinchwedczuk.fx98.gui.mainwindow;
    exports pl.marcinchwedczuk.fx98.gui.samples;
    exports pl.marcinchwedczuk.fx98.gui.samples.buttons;
    exports pl.marcinchwedczuk.fx98.gui.samples.textinput;
    exports pl.marcinchwedczuk.fx98.gui.samples.choosers;
    exports pl.marcinchwedczuk.fx98.gui.samples.values;
    exports pl.marcinchwedczuk.fx98.gui.samples.lists;
    exports pl.marcinchwedczuk.fx98.gui.samples.menus;
    exports pl.marcinchwedczuk.fx98.gui.samples.containers;
    exports pl.marcinchwedczuk.fx98.gui.samples.charts;
    exports pl.marcinchwedczuk.fx98.gui.samples.dialogs;
    exports pl.marcinchwedczuk.fx98.gui.samples.labels;
    exports pl.marcinchwedczuk.fx98.gui.samples.windows;
    exports pl.marcinchwedczuk.fx98.gui.demo;

    // Allow @FXML injection to private fields.
    opens pl.marcinchwedczuk.fx98.gui.mainwindow;
}