package pl.marcinchwedczuk.fx98.browser.samples.buttons;

import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;

import java.util.List;

/** Menu items shared by the menu button samples. */
final class SampleMenuItems {
    private SampleMenuItems() { }

    static List<MenuItem> create() {
        MenuItem open = new MenuItem("Open", new FontIcon(FontAwesomeSolid.FOLDER_OPEN));
        MenuItem save = new MenuItem("Save");
        MenuItem disabled = new MenuItem("Disabled item");
        disabled.setDisable(true);
        CheckMenuItem wordWrap = new CheckMenuItem("Word wrap");
        wordWrap.setSelected(true);
        Menu recent = new Menu("Recent files", null,
                new MenuItem("readme.txt"), new MenuItem("autoexec.bat"));
        return List.of(open, save, disabled, new SeparatorMenuItem(), wordWrap, recent);
    }
}
