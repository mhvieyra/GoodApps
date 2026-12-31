---
name: write-kotlin
description: How to write modern Kotlin well for Android and Compose apps, null safety, sealed types and exhaustive when, data and value classes, scope functions, coroutines and Flow with structured concurrency and the right dispatchers, StateFlow for UI state, context parameters and explicit backing fields (stable in Kotlin 2.4), Compose stability and state, kotlinx.serialization, testing, and the language mistakes agents commonly make. Use when writing, reviewing, or migrating Kotlin, or when a coroutine leak, a crash on the wrong thread, a recomposition storm, or a nullability or concurrency bug needs fixing. For Swift use `write-swift`; for TypeScript in React Native use `write-typescript`.
---

# Writing Modern Kotlin

## Initial Response

If the user runs this skill on its own, with no request attached, reply only with:

> I'm ready to write and review modern Kotlin for Android and Jetpack Compose. I can help with types, coroutines and Flow, state, and Compose stability.

Otherwise, start on the request.

The Kotlin counterpart of `write-swift`. The project baseline is **Kotlin 2.4** (K2 compiler only; K1 is no longer supported, and language version 1.9 is gone), with Jetpack Compose. Check the project's `libs.versions.toml` or Gradle files before assuming a version, and read the official "What's new" page for any feature you aren't certain of. Never invent an API.

## Operating Posture

Make the call, say why in one line, write the code. When a language feature is experimental in the project's version, say so and name the opt-in instead of using it silently.

## Hard Rules

1. **Model the domain with types, not with strings and nulls.** Sealed interfaces for closed sets of states, `data class` for values, `value class` for typed ids and units, enums for fixed sets without payload.
2. **No `!!` outside tests.** Prefer `?.`, `?:`, `requireNotNull` with a message, or a type that can't be null.
3. **Structured concurrency only.** Every coroutine has an owner scope (`viewModelScope`, `lifecycleScope`, `rememberCoroutineScope`, a scope you inject). No `GlobalScope`. Never swallow `CancellationException`.
4. **Suspend functions are main-safe.** A `suspend fun` that does blocking IO or heavy work switches dispatcher inside itself (`withContext(ioDispatcher)`), so callers never choose. Inject dispatchers; don't hard-code `Dispatchers.IO` in logic you want to test.
5. **UI state is one immutable object.** One `StateFlow<UiState>` per screen, with `UiState` as a data class or sealed interface of immutable data. One-time events are modeled as state that is consumed, not as a `SharedFlow` that can be dropped.
6. **Collect lifecycle-aware.** In Compose, `collectAsStateWithLifecycle()`. In classic views, `repeatOnLifecycle`.
7. **Immutability by default.** `val` over `var`, read-only collection types in public APIs, `copy()` to change data classes.
8. **Keep it idiomatic, not clever.** Scope functions (`let`, `apply`, `run`, `also`, `with`) when they clarify, not when they nest.

## Types and nullability

- **Sealed interface plus exhaustive `when`** (as an expression, no `else`) so the compiler flags a missing case when a state is added.

```kotlin
sealed interface TripState {
    data object Loading : TripState
    data class Ready(val trips: List<Trip>) : TripState
    data class Failed(val message: String) : TripState
}
```

- **`value class`** for ids and units: `@JvmInline value class TripId(val raw: String)`. Cost-free type safety; a `TripId` can't be passed where a `UserId` is expected.
- **Default and named arguments** replace builders and overload piles. Keep a boolean flag from becoming an unreadable positional argument by naming it.
- **Extension functions** for operations on types you don't own; keep them close to the feature. Don't hide business rules in global extensions.
- **`object` and `companion object`** only for stateless helpers or constants; a singleton with mutable state is a global in disguise. Inject it.
- **Platform types** (from Java) are nullable until proven otherwise: annotate or check at the boundary.
- **`lateinit`** only for things the framework injects; model optional state as nullable.

## Kotlin 2.4 features worth knowing

Confirm each one against the project's actual Kotlin version and the release notes before using it:

- **Context parameters** (stable in 2.4) replace the old context receivers. They pass implicit dependencies (a logger, a transaction, a clock) down a call chain without threading them through every signature. Use sparingly: they make APIs less obvious when overused. Prefer explicit parameters for anything a caller would reasonably want to see.
- **Explicit backing fields** (stable in 2.4): declare a mutable private view and a read-only public view of the same property without the `_state` / `state` pair.

```kotlin
class TripsViewModel : ViewModel() {
    val state: StateFlow<TripState>
        field = MutableStateFlow<TripState>(TripState.Loading)
}
```

- **Stable `kotlin.uuid.Uuid`** in the standard library (stable in 2.4).
- Language features marked Experimental need an explicit opt-in: say so and keep the opt-in local.

## Coroutines and Flow

- **`viewModelScope.launch`** for work tied to a screen; `suspend` functions for work you call and wait for. Don't expose `Deferred` or a bare `launch` from a repository.
- **Run independent work in parallel with `coroutineScope { async { … } }`**; a failure in one cancels the others, which is what you almost always want. Use `supervisorScope` only when siblings must survive each other's failures.
- **Cancellation is cooperative.** Long loops call `ensureActive()` or `yield()`. In a `catch (e: Exception)` block, rethrow `CancellationException` or catch a narrower type.
- **Flow:** a cold flow for streams of values (Room queries, sensors); `StateFlow` for state with a current value; `SharedFlow` for events that really can be dropped. Convert with `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)`.
- **Operators:** `map`, `combine`, `flatMapLatest` for dependent streams (search as you type), `debounce` for input, `distinctUntilChanged` where it matters. Don't collect a flow inside another flow's collector; combine them.
- **Don't block** with `runBlocking` outside tests and `main`. Don't call `Thread.sleep` in a coroutine; `delay` instead.
- **Inject** `CoroutineDispatcher`s; in tests, use `runTest` with a `StandardTestDispatcher` and advance virtual time explicitly.

## State, Compose and stability

- **State hoisting:** a composable receives state and emits events; a stateful wrapper owns the state. The same composable should be previewable with plain arguments.
- **`remember` for derived objects, `rememberSaveable` for state that must survive recreation**, `derivedStateOf` for state derived from other state when the derived value changes less often than its inputs.
- **Stability:** since Kotlin 2.0.20, strong skipping is on by default, so composables with unstable parameters can still skip when the instances are the same, but equality is by reference for unstable types. Prefer immutable data classes and `kotlinx.collections.immutable` (or a stable wrapper) for collections in UI state. Use the Compose compiler reports to see what is unstable instead of guessing.
- **Keys:** `LazyColumn` items get a stable `key`; otherwise state is tied to position.
- **Side effects:** `LaunchedEffect(key)` for work that depends on a key, `DisposableEffect` for register/unregister, `rememberUpdatedState` for a lambda captured by a long-lived effect. Don't launch coroutines from composition directly.
- **Never read hot animated state in composition** (see `animate-compose`).

## Errors and data

- Model expected failures as values (`Result`, or a sealed `Outcome`) at boundaries; use exceptions for programmer errors and truly exceptional cases. Don't catch `Throwable`.
- `kotlinx.serialization` for JSON, with `@Serializable` data classes and explicit defaults; handle unknown keys deliberately.
- Persist locally with Room or DataStore; keep entities separate from domain and UI models when they differ.
- Never log secrets or personal data. Never hard-code keys; read them from secure storage or build config.

## Structure and tests

- One feature per package; keep domain logic free of Android imports so it can be unit-tested on the JVM (see `clean-architecture`).
- Use **fakes over mocks** for repositories. Test state transitions of a ViewModel by collecting `StateFlow` with Turbine or an explicit `runTest` collector.
- Compose UI tests use `createComposeRule`, find nodes by semantics, not by index.
- Run `./gradlew test` for JVM tests and `connectedAndroidTest` for instrumented tests; run lint (`./gradlew lint`) and the project's formatter (ktlint or spotless) before finishing.

## Common agent mistakes

| Mistake | Fix |
| --- | --- |
| `GlobalScope.launch` | Use the owner's scope |
| `!!` to silence the compiler | Model the null or fail with a message |
| `catch (e: Exception)` around a suspend call | Catch a narrower type or rethrow `CancellationException` |
| `Dispatchers.Main` hard-coded in a repository | Inject a dispatcher; make the suspend function main-safe |
| `MutableStateFlow` exposed publicly | Expose `StateFlow`, keep the mutable one private (or use an explicit backing field) |
| `collectAsState()` on a flow tied to the lifecycle | `collectAsStateWithLifecycle()` |
| `List` of unstable items in UI state with no key | Immutable list and `key` |
| Business rules in a composable | Move to a use case or ViewModel; keep composables rendering |
| Context receivers in new code | Context parameters |
| Inventing an API from memory | Check the docs for the project's version |

## Output

Write the code. In one or two lines after it, say what you chose (type shape, scope and dispatcher, state holder) and anything experimental or version-dependent the user should confirm.
