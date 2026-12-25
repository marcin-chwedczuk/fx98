package pl.marcinchwedczuk.fx98.browser.samples.lists;

import javafx.scene.Node;
import javafx.scene.control.CheckBoxTreeItem;
import javafx.scene.control.Label;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.control.cell.CheckBoxTreeCell;
import javafx.scene.control.cell.TextFieldTreeCell;
import javafx.scene.layout.VBox;
import javafx.util.Callback;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.lists.SpecialCells.NONE;

public class TreeViewSample implements ComponentSample {
    @Override
    public String name() {
        return "TreeView";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), TreeView.class)
                .note("Windows 2000 trees draw dotted lines between items and +/- boxes, "
                        + "and highlight only the selected item's text. The fx98 theme gives "
                        + "tree cells a skin that draws them (.tree-lines, .text-box); the "
                        + "style class no-root-lines leaves the top level without lines and "
                        + "boxes, as in Explorer's folder tree.");

        page.states()
                .tile("Selection, tree not focused", selected(tree(), 2))
                .tile("Selection, tree focused", focused(selected(tree(), 2)))
                .tile("Hover row", withCells(tree(), SpecialCells.treeCells(3, NONE)))
                .tile("Editing a cell", selected(withCells(tree(), SpecialCells.treeCells(NONE, 3)), 3))
                .tile("Root hidden", rootHidden())
                .tile("Collapsed", collapsed())
                .tile("Empty (placeholder)", empty())
                .tile("Disabled", disabled(selected(tree(), 2)));

        page.variants()
                .tile("Check box tree (parent indeterminate)", checkBoxTree())
                .tile("No lines at the root (no-root-lines)", noRootLines());

        page.interactive()
                .tile("Expand/collapse, double-click to rename", interactiveTree());

        return page.build();
    }

    private static <T> TreeView<T> sized(TreeView<T> tree) {
        tree.setPrefSize(220, 170);
        return tree;
    }

    private static TreeView<String> tree() {
        return sized(new TreeView<>(ListsData.computerTree()));
    }

    private static <T> TreeView<T> selected(TreeView<T> tree, int row) {
        tree.getSelectionModel().select(row);
        return tree;
    }

    private static <T> TreeView<T> withCells(TreeView<T> tree,
                                             Callback<TreeView<T>, TreeCell<T>> cells) {
        tree.setCellFactory(cells);
        return tree;
    }

    private static TreeView<String> rootHidden() {
        TreeView<String> tree = tree();
        tree.setShowRoot(false);
        return selected(tree, 1);
    }

    private static TreeView<String> noRootLines() {
        TreeView<String> tree = tree();
        tree.getStyleClass().add("no-root-lines");
        return selected(tree, 2);
    }

    private static TreeView<String> collapsed() {
        TreeItem<String> root = ListsData.computerTree();
        root.getChildren().forEach(child -> child.setExpanded(false));
        return selected(sized(new TreeView<>(root)), 2);
    }

    private static TreeView<String> empty() {
        // TreeView has no placeholder property; an empty tree is just blank.
        return sized(new TreeView<>());
    }

    private static TreeView<String> checkBoxTree() {
        CheckBoxTreeItem<String> root = new CheckBoxTreeItem<>("Windows Components");
        CheckBoxTreeItem<String> accessories = new CheckBoxTreeItem<>("Accessories and Utilities");
        CheckBoxTreeItem<String> calc = new CheckBoxTreeItem<>("Calculator");
        CheckBoxTreeItem<String> paint = new CheckBoxTreeItem<>("Paint");
        CheckBoxTreeItem<String> games = new CheckBoxTreeItem<>("Games");
        accessories.getChildren().addAll(calc, paint, games);
        CheckBoxTreeItem<String> iis = new CheckBoxTreeItem<>("Internet Information Services");
        root.getChildren().addAll(accessories, iis);
        ListsData.expandAll(root);
        calc.setSelected(true);
        paint.setSelected(true);

        TreeView<String> tree = sized(new TreeView<>(root));
        tree.setCellFactory(CheckBoxTreeCell.forTreeView());
        return selected(tree, 2);
    }

    private static Node interactiveTree() {
        TreeView<String> tree = tree();
        tree.setPrefHeight(240);
        tree.setEditable(true);
        tree.setCellFactory(TextFieldTreeCell.forTreeView());

        Label status = new Label();
        status.textProperty().bind(tree.getSelectionModel().selectedItemProperty()
                .map(item -> "Selected: " + item.getValue()).orElse("Nothing selected"));
        return new VBox(6, tree, status);
    }
}
