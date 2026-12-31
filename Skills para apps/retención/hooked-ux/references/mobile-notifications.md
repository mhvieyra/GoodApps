# Notifications and re-engagement on mobile

`triggers.md` covers external and internal triggers in general. On a phone the external trigger is mostly a **push notification, a badge, a widget, or a home-screen presence**, and the platforms control how those work. Read [../../../MOBILE.md](../../../MOBILE.md). Platform rules change; verify against the current iOS and Android documentation.

## What the platform decides

| | iOS | Android |
| --- | --- | --- |
| Permission | A one-time prompt (system dialog); if denied, only Settings can change it. Provisional authorisation delivers quietly without a prompt | Runtime permission since Android 13 (`POST_NOTIFICATIONS`); denying twice stops the dialog; older versions grant by default |
| Organisation | Notification categories, interruption levels, Focus modes, summaries | **Notification channels** (required) per type; users mute channels separately |
| Delivery | APNs | FCM; delivery priority and battery optimisations affect timing |
| Background | Throttled; silent pushes aren't guaranteed | Doze and app standby; WorkManager for deferrable work |
| Local notifications | Yes (scheduled on device) | Yes (alarms/WorkManager; exact alarms are restricted) |

Expo wraps both with `expo-notifications` and a push service; you still handle permissions and channels per platform.

## The permission is the asset: earn it

- **Never ask on first launch.** Ask after the user has felt value and at the moment the notification solves a problem the user cares about ("Remind me before this trip").
- **Pre-prompt in your own UI first** that explains the value in one sentence, with "Allow" and "Not now". Only "Allow" triggers the system dialog; "Not now" leaves the system prompt available for later. (See `onboarding` for where this fits in the flow.)
- If the system prompt was denied, don't re-ask in a loop. Offer a clear link to system settings when the user tries a feature that needs it.
- Keep per-type controls in the app (and channels on Android): trip reminders, tips, social. One toggle that kills everything pushes people to disable all of it from the system.

## Designing the notification

- **Trigger from the user's own intent**, not your engagement target. The best ones are time-based reminders the user set, or an event that matters to them (a friend's reply, an arrival, a deadline).
- **Value in the text**, not "Come back!". One thing, one action, deep link to the exact screen with a sensible back stack.
- **Frequency and timing:** respect time zones, quiet hours and the platform's summaries. Start low; watch opt-out and uninstall, not just open rate.
- **Cap and coalesce:** group similar notifications; don't send five in a row; collapse stale ones.
- **Make the content right at tap time:** if the notification is stale when tapped, the app says so and shows what's current.

## Beyond push

- **Badges** show a real, resolvable count. Clear them when the thing is handled.
- **Widgets and Live Activities / ongoing notifications** (home-screen widgets on both platforms; Live Activities and Dynamic Island on iOS; Glance on Android) keep the habit visible without interrupting. Prefer these for glanceable state: a countdown to a trip, today's streak.
- **Shortcuts, share targets, app clips / instant apps** shorten the path to the internal trigger.
- **Email or in-app messages** for non-urgent content; don't spend the push channel on them.

## Measure honestly

Track: permission opt-in rate (prompt shown → allowed), notification delivery and open rate by type, **opt-out and uninstall after sends**, and whether notified users retain better *and* are happier (see `lean-analytics`, `ethical-boundaries.md`). A rising open rate with a falling opt-in is a warning, not a win.

## Ethics

The same line as in `ethical-boundaries.md` holds, and mobile makes it sharper: a phone is in someone's pocket all day. Notifications that exploit loss aversion, fake urgency, or guilt ("your streak is about to die!") may lift metrics and cost trust. Use streaks to help users do what they said they want, make them forgivable (freeze, repair), and make leaving the app feel fine.
