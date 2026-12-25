package pl.marcinchwedczuk.fx98.browser.samples.lists;

import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.control.cell.TextFieldListCell;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import java.util.HashMap;
import java.util.Map;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.lists.SpecialCells.NONE;

public class ListViewSample implements ComponentSample {
    @Override
    public String name() {
        return "ListView";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), ListView.class)
                .note("Selected rows look different in a focused and an unfocused list. "
                        + "The focused row (dotted outline in Windows 2000) follows the selection, "
                        + "or moves alone with Ctrl+arrow keys. While a cell is edited the list "
                        + "itself is not focused; its editor is. Windows 2000 has no row hover.");

        page.states()
                .tile("Selection, list not focused", selected(list(), 2))
                .tile("Selection, list focused", focused(selected(list(), 2)))
                .tile("Multiple selection, focused", focused(multiSelected(list(), 1, 2, 3)))
                .tile("Hover row", withCells(list(), SpecialCells.listCells(1, NONE)))
                .tile("Focused row, not selected", focused(focusedRow(selected(multiple(list()), 1), 3)))
                .tile("No selection, list focused", focused(list()))
                .tile("Editing a cell", selected(withCells(list(), SpecialCells.listCells(NONE, 2)), 2))
                .tile("Empty (placeholder)", empty())
                .tile("Disabled", disabled(selected(list(), 2)))
                .tile("Short list, no scroll bar", shortList());

        page.variants()
                .tile("Horizontal", horizontal())
                .tile("Check box cells", checkBoxList())
                .tile("Cells with icons", iconList());

        page.interactive()
                .tile("Multiple selection (Ctrl/Shift), double-click to rename", interactiveList());

        return page.build();
    }

    private static <T> ListView<T> sized(ListView<T> list) {
        list.setPrefSize(200, 130);
        return list;
    }

    private static ListView<String> list() {
        return sized(new ListView<>(ListsData.names()));
    }

    private static <T> ListView<T> selected(ListView<T> list, int index) {
        list.getSelectionModel().select(index);
        return list;
    }

    private static <T> ListView<T> multiple(ListView<T> list) {
        list.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        return list;
    }

    /** Moves the focused row (the dotted rectangle) without changing the selection, as Ctrl+arrow does. */
    private static <T> ListView<T> focusedRow(ListView<T> list, int index) {
        list.getFocusModel().focus(index);
        return list;
    }

    private static <T> ListView<T> multiSelected(ListView<T> list, int... indices) {
        list.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        for (int index : indices) {
            list.getSelectionModel().select(index);
        }
        return list;
    }

    private static <T> ListView<T> withCells(ListView<T> list,
                                             Callback<ListView<T>, ListCell<T>> cells) {
        list.setCellFactory(cells);
        return list;
    }

    private static ListView<String> empty() {
        ListView<String> list = sized(new ListView<>());
        list.setPlaceholder(new Label("This folder is empty."));
        return list;
    }

    private static ListView<String> shortList() {
        ListView<String> list = sized(new ListView<>(FXCollections.observableArrayList(ListsData.names().subList(0, 3))));
        return selected(list, 0);
    }

    private static ListView<String> horizontal() {
        ListView<String> list = selected(new ListView<>(ListsData.names()), 1);
        list.setOrientation(Orientation.HORIZONTAL);
        list.setPrefSize(260, 50);
        return list;
    }

    private static ListView<String> checkBoxList() {
        Map<String, BooleanProperty> checked = new HashMap<>();
        ListView<String> list = list();
        list.setCellFactory(CheckBoxListCell.forListView(name ->
                checked.computeIfAbsent(name, n -> new SimpleBooleanProperty(n.contains(".")))));
        return selected(list, 1);
    }

    private static ListView<ListsData.FileEntry> iconList() {
        ListView<ListsData.FileEntry> list = sized(new ListView<>(ListsData.files()));
        list.setCellFactory(l -> new ListCell<>() {
            @Override
            protected void updateItem(ListsData.FileEntry file, boolean empty) {
                super.updateItem(file, empty);
                setText(empty || file == null ? null : file.name());
                setGraphic(empty || file == null ? null : ListsData.icon(file));
            }
        });
        return selected(list, 3);
    }

    private static Node interactiveList() {
        ListView<String> list = list();
        list.setPrefHeight(180);
        list.setEditable(true);
        list.setCellFactory(TextFieldListCell.forListView());
        list.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        Label status = new Label();
        status.textProperty().bind(Bindings.size(
                list.getSelectionModel().getSelectedIndices()).asString("%d item(s) selected"));
        return new VBox(6, list, status);
    }
}
