module pl.marcinchwedczuk.fx98.browser {
    requires pl.marcinchwedczuk.fx98.theme;
    requires pl.marcinchwedczuk.fx98.controls;

    requires javafx.controls;
    requires javafx.fxml;
    requires java.prefs;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.fontawesome6;

    exports pl.marcinchwedczuk.fx98.browser;
    exports pl.marcinchwedczuk.fx98.browser.mainwindow;
    exports pl.marcinchwedczuk.fx98.browser.samples;
    exports pl.marcinchwedczuk.fx98.browser.samples.buttons;
    exports pl.marcinchwedczuk.fx98.browser.samples.textinput;
    exports pl.marcinchwedczuk.fx98.browser.samples.choosers;
    exports pl.marcinchwedczuk.fx98.browser.samples.values;
    exports pl.marcinchwedczuk.fx98.browser.samples.lists;
    exports pl.marcinchwedczuk.fx98.browser.samples.menus;
    exports pl.marcinchwedczuk.fx98.browser.samples.containers;
    exports pl.marcinchwedczuk.fx98.browser.samples.charts;
    exports pl.marcinchwedczuk.fx98.browser.samples.dialogs;
    exports pl.marcinchwedczuk.fx98.browser.samples.labels;
    exports pl.marcinchwedczuk.fx98.browser.samples.windows;
    exports pl.marcinchwedczuk.fx98.browser.demo;

    // Allow @FXML injection to private fields.
    opens pl.marcinchwedczuk.fx98.browser.mainwindow;
}