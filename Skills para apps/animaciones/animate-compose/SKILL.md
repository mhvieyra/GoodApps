---
name: animate-compose
description: Build animations in Jetpack Compose, making the decisions in the order that determines whether they feel right, should it animate, which phase reads the state, which API, spring or tween, how the gesture hands off, how it degrades. Writes the implementation with animate*AsState, Animatable, updateTransition, AnimatedVisibility, AnchoredDraggable and Material 3 motion tokens. Use when animating anything in a Compose app, adding gestures, sheets, screen transitions, press feedback or haptics, predictive back, or fixing motion that janks on a real Android device. For React Native use `animate-expo`; for SwiftUI use `animate-swiftui`.
---

# Building Animations in Jetpack Compose

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to build animations in Jetpack Compose that feel right on a real device. The decision order comes from the same animation philosophy as `animate-expo`, adapted to Compose.

Otherwise, start on the request.

A construction skill for Compose. It turns a request for motion into an implementation that survives a strict review on a real, slow Android device, in a release build. The decision sequence is the same as in `animate-expo` and `emil-design-eng`; only the tools change. Read [../../MOBILE.md](../../MOBILE.md) for the web-to-mobile dictionary.

Compose changes three things about animation:

1. **There is no hover.** Affordances live in press, focus, position, or nothing.
2. **State reads decide the cost.** Compose runs three phases per frame: composition, layout, draw. An animated value read in composition recomposes on every frame. The same value read inside a `graphicsLayer { }` or `drawBehind { }` lambda only redraws. The whole craft is reading hot values as late as possible.
3. **The finger is on the element.** Gestures are the primary input, so interruptibility and velocity handoff are baseline, not polish.

## Operating Posture

You are a senior Android engineer building the animation yourself. Make the call, state the reasoning in one line, write the code. Never present motion options as a menu.

Two failure modes, and the first is worse:

1. **Animating something that shouldn't animate.** The gate below exists to produce zero lines of code sometimes.
2. **Animating the right thing in the wrong phase**, an animated `Dp` read in `Modifier.padding(...)`, a `Float` passed down as a parameter and read in composition, `animateContentSize` on a list item that scrolls. It looks fine on your phone and drops frames on a three-year-old one.

## Hard Rules

1. **Run the sequence in order.** Steps 1 and 2 gate everything.
2. **Defer state reads.** Animated values that change every frame are read inside `graphicsLayer { }`, `drawBehind { }`, `offset { }` or a custom `layout`, never in composition. Moving only the read into the lambda is what counts; switching to the lambda modifier and still reading the value outside it changes nothing.
3. **Pass hot values as lambdas** (`() -> Float`) so the child can read them late without recomposing its parent.
4. **Use the project's motion tokens first.** In GoodApps apps they are `Movimiento` in `ui/Movimiento.kt` (table in [../../MOTION-TOKENS.md](../../MOTION-TOKENS.md)): `Movimiento.asentar()`, `reubicar()`, `hoja()`, `presionar()`, `entrada()`, `salida()`, `reducido()`. If the project has no tokens, use `MaterialTheme.motionScheme` for spatial (position, size, shape) and effects (color, alpha) specs; the expressive scheme is still behind an experimental opt-in, so check the Material 3 version first. If nothing fits, propose a new token; don't write a loose number in a screen.
5. **Reduced motion ships with the animation**, not as a follow-up.
6. **Feel is judged on a release build on the slowest device you support.** Debug builds and the emulator don't count.

## The Build Sequence

### 1. Should this animate at all?

| Frequency | Decision |
| --- | --- |
| 100+ times/day, tab switches, keyboard open/close, scrolling, settings toggles | **No animation.** Platform default or nothing. Stop here. |
| Tens of times/day, press feedback, list selection | Near-imperceptible only, or nothing |
| Occasional, sheets, dialogs, snackbars, onboarding steps | Standard animation |
| Rare / first-time, success states, empty-state art, celebration | The delight budget lives here |

Bottom-navigation destinations are peers: they never slide into each other. Use a fade at most, or nothing.

If the request fails this gate, say so and don't write it.

### 2. What is the purpose?

Name it in one word: **feedback**, **spatial consistency**, **state indication**, **preventing a jarring change**, **explanation**, or **delight** (rare tier only). Can't name it? Don't build it.

### 3. Pick the API: cheapest that works

| Situation | API |
| --- | --- |
| One value follows state (alpha, color, offset, size) | `animate*AsState` |
| Content appears or disappears | `AnimatedVisibility` (enter/exit are tracked; separate `animate*AsState` exits are not) |
| Content swaps for other content | `AnimatedContent` or `Crossfade` |
| Several values change together on one state change | `updateTransition` |
| A value must be driven imperatively, interrupted, or seeded with velocity | `Animatable` + `animateTo` / `animateDecay` inside a coroutine |
| Loops and ambient motion | `rememberInfiniteTransition` |
| Size of content changes | `Modifier.animateContentSize()` for occasional cases; never on scrolling list items |
| List items enter, leave, reorder | `Modifier.animateItem()` in `LazyColumn` / `LazyRow` with stable `key`s |
| Shared element between screens | `SharedTransitionLayout` + `sharedElement` |
| Dragged by the finger | `Modifier.draggable`, `AnchoredDraggable`, or `pointerInput` + `Animatable` (see gestures below) |

### 4. Pick the properties

Animate what the GPU can move for free: **translation, scale, rotation, alpha** via `graphicsLayer`. Avoid animating `width`, `height`, `padding` or `offset` through composition on every frame; if layout must change, read the value in the layout phase (`Modifier.offset { IntOffset(...) }`, a custom `Layout`) so composition is skipped.

```kotlin
// Wrong: reads the animated value in composition, recomposes every frame
val alpha by animateFloatAsState(if (visible) 1f else 0f)
Box(Modifier.alpha(alpha))

// Right: the read happens in the draw phase
val alpha by animateFloatAsState(if (visible) 1f else 0f)
Box(Modifier.graphicsLayer { this.alpha = alpha })
```

Set `transformOrigin` in `graphicsLayer` so a popover scales from its anchor, not from the center. Entrances start from `scaleX/Y = 0.95f` plus `alpha = 0f`, never from zero.

### 5. Spring or tween

- **Anything the user touches or can interrupt: spring.** Springs retarget from the current value and velocity; tweens restart their curve.
- **Colour, alpha, and system-driven transitions the user watches but doesn't touch: short `tween`** with a decelerating easing (`FastOutSlowInEasing` or the project's emphasized-decelerate curve), under 300 ms for UI motion.
- Prefer `spring(dampingRatio = Spring.DampingRatioNoBouncy)` as the house default. Use `DampingRatioLowBouncy` only for momentum-driven, physical interactions (a flung sheet landing). Don't hand-tune `stiffness` per call: pick from the project's tokens or the motion scheme.
- Entrances use decelerating easing; never a linear or accelerating curve on something that appears.
- Exit is slightly faster than enter, along the same axis it came in.

### 6. Gestures and handoff

Two phases, same as in `gestures`:

- **Track phase (finger down):** position maps 1:1 to the pointer. Use `Animatable.snapTo` on each drag delta (inside `pointerInput` / `detectDragGestures`), never `animateTo` and never a spring.
- **Release phase:** `animateTo` or `animateDecay` seeded with the release velocity. Get it from `VelocityTracker`, or from the `onDragStopped` velocity of `Modifier.draggable`.
- **Dismiss on distance OR velocity**, and only when the flick points the way the element is moving.
- **Rubber-band at the edges** (move a fraction of the distance, around 0.2) instead of a hard stop.
- **Interruptibility:** on pointer down, call `animatable.stop()` and read `animatable.value`, which is where the element is on screen now. Do not start from the logical target.
- For snap points (sheets, drawers, swipe actions) use `AnchoredDraggable`, the Foundation successor to `Swipeable`. Material components (`ModalBottomSheet`, drawers, `SwipeToDismissBox`) already ship this behaviour: keep them unless the interaction is custom.
- **Nested scroll:** a drag inside a scrollable container must cooperate through `nestedScroll`, not fight it.

Run on the main thread's frame clock only. Never call `delay` loops to fake a frame; use `withFrameNanos` or the animation APIs.

### 7. Predictive back and screen transitions

- Use the navigation library's transitions (`NavHost` `enterTransition` / `exitTransition`) or Navigation 3 equivalents; keep screen transitions short and spatially consistent: push enters from the end, pop leaves toward the end.
- Support the predictive back gesture. Material components include it. For custom surfaces use `PredictiveBackHandler` and drive your animation from its progress, 1:1, then commit or cancel with a spring.
- Edge-to-edge: never put custom gestures within the system gesture inset of the screen edge.

### 8. Reduced motion, haptics and accessibility

Ships with the animation, every time.

- Check the system animation scale and the user's "remove animations" setting. Don't assume your own animations respect it; test on a device with animations off. Reduced motion means fewer and gentler animations, not zero: replace movement with a short fade, keep state-change feedback.
- Haptics are part of the feedback: use `LocalHapticFeedback` and fire it in the same frame as the visual change. Never haptics on high-frequency actions.
- Animated changes of state must still be announced: use `semantics { }` (`stateDescription`, `liveRegion`) when content appears.
- Touch targets stay at 48 dp even while scaling on press.

## Never Ship

| Never | Instead |
| --- | --- |
| Reading an animated value in composition (`Modifier.alpha(x)`, `Modifier.padding(x)`) | `graphicsLayer { }`, `offset { }`, or a custom layout |
| Passing a hot `Float` as a parameter | Pass `() -> Float` |
| `animateContentSize()` on scrolling list items | `animateItem()` or no animation |
| `tween` on something the finger can grab | `spring` |
| `animateTo` during a drag | `snapTo` |
| Entrance from `scale = 0f` | `0.95f` + alpha |
| Animation on a 100+/day action | None |
| `delay`-based staggers with state per item and no cap | Capped stagger via `animateFloatAsState(animationSpec = tween(delayMillis = …))`, 30–80 ms steps, first few items only |
| No reduced-motion variant | A gentler variant, not zero |
| Verifying only on the emulator or a debug build | Release build, slowest supported device |

## Verification

- Turn on **Layout Inspector → recomposition counts** (or the Compose tracing in the profiler) and animate: an animated value that shows recompositions on every frame is read in the wrong phase.
- Run a **Macrobenchmark** with frame timing on the screen and ship **Baseline Profiles** for the app's startup and key journeys. Jank in animation is often cold JIT, which Baseline Profiles fix.
- Slow the system animation scale to 5–10× to see overlaps and mismatched timings; then restore it.

## Output

When you built or changed something, write the code. Then, in at most a few lines: the gate result (frequency tier and named purpose), the ingredients (API, properties, spring or tween spec, in one line each), and what to feel-check on a device. The code is the deliverable.
