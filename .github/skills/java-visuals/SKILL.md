---
name: java-visuals
description: Create basic Swing/AWT visualisations for Advent of Code solutions in this repo (static charts and timer-driven animations), following the patterns used in Day 1, Day 2 and Day 3. Use when asked to add a visual or visualisation for a day's puzzle.
---

# Java visuals for Advent of Code

Reference implementations (in `src/main/java/`):
- `Day1Visualization.java` – static bar chart
- `Day2Visualisation.java` – animated walk through steps
- `Day3Visualisation.java` – animated search with candidates/results

## Structure

- One file per day: `DayNVisualisation.java`, `package main.java;`, JDK only (Swing/AWT, no dependencies).
- A `final class` with a private constructor and a single `static void show(...)` taking the already-computed puzzle data.
- A `private static final class DayNPanel extends JPanel` holding all drawing/state.
- `show` creates a `JFrame("Advent of Code - Day N")`, `EXIT_ON_CLOSE`, `setContentPane`, `pack()`, `setLocationRelativeTo(null)`, `setVisible(true)`.
- The solution calls it from `main` via `SwingUtilities.invokeLater(() -> DayNVisualisation.show(...))` so it runs on the EDT. Pass copies of data (`List.copyOf`, copied arrays) so the panel owns its state.

## Panel conventions

- Fixed logical size `WIDTH = 1100`, `HEIGHT = 720`; `setPreferredSize(new Dimension(WIDTH, HEIGHT))`.
- Draw in logical coordinates and scale to the real size in `paintComponent`:
  ```java
  Graphics2D g = (Graphics2D) graphics.create();
  g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
  g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
  g.scale((double) getWidth() / WIDTH, (double) getHeight() / HEIGHT);
  paintVisualisation(g);
  g.dispose();
  ```
  Always call `super.paintComponent` first and `dispose()` any `create()`d graphics.
- Dark GitHub-like palette as `private static final Color` constants:
  `BACKGROUND (13,17,23)`, `PANEL (24,31,42)`, `GRID (54,65,81)`, `MUTED (145,156,174)`,
  accents: green `(67,194,117)`, amber `(255,190,70)`, cyan `(87,224,238)`, red `(244,96,109)`.
- Fill the background first, then draw panels/axes, then data, then text labels.
- Use `fillRoundRect`, `BasicStroke`, and `GradientPaint` for polish; highlight puzzle part 1 vs part 2 results with different accent colours and dim everything else.
- Scale bar/cell sizes from the data (`max`, `Math.max(1, size)`) so any input fits; keep minimum sizes (e.g. at least 3px bars).

## Animation (timer-driven)

- `private static final int FRAME_DELAY = 16;` and `javax.swing.Timer timer = new Timer(FRAME_DELAY, e -> advanceAnimation());` started in the constructor.
- Target a total run time (e.g. `TARGET_ANIMATION_MS = 25_000`) and compute progress per frame from the amount of work, so short and long inputs both finish in reasonable time.
- `advanceAnimation()` updates state, then calls `repaint()`; stop advancing once a `complete` flag is set.
- Override `removeNotify()` to `timer.stop()` before `super.removeNotify()`.
- Cap retained history (e.g. a `Deque` with `MAX_VISIBLE_*`) to keep painting cheap.
- Keep puzzle logic out of the panel where possible; it only replays/derives what's needed for display. Use small private records/classes (`Point`, `Square`) for visual state.

## Checklist

1. Compute results in `DayN.java` first; expose the data the visual needs.
2. Add `DayNVisualisation` following the structure above.
3. Hook up with `SwingUtilities.invokeLater` in `DayN.main`.
4. Compile and run to check it opens, scales when resized, and the window closes cleanly.
