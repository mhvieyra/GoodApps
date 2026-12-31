# Performance on mobile (Compose · SwiftUI · React Native/Expo)

[PERFORMANCE.md](PERFORMANCE.md) is written for the web (compositor, `will-change`, layout thrash, DevTools). On a native app the questions are the same, why does it drop frames, but the causes and the tools differ. Use this file when the codebase is Compose, SwiftUI or React Native. Read [../../MOBILE.md](../../MOBILE.md) for the dictionary.

## Method, on every platform

1. **Reproduce on a real device**, a release build, the slowest device you support. Emulators, simulators, debug builds and Previews lie.
2. **Name the dropped frames**: which interaction, which screen, 60 or 120 Hz. A frame budget is about 16.6 ms at 60 Hz and 8.3 ms at 120 Hz.
3. **Find which thread misses the budget**: the UI/main thread, the render thread, or (React Native) the JS thread.
4. **Fix the cause, not the symptom.** Moving work off the hot path beats adding a shader or a cache.
5. **Re-measure** the same interaction and say what changed.

## Jetpack Compose

Compose runs three phases per frame: composition, layout, draw. The cheapest animation skips composition and layout entirely.

| Symptom | Likely cause | Fix |
| --- | --- | --- |
| Animated value makes the whole screen recompose each frame | The value is read in composition (`Modifier.alpha(x)`, `Modifier.padding(x)`, a parameter read in the body) | Read it inside `graphicsLayer { }`, `drawBehind { }`, `offset { }` or a custom `Layout`; pass `() -> Float` to children |
| Scroll jank in a long list | Missing `key`, heavy item composables, work in composition, images decoded on the main thread | Stable `key`, `contentType`, lighter items, async image loading with correctly sized bitmaps, `remember` for derived values |
| First run is janky, second is smooth | Cold start / JIT, no Baseline Profile | Ship Baseline Profiles; measure with Macrobenchmark |
| `animateContentSize` stutters in a list | Layout change on every frame for many items | Remove it from scrolling items; use `animateItem()` |
| Unstable parameters cause recomposition even when nothing changed | Unstable types (`List`, classes from other modules) | Immutable data classes, immutable collections; read the Compose compiler reports. Strong skipping is the default since Kotlin 2.0.20, but equality for unstable types is by reference |
| Gesture trails the finger | `animateTo` used during tracking, state updated per move and read in composition | `Animatable.snapTo` per delta; read the offset in a lambda modifier |
| Overdraw, blur, large shadows | Stacked translucent layers, `Modifier.blur` on big areas, big `shadow` | Flatten layers, limit blur, test on a low-end GPU |

Tools: **Layout Inspector** (recomposition counts), **Compose tracing** in the system trace, **Macrobenchmark** with `FrameTimingMetric`, **Baseline Profiles**, and the **Profile GPU Rendering** developer option. Record a trace of the interaction before changing anything.

## SwiftUI

| Symptom | Likely cause | Fix |
| --- | --- | --- |
| Hitches during a transition | Heavy `body` runs while animating; large view trees invalidated by one state change | Split views so each depends on less state; move work out of `body`; use `@Observable` so only readers invalidate |
| Whole container animates unexpectedly | Implicit `.animation` with no `value`, attached high in the tree | Scope with `.animation(_:value:)` or `withAnimation` |
| Layout changes every frame | Animating `frame`, `GeometryReader` driving layout | Animate `offset` / `scaleEffect` / `opacity`; avoid `GeometryReader` on hot paths |
| Expensive rendering | Blur, shadow, masks on big areas; `drawingGroup` misapplied | Reduce them; use `drawingGroup` only after measuring |
| Scroll jank | Unstable `id`s in `ForEach`, work in cell bodies, images decoded on the main thread | Stable identity, lazy containers, downsampled images |

Tools: **Instruments** with the SwiftUI template (View Body, View Properties) and the **Animation Hitches** template; `Self._printChanges()` in `body`, temporarily; **MetricKit** for field data.

## React Native + Expo

Two runtimes: the JS (React) runtime and the UI runtime where Reanimated worklets run. An animation that touches the JS runtime per frame stutters the moment the app does anything else.

| Symptom | Likely cause | Fix |
| --- | --- | --- |
| Animation stutters when something else loads | Driven from JS: `setState` per frame, core `Animated` without native driver, `PanResponder` | Reanimated shared values and worklets; Gesture Handler `Gesture.Pan()` |
| Gesture feels laggy | Gesture callbacks run on the JS thread | Use worklet callbacks that write to shared values directly |
| Animated `height`/`width` is choppy | Layout recalculated every frame | Animate `transform` and `opacity`; if layout must change, keep the subtree tiny |
| Long list janks | Non-virtualized lists, heavy items, inline lambdas, large images | `FlatList`/`FlashList` with stable keys and sized items; memoize rows; resize images |
| Smooth in dev, slow in release (or the reverse) | Dev mode overhead, Hermes differences | Always judge in a release build on a device |
| Jank only on older Androids | Overdraw, many animated views, shadows | Reduce animated nodes; avoid large elevation and blur |

Reanimated 4 supports only the New Architecture and needs `react-native-worklets`. Tools: the **Perf Monitor** overlay, the React profiler, the Hermes profiler, and platform traces (Android system trace, Instruments).

## `will-change` has no equivalent

The question "should I add `will-change`?" has no mobile counterpart. The nearest ideas are `graphicsLayer` (Compose), `drawingGroup` (SwiftUI) and moving work to the UI runtime (React Native). Apply them only after a measurement shows a problem.

## Report format

For each issue: the interaction and device, the thread or phase that missed the budget, the cause with `file:line`, the fix, and the measurement that confirms it. State plainly what you couldn't measure from code.
