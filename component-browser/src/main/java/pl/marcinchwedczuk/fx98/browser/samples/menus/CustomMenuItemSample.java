package pl.marcinchwedczuk.fx98.browser.samples.menus;

import javafx.scene.Node;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.item;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.menu;
import static pl.marcinchwedczuk.fx98.browser.samples.menus.MenuTiles.separator;

public class CustomMenuItemSample implements ComponentSample {
    @Override
    public String name() {
        return "CustomMenuItem";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), CustomMenuItem.class)
                .note("A custom item holds any node; the controls inside it are live.");

        page.popups()
                .tile("Slider in a menu", menu(item("Mute"), separator(), custom(volume())))
                .tile("Text field in a menu", menu(custom(search()), separator(), item("Advanced Search...")))
                .tile("Plain label (hides menu on click)", menu(item("Normal item"), labelItem()));

        return page.build();
    }

    private static CustomMenuItem custom(Node content) {
        CustomMenuItem item = new CustomMenuItem(content);
        item.setHideOnClick(false);
        return item;
    }

    private static Node volume() {
        Slider slider = new Slider(0, 100, 60);
        slider.setPrefWidth(120);
        return new HBox(6, new Label("Volume"), slider);
    }

    private static Node search() {
        TextField field = new TextField();
        field.setPromptText("Search for files...");
        return field;
    }

    private static CustomMenuItem labelItem() {
        return new CustomMenuItem(new Label("A custom label item"));
    }
}
