package pl.marcinchwedczuk.fx98.browser.samples.containers;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Pagination;
import javafx.scene.layout.StackPane;
import pl.marcinchwedczuk.fx98.browser.samples.ComponentSample;
import pl.marcinchwedczuk.fx98.browser.samples.ForcedState;
import pl.marcinchwedczuk.fx98.browser.samples.SamplePage;

import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.disabled;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.focused;
import static pl.marcinchwedczuk.fx98.browser.samples.ForcedState.onDescendant;

public class PaginationSample implements ComponentSample {
    @Override
    public String name() {
        return "Pagination";
    }

    @Override
    public Node createPreview() {
        SamplePage page = new SamplePage(name(), Pagination.class)
                .note("Windows 2000 has no pagination control; its look in the theme is a free choice, "
                        + "e.g. small flat buttons like a toolbar.");

        // The skin rebuilds its page buttons when the number that fits changes. The tiles
        // get their preferred width, so the buttons are built once and keep forced states.
        page.states()
                .tile("First page", pagination(0))
                .tile("Middle page", pagination(4))
                .tile("Page button hover", onDescendant(pagination(0), ".number-button", 2, ForcedState::hovered))
                .tile("Page button pressed", onDescendant(ForcedState.focusedByMouse(pagination(0)),
                        ".number-button", 2, node -> ForcedState.pressedPart(ForcedState.hovered(node))))
                .tile("Arrow hover", onDescendant(pagination(4), ".right-arrow-button", ForcedState::hovered))
                .tile("Focused (keyboard)", focused(pagination(4)))
                .tile("Disabled", disabled(pagination(4)));

        page.variants()
                .tile("Bullet style", bullets(pagination(2)))
                .tile("Bullet style, focused", focused(bullets(pagination(2))));

        page.interactive()
                .tile("Click the pages or arrows", pagination(0));

        return page.build();
    }

    private static Pagination pagination(int page) {
        Pagination pagination = new Pagination(10, page);
        pagination.setMaxPageIndicatorCount(5);
        pagination.setPageFactory(index -> {
            StackPane content = new StackPane(new Label("Page " + (index + 1) + " of 10"));
            content.setPrefSize(240, 50);
            return content;
        });
        return pagination;
    }

    private static Pagination bullets(Pagination pagination) {
        pagination.getStyleClass().add(Pagination.STYLE_CLASS_BULLET);
        return pagination;
    }
}
