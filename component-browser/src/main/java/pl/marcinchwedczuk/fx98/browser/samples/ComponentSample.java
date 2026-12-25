package pl.marcinchwedczuk.fx98.browser.samples;

import javafx.scene.Node;

/**
 * A single component shown in the component browser.
 */
public interface ComponentSample {
    /** Name shown in the browser tree, usually the control's class name. */
    String name();

    /** Builds a fresh preview page. Called each time the sample is selected. */
    Node createPreview();
}
