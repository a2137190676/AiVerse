---
description: "AiVerse Docs — Sketch Canvas: The \"+\" drawer in the chat input area now includes a sketch canvas (since 1.0.6). It lets you draw a sketch right on the pho…"
---

# Sketch Canvas

The "+" drawer in the chat input area now includes a **sketch canvas** (**since 1.0.6**). It lets you draw a sketch right on the phone and send it to the AI as an image attachment — for example a UI layout, a flow chart, highlights on a screenshot, or a handwritten idea.

## How to open it

1. Tap "+" on the left of the chat input to open the upload drawer
2. Choose "Sketch canvas"
3. The canvas opens full screen; when you confirm, the sketch is attached to the current session

## Toolbar

| Tool | Description |
| --- | --- |
| Pen | Default tool, draws as you touch; color and width adjustable |
| Eraser | Erases strokes; only affects the canvas content, not an already exported image |
| Color | Pick a color from the swatch; **the selected swatch has a contrast-color ring**, so it stays visible in both light and dark themes |
| Width | Three stroke widths; slider and swatches share the same size and outline spec |
| Undo / Redo | Step back or forward stroke by stroke — no need to redraw the whole sketch |
| Clear | Wipes all strokes at once; still undoable afterwards |

## Leaving and confirming

- If there are **strokes on the canvas**, tapping back or close asks first whether to discard the sketch
- With **no strokes**, leaving produces no attachment
- The sketch is exported only after you confirm; cancel keeps you on the chat page with nothing added

## Export and sending

After confirming, the sketch is exported as **PNG** into the current workspace's **attachment directory** and appears in the current session's attachment preview area:

- You can add a text note in the preview and send it together with the sketch
- You can remove the sketch alone, or send it together with other attachments
- **The canvas never sends a message by itself** — sending is entirely up to you on the chat page

Images go through the same compression and attachment limits as other attachments: the long edge is scaled down to what the model accepts while the original stays in the workspace, so request size and traffic stay small. Both local and remote SSH workspaces are supported.

## Typical uses

- **UI sketches**: draw a rough page structure and have the AI write the Compose layout from it
- **Flows**: sketch state transitions and let the AI generate the matching state machine
- **Highlighting**: circle the failing area in a screenshot instead of describing it in words
- **Handwritten formulas / pseudocode**: draw symbols that are awkward to type and let the model read them

::: tip Difference from an image attachment
An image attachment picks an existing picture from the gallery; the sketch canvas draws a new one on the spot. Both end up as image attachments in the same sending path, with identical compression, limits and preview behaviour.
:::
