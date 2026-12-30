# TODO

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
