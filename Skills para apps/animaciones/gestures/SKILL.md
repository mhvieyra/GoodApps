---
name: gestures
description: Build drag, swipe, and sheet interactions that track the finger 1:1 and stay interruptible. Use when building or fixing anything the user drags, swipes, flings, holds, or dismisses with a gesture, drawers, sheets, swipe-to-dismiss toasts and cards, drag-to-reorder, pull-to-refresh, hold-to-confirm, or when a gesture feels laggy, disconnected from the finger, jumps on release, or can't be caught mid-animation. The rules apply to native apps (Compose, SwiftUI, React Native) as much as to the web; see the Native mobile section. Triggers on, gesture, drag, swipe, fling, sheet, snap points, rubber-band, pull to refresh, hold to delete, touch-action, "doesn't follow my finger", "jumps when I let go", "can't grab it mid-animation".
---

# Gesture-Driven UI

How to build gestures that feel physical. A gesture is direct manipulation: while the finger is down, the UI is the finger; the moment it lifts, physics takes over. Every rule below follows from that split.

> **Native apps.** The two-phase model, velocity handoff, distance-or-velocity dismissal, rubber-banding and interruptibility below apply unchanged. The web code and CSS (`touch-action`, `pointer*` events, `transform` writes) are the web mapping: on a native stack use the **Native mobile** section at the end and the build skills `animate-compose`, `animate-swiftui` and `animate-expo`.

## First decision: build it, or use a solution that exists?

Doing a drawer gesture *right* means momentum-based dragging, overlay opacity matched to drag progress, velocity-aware dismissal, focus trapping, and Escape-to-close. That is weeks of edge cases, not an afternoon. If the project already uses a drawer library, keep it. Build the gesture yourself only when no library covers the interaction (custom swipe cards, bespoke drag interactions).

## The two phases of every gesture

Walk this split for any gesture you build. Mixing the phases up is the #1 cause of gestures that feel wrong.

```
Is the pointer currently down?
├── Yes → TRACK phase: position maps 1:1 to the pointer.
│         No easing. No duration. No spring. The element IS the finger.
└── No  → RELEASE phase: physics finishes the motion.
          A spring seeded with the release velocity, or a CSS transition
          when the component is CSS-only (hold-to-confirm). Never a keyframe.
```

### Track phase rules

- **1:1 means 1:1.** Drive position with direct `transform` writes, never a spring or a transition — a spring during tracking makes the element trail the finger and feel disconnected, like dragging something through syrup.
- **Write `transform` directly on the dragged element.** Never update a CSS variable on a parent to move children: CSS variables are inheritable, so every change recalculates styles for all descendants. This exact bug makes a drag laggy past ~20 list items; setting `transform` on the element fixes it.
- **No React state per move event.** A re-render every pointermove drops frames. Direct style writes bypass the render cycle.
- **Rubber-band at the edges.** Dragging past a boundary should move the element a fraction of the distance (≈ 0.2), not stop dead — hard stops feel like hitting a wall; resistance communicates "there's nothing further" physically.

### Release phase rules

- **Custom drags finish with a spring, seeded with the gesture's velocity.** The element should leave the finger at the speed it was moving. A fixed-duration ease here makes every fling land identically, which reads as fake.
- **Dismiss on distance OR velocity.** Passing a distance threshold (~40–50% of travel) dismisses, but so does a fast flick over a short distance (~500px/s). Track the speed yourself. Distance-only thresholds make flicks feel ignored. The flick has to point the way the element is going (`Math.sign(velocity) === Math.sign(offset)`), or a quick flick back to cancel dismisses it. A flick back also wins over distance: past the threshold and moving home again still means cancel. If the finger rests before lifting, its speed is zero. Use the speed of the last move, or zero if that was more than ~50ms before the release: a finger that stopped sends no more moves, so the last one still looks fast. Averaging over a longer window hides a quick change of direction.
- **Bounce belongs only at the end of a drag.** A drag applies force — like throwing a ball at a wall — so a slight bounce on release feels physical. The same element closed by a button press gets **zero** bounce: no force was applied. Keep bounce at 0.1–0.3, and remember bounce scales inversely with element size (smaller elements need more bounce to read the same).
- **A cancelled gesture isn't a release.** `pointercancel` fires when the browser takes over, usually to scroll. Always return to rest and skip both tests.
- **Leave the screen, not the box.** Animate a dismissed element past the edge of the viewport. One card width isn't enough on a wide screen, and it pops out of view while still visible.
- **Snap-back is fast.** If the gesture doesn't pass the threshold, return quickly with the spring — a slow snap-back feels like the UI is disagreeing with the user in slow motion.

## Interruptibility is non-negotiable

The user must be able to catch a sheet mid-close and drag it back. Springs allow this: when retargeted mid-flight they keep their current velocity, so the redirect is seamless. CSS `@keyframes` restart from zero and cannot be caught. **Never use a keyframe animation on anything a gesture can touch.** CSS transitions and springs only. When you track the position yourself, read where the element is on screen right now (`getComputedStyle(el).transform`) on pointer down. Your state already holds the target, so starting from that makes it jump.

## Linked values

The dragged element is rarely alone — an overlay fades, the page behind scales. Derive these from drag progress, don't animate them separately.

One source of truth means the overlay is always exactly as faded as the drawer is dismissed — including mid-gesture, including when the user reverses. Two separate animations drift apart the moment a gesture is interrupted.

## Sheets without springs: the iOS sheet curve

To mimic the iOS sheet with pure CSS, use `cubic-bezier(0.32, 0.72, 0, 1)` over **500ms**. The curve is extremely steep at the start — that's what lets a 500ms duration still feel snappy while landing with a spring-like gentle settle. Three rules for it:

- A **small floating drawer** (not touching the screen edge) should override to ~200ms — the 500ms iOS timing only reads right on a full-width edge-attached sheet:
  ```css
  .DrawerPopup    { transition: transform 0.2s cubic-bezier(0.165, 0.84, 0.44, 1); }
  .DrawerBackdrop { transition: opacity  0.2s cubic-bezier(0.165, 0.84, 0.44, 1); }
  ```
- **The component must feel like a single entity.** If the drawer opens in 200ms, its height changes and content crossfades must live in the same timing family — one slow sub-animation makes the whole thing feel broken.
- **No transition while the finger is down.** Turn the transition off during a drag, or the drawer trails the finger.

Pressing a button inside the drawer shouldn't start a drag. On a widget that scrolls along one axis, like a horizontal row of chips, vertical drags should still move the drawer.

## Spatial consistency

**An element dismisses in the direction it entered.** A toast that slides up from the bottom is dismissed by swiping down — enter and exit share one axis, which is what makes the gesture feel discoverable and intuitive without instruction. A gesture that dismisses along an axis the element never moved on has to be learned; one that reverses the entrance is *felt*.

## Hold gestures are asymmetric

Hold-to-delete and similar press-and-hold interactions use **`linear`** during the hold — the animation visualizes time passing, and time passes linearly; any other curve lies about how long is left. On release before completion, snap back fast with `ease-out`. The deliberate phase is slow and honest; the cancel is instant. Symmetric timing here is a bug.

Fire the action from a timer you start on press, not from `transitionend`. A second press while the fill drains reverses the transition, and browsers shorten a reversed transition, so the action can fire early. Start the fill from empty on every press, so it always shows the time that's left.

Sliding off the button cancels. On touch, `pointerleave` won't tell you: the browser captures the pointer for the element you pressed. Check on `pointermove` that the finger is still inside the button's box.

## Touch checklist

Run through this for every gesture you ship:

- **Test on a real phone** — hit the dev server by local IP. Trackpad simulation lies about touch, and a 60Hz desktop monitor hides opacity-transition roughness that a 120Hz phone shows.
- **Hit targets ≥ 44×44px.** Enlarge small visual targets with an invisible `::before` hitbox instead of growing the layout.
- **`touch-action`** on the drag axis (`touch-action: pan-x` for a vertical drag, etc.) so the browser doesn't fight the gesture with native scrolling.
- **Gate hover effects** behind `@media (hover: hover) and (pointer: fine)` — touch fires phantom hovers on tap.

## Reduced motion

Tracking is direct manipulation — the user is producing the motion — so it stays. What reduces: momentum flings, bounce, and any decorative motion around the gesture. On release under `prefers-reduced-motion`, settle with a short opacity/position change instead of a bouncy spring.

## When it still feels wrong

A "weird" spring is usually fixed by increasing `damping`. A gesture that stutters is a performance problem — check the track-phase rules above first, then use `/improve-animations performance`. To diagnose a feeling you can't name, record the gesture and scrub it frame by frame.

## Native mobile

The same two phases, with the platform's tools. See [../../MOBILE.md](../../MOBILE.md).

| | Jetpack Compose | SwiftUI | React Native / Reanimated |
| --- | --- | --- | --- |
| Library or system component first | `ModalBottomSheet`, `SwipeToDismissBox`, `ModalNavigationDrawer`, `PullToRefreshBox`, a reorderable-list library | `.sheet` + `presentationDetents`, `.swipeActions`, `.refreshable`, `.onMove` | `@gorhom/bottom-sheet`, native stack sheet presentation, `FlatList` refresh |
| Track phase (finger down) | `Animatable.snapTo` per drag delta in `pointerInput` / `detectDragGestures` / `draggable` | `DragGesture.onChanged` writing state with animation disabled; `@GestureState` for the transient offset | `Gesture.Pan().onChange` writing a shared value in a worklet |
| Release phase | `animateTo` / `animateDecay` seeded with `VelocityTracker` or `onDragStopped` velocity; `AnchoredDraggable` for snap points | `withAnimation(.spring)` in `onEnded`, using `value.velocity` (iOS 17+) and `predictedEndTranslation` | `withSpring(target, { velocity })` or `withDecay` in `onEnd` |
| Interruption | `animatable.stop()`, read `value` on pointer down | State retargets from the current value; keep the gesture attached while animating | Shared values retarget; `cancelAnimation` on touch down |
| Cancelled gesture | `pointerInput` is cancelled when a parent takes over; settle to rest | `@GestureState` resets itself when the gesture is cancelled: settle to rest in the state it resets to, and skip both tests | `.onFinalize` with `success === false`: return to rest, skip both tests |
| Conflicts with scroll | `nestedScroll`, `Modifier.scrollable` axis, `awaitTouchSlop` | Gesture priority (`highPriorityGesture`, `simultaneousGesture`), `ScrollView` axes | `activeOffsetX/Y`, `failOffsetX/Y`, `simultaneousWithExternalGesture` |
| Hold to confirm | A `pointerInput` press with a timer coroutine; progress is a linear `Animatable` | `LongPressGesture` plus a linear progress animation | `Gesture.LongPress()` with a linear `withTiming` fill, action from a timer or the gesture's own completion |
| Hit targets | 48 dp (`minimumInteractiveComponentSize`) | 44 pt (`.contentShape`, `.frame(minWidth:minHeight:)`) | `hitSlop` or padding to 48 dp / 44 pt |

Mobile-specific rules:

- **Respect the system back and edge gestures.** Don't start custom horizontal drags in the edge zone. On Android, support predictive back (`PredictiveBackHandler`) for custom surfaces. On iOS, don't override the interactive pop gesture unless you replace it with an equal one.
- **Give every gesture a non-gesture alternative.** Swipe actions need a visible button or an accessibility action; drag-to-reorder needs move up/down; this is required for TalkBack, VoiceOver, switch control and anyone who can't make the gesture.
- **Haptics mark the commit, not the movement.** A light tap when a snap point is crossed or an action commits; none during continuous tracking.
- **Test on a real device**, a release build, the slowest device you support, with a 120 Hz device if you have one. Trackpad-style emulator touch lies.
- **Reduced motion:** tracking stays (the user makes the motion). Momentum flings, bounce and decorative motion go; the release becomes a short fade or position change.
- There's no hover and no `touch-action`. The equivalent of `touch-action` is declaring which axis your gesture owns and letting the scroll view own the other.

---

Before/after examples and docs for this skill: https://aiforui.dev/skills/gestures
