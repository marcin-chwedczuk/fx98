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

You need the controls, `controls/target/controls-1.0.0-SNAPSHOT.jar`, and the
stylesheet as a file, because Scene Builder can't open one inside a JAR.
Unpack it from the theme (keep the `images` folder next to it):

```
unzip theme/target/theme-1.0.0-SNAPSHOT.jar \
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
Scene Builder can't load the theme's skins. For example, sliders have no thumb,
titled panes aren't drawn as group boxes, and tool bar buttons don't grow with
their images. Scene Builder logs "Failed to load skin" for them; it is harmless.

## 4. Add children

Scene Builder only lets you drop children into the containers it knows, so it
refuses a drop on an empty `GroupBox`, `StatusBar`, `Rebar`, `RebarBand`,
`MdiDesktop`, `MdiWindow` or `WindowFrame`. Use the templates instead, which
already have children:

| Template | What is in it |
|---|---|
| `GroupBox with content` | a `VBox` to drop controls into |
| `StatusBar with panes` | three panes |
| `Rebar with bands` | a menu bar, a tool bar and an address combo box |
| `MDI application` | a desktop with a child window, an `MdiMenuBar` and a status bar |

Click a child in the design area to select it: its properties are in the
Inspector (fx98's own under **Custom**), and Delete removes it. The Hierarchy
panel doesn't list these children. Layouts inside them, such as the `VBox` of
the group box, accept drops as usual.

To add a pane, a band or a child window, edit the FXML file by hand. Scene
Builder keeps what you write:

```xml
<StatusBar>
    <panes>
        <StatusBarPane text="Ready" grow="true"/>
        <StatusBarPane text="Ln 1, Col 1"/>
    </panes>
</StatusBar>
```

The properties that hold children are `content` (`GroupBox`, `RebarBand`,
`MdiWindow`, `WindowFrame`), `panes` (`StatusBar`), `bands` (`Rebar`),
`windows` (`MdiDesktop`) and `menuBar` (`MdiMenuBar`).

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
