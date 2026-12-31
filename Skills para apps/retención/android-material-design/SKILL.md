---
name: android-material-design
description: 'Load before you design or review a native Android screen in Jetpack Compose, choose navigation (bottom bar, rail, drawer), sheets, dialogs or snackbars, plan theming with dynamic color, adaptive layouts for phones, foldables and tablets, edge-to-edge, predictive back, notifications, widgets, icons, permission prompts or accessibility, even with all the facts given. Use for "make my app feel native on Android" or "review my Compose screen". iPhone and iPad: ios-hig-design. Web: refactoring-ui.'
license: MIT
---

# Android Material Design (Compose)

The Android counterpart of `ios-hig-design`: how to design and review native Android screens so they feel like they belong on the platform. It targets Jetpack Compose and Material 3. For cross-platform apps (React Native / Expo), use it to decide what Android should do differently from iOS instead of copying iOS patterns. Read [../../MOBILE.md](../../MOBILE.md) for the web-to-mobile dictionary.

> Verify against the official Material 3 and Android docs for the project's library version before fixing exact values. Material 3 Expressive APIs are partly experimental and need an explicit opt-in.

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to design or review native Android screens in Jetpack Compose with Material 3. Tell me the screen or paste the composable, and what you want to decide.

Otherwise, start on the request.

## Operating Posture

Opinionated and concrete. Use the platform's components and tokens before inventing anything. Name the exact component or API. If the app is a custom brand design system (as in GoodApps), keep the brand's identity for colour, type and shape, and keep the platform's behaviour for navigation, back, insets, sheets, gestures, accessibility and system integration.

## Hard Rules

1. **Components first.** Reach for `Scaffold`, `TopAppBar`, `NavigationBar`, `NavigationRail`, `ModalBottomSheet`, `AlertDialog`, `SnackbarHost`, `FloatingActionButton`, `ListItem`, `SearchBar` before building custom ones.
2. **Theme through tokens**: `MaterialTheme.colorScheme`, `typography`, `shapes`, `motionScheme`. No hard-coded colours or text sizes in screens.
3. **Edge-to-edge always.** Draw behind the system bars, and apply `WindowInsets` where content or controls must stay clear of them.
4. **Back works everywhere.** System back (and the predictive back gesture) must do the obvious thing on every screen.
5. **Touch targets ≥ 48 dp**, with about 8 dp between targets.
6. **Text in `sp`, layout in `dp`**, nothing that breaks at 200 % font scale.
7. **Dark theme and dynamic color are not optional.**
8. **Adapt to window size**, not to device type.

## 1. Navigation

| Situation | Pattern |
| --- | --- |
| 3–5 top-level destinations on a phone | `NavigationBar` at the bottom |
| Same destinations, medium or expanded width (tablet, foldable, landscape) | `NavigationRail`; use the adaptive navigation suite to switch by window size class |
| Many destinations, or a large app on a wide screen | `ModalNavigationDrawer` or permanent drawer |
| Drill-down | Push on a back stack; the top app bar shows an up/back icon only on non-root screens |
| A single frequent primary action | `FloatingActionButton` (or the extended one); one per screen |
| Secondary, temporary content | `ModalBottomSheet` for a task that can be dismissed; a full screen for a long task |

- Destinations in the bottom bar are peers: switching preserves each destination's own back stack and scroll position, and doesn't animate sideways.
- Don't use a hamburger menu for primary navigation on phones when the destinations fit in a bar.
- Never put a back arrow on a root destination.

## 2. Layout and adaptivity

- Use **window size classes** (compact, medium, expanded) to choose layouts. Use the canonical layouts (list-detail, supporting pane, feed) through the adaptive libraries when the content fits them.
- Content max width: do not stretch a text column across a tablet. Cap line length and centre or use two panes.
- Handle **foldable posture** and **multi-window**: the app can be resized at any moment; never assume a fixed size or orientation, and never lock orientation without a reason.
- Spacing on a 4/8 dp rhythm; keep one consistent spacing scale (see `refactoring-ui`, mapped to dp).

## 3. System bars, insets and gestures

- **Edge-to-edge** (default since Android 15 for apps targeting it): use `enableEdgeToEdge()`, `Scaffold` with its `innerPadding`, `Modifier.safeDrawingPadding()` or specific `WindowInsets`. Keep the status and navigation bars legible with scrims or by setting icon appearance.
- Keep tappable content out of the **system gesture insets**. A custom horizontal swipe within the edge zone fights back navigation.
- Handle the **IME**: `Modifier.imePadding()` so the focused field stays visible; test with the keyboard open on a small screen.

## 4. Back and predictive back

- Back dismisses overlays first (sheet, dialog, search), then pops the stack, then leaves the app.
- Use `BackHandler` for conditional back (unsaved changes) and `PredictiveBackHandler` for custom animated back. Material sheets, drawers and search bars already support predictive back: don't override them.
- The back gesture must never discard work silently: confirm, or save a draft.

## 5. Colour, type and shape

- **Colour roles**, not hex values: `primary`, `onPrimary`, `primaryContainer`, `secondary`, `tertiary`, `surface`, `surfaceContainer*`, `outline`, `error`. Pair each role with its `on*` colour and the contrast is handled.
- **Dynamic color** (Android 12+) lets the system's wallpaper-derived palette theme the app. Offer it as a default or as a setting, and keep a static brand scheme as the fallback and for brands that must stay recognisable.
- **Dark theme:** use the dark colour scheme, not inverted colours; surfaces get lighter with elevation through tonal roles, not shadows.
- **Typography:** Material's type scale roles (`displayLarge` … `labelSmall`). Custom brand fonts replace the font family, not the scale. All sizes in `sp`.
- **Shape:** the shape scale (extra small to extra large); use the same corner family everywhere.
- **Elevation** is tonal first, shadow second.

## 6. Components worth getting right

- **Buttons:** one `Button` (filled) per screen as the primary; `FilledTonalButton`, `OutlinedButton`, `TextButton` for lower emphasis. Destructive actions are never the filled default.
- **Dialogs** are for decisions that block (confirm, choose). Title is a question or a short statement; buttons name the action ("Delete trip"), not "OK". Don't use a dialog for information that could be a snackbar or inline text.
- **Snackbars** for brief feedback with at most one action (Undo). Prefer undo to a confirmation dialog.
- **Lists:** `ListItem` with leading, headline, supporting and trailing content; ≥ 56 dp for two-line rows; swipe actions via `SwipeToDismissBox` with an undo.
- **Text fields:** a visible label, supporting text for errors next to the field, the right `KeyboardOptions` (type, `ImeAction`), and error state shown after the user leaves the field, not on every keystroke.
- **Chips, switches, sliders:** use the Material ones; a switch applies immediately, never needs a Save button.
- **Empty, loading and error states** are designed screens: one clear sentence and one action.
- **Pull to refresh**: `PullToRefreshBox`, only where data is remote and refreshable.
- **Loading:** a skeleton or progress indicator in place, never a blocking spinner for something under about a second.

## 7. Motion

Use `animate-compose`. Material 3 provides spatial and effects motion specs through `MaterialTheme.motionScheme`; the expressive scheme is experimental, so opt in explicitly. Container transforms and shared-axis transitions are the platform's vocabulary for moving between screens.

## 8. Notifications and permissions

- Create **notification channels** (required since Android 8) with meaningful names; users can mute each one. One channel per kind of notification, not one per message.
- **Android 13+** requires a runtime permission (`POST_NOTIFICATIONS`). Ask in context, after the user has seen the value, with a short pre-prompt. If denied twice, the system stops showing the dialog; offer a link to settings instead of nagging.
- Ask for each permission when the feature needs it, with one sentence on why. Prefer the **photo picker**, the system file picker and approximate location over broad permissions.
- Tapping a notification deep-links to the exact screen with the back stack a user would expect.

## 9. Widgets, icons and system surfaces

- Widgets (with Jetpack Glance) are small, glanceable, and update sparingly; they must be useful with no interaction.
- **Adaptive icon** with a foreground and background layer, plus a **monochrome (themed) icon** layer so the icon follows the user's theme.
- Support the app shortcuts, share sheet and, where relevant, Quick Settings tiles.

## 10. Accessibility

- **TalkBack:** every control has a role and a label. `Modifier.semantics { }`, `contentDescription` (null for decorative), `clickable(onClickLabel = …)`, `stateDescription`, `heading()`, `mergeDescendants` to group a card into one focus stop.
- Contrast ratio: 4.5:1 for body text, 3:1 for large text and icons (see `ux-heuristics` → mobile accessibility checklist).
- Focus order follows the visual order; custom components work with a keyboard and D-pad.
- Never rely on colour alone; never convey state only through a gesture.
- Test with font scale at maximum, display size large, TalkBack on, and the system animation scale off.
- Use Compose's accessibility checks in tests and the Accessibility Scanner on a device.

## Review output

When reviewing a screen, give one table, one row per issue, ordered by severity:

| Issue | Where | Fix (component or API) | Why it matters on Android |
| --- | --- | --- | --- |

End with what you could not judge from code (real device, TalkBack, foldable, 200 % font scale).

## What to carry over from iOS, and what not

| Keep | Change |
| --- | --- |
| Clear hierarchy, restraint, one primary action | Navigation: bar plus rail, system back, no swipe-from-edge conventions of your own |
| Large touch targets, Dynamic Type thinking | Title and top bar behaviours differ; follow `TopAppBar` scroll behaviours |
| Spring-based fluid motion | Share sheet, permission flows and notification rules are Android's |
| Haptic as part of feedback | Dialog and sheet idioms differ; use Material's |
