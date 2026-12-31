# Using fx98 in Scene Builder

Checked with Scene Builder 26. The fx98 libraries are Java 25 classes, so
Scene Builder must run on Java 25 or newer; the downloads from
[Gluon](https://gluonhq.com/products/scene-builder/) bring their own Java
(version 26 brings Java 26).

## 1. Get the files

Until the libraries are published, build them:

```
./mvnw install -DskipTests
```

You need the controls, `controls/target/fx98-controls-0.9.0-SNAPSHOT.jar`, and the
stylesheet as a file, because Scene Builder can't open one inside a JAR.
Unpack it from the theme (keep the `images` folder next to it):

```
unzip theme/target/fx98-theme-0.9.0-SNAPSHOT.jar \
    'pl/marcinchwedczuk/fx98/theme/fx98.css' \
    'pl/marcinchwedczuk/fx98/theme/images/*' -d fx98-stylesheet
```

## 2. Import the controls

1. In the Library panel, open the menu of the gear button and choose
   **JAR/FXML Manager**.
2. Click **Add Library/FXML from file system** and pick the controls JAR.
3. In the import dialog keep all the controls ticked and click
   **Import Components**.
4. Do the same with the templates in [`docs/scene-builder`](scene-builder)
   (`.fxml` files). [Add children](#4-add-children) explains what they are for.

The controls and templates are now in the Library's **Custom** section.

`CaptionButton` isn't in the list: it is a part of a window's caption, not a
control to use on its own.

After rebuilding fx98, import the JAR again: Scene Builder keeps its own copy.

## 3. Turn on the look

Without the theme the controls have no frames or colours. Choose
**Preview > Scene Style Sheets > Add a Style Sheet…** and pick the unpacked
`fx98.css`. This changes only what Scene Builder shows; nothing is written to
the FXML file. The application itself calls `Fx98Theme.install()`.

A few standard controls don't look exactly as in the application, because
Scene Builder can't load the theme's skins. For example, scroll bars aren't
drawn, sliders have no thumb,
titled panes aren't drawn as group boxes, and tool bar buttons don't grow with
their images. Scene Builder logs "Failed to load skin" for them; it is harmless.

## 4. Add children

Drop children into the fx98 containers as into any pane:

| Container | What a dropped node becomes |
|---|---|
| `GroupBox`, `RebarBand`, `MdiWindow`, `WindowFrame` | the content, in place of the one before. For more than one control, drop a layout such as a `VBox` first |
| `StatusBar` | a pane; anything but a `StatusBarPane` gets a pane of its own |
| `Rebar` | a band; anything but a `RebarBand` gets a band of its own |
| `MdiDesktop` | a window; anything but an `MdiWindow` gets a window of its own |

Scene Builder writes them as `<children>`. In FXML written by hand you can also
use the properties `content`, `panes`, `bands` and `windows`; Scene Builder
shows such children, but its Hierarchy panel doesn't list them.

The templates are a quick start, with children already in place:

| Template | What is in it |
|---|---|
| `GroupBox with content` | a `VBox` to drop controls into |
| `StatusBar with panes` | three panes |
| `Rebar with bands` | a menu bar, a tool bar and an address combo box |
| `MDI application` | a desktop with a child window, an `MdiMenuBar` and a status bar |

The menu bar of an `MdiMenuBar` is its `menuBar` property.
In an `MdiMenuBar`, `desktop="$mdiDesktop"` refers to the desktop by its
`fx:id`. The desktop must come earlier in the file than the menu bar.

## Windows and dialogs

Design the *content* of a window in Scene Builder, and put the frame around it
in code:

```java
Parent content = FXMLLoader.load(getClass().getResource("main.fxml"));
WindowFrame.decorate(stage, content);
```

`DialogWindow` and `MessageBox` aren't nodes, so they are for code only.
