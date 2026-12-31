---
name: mobile-performance
description: 'Load before you find out why a native or React Native/Expo app feels slow, measure startup, frame time, hangs, crashes, memory, battery or app size, set performance targets, or review a performance plan, even with all the numbers given. Use for "the app is slow to open", "scrolling janks", "it drains battery", "the app is too big". Animation jank specifically: improve-animations performance. Web speed: high-perf-browser.'
license: MIT
---

# Mobile Performance

The native-app counterpart of a browser-speed skill: instead of INP, LCP and CLS, you measure what users feel on a phone. It covers Jetpack Compose, SwiftUI and React Native/Expo. Read [../../MOBILE.md](../../MOBILE.md) for the dictionary and [../../animaciones/improve-animations/PERFORMANCE-MOBILE.md](../../animaciones/improve-animations/PERFORMANCE-MOBILE.md) for frame drops in animations.

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to find out why your app feels slow and fix it in order of impact. Tell me what feels slow, on which device, and which stack (Compose, SwiftUI or React Native/Expo).

Otherwise, start on the request.

## Operating Posture

Measure first, then change one thing, then measure again. The developer's phone is the least representative device the app will ever run on. Say what you verified from code and what needs a trace on a real device.

## Hard Rules

1. **Real device, release build, slowest supported device.** Debug builds, the emulator, the simulator and Previews are not evidence. React Native dev mode is far slower than release.
2. **Name the metric and the interaction** before changing code. "It feels slow" becomes "cold start to first usable screen takes N seconds on device X".
3. **Fix the biggest cost first.** Take a trace; the top item usually accounts for most of the time.
4. **One change, one measurement.** Report before and after.
5. **Performance is a budget,** set per metric, checked in CI or in a periodic benchmark, not a one-off cleanup.
6. **Don't trade correctness for speed.** Caching with no invalidation, optimistic updates with no rollback and dropped error handling are bugs.

## The metrics that matter

| What users feel | Metric | Where to read it |
| --- | --- | --- |
| "It takes forever to open" | **Cold start** time to the first usable screen (not just the first frame); warm and hot start | Android: Macrobenchmark `StartupTimingMetric`, Android vitals. iOS: Xcode Organizer launch metrics, Instruments App Launch, MetricKit. RN: time from process start to first interactive screen, release build |
| "Scrolling and animations stutter" | **Frame time and dropped frames** (16.6 ms budget at 60 Hz, 8.3 ms at 120 Hz) | Android: `FrameTimingMetric`, Compose tracing, the system trace. iOS: Instruments Animation Hitches, Xcode Organizer scrolling metrics. RN: Perf Monitor, Android/iOS traces |
| "It freezes" | **Hangs / ANR** (main thread blocked) | Play Console vitals (ANR rate), Xcode Organizer hangs, MetricKit hang diagnostics |
| "It crashes" | **Crash-free sessions** | Play Console vitals, Xcode Organizer crashes, a crash reporter |
| "It heats the phone and drains the battery" | **Wakeups, CPU, location and network use, background work** | Android Studio Energy profiler and battery stats, Xcode Energy gauge and Organizer, MetricKit |
| "The app is huge" | **Install and download size**, resources, native libraries | Play Console size analysis, App Store Connect size report, bundle analyzers |
| "It runs out of memory" | **Memory footprint, leaks, image sizes** | Android Studio Memory profiler and LeakCanary, Instruments Allocations and Leaks, Xcode memory graph |
| "It's slow without signal" | **Time to usable data over a slow network and offline** | Network link conditioner, airplane mode, a throttled proxy |

Use each store console's field data (Play Console vitals, Xcode Organizer, MetricKit) as the real picture and its published bad-behaviour thresholds as the lines in the sand; those thresholds change, so read the current ones. Lab traces explain why; field data says whether it matters.

## Working order

1. **Reproduce and baseline** on the slowest supported device. Record the metric three times; use the median.
2. **Trace.** Take the system trace or profiler capture of the exact interaction.
3. **Classify** the top cost:
   - **Main/UI thread blocked** → move work off it.
   - **Too much work per frame** → do less per frame, defer, or cache.
   - **Too many renders or recompositions** → narrow state, stabilise inputs.
   - **Waiting on I/O** → local-first reads, prefetch, parallelise, cache.
   - **Too much at startup** → defer everything not needed for the first screen.
   - **Too much memory or too many bytes** → resize, stream, evict.
4. **Fix the biggest one,** re-measure, repeat until the budget is met or the returns are small.
5. **Add a guard:** a benchmark or a CI check on the metric, so it doesn't regress.

## Startup

- Do the minimum before the first screen: defer SDK initialisation, analytics, remote config and database migrations that the first screen doesn't need; show a real first screen from local data.
- **Android:** ship **Baseline Profiles** (they compile the startup and key-journey code ahead of time) and measure with Macrobenchmark; use the splash screen API; avoid heavy work in `Application.onCreate` and content providers; lazy-initialise with an app startup mechanism.
- **iOS:** keep `application(_:didFinishLaunching…)`/the `App` initialiser light; avoid synchronous disk and network on the main thread at launch; reduce dynamic libraries and large static initialisers; measure with the App Launch instrument.
- **React Native/Expo:** use Hermes (default), keep the JS bundle small, use inline requires/lazy loading for heavy screens where supported, avoid large synchronous work in the root component, and minimise what loads before the first route. Judge only in release.

## Rendering and scrolling

- Virtualised lists with stable keys and cheap rows (`LazyColumn` with `key`/`contentType`; SwiftUI `List`/`LazyVStack` with stable ids; `FlatList`/`FlashList` with `keyExtractor` and sized items).
- Images: decode at the displayed size, cache, load off the main thread, avoid full-resolution bitmaps in lists, use a modern format.
- Avoid layout thrash and deep nesting; avoid heavy blur, large shadows and many translucent layers on low-end devices.
- For animation-specific causes (reading state in the wrong phase, JS-thread animation), go to `improve-animations performance` and `animate-compose` / `animate-swiftui` / `animate-expo`.

## Threads and work

- Never block the main/UI thread: database, file, network and parsing run off it (Kotlin coroutines on an injected dispatcher; Swift concurrency with actors/`@concurrent`; React Native: keep the JS thread free, move heavy work to native modules or workers).
- Batch and debounce: coalesce writes and network calls; debounce search input.
- Background work is deferrable (WorkManager, background tasks); never assume exact timing.

## Data, network and battery

- **Local-first:** read from the local database, refresh in the background, and show cached content immediately.
- Fewer, smaller requests: batch, paginate, compress, cache with validators; push instead of poll (see `system-design` → `references/mobile-backend.md`).
- Respect battery: no wakeup loops, no continuous location unless required, stop work when the app is backgrounded, and use platform-provided scheduling.

## App size

- Strip unused resources and architectures; use app bundles (Android) and app thinning/on-demand resources (iOS); compress images and audio; remove unused dependencies; for React Native, analyse the JS bundle and native libraries.
- Size affects installs and updates, especially on slow networks and low-end devices.

## Report

For each issue: the metric and interaction, device and build, baseline, the cause (with `file:line` if known), the fix, the measurement after, and what remains unverified. "It's already fast enough" is a valid result when the budget is met.

## Common mistakes

| Mistake | Fix |
| --- | --- |
| Measuring on the emulator, in a debug build, or on a flagship | Release build on the slowest supported device |
| Optimising by hunch | Trace first |
| Starting everything at launch | Defer what the first screen doesn't need |
| Blocking the main thread with I/O or parsing | Move it off |
| Full-size images in lists | Decode at display size |
| Fixing once, never guarding | A benchmark or CI check |
| Ignoring the field data | Check the store consoles |
