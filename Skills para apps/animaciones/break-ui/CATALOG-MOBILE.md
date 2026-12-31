# Worst-case catalog for mobile (Compose · SwiftUI · React Native/Expo)

[CATALOG.md](CATALOG.md) lists worst-case data for any UI: long names, missing fields, huge counts. A phone adds a second axis, the device and the system settings. Run both: the data cases from `CATALOG.md` and the cases below. Read [../../MOBILE.md](../../MOBILE.md) for the dictionary.

## How to render the "Worst case" toggle on mobile

Put the demo data behind a debug-only switch, never in a release build.

- **Compose:** a `@PreviewParameter` provider with a `PreviewParameterProvider` of states (`Normal`, `Worst`), plus a debug-only screen or a toggle in a developer menu.
- **SwiftUI:** `#Preview("Worst case")` with the worst-case model, plus a debug-only toggle (`#if DEBUG`).
- **Expo / React Native:** a dev-only route (for example under `app/(dev)/`) excluded from production builds, or an `__DEV__`-gated toggle.

## Device and system cases

| Case | What it breaks | How to try it |
| --- | --- | --- |
| **Largest font scale** (Android up to 200 %, iOS accessibility sizes) | Clipped text, overlapping rows, buttons that push off screen | Set the system font to the maximum; in Compose use `@PreviewFontScale`; in SwiftUI `.dynamicTypeSize(.accessibility5)`; in RN `allowFontScaling` and the system setting |
| **Largest display size** | Layouts built for one density | Android "Display size" at maximum; iOS "Display Zoom" |
| **Small screen** (around 320 dp wide / iPhone SE) | Cut-off content, tiny hit targets | Preview on the smallest device you support |
| **Large screen, foldable, split-screen** | Stretched layouts, wrong nav pattern | Window size classes; resizable emulator |
| **Landscape** | Content hidden behind the keyboard or insets | Rotate with the keyboard open |
| **Notch, dynamic island, gesture bar, cutouts** | Content under the camera or the system gesture area | Check safe areas and insets on a device with a cutout |
| **Keyboard open** | Focused field hidden; bottom buttons covered | Open the IME on a small screen; test `imePadding` / keyboard avoiding |
| **Dark mode** and high contrast | Hard-coded colours, invisible borders, low contrast | Toggle the system theme |
| **Right-to-left language** | Mirrored layouts that aren't mirrored, arrows that point the wrong way | Force RTL; use `start`/`end`, not `left`/`right` |
| **Long translations** (German, Finnish) and **CJK / Arabic / Thai text** | Truncation, line height, baseline | Pseudo-locale or real strings |
| **Reduced motion on, animations off** | Animations that carry meaning vanish | Turn the system setting on |
| **Screen reader on** (TalkBack / VoiceOver) | Unlabelled controls, wrong focus order, gestures with no alternative | Navigate the screen without looking |
| **Bold text, button shapes, grayscale** | Layout shifts, state conveyed only by colour | iOS accessibility display settings; Android colour correction |
| **Low memory, process death and restore** | State lost on return; crashes on `null` | Android "Don't keep activities"; background the app and kill it |
| **No network, flaky network, airplane mode** | Spinners forever, silent failures, stale data | Airplane mode; network link conditioner |
| **Slow device, low battery mode** | Jank, timeouts | The slowest supported device, in release |
| **Interrupted flow** (incoming call, notification, backgrounding mid-gesture) | Gestures that never finish, timers that keep running | Background the app mid-gesture |
| **Permission denied or revoked** | Dead screens with no way out | Deny, then deny twice; revoke in settings |
| **Time and locale** (12/24 h, time zones, DST, different calendars, decimal comma) | Wrong dates and numbers | Change the device region and time zone |

## Data cases that matter more on a small screen

- Titles that must truncate: decide `maxLines` and the overflow (`TextOverflow.Ellipsis`, `lineLimit`, `numberOfLines`) deliberately, and make the full text reachable.
- Lists with 0, 1, 2, and 10 000 items; with a very tall single item.
- Images missing, huge, wrong aspect ratio, slow to load; avatars with no photo.
- Counts and prices that overflow a badge (`99+`), negative or zero amounts, very long currency strings.

## Report

Use the format in [SKILL.md](SKILL.md). For every break, name the case, the screen, a screenshot or recording if you can, the fix (the component or API), and what held up.
