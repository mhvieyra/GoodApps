---
name: write-typescript
description: How to write modern TypeScript well for React Native and Expo apps, with strict types and the failure modes agents commonly hit, modeling state with discriminated unions, unknown over any, validating data at the boundaries, typed navigation with Expo Router, typed Reanimated shared values and styles, React hooks and effects done right, async code and cancellation, and testing. Use when writing, reviewing, or migrating TypeScript in an Expo or React Native app, or when a type error, a stale closure, an effect loop, a re-render storm, or an unhandled promise needs fixing. For Kotlin use `write-kotlin`; for Swift use `write-swift`.
---

# Writing Modern TypeScript for React Native and Expo

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to write and review strict TypeScript for React Native and Expo: types, state, hooks, navigation, animation typing and async code.

Otherwise, start on the request.

The TypeScript counterpart of `write-swift` and `write-kotlin`. Check the project's `package.json`, `tsconfig.json` and Expo SDK version before assuming anything, and read the release notes for any API you aren't certain of. Never invent an API. As of this writing the current stable TypeScript is 7.0 (the native compiler, with `strict` on by default) and the current Expo SDK is 58 on React Native 0.88, which assumes the New Architecture and Reanimated 4; confirm against the project's actual versions. TypeScript 7.0 has no stable programmatic API yet, so some tooling (typescript-eslint, framework plugins) may lag: check what the project's lint setup supports before upgrading.

## Operating Posture

Make the call, say why in one line, write the code. Types describe the domain; they are not decoration. If a type is hard to write, the model is usually wrong.

## Hard Rules

1. **`strict` is on, always.** No `// @ts-ignore`. Use `// @ts-expect-error` with a reason only when a library's types are wrong.
2. **No `any`.** Use `unknown` and narrow, or a generic. `as` is a last resort and never to silence an error you don't understand.
3. **Parse, don't trust.** Anything from outside the app (network, storage, deep links, push payloads, imported files, `JSON.parse`) enters as `unknown` and is validated once at the boundary (a schema library such as Zod, or hand-written guards). Inside the app, types are trusted.
4. **Model state so impossible states can't exist.** Discriminated unions, not parallel booleans.
5. **Effects are for synchronising with the outside world,** not for deriving state or handling events.
6. **Every promise is awaited or handled.** No floating promises; async work that outlives a screen is cancelled.
7. **Animation runs on the UI runtime** (see `animate-expo`): worklets are typed and pure of React state.

## Types that carry the domain

```ts
type Trip = { id: TripId; name: string; start: IsoDate; end: IsoDate };

type TripsState =
  | { status: 'loading' }
  | { status: 'ready'; trips: readonly Trip[] }
  | { status: 'error'; message: string };
```

- **Discriminated unions** with a literal `status`/`type`/`kind` field, narrowed with `switch` and an exhaustiveness check:

```ts
function assertNever(x: never): never {
  throw new Error(`Unhandled case: ${JSON.stringify(x)}`);
}
```

- **Branded types** for ids and units so a `TripId` can't be passed as a `UserId`: `type TripId = string & { readonly __brand: 'TripId' }`, created in one place.
- **`readonly` and `as const`** for data that shouldn't change; `satisfies` to check a literal against a type without widening it (theme objects, route tables, the motion tokens).
- **`type` vs `interface`:** pick one convention and keep it. Prefer `type` for unions and compositions; `interface` where declaration merging is wanted.
- **`unknown` + narrowing** (`typeof`, `in`, `Array.isArray`, custom type guards, Zod `safeParse`) instead of casting.
- **Utility types** (`Pick`, `Omit`, `Partial`, `Record`, `ReturnType`, `Awaited`) when they remove duplication, not to build puzzles.
- **No enums for new code:** use string-literal unions or an `as const` object.
- **Dates and money:** don't pass raw `string`/`number` around. Use a branded `IsoDate` or a date library's type; keep money in integer minor units with a currency code.

## React Native specifics

- **Components:** function components with an explicit props `type`; no `React.FC` needed. Children typed with `ReactNode`. On React 19 a ref is a regular prop, so there's no `forwardRef` for new code; check the project's React version.
- **Styles:** `StyleSheet.create` or a theme-aware style function with typed tokens; style props typed as `StyleProp<ViewStyle>`. Never literal colours or font sizes in screens: import from the theme (see `refactoring-ui` → `references/mobile.md`).
- **Platform differences:** `Platform.select` and `.ios.tsx` / `.android.tsx` files with the same exported type, so callers don't branch.
- **Lists:** `FlatList` or `FlashList` with a stable `keyExtractor`, `renderItem` memoised, typed item. Don't create new objects or arrow functions in a render path of a long list when it matters.
- **Safe areas, font scaling, accessibility props** are part of the component's API, not an afterthought: `accessibilityLabel`, `accessibilityRole`, `accessibilityState`, `hitSlop`.

## Hooks and state

- **Derive, don't store.** If a value can be computed from props or state, compute it in render (or `useMemo` when it's expensive). Don't mirror it with `useState` plus `useEffect`.
- **Dependency arrays are honest.** Lint with `react-hooks/exhaustive-deps` as an error. A stale closure is fixed by correct dependencies or a functional update (`setX(prev => …)`), not by disabling the rule.
- **Effects:** subscribe and clean up; fetch with cancellation (`AbortController`) or a data library; never `async` directly as the effect callback; guard against setting state after unmount only when cancellation isn't possible.
- **Events belong in handlers,** not effects: "when the user taps, do X" is an `onPress`, not an effect watching a flag.
- **React Compiler:** if the project has enabled it, don't add `useMemo`/`useCallback` by habit; if it hasn't, memoise where a measured re-render problem exists. Check the project's setup; don't assume.
- **State libraries:** keep server data and UI state separate; one small store per concern; select narrow slices so unrelated changes don't re-render.
- **Local-first data:** the local database is the source of truth (see `clean-architecture` → `references/mobile-architecture.md`). Type rows from the schema, map to domain types at the boundary.

## Navigation (Expo Router)

- File-based routes. Keep route params typed: use the router's typed routes if the SDK version supports them, and validate `useLocalSearchParams()` values (they arrive as strings or arrays) before use.
- Navigation is a presentation concern: screens call `router.push` with typed hrefs; they don't import each other's internals.
- Deep links and notification taps are boundary input: parse and validate the URL or payload, then navigate.

## Animation typing (Reanimated 4)

- Shared values are `SharedValue<number>`; derived values come from `useDerivedValue`; styles from `useAnimatedStyle`. Types flow; don't cast to `any` to satisfy a worklet.
- A worklet captures only serialisable values; don't close over React state or props objects. Pass what you need as shared values or via `runOnJS`/the worklets API for callbacks to the JS runtime, kept small and rare.
- Use the shared motion tokens (`MOTION-TOKENS.md`), declared `as const`, so a typo is a compile error.
- Reduced motion: `useReducedMotion()` and `ReduceMotion` in the animation config. See `animate-expo`.

## Async code

- `async/await` with `try/catch` at a boundary that can do something about the error; don't swallow errors. Convert expected failures to values (`{ ok: true, value } | { ok: false, error }`) at the edges.
- **`Promise.all`** for independent work; `Promise.allSettled` when one failure mustn't cancel the rest.
- **Cancellation:** `AbortController` for `fetch`; ignore stale results with a request id or let the data library handle it.
- **Never block the JS thread** with heavy synchronous work during an interaction: chunk it, move it to a native module, or defer it with `InteractionManager`/`requestIdleCallback`-style scheduling (check what the project's runtime offers).
- Retries use backoff and idempotency (see `system-design` → `references/mobile-backend.md`).

## Security and privacy

- Secrets and tokens in secure storage (`expo-secure-store`), never in AsyncStorage or the bundle. Anything shipped in the bundle can be extracted.
- Don't log personal data or tokens. Strip debug logging from release builds.
- Validate deep link and push payloads; never execute strings from them.

## Testing and tooling

- **Unit tests** (Jest with the Expo preset, or the project's runner) for pure logic: reducers, mappers, validators, date maths. Keep logic out of components so it's testable without rendering.
- **Component tests** with React Native Testing Library: query by role/label/text like a user (and like a screen reader), not by test id unless needed.
- **End-to-end** on a real device or emulator (Maestro, Detox, or the project's choice) for the key journeys.
- `tsc --noEmit` in CI, ESLint (with `react-hooks` and the a11y plugin) and the project's formatter before finishing.
- Judge performance on a release build on a slow device, not in dev mode (see `mobile-performance`).

## Common agent mistakes

| Mistake | Fix |
| --- | --- |
| `any`, or `as X` to silence an error | `unknown` plus narrowing or a schema parse |
| Parallel booleans (`isLoading`, `isError`, `data`) | One discriminated union |
| `useEffect` to compute derived state | Compute in render |
| Disabling `exhaustive-deps` | Fix the dependencies or use a functional update |
| `async` function passed directly to `useEffect` | An inner async function with cleanup |
| Floating promise | `await` it, or handle and log the rejection |
| Reading route params as if typed | Validate `useLocalSearchParams()` |
| Inline styles and magic numbers in screens | Theme and motion tokens |
| Closing over React state in a worklet | Shared values |
| Trusting the bundle to keep a secret | Server-side proxy; secure storage for tokens |
| Verifying only in dev mode | A release build on a real device |
| Inventing an API from memory | Check the docs for the project's version |

## Output

Write the code. In one or two lines after it, say what you chose (type shape, where validation happens, which hook pattern) and anything version-dependent the user should confirm.
