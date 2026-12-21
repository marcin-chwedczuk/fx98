# TODO

## Custom skins for the fx98 theme

Things the Windows 98/Me look needs that CSS alone can't do.

- **Group box.** A non-collapsible TitledPane drawn as a Windows group box:
  an etched frame whose top line runs through the caption, broken around it.
- **Tabs at the bottom, left and right.** The panel's edge on the tabs'
  side should be two lines (shadow and dark shadow, or white for left),
  with the selected tab covering both. Now it is one line, and the selected
  tab doesn't join the panel. The tab header area is clipped to its own
  box, so Fx98TabPaneSkin would have to let the selected tab reach into the
  panel.
- **Dialog buttons (ButtonBar).** Buttons centred, in Windows order
  (OK, Cancel, Apply), at least 75px wide, on every OS.
- **Pointed slider thumb.** The thumb that points at the ticks (TBS_BOTH
  draws the rectangle). Needs images or a shape skin. A skin would also
  stop the thumb landing on a fractional x and being anti-aliased.
- **Mnemonic underlines.** Exactly as long as the letter's advance - 1px
  (JavaFX's are fractional), and drawn on macOS too.

## To compare with Windows 98/Me in PCjs

Wine is close to Windows but not pixel-perfect; these are the places where
it was unclear or our reading of it disagreed.

- Edit box text margins (Wine about 6px from the edge, we have 4) and the
  text's top row.
- Spinner layout (2px face spacer, 8px buttons).
- Scroll bar up/left arrows: 1px offset of the glyph.
- Check box and radio button text x and focus rectangle.
- Tool bar toggle button label offset when toggled on.
- Tab height and the selected tab's text position (Wine reads 1px taller
  than ours; the audit agent read it the other way).
- Menu accelerator gap, radio bullet size, menu bar text shift while open.
- Disabled static label emboss.
- Column header sort arrow and text inset.
- Push button focus rectangle inset (3px or 4px).
