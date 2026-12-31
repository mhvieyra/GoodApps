# Mobile accessibility checklist (Android · iOS · React Native)

[wcag-checklist.md](wcag-checklist.md) is organised around WCAG for the web. WCAG's success criteria still define the standard (contrast, non-text content, name/role/value, target size, motion), but a native app is tested with different tools and has platform guidance. Use this checklist for Compose, SwiftUI and React Native screens, and the web one for web. Read [../../../MOBILE.md](../../../MOBILE.md).

## Perceivable

- [ ] **Text contrast** 4.5:1 for body, 3:1 for large text (about 18 sp bold or 24 sp) and for meaningful icons and control boundaries. Check in both light and dark themes and over images.
- [ ] **Non-text content** has a label: Compose `contentDescription` (use `null` for decorative); SwiftUI `.accessibilityLabel` (`.accessibilityHidden(true)` for decorative); RN `accessibilityLabel`. Labels say what it is or does, not "button" or "image".
- [ ] **Colour is never the only signal.** State has an icon, text or shape too (error, selected, connected).
- [ ] **Text scales**: Android font scale up to 200 %, iOS Dynamic Type through the accessibility sizes. No clipped text, no fixed-height containers, and the layout reflows (see `break-ui` → `CATALOG-MOBILE.md`).
- [ ] **Orientation**: both orientations work unless a fixed orientation is essential.
- [ ] **Bold text, increased contrast, reduced transparency, grayscale** don't break the UI.
- [ ] **Media**: captions for video, transcripts for audio, and nothing autoplays with sound.

## Operable

- [ ] **Touch targets** at least 48×48 dp on Android and 44×44 pt on iOS, with about 8 dp between adjacent targets. Compose: `minimumInteractiveComponentSize`, `IconButton`; SwiftUI: `.frame(minWidth: 44, minHeight: 44)` and `.contentShape`; RN: `hitSlop` or padding.
- [ ] **Every gesture has a simple alternative**: swipe-to-delete also has a visible button or accessibility action; drag-to-reorder has move up/down; pinch has buttons; long-press is never the only path. Compose `customActions` in semantics; SwiftUI `.accessibilityAction`; RN `accessibilityActions`.
- [ ] **Focus order** follows the visual and logical order. Group related content into one focus stop (Compose `mergeDescendants = true`; SwiftUI `.accessibilityElement(children: .combine)`; RN `accessible` on the container).
- [ ] **Keyboard and switch access**: external keyboards, D-pad, Switch Access and Switch Control reach every control, and focus is visible.
- [ ] **Time limits** can be extended or turned off; auto-dismissing messages stay long enough to read and have a way back.
- [ ] **Motion**: honours Reduce Motion / remove animations; no flashing more than three times per second; parallax and large movement have a reduced variant.
- [ ] **System gestures** are not blocked; back works.
- [ ] **Pointer or motion-only input** (shake, tilt) has an alternative.

## Understandable

- [ ] **Language** is set (the app's locale) so screen readers pronounce text correctly; mixed-language content is marked.
- [ ] **Errors** are identified in text, next to the field, with how to fix them; focus moves to the first error; the error is announced.
- [ ] **Labels and instructions** are visible and don't disappear when typing (no placeholder-only labels).
- [ ] **Consistent** navigation, controls and wording across screens.
- [ ] **Destructive or financial actions** can be undone or confirmed.
- [ ] **Input types** are right: keyboard type, autofill hints, ImeAction, secure entry for passwords.

## Robust

- [ ] **Name, role, value, state** are exposed for custom controls: Compose `Modifier.semantics { role = …; stateDescription = … }` or `toggleable`/`selectable`; SwiftUI `.accessibilityAddTraits`, `.accessibilityValue`; RN `accessibilityRole`, `accessibilityState`, `accessibilityValue`.
- [ ] **Headings** are marked so users can jump (Compose `heading()`; SwiftUI `.accessibilityAddTraits(.isHeader)`; RN `accessibilityRole="header"`).
- [ ] **Dynamic content** is announced: live regions (Compose `liveRegion`; SwiftUI `AccessibilityNotification.Announcement`; RN `AccessibilityInfo.announceForAccessibility`).
- [ ] **Modals and sheets** trap focus appropriately and return it when dismissed.
- [ ] **Custom drawing and canvas content** (charts, maps) has a text equivalent.

## How to test

| Check | Android | iOS | React Native |
| --- | --- | --- | --- |
| Screen reader | TalkBack | VoiceOver | Both, on a device |
| Automatic scan | Accessibility Scanner; Compose accessibility checks in tests; Android Studio and lint | Xcode Accessibility Inspector; audit in UI tests | `eslint-plugin-react-native-a11y`; platform tools |
| Text size | Font size and Display size at maximum | Dynamic Type at the largest accessibility size | Both |
| Reduced motion | Remove animations / animation scale off | Reduce Motion | Both |
| Contrast | Colour correction, high contrast text, a contrast tool | Increase Contrast, Differentiate Without Color | Both |
| Switch / keyboard | Switch Access, D-pad, Bluetooth keyboard | Switch Control, Full Keyboard Access | Both |

Manual testing with the screen reader on, eyes closed, for the app's main journey is part of the check. An automated scan finds some problems and never all of them; say which were checked by hand.
