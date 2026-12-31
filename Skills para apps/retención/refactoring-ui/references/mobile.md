# Refactoring UI for native mobile (Compose · SwiftUI · React Native)

The skill's principles (hierarchy, grayscale first, constrained scales, one job per colour, depth, spacing) apply unchanged to a phone. The CSS, hover and web-specific examples don't. This file translates them. Read [../../../MOBILE.md](../../../MOBILE.md) for the full dictionary, and `android-material-design` / `ios-hig-design` for platform rules.

## Units and scales

| Web | Android (Compose) | iOS (SwiftUI) | React Native |
| --- | --- | --- | --- |
| `px` | `dp` | pt | logical units (dp/pt) |
| `rem` for type | `sp` (scales with the user's font size) | Dynamic Type text styles | `fontSize` with font scaling on |
| 4/8 spacing scale | 4/8 dp scale | 4/8 pt scale | 4/8 scale in a theme object |
| Breakpoints | Window size classes | Size classes | `useWindowDimensions` |

Keep one spacing scale, one type scale and one radius scale as tokens (a theme object, `MaterialTheme`, an `enum` or `Theme` struct). No literal numbers in screens.

## Hierarchy on a small screen

- A phone shows one column. Hierarchy comes from size, weight, colour and position, in that order. Count the bold, filled and boxed things before adding emphasis.
- **One primary action per screen**, placed where the thumb reaches: the bottom third. Secondary actions are quieter; destructive actions never carry the primary style.
- Prefer **spacing over borders and cards** to separate groups. Too many cards turns a screen into boxes in boxes.
- Lists: row height of at least 48 to 56 dp / 44 pt, a clear leading element, one line of primary text, one of secondary, and a trailing affordance only if it does something.

## Touch, not pointer

- **No hover state exists.** Everything the skill puts in hover, put in the pressed state, in focus, in a visible label, or remove.
- **Pressed state is mandatory**: visible change on touch down (ripple on Android, highlight/scale on iOS), and a minimum target of 48 dp / 44 pt.
- Don't make small, dense controls. If the design needs a tiny icon, expand the hit area, not the glyph.
- Keep primary controls out of the system gesture zones at the screen edges.

## Colour, contrast and dark mode

- Define colours as **roles** (surface, on-surface, primary, on-primary, outline, error, success) with a light and a dark value each, as in the skill's dark-mode reference; `theming-dark-mode.md` still applies, minus the CSS. In Compose use `ColorScheme`; in SwiftUI asset catalog colours or semantic colours; in RN a theme from `useColorScheme()`.
- Contrast: 4.5:1 for body text, 3:1 for large text and meaningful icons. Measure the pairings your screen actually produces, including text on images and on tinted surfaces.
- In dark mode, elevate with lighter surfaces, not shadows. Don't use pure black and pure white together at full contrast for large areas on OLED.
- Never use colour alone for state (see `ux-heuristics` mobile accessibility checklist).

## Typography

- Use the platform scale as the base (Material type roles, iOS text styles) and replace only the family. Type must reflow at the largest font size: no fixed-height rows, `minHeight` rather than `height`, wrap rather than truncate unless truncation is a choice.
- Line length is naturally short; set a maximum on tablets.

## Depth and shape

- Shadows are quieter on mobile; elevation is communicated by surface tone (Android) and by blur/materials (iOS). Use the platform's elevation and shape scales.
- Rounded corners follow one scale; nested radii shrink toward the inside.

## Safe areas and spacing

- Content respects safe areas and system insets; backgrounds can extend behind them.
- Respect the keyboard: the focused field and the primary action stay visible.

## Data visualization on mobile

`data-visualization.md` still holds: honest axes, direct labels, colour with a job. Add: touch targets for interactive points (no hover tooltips; use tap-to-reveal and a visible selected state), horizontal scrolling only with an affordance, text sizes that respect font scaling, and a text alternative for screen readers (a summary label and a data table view).

## What not to carry over

`:hover`, `:focus-visible` rings designed for a mouse, tooltips as a primary explanation, `position: sticky` hacks, CSS shadows, `rem` breakpoints, and "hover reveals actions" patterns. Replace them with long-press menus (as a shortcut, never the only way), swipe actions with a visible alternative, and a visible overflow menu.
