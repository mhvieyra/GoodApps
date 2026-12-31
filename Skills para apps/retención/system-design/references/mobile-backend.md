# System design for mobile apps: what changes when the client is a phone

The skill's four-step process, estimation and building blocks still apply to whatever backend an app needs. A mobile client changes the constraints: the network is slow, intermittent and metered; the client can't be updated instantly; the battery and the OS limit background work; and you can't trust the client. Read [../../../MOBILE.md](../../../MOBILE.md).

**First question for GoodApps-style apps: do you need a server at all?** Personal apps that keep data on the phone and need no accounts have no backend to scale. Don't design one. Add a server only for something the device can't do: sync across devices, sharing between people, payments validation, push notifications, remote config, or heavy compute. Each one is a separate, small decision.

## Design for the network you actually get

- **Offline first.** The local database is the source of truth, reads never wait for the network, writes are applied locally then synced. Show cached data immediately and refresh in the background.
- **Every request can fail, repeat or arrive late.** Make writes **idempotent** (client-generated ids / idempotency keys), retry with exponential backoff and jitter, and handle duplicates server-side.
- **Small payloads, few round trips.** Batch, paginate with cursors, request only the fields needed, compress, and cache with ETags. A screen should need one or two calls, not ten.
- **Resumable uploads** for photos and files; show progress; survive backgrounding.
- **Timeouts and cancellation:** short timeouts; cancel requests when the user leaves the screen.
- **Conflict handling** if the same data can change on two devices: decide the rule (last-write-wins by field, merge, or a CRDT for collaborative data) before writing code. Per-field timestamps are usually enough for personal data.

## Sync

| Approach | When | Cost |
| --- | --- | --- |
| No sync (local only) | Personal apps with no account | None; add export/import and device backup |
| Platform backup (iCloud, Auto Backup / Backup & Restore) | Restore after a new phone | Cheap; not real-time sync |
| CloudKit / Firebase / Supabase / a managed backend | Multi-device sync with accounts | Vendor dependency; check lock-in (see `pragmatic-programmer`) |
| Custom sync service | Special conflict rules, scale | The most work; last resort |

Whatever you choose: a change log or version per record, tombstones for deletes, and a migration path for the local schema.

## API design for clients you can't update

- **Version the API** and keep old versions alive: users run old app versions for months. Add fields; don't change meaning. Have a **minimum supported version** and a graceful "please update" path.
- **Feature flags and remote config** let you turn things off without a release. The server decides; the client degrades safely.
- **Tolerant readers:** ignore unknown fields, handle missing ones, and don't crash on a new enum value.
- **Push, not poll.** Use push notifications (FCM on Android, APNs on iOS; Expo's push service wraps both) to tell the app that something changed; fetch data when the app opens. Polling drains battery and is throttled by the OS anyway.
- **Background work is a request, not a promise.** Android WorkManager and iOS background tasks run when the OS decides. Never rely on exact timing.

## Auth and security

- **Never trust the client.** Validate everything server-side, including purchases (verify receipts or server notifications on the server) and entitlements.
- Tokens in secure storage (Android Keystore / EncryptedSharedPreferences, iOS Keychain); short-lived access tokens with refresh; log out clears them.
- No API keys that matter in the app bundle: anything shipped can be extracted. Proxy third-party calls that carry secrets through your server.
- Certificate pinning is a trade-off; use it only with a rotation plan.
- Privacy: collect the minimum; declare it accurately (App Store privacy labels, Play Data safety); honour deletion requests.

## Observability

- **Crash and ANR reporting** (Crashlytics, Sentry, or the platform's own: Play Console vitals, Xcode Organizer / MetricKit).
- **Product analytics** with a small, named event set tied to the questions in `lean-analytics`; privacy-aware and consented.
- Log client versions on every request so you can see who's still on an old build.

## Estimating for mobile

When you do need numbers: daily active users × sessions per day × requests per session gives the request rate; multiply by payload size for bandwidth; account for **thundering herds** (a push or a scheduled sync at the same minute wakes every phone at once, so add jitter), and for **cold-start spikes** after a release or an outage.

## Common mobile mistakes

| Mistake | Fix |
| --- | --- |
| Building a backend for an app that needs none | Local-first; add services one at a time |
| Blocking the UI on the network | Show local data, refresh in the background |
| Non-idempotent writes with retries | Idempotency keys |
| Breaking an API change | Versioning and a minimum supported version |
| Polling | Push + fetch on open |
| Secrets in the app | Server-side proxy |
| Trusting a client-side "isPremium" flag | Verify entitlements on the server |
