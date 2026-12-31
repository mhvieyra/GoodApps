# Clean architecture in mobile apps (Android · iOS · React Native)

The dependency rule is the same on a phone: business rules don't depend on the UI, the framework, the database or the network. The mobile flavour of it is mostly about **where the platform pulls you toward mixing them**: Activities and view controllers, lifecycle, persistence, and UI frameworks that make it easy to put logic in the view. Read [../../../MOBILE.md](../../../MOBILE.md).

## The layers, in app terms

| Layer | What lives here | Must not import |
| --- | --- | --- |
| **Domain** (entities, use cases, repository interfaces) | Rules and data types that are true regardless of UI or storage | Android/UIKit/SwiftUI/React, Room, SQLite, network libraries |
| **Data** (repository implementations, local storage, network, mappers) | How data is stored and fetched; converts storage/network models to domain models | UI code |
| **Presentation** (state holder + UI) | Screen state, one-way events, formatting for display; the UI itself renders it | Data-layer details |

Small apps (as GoodApps' local-first apps are) don't need a full multi-module setup. The minimum worth having: **domain code that is pure and unit-testable on the JVM / Swift package, and a state holder per screen that is separate from the UI.** Add layers when a rule is reused or a dependency threatens to leak, not before (see `software-design-philosophy` on over-engineering).

## State holder per screen

One-way flow: the UI sends **events**, the state holder updates **one immutable state object**, the UI renders it.

| Platform | State holder | Exposed state | Notes |
| --- | --- | --- | --- |
| Compose | `ViewModel` | `StateFlow<UiState>`, collected with `collectAsStateWithLifecycle()` | UI is a function of state; hoist state out of composables; events go up as lambdas |
| SwiftUI | `@Observable` class (iOS 17+) or `ObservableObject` | Properties of the model | Views read what they need so only they invalidate; keep rules out of `body` |
| React Native | A hook or store (`useReducer`, Zustand, or similar) | Selected slices | Keep derived data out of components; avoid prop drilling for things many screens need |

Keep a screen's state **serialisable and restorable**: the OS kills and restores the app, so state that matters survives process death (`SavedStateHandle` / `rememberSaveable`; scene storage; persisted store).

## Dependency direction and wiring

- Define repository **interfaces in the domain**, implement them in data, inject them. Compose/Android: Hilt, Koin or manual constructor injection. SwiftUI: initialiser injection and the `Environment` for app-wide services. RN: context or a small container.
- Inject **clocks, dispatchers/schedulers, UUID generators and storage** so rules are testable.
- **Map at the boundary.** Storage entities (Room, SwiftData, SQLite rows) and network DTOs are not domain models and not UI models. Map them; don't leak them upward.
- Navigation is a presentation concern: screens emit navigation events, they don't import each other's internals.

## Local-first specifics

For apps that keep data on the device:

- The **local database is the source of truth**; the UI observes it (`Flow` from Room, `@Query`/Observation in SwiftData, a store subscription in RN).
- Writes are local, immediate and transactional; background sync, if any, reconciles later (see `system-design` → `mobile-backend.md`).
- **Migrations are code**: every schema change ships with a migration and a test that opens an old database. Never ship a schema change without one.
- Backups and device transfer: decide what is included, and don't write secrets in plain storage.

## Testing by layer

| Layer | Test |
| --- | --- |
| Domain | Fast unit tests with no framework; table-driven cases for the rules |
| Data | Repository tests against an in-memory/real local database; fake network |
| State holder | Given events and fakes, assert the sequence of states |
| UI | A few screenshot or semantic UI tests for key screens; previews for the rest |

## Common mobile mistakes

| Mistake | Fix |
| --- | --- |
| Business rules inside a composable, view body or component | Move them to a use case or state holder |
| The Activity / ViewController / root component as a god object | One state holder per screen; navigation separate |
| Passing a database entity into the UI | Map to a UI/domain model |
| Network calls from the UI layer | Through a repository |
| Using `Context` / `UIApplication` / platform types in domain code | Wrap behind an interface |
| One shared mutable singleton for app state | Inject; expose read-only state |
| Skipping process-death restoration | Persist and restore state that matters |
| Feature code organised by type (all ViewModels together) | Organise by feature |
