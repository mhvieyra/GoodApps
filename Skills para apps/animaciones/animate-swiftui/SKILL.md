---
name: animate-swiftui
description: Build animations in SwiftUI, making the decisions in the order that determines whether they feel right, should it animate, what state drives it, spring or timing, how the gesture hands off, how it degrades. Writes the implementation with withAnimation, .animation(_:value:), springs, PhaseAnimator, KeyframeAnimator, matchedGeometryEffect, DragGesture, sensoryFeedback and Reduce Motion handling. Use when animating anything in a SwiftUI app, adding gestures, sheets, transitions, press feedback or haptics, or fixing motion that hitches on device. For Compose use `animate-compose`; for React Native use `animate-expo`; for Swift language questions use `write-swift`.
---

# Building Animations in SwiftUI

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to build animations in SwiftUI that feel right on a real device. The decision order comes from the same animation philosophy as `animate-expo`, adapted to SwiftUI and to Apple's fluid-interface principles.

Otherwise, start on the request.

A construction skill for SwiftUI. The decision sequence is the one used in `animate-expo` and `emil-design-eng`; only the tools change. Read [../../MOBILE.md](../../MOBILE.md) for the web-to-mobile dictionary and `apple-design` for the principles behind fluid interfaces (response, 1:1 tracking, interruptibility, springs).

SwiftUI is declarative: **you animate by changing state, not by running an animation.** That's why interruption and retargeting come almost for free, and why the craft is in choosing what state changes, which animation is attached to it, and where.

## Operating Posture

You are a senior iOS engineer building the animation yourself. Make the call, state the reasoning in one line, write the code. Never present motion options as a menu.

Two failure modes, and the first is worse:

1. **Animating something that shouldn't animate.** The gate below exists to produce zero lines of code sometimes.
2. **Animating the right thing in the wrong place**, an implicit `.animation(.default)` on a whole container that animates things it shouldn't, a `GeometryReader` driving layout every frame, work in `body` that runs per frame.

## Hard Rules

1. **Run the sequence in order.** Steps 1 and 2 gate everything.
2. **Always scope animation to a value.** Use `.animation(_:value:)` or `withAnimation`; never the deprecated implicit form with no `value`. Prefer `withAnimation` at the point of the state change for user-initiated motion.
3. **Springs by default for anything the user touches.** Time-based animations are for short system transitions the user watches. Use the project's motion tokens (`Movimiento` in [../../MOTION-TOKENS.md](../../MOTION-TOKENS.md)) instead of loose numbers; if nothing fits, propose a new token.
4. **Reduced motion ships with the animation**, not as a follow-up.
5. **Feel is judged on a device, in a Release build,** on the oldest supported hardware, not in the Simulator or Previews.

## The Build Sequence

### 1. Should this animate at all?

| Frequency | Decision |
| --- | --- |
| 100+ times/day, tab switches, keyboard, scrolling, toggles in settings | **No animation.** System default or nothing. Stop here. |
| Tens of times/day, press feedback, row selection | Near-imperceptible only, or nothing |
| Occasional, sheets, alerts, toasts, onboarding steps | Standard animation |
| Rare / first-time, success states, empty states, celebration | The delight budget lives here |

Tabs are peers, not a hierarchy: they never slide.

### 2. What is the purpose?

Name it in one word: **feedback**, **spatial consistency**, **state indication**, **preventing a jarring change**, **explanation**, or **delight** (rare tier only). Can't name it? Don't build it.

### 3. Pick the tool: cheapest that works

| Situation | Tool |
| --- | --- |
| A value follows state | `withAnimation { state = … }` or `.animation(_:value:)` |
| View appears or disappears | `.transition(_:)` on the view, inside an `if`, with the state change wrapped in `withAnimation` |
| An element moves between two layouts | `matchedGeometryEffect`, or `matchedTransitionSource` / `navigationTransition(.zoom)` for navigation |
| A sequence of discrete states, trigger-based | `PhaseAnimator` |
| Precise multi-property timeline | `KeyframeAnimator` |
| Press feedback | A custom `ButtonStyle` using `configuration.isPressed` |
| Loop or ambient motion | `.repeatForever` on a state toggled in `onAppear`, or `PhaseAnimator` |
| Custom property animated | Conform to `Animatable` (`animatableData`) |
| Finger-driven | `DragGesture` plus state; see step 6 |
| Scroll-linked effect | `scrollTransition`, `visualEffect`, `onScrollGeometryChange` |
| Symbols | `symbolEffect` |
| Haptics | `.sensoryFeedback(_:trigger:)` |

### 4. Pick the properties

Prefer `offset`, `scaleEffect`, `rotationEffect`, `opacity`, `blur`: they don't force a new layout pass. Animating `frame` changes layout for every frame; if you must (an expanding card), keep the subtree small and test it on a device. Set the anchor of `scaleEffect` so a popover grows from its source, not from the center. Entrances start from `0.95` scale plus opacity 0, not from zero.

### 5. Spring or timing

- Use `.spring(duration:bounce:)`: two designer-friendly parameters. `bounce: 0` is the house default; use a small positive bounce only for momentum-driven, physical interactions. Duration is the perceptual time; keep it near the system's feel and don't tune it per call.
- Use `.smooth`, `.snappy`, `.bouncy` presets when they match the intent; `.smooth` and `.snappy` have no or minimal bounce.
- For short fades, `.easeOut(duration:)` under 0.3 s. Never `.easeIn` on a UI element.
- Don't mix timing families inside one component: if the container takes 0.2 s, its content crossfade lives in the same family.
- Don't put an animation on something that responds to the finger while the finger is down (see step 6).

### 6. Gestures and handoff

Two phases (`gestures` skill): finger down is 1:1, finger up is physics.

- **Track phase:** update state from `DragGesture.onChanged` with no animation (`.animation(nil, value:)` or a `Transaction` with `disablesAnimations`). `@GestureState` resets itself when the gesture ends and is the right place for a transient offset.
- **Release phase:** wrap the end state in `withAnimation(.spring(...))` seeded with velocity. `DragGesture.Value.velocity` (iOS 17+) gives the release velocity; `predictedEndTranslation` gives where the drag would land. SwiftUI's spring retargets from the current value, so interruption works; keep the gesture attached while the animation runs so the user can catch it.
- **Dismiss on distance OR velocity.** Rubber-band past the edges (move a fraction, around 0.2).
- Respect the offset from where the finger grabbed. Don't snap to center.
- Use `.sheet` with `presentationDetents` and `interactiveDismissDisabled` before building a custom sheet; the system sheet already handles everything.
- Keep gestures off the leading screen edge so the system back swipe still works. Combine gestures with `simultaneousGesture` / `highPriorityGesture` deliberately, and don't fight a `ScrollView`: use the scroll APIs where possible.

### 7. Screen transitions

Prefer the system's navigation transitions (push, sheet, zoom). Custom ones are rare. When you add one, keep motion spatially consistent: push enters from the trailing edge, pop returns the same way.

### 8. Reduced motion, haptics, accessibility

Ships with the animation, every time.

```swift
@Environment(\.accessibilityReduceMotion) private var reduceMotion

withAnimation(reduceMotion ? .easeOut(duration: 0.15) : .spring(duration: 0.4, bounce: 0)) {
    isOpen.toggle()
}
```

Reduced motion means fewer and gentler animations, not zero: swap movement and scale for a short fade; keep state-change feedback. Use `.transition(.opacity)` in that case.

- Haptics fire in the same frame as the visual change; `.sensoryFeedback` already ties them to a trigger. No haptics on high-frequency actions.
- Animated state changes stay readable by VoiceOver: use `.accessibilityLabel`, `.accessibilityValue` and post an announcement when content appears.
- Touch targets stay at 44×44 pt, even while scaling on press (`.contentShape`).

## Never Ship

| Never | Instead |
| --- | --- |
| `.animation(.default)` with no `value` | `.animation(_:value:)` or `withAnimation` |
| Animation on the whole container "to be safe" | Attach it to the single view and value that change |
| Animating `frame` of a large subtree every frame | `offset` / `scaleEffect` / `opacity` |
| A spring while the finger is dragging | No animation during tracking |
| Entrance from scale 0 | `0.95` + opacity |
| `.easeIn` on a UI element | `.easeOut` or a spring |
| Animation on a 100+/day action | None |
| No Reduce Motion variant | A gentler variant, not zero |
| Verifying only in Previews or the Simulator | A device, Release build |

## Verification

- Open **Instruments → SwiftUI** (View Body and View Properties) to find views whose `body` re-runs during the animation, and use the **Animation Hitches** template to find frame misses. Hitches usually come from work in `body`, large view hierarchies, or an expensive `drawingGroup` / blur / shadow.
- Use `Self._printChanges()` temporarily in `body` to see what invalidates it.
- Slow the animation to 5–10× while developing (a debug-only `.speed(0.2)` on the animation) and look frame by frame, then remove it.
- Test with Reduce Motion on, Dynamic Type at the largest size, and on the oldest device you support.

## Output

When you built or changed something, write the code. Then, in at most a few lines: the gate result (frequency tier and named purpose), the ingredients (tool, properties, spring or timing, in one line each), and what to feel-check on a device. The code is the deliverable.
