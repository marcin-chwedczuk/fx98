# TODO

## Bugs to fix before the release

Found in the code review of 2026-12-30, each reproduced headless. Fix them one
by one, each with a regression test.

### Cut-off content

1. **Dialog buttons stay 75px wide**, so "Save all the documents" shows as
   "Save all th...". Fx98ButtonBarSkin's constructor measures the buttons
   before they have skins and stores the result as their pref width. Set only
   the min and max there; set the uniform pref width in the container's layout.
2. **Wrapped text is cut off in message boxes and framed dialogs.**
   WindowFrame.computePrefHeight ignores its width and asks the content for
   prefHeight(-1). GroupBox does the same.
3. **Table and tree table rows are always 14px high**, cutting off buttons,
   images and wrapped text. TableRowSkinBase doesn't ask the cells when
   `-fx-cell-size` is below 24px. Needs row skins: max(14px, the cells' pref).
4. **Tool bar buttons and tabs don't grow.** `-fx-pref-height: 22px` in
   _tool-bar.scss and `-fx-tab-max-height: 16px` in _tab-pane.scss cut off
   larger icons and fonts. Check the demo's tool bars and all four tab sides.

### Unreadable selection

5. **A selected tree row with only a graphic looks blank**: white text and no
   highlight. Fx98TreeCellSkin.placeTextBox should cover the graphic when the
   cell has no text.
6. **Wrong text colours in selected rows.** Labels in combo box cells are black
   on navy or white on white (_combo-box.scss sets `-fx-text-fill` without
   `-fx-text-base-color`; `-fx98-row-selection*` isn't defined there). Check
   boxes, radio buttons and links in selected list rows stay black or blue.

### Windows and MDI

7. **Maximizing too early breaks restore.** A stage maximized before it is
   shown restores to NaN bounds; an MDI child maximized right after open()
   restores to 0x0. Don't store restore bounds that aren't valid yet.
8. **Closing a window during keyboard Move/Size leaves the keyboard dead.**
   The scene's key filter goes only on Enter or Esc, and Esc throws for a
   closed MDI child. End the mode when the window closes or its host changes.
9. **Default and cancel buttons work across MDI children.** Esc in one child
   presses Cancel in another; after one dialog closes, Enter and Esc are dead
   in the other. JavaFX registers these buttons for the whole scene; only the
   active child's should be registered.
10. **Opening an MDI child can leave the focus in the previous one**, when its
    controls are inside a SplitPane or ScrollPane that has no skin yet
    (MdiDesktop.moveFocusInto). The demo's Explorer and Shut Down dialog work
    around it: remove the workarounds.
11. **DialogWindow.showAndWait() takes over the initial focus**: it always
    focuses the default button and replaces the application's onShown.
    MessageBox must keep focusing its default button.
12. **Handlers added for FrameEvent.CLOSE_REQUEST and HELP never run**, only
    those set with setOnCloseRequest/setOnHelp. Public API: settle it before
    the release, including whether an MDI child's events bubble to the frame
    around its desktop.

## Found in the same review, can come later

Theme:

- fx98 doesn't define many of Modena's colour names (`-fx-outer-border`,
  `-fx-body-color`, `-fx-default-button`, `CHART_COLOR_1`...), so application
  CSS using them breaks.
- Disabled buttons and menu items keep full-colour images.
- Tree scrolling slows down badly once most rows' height differs in parity from
  the first one's, e.g. after a font size change (Fx98TreeCellSkin.rowTopParity).
- Fx98Theme.uninstall() leaves the fx98 skins on existing controls: document it.
- A ButtonBar takes the focus with BUTTON_ORDER_NONE and when it is moved.
- Right-to-left: ChoiceBox lists and the colour palette open in the wrong place.
- Text fields inside spinners, combo boxes and date pickers in tree cells get
  the cell editor's black frame (`.tree-cell .text-field`).
- A TextArea or ListView as a dialog's content gets the dialog's margin inside it.
- Dark schemes: the tree's +/- signs and the dither are fixed images.
- `-fx98-menu` doesn't colour popup menus.
- The arrow keys show no selection in a combo list while the mouse is over it.
- Hiding a slider's ticks leaks its axis; a ChoiceBox whose selection model is
  removed shows its old list.

Controls:

- WindowFrame.attach() erases the frame's title when the stage has none.
- The frame ignores the stage's resizable (set before decorating), maximized,
  iconified and min/max sizes.
- Decorating a stage twice loses Alt+F4 and Alt+Space; decorating a dialog twice
  makes its second show() throw.
- WindowFrame overwrites its content's `visible` on every state change.
- MDI in desktop mode: maximizing a window un-maximizes the others; Ctrl+F6
  activates minimized (hidden) ones; a window closed while minimized reopens
  invisible.
- MDI: tiling before the first layout gives 0x0 children; a reopened maximized
  child mixes with normal ones; open() of an open window throws; a child with
  nothing focusable leaves the focus in the previous one; two desktops in a
  scene both handle Ctrl+F4.
- Rebar doesn't follow changes of `breakBefore` or a band's visibility.
- An empty Window menu never opens; from the 10th child on, underscores in
  titles vanish.
- A lost mouse release leaves a caption drag on.
- A dialog taller than its owner can open with its caption off the screen.
- DialogWindow.setContent(null) throws; setDefaultButton() while another button
  has the focus leaves two default buttons.
- A second MessageBox `Shown.showAndWait()` can return the previous answer.
- Right-to-left: resizing a frame by its right edge goes the wrong way.
- MdiWindow.setBounds() while maximized is lost on restore; an icon changed
  while maximized doesn't reach the MdiMenuBar.

Component browser and CI:

- Switching to Modena leaves the demo desktop and the sample windows open,
  drawn without frames. A switch also loses the browser's maximized state and
  the tree's collapsed groups.
- Explorer's Details view sorts sizes as text, and sorting by name does nothing.
- Opening a minimized program from the Sails menu leaves it minimized.
- CI runs only on Linux and not on pull requests; macOS is the supported platform.

## Regression tests

- **Compare screenshots of the sample pages** before and after a theme change,
  on the same machine (no stored images). Pages rendered headless come out
  pixel-identical after a 1.2s wait, except the indeterminate progress tiles;
  the date picker's "today" tile changes daily.
- **Little of the theme is tested.** Deleting every `:disabled` rule except
  mnemonics', sliders', captions', check boxes' and plain buttons' fails no
  test. No fx98 look test covers spinners, date pickers, tree tables, tooltips,
  accordions, pagination, progress indicators or charts.
- **19 of the 55 integration tests run only under Modena**; run the page sweeps
  under both themes.
- No test covers MDI tiling and cascading, Ctrl+F6, the system menu, or keyboard
  Move/Size.

## Custom skins for the fx98 theme

Things the Windows 98/Me look needs that CSS alone can't do.

- **Menu shortcuts on macOS.** JavaFX shows accelerators the Mac way
  (^Z, ⌥↩); Windows writes Ctrl+Z, Alt+Enter, Del.
- **Size setters before CSS.** Region keeps setMinHeight/setPrefHeight
  values in plain fields until the property exists, and fx98's CSS then
  overrides them (the WordPad demo sets its status panes' heights through
  the properties). Document this, or work around it.
- **Mnemonic underlines.** Exactly as long as the letter's advance - 1px
  (JavaFX's are fractional), and drawn on macOS too.
- **Editable combo box focused before its skin.** JavaFX's skin then
  never shows the focus in the editor (and replacing the editor's text
  drops a selection). The demo's Run dialog moves the focus off and back
  once the skin exists; a theme skin could do that for every combo box.
- **Tree lines in TreeTableView.** Tree views get Windows' dotted lines,
  boxes and text-only highlight from Fx98TreeCellSkin; TreeTableView's tree
  column (TreeTableRowCellSkin and its disclosure node) still has only the
  boxes.
- **Table column headers' sort arrow.** Windows draws it right after the
  text (3 margins = 18px on), as an etched outline triangle (Explorer's
  Details view, Name sorted up). JavaFX's TableColumnHeader puts it at the
  header's right end, and the theme's glyph is a small filled grey one.
- **Custom colours in the colour picker.** Fx98ColorPickerSkin hides
  "Custom Color...": JavaFX's CustomColorDialog is a native utility window
  made and shown in one step, which no theme can frame. To bring custom
  colours back, the skin could open its own compact dialog (colour area,
  hue bar, RGB fields, OK/Cancel) built in the theme, framed through a small
  theme hook the application fills with WindowFrame::decorate (the theme
  can't depend on controls). Not a replica of Windows' Color dialog.

## Colour schemes

- **Windows 98 and Windows Me palettes.** The two differ: Windows 98's
  "Windows Standard" has a #c0c0c0 face and a teal (#008080) desktop; Windows
  Me's has the #d4d0c8 face of Windows 2000 and a blue (#3a6ea5) desktop.
  The palette now is Me's. Provide both as switchable schemes, each checked
  against its system in PCjs.
- **Compare colours at True Color.** The Windows Me reference screenshots
  were taken at High Color (16 bit), which shifts every colour slightly
  (#d4d0c8 shows as #d6cfc6, #808080 as #7b7d7b, #3a6ea5 as #316da5).
  Retake them at True Color before comparing colours pixel for pixel.

- **List views (icons).** Windows' list view (SysListView32) differs from
  a list box: in icon views only the item's text is highlighted, and a
  disabled list view has a grey background with black text. Seen in
  Display Properties' Effects and Web pages; fx98 lists draw list boxes.

## To compare with Windows 98/Me in PCjs

Wine is close to Windows but not pixel-perfect; these are the places where
it was unclear or our reading of it disagreed.

- Edit box text margins (Wine about 6px from the edge, we have 4) and the
  text's top row.
- Spinner layout (2px face spacer, 8px buttons).
- Scroll bar up/left arrows: 1px offset of the glyph.
- Check box and radio button text x and focus rectangle.
- Tool bar toggle button label offset when toggled on.
- The selected tab's text position (tab heights now follow Windows Me's
  Display Properties: 18px tabs, the selected one reaching the pane's edge).
- Menu accelerator gap, radio bullet size, menu bar text shift while open.
- Disabled static label emboss.
- Column header sort arrow and text inset.
- Push button focus rectangle inset (3px or 4px).
- Tree boxes: Explorer's (measured on Me) are 1px left of comctl32's usual
  place, which plain trees use.
- Old-style dialog templates (no DS_SHELLFONT, like Run) use MS Sans Serif
  on Me, narrower than Tahoma: the demo's Run text wraps one word earlier.

## Controls module (window frames, MDI, status bar, dialogs)

- Check in PCjs: the message box margins, icon-to-text gap and button
  spacing (taken from Wine's MSGBOX_OnInit and memory), the restore glyph,
  and the caption text's vertical position (ours is 1px lower than Explorer's,
  likely the font).
- The Window menu lists every child; Windows stops at 9 and adds
  "More Windows...".
- System menu Move/Size: the keyboard mode ends on Enter or Esc only; Windows
  also ends it on a mouse click and lets the mouse drag the outline.
- A maximized top-level window doesn't follow a screen change (resolution,
  moving between monitors) until it is restored and maximized again.
- A close request from the system (for example the task bar's Close) goes to
  the stage and skips the frame's `onCloseRequest`, so the frame can't veto it
  (and a DialogWindow's cancel button isn't pressed). When fixing it, make sure
  no handler runs twice for the frame's own close button.
- Placeholder message box icons; swap in the icon library's when it comes.
