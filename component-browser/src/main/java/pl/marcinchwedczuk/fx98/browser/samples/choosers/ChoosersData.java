package pl.marcinchwedczuk.fx98.browser.samples.choosers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** Sample data shared by the chooser samples. */
final class ChoosersData {
    static final String[] FONTS = {
            "Arial", "Courier New", "MS Sans Serif", "Tahoma", "Times New Roman", "Verdana",
            "Wingdings", "Comic Sans MS", "Georgia", "Impact", "Lucida Console", "Trebuchet MS"
    };

    private ChoosersData() { }

    @SafeVarargs
    static <T> ObservableList<T> list(T... items) {
        return FXCollections.observableArrayList(items);
    }
}
