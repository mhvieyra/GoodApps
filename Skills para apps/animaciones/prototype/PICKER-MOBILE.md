# The variant picker on mobile (Compose · SwiftUI · React Native/Expo)

[PICKER.md](PICKER.md) specifies a web picker (markup, CSS, keyboard). On a phone the picker is a debug-only screen or overlay that lets you flip between variants **on the device**, with real touch. Same rules: the picker is chrome, not a contestant, it never touches production code, and it is deleted when a winner is promoted. Read [../../MOBILE.md](../../MOBILE.md).

## Hard rules for the mobile picker

1. **Debug-only.** Excluded from release builds: `BuildConfig.DEBUG` / a `debug` source set (Compose), `#if DEBUG` (SwiftUI), `__DEV__` and a route group that isn't shipped (Expo).
2. **Isolated surface.** Variants live in their own files or source set. They import the product's tokens (colour, type, motion) so they look native to the app, but they don't import or modify production screens.
3. **Real data and real interaction.** Touch, gestures, haptics, safe areas and the keyboard all work in every variant. Test on a device, not a preview.
4. **Switching is a one-tap action that doesn't reset state** unless the variant itself says so. Provide a "reset" control.
5. **The picker's own look never adapts to the product.** A fixed, neutral, small control that doesn't overlap the variant's touch targets: a pill at the top or bottom, with the variant's name and previous/next.
6. **Name each variant by its axis** (layout, density, personality, motion, interaction), as in the main skill.

## Harness per stack

**Jetpack Compose.** A debug-only `PrototypeHost` composable with a `HorizontalPager` or a simple `when (index)`; a small `Row` overlay shows the name and arrows. Add `@Preview`s for each variant for quick checks, but judge feel on a device. Navigate to the host through a debug-only entry (an intent or a hidden menu).

**SwiftUI.** A `PrototypeHost` view with a `TabView` in page style, or a `switch` on an `@State` index, with an overlay control. Wire it to a `#Preview` for iteration and to a debug-only entry point for the device (`#if DEBUG`).

**Expo / React Native.** A dev-only route (e.g. `app/(dev)/prototype.tsx`) with a segmented control or swipeable pager; guard the route and its link with `__DEV__`. Variants are components in one dev folder.

## Promoting the winner

Move the winning variant's code into the real screen, adapt it to the project's architecture, tokens and strings, then delete the prototype surface and the picker (unless the user asks to keep it). Verify on a device with font scale at maximum, dark mode, and reduced motion on.
