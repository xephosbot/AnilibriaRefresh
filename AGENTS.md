# AGENTS.md - AnilibertyRefresh Project Context

## Project Overview

**AnilibertyRefresh** is a modern Kotlin Multiplatform (KMP) application for streaming anime from the Aniliberty service. It targets Android, iOS, and JVM Desktop, sharing business logic, state, networking, and UI via Compose Multiplatform.

### Tech Stack & Libraries

- **Language**: Kotlin
- **UI Framework**: Compose Multiplatform (Material 3 Expressive, Material 3 Adaptive)
- **Architecture**: Clean Architecture + MVI + Multi-Module
- **State management**: Orbit MVI (`OrbitContainerHost` on top of Jetpack `ViewModel`)
- **DI**: Koin (compiler plugin + annotations in `:shared`, DSL modules in features)
- **Error handling**: Arrow (`Either<AppError, T>`)
- **Networking**: Ktor Client + Ktorfit (annotation-based API interfaces, KSP)
- **Persistence**: DataStore Preferences; the session token in Tink-encrypted DataStore (Android), Keychain (iOS), the OS keyring (desktop)
- **Paging**: AndroidX Paging
- **Image Loading**: Coil 3
- **Navigation**: Navigation 3 (type-safe, serializable keys)
- **Serialization**: Kotlinx Serialization
- **Asynchrony**: Coroutines & Flow
- **Logging**: Kermit
- **Monitoring**: Kotzilla (Koin observability)
- **Video Player**: Media3 (ExoPlayer) / Compose Media Player

## Project Structure

### Root Directory Layout

- **`android-app/`**: Android application entry point.
- **`jvm-app/`**: Desktop (JVM) application entry point.
- **`ios-app/`**: iOS application (Xcode project). A thin Swift shim that hosts the Compose UI — no SwiftUI feature code. See `ios-app/AGENTS.md`.
- **`shared/`**: Business logic and screen state (Domain, Data, Network, ViewModels). Plain KMP library, produces no Apple framework.
- **`shared-ui/`**: Compose Multiplatform UI: app shell, navigation, design system, features. **Also the iOS framework producer** (`SharedUI`, static, arm64 only).

### Module Hierarchy

#### 1. Shared Core (`:shared`)

| Module | Contents |
|---|---|
| `:shared:common` | Cross-cutting primitives: `AppError`, `AsyncResult`, `AsyncLoad`, `DispatcherProvider`. No Compose. |
| `:shared:core:domain` | Domain models (`domain.models`), repository interfaces (`domain.repository`), use cases (`domain.usecase`). |
| `:shared:core:data` | Repository implementations, data sources, mappers (`Dto.toDomain()`), DataStore, platform modules. |
| `:shared:core:test-fixtures` | Fake domain models (`domain.fixtures`) and fake repositories (`data.fixtures`) for previews and tests. |
| `:shared:core:network` | Ktorfit API interfaces (`network.api`), DTOs, request bodies, responses, network enums, Ktor client setup. Platform engines live here. |
| `:shared:state:<feature>` | Screen state holders: `ViewModel`, `*ScreenState`, `*ScreenAction`, `*ScreenSideEffect`. |

**Dependency direction:** `data → domain`, `data → network`. `domain` depends on nothing but `:shared:common`. `api` modules never depend on `impl` modules; only the app shell wires `impl` modules together.

#### 2. Shared UI (`:shared-ui`)

| Module | Contents |
|---|---|
| `:shared-ui` (root) | App shell: `AnilibertyApp`, nav graph, navigation chrome, `initKoin`, Kotzilla + log writers, Coil setup. iOS framework producer. |
| `:shared-ui:common` | Compose-side utilities: `dropUnlessResumed`, `polymorphic` serialization helper, `AppState`, clipboard. |
| `:shared-ui:resource` | Compose Multiplatform resources (`Res`: strings, drawables, fonts). |
| `:shared-ui:formatters` | Domain → display text (`Release`, `Episode`, dates, durations, `AppError` messages) and localization (`LocaleManager`). |
| `:shared-ui:navigation:api` | `NavKey`, `TopLevelNavKey`, `ExternalUriNavKey`, `Navigator`, `LocalNavigator`. |
| `:shared-ui:navigation:impl` | `AnilibertyNavigator`, navigation state, top-level routes, deep links. |
| `:shared-ui:navigation:scene` | Scene/entry decorators: global snackbar, `SharedViewModelStoreNavEntryDecorator`. |
| `:shared-ui:design-system:theme` | `AnilibertyTheme`, colors, typography, shapes, `LocalMargins`. |
| `:shared-ui:design-system:icons` | `AnilibertyIcons` (Material Symbols Rounded + brand logos) as `ImageVector`s. |
| `:shared-ui:design-system:components` | Reusable components (`PreferenceItem`, `PosterImage`, `Header`, `section` modifier, …). |
| `:shared-ui:feature:<name>:api` / `:impl` | Feature modules, see below. |

### Feature Modules (API/Impl)

Each feature is split into an `api` module (what other features may see) and an `impl` module (everything else). The matching state lives in `:shared:state:<feature>`.

**Available features:** `home` (Feed, Schedule), `search` (Filters, Results), `title` (Details), `player` (Video Playback), `favorite` (User Favorites), `preference` (Settings), `login` (Login dialog).

#### `:feature:<name>:api`

- Navigation keys (`@Serializable` `data object` / `data class` implementing `NavKey`, `TopLevelNavKey` or `ExternalUriNavKey`).
- `Navigator.navigateTo{Target}()` extension functions — the only way other features navigate here.
- Keys may carry UI metadata (title, icon, description) as `StringResource` / `ImageVector`. This is intentional: every destination, including list entries and external links, is a node of one navigation graph. Hence `api` may depend on `:shared-ui:resource` and `:shared-ui:design-system:icons`.
- Typical dependencies: `:shared-ui:navigation:api`, `:shared:core:domain` (for keys that carry domain types), `:shared-ui:resource`, `:shared-ui:design-system:icons`.

#### `:feature:<name>:impl`

Dependencies: its own `api`, `:shared:state:<feature>`, `:shared-ui:design-system:*`, `:shared-ui:common`, other features' **`api`** modules only (never another `impl`). `:shared:core:test-fixtures` is allowed for previews.

**Package layout** (root package `com.xbot.<feature>`):

```
com/xbot/<feature>/
├── di/
│   └── <Feature>FeatureModule.kt      # Koin DSL module: polymorphic NavKey registration + navigation<Key> entries
├── screen/
│   └── <screen>/                      # one folder per screen (nav entry, or a large section of one), ALWAYS
│       ├── <Screen>Pane.kt            # stateful root + stateless content + previews (or <Screen>Screen.kt)
│       └── <Screen>Components.kt      # optional: pieces used only by this screen
└── component/                         # optional: composables shared by 2+ screens of this feature
```

**Where a composable lives** (promote it when the rule changes):

1. Used by one screen → `screen/<screen>/`, `private` or `internal`.
2. Used by 2+ screens of the same feature → `component/`, `internal`.
3. Used by 2+ features → `:shared-ui:design-system:components`, `public`.

**Rules:**

- Platform-specific code (`expect`/`actual`) mirrors the same package path in `androidMain`/`iosMain`/`jvmMain`, e.g. `screen/player/PictureInPictureController.android.kt`.
- No `ui/`, `util/` or `utils/` folders. Helpers live next to the screen that uses them; shared ones go to `component/`.
- Composables used only as navigation scaffolding (e.g. a list-detail `detailPlaceholder`) belong in `component/`.
- Everything in `impl` is `internal` except the Koin module value (`val <feature>FeatureModule`).

#### `:shared:state:<feature>`

```
com/xbot/<feature>/
├── di/<Feature>StateModule.kt         # @Module @Configuration @ComponentScan("com.xbot.<feature>")
├── <Feature>ViewModel.kt              # single state holder for the feature, or …
├── <Feature>ScreenState.kt
├── <Feature>ScreenAction.kt
├── <Feature>ScreenSideEffect.kt
└── <screen>/                          # … one subpackage per screen when the feature has several ViewModels
    └── <Screen>ViewModel.kt, <Screen>ScreenState.kt, …
```

- The `<screen>` subpackage name equals the `impl` folder name: `state/…/preference/appearance/` ↔ `impl/…/preference/screen/appearance/`.
- One ViewModel may serve several screens (`HomeViewModel` → Feed + Schedule, `SearchViewModel` → Filters + Results). Screens sharing a ViewModel across nav entries use `SharedViewModelStoreNavEntryDecorator`.
- No Compose dependencies in state modules.

## Architecture & Code Style

### Clean Architecture Layers

1. **Domain** (`:shared:core:domain`): Source of truth.
    - Models: data classes (e.g., `Release`, `Episode`).
    - Repository interfaces (`domain.repository`); `data` implements them.
    - Use cases are concrete `@Factory` classes (no per-use-case interface, no `Default` prefix) that implement one of the base contracts in `domain/usecase/UseCase.kt`:
        - `EitherUseCase<P, R>` — `suspend`, fallible, returns `Either<AppError, R>`;
        - `UseCase<P, R>` — `suspend`, plain result (e.g. `Update*` setters returning `Unit`);
        - `FlowUseCase<P, R>` — non-suspending, returns `Flow<R>` (observed settings, paging).
    - Input goes in a nested `data class Params` declared inside the use case; use cases without input use `Unit` and are called as `useCase()` via the `invoke()` extensions (import `com.xbot.domain.usecase.invoke`).

    ```kotlin
    @Factory
    @HiddenFromObjC
    class GetReleaseUseCase(
        private val releasesRepository: ReleasesRepository
    ) : EitherUseCase<GetReleaseUseCase.Params, ReleaseDetails> {
        data class Params(val aliasOrId: String)

        override suspend fun invoke(params: Params): Either<AppError, ReleaseDetails> =
            releasesRepository.getRelease(params.aliasOrId)
    }
    ```
2. **Data** (`:shared:core:data`, `:shared:core:network`): Implementation details.
    - Repository implementations (`Default{Noun}Repository`, `@Singleton`).
    - Mappers: `Dto.toDomain()`.
    - Network APIs are Ktorfit interfaces (`@GET`/`@POST`/`@Path`/`@Query`/`@Body`) returning `Either<AppError, T>`; `EitherConverterFactory` maps failures to `AppError`. Implementations are generated (`ktorfit.create{Name}Api()`) and provided in `NetworkModule`. Never hand-write an API implementation.
    - List query params are typed `List<T>?` with an array-style name, e.g. `@Query("f[genres][]")`. The API reads `key[]=a&key[]=b` as an array, but a repeated plain key (`key=a&key=b`) keeps only the last value. JSON bodies are `@Serializable` classes in `network.models.requests`.
    - Bearer auth is sent only for `accounts/users/me/**`, logout, `anime/releases/{id}/rating`, episode timecodes and release comments (path check in `NetworkModule`); add new authenticated paths there. The API answers 403 (not 401) without a token, so a path missing from that check never gets one.
3. **State** (`:shared:state:*`): Orbit MVI ViewModels.
4. **UI** (`:shared-ui:*`): Compose screens rendering state, Unidirectional Data Flow.

### State Holders (Orbit MVI)

```kotlin
@KoinViewModel
class AppearanceViewModel(
    private val getThemeOptionUseCase: GetThemeOptionUseCase,
    private val updateThemeOptionUseCase: UpdateThemeOptionUseCase
) : ViewModel(), OrbitContainerHost<AppearanceScreenState, AppearanceScreenState, Nothing> {

    override val container = orbitContainer(initialState = AppearanceScreenState()) {
        startObservingAppearance()
    }

    fun onAction(action: AppearanceScreenAction) {
        when (action) {
            is AppearanceScreenAction.OnThemeOptionChange -> onThemeOptionChange(action.option)
        }
    }

    private fun onThemeOptionChange(option: ThemeOption) = intent {
        updateThemeOptionUseCase(UpdateThemeOptionUseCase.Params(option))
    }
}
```

- Public surface: `container` + a single `fun onAction(action: {Feature}ScreenAction)`, plus, until Paging ships `asState()`, one `Flow<PagingData<T>>` built with `cachedIn(viewModelScope)`.
- Loading an `Either` into state goes through `asyncLoad(request, onError, reducer)` and `AsyncResult` inside `subIntent { }` (`HomeViewModel`).
- One-off events (snackbars, navigation requests) go through the Orbit side-effect type `{Feature}ScreenSideEffect`, not through state.
- Use `Nothing` as the side-effect type when the screen has none.

### Naming Conventions

#### Classes & Files

- **ViewModels**: `{Feature}ViewModel`, or `{Screen}ViewModel` in a per-screen subpackage (`HomeViewModel`, `AppearanceViewModel`). State, action and side-effect types take the same prefix.
- **States**: `{Feature}ScreenState`.
- **Actions**: `{Feature}ScreenAction` (sealed interface, entries `On{Something}`; older `Refresh` / `Update…` entries are legacy, new ones use `On…`).
- **Side effects**: `{Feature}ScreenSideEffect`.
- **Use Cases**: `{Verb}{Noun}UseCase` — the class itself, no interface or `Default` prefix.
- **Repositories**: `{Noun}Repository`.
- **Navigation keys**: `{Feature}Route` and `{Feature}{Screen}Route` (`PreferenceHistoryRoute`), in `com.xbot.<feature>.navigation` of the feature's `api`.
- **Koin modules**: `{Feature}FeatureModule` (DSL `val`, in `impl`), `{Feature}StateModule` / `DomainModule` / `DataModule` (annotated classes).

#### Navigation Callbacks

- **Naming**: Use `on[Target]Click` pattern (e.g., `onScheduleClick`, `onReleaseClick`, `onBackClick`, `onPreferenceClick`). Name the target, not the layout role (`onPreferenceClick`, not `onDetailClick`).
- **Lifecycle Protection**: All navigation callbacks must be wrapped with `dropUnlessResumed` using the custom extension.
- **Extensions**: Navigation into another feature goes through the `navigateTo…()` helpers of that feature's `api` (e.g., `navigator.navigateToSchedule()`). A feature's own DI module may call `navigate` / `replace` for its own keys.

**Example:**
```kotlin
// In <Feature>FeatureModule.kt
navigation<HomeRoute> {
    val navigator = LocalNavigator.current
    val lifecycleOwner = LocalLifecycleOwner.current
    FeedPane(
        onScheduleClick = lifecycleOwner.dropUnlessResumed {
            navigator.navigateToSchedule()
        },
        // For callbacks with parameters:
        onReleaseClick = { releaseId ->
            lifecycleOwner.dropUnlessResumed {
                navigator.navigateToTitle(releaseId)
            }.invoke()
        }
    )
}
```

#### Composables

1. **Stateful Screen (Root)**: Named `{Screen}Pane` when its nav entry uses list-detail or supporting-pane metadata (or lays out panes itself, like `TitleDetailsPane`), otherwise `{Screen}Screen` (dialogs and single entries: `LoginScreen`, `PlayerScreen`, `FavoriteScreen`).
    * Carries `@TrackScreen` (it records nothing until Kotzilla supports Kotlin 2.5, see Rules).
    * Accepts `ViewModel` (via `koinViewModel()`) as a defaulted parameter.
    * Collects state with Orbit's `viewModel.collectAsState()` and side effects with `viewModel.collectSideEffect { }`.
    * Receives navigation callbacks; never touches `Navigator` directly.
    * Passes data to the stateless content composable.
2. **Stateless Content**: Named after its root plus `Content` (`FeedPane` → `FeedPaneContent`, `LoginScreen` → `LoginScreenContent`), `private`.
    * Accepts `state`, `onAction` lambda, and specific event callbacks.
    * No ViewModel usage.
    * Preview friendly (`@AnilibertyPreview`, fixtures from `:shared:core:test-fixtures`).
3. **Adaptive layout decisions are made by the caller.** Screens do not read layout locals such as `LocalIsSinglePane` to decide what to render; the nav entry computes the value (e.g., `selectedRoute = if (isSinglePane) null else …`) and passes it in.
4. **Parameter order** follows the Compose API guidelines: required parameters, then `modifier: Modifier = Modifier`, then optional parameters, then trailing content lambda. Existing roots that start with `modifier` and end with an event lambda are baselined legacy: don't copy them.
5. **Lazy lists**: provide `key` and `contentType` for items. Spacing between groups belongs to the group header/item, not to `Spacer` items between groups (a single trailing `Spacer` is fine).

**Example** (the target shape; the real `AppearancePane` predates it):
```kotlin
// Stateful
@TrackScreen
@Composable
internal fun AppearancePane(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppearanceViewModel = koinViewModel()
) {
    val state by viewModel.collectAsState()
    AppearancePaneContent(
        state = state,
        onAction = viewModel::onAction,
        onBackClick = onBackClick,
        modifier = modifier
    )
}

// Stateless
@Composable
private fun AppearancePaneContent(
    state: AppearanceScreenState,
    onAction: (AppearanceScreenAction) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) { ... }
```

### Dependency Injection (Koin)

Two styles, by layer:

- **`:shared:*` modules (domain, data, network, state)** use the **Koin compiler plugin with annotations**:
    - One `@Module @Configuration @ComponentScan("com.xbot.<package>") class <Name>Module` per module, in a `di` package. `@Configuration` makes it auto-included by `@KoinApplication`.
    - Classes are annotated directly: `@Factory` (use cases), `@Singleton` (repositories, clients), `@KoinViewModel` (ViewModels).
    - Apply `alias(libs.plugins.koin.compiler)`. Compile safety is the plugin's default; only `:shared-ui` turns it off for now.
- **`:shared-ui:feature:*:impl` modules** use the **Koin DSL**:
    - `val <feature>FeatureModule = module { ... }` in `di/<Feature>FeatureModule.kt`.
    - Registers back-stack keys via `polymorphic<NavKey> { subclass(...) }` and screens via `navigation<Key>(metadata = ...) { ... }`.
    - Must be added to `modules(...)` in `shared-ui/.../sharedapp/di/StartKoin.kt`.

### Navigation (Navigation 3)

- Type-safe keys defined in `:api` modules; serializable data classes/objects.
- `Navigator` (`LocalNavigator.current`) abstracts all navigation; screens receive callbacks, nav entries call the navigator.
- **External links** are `ExternalUriNavKey`s and go through the navigator like any other destination; `AnilibertyNavigator` opens the URI instead of pushing it.
- **Only keys that can end up on the back stack** are registered in `polymorphic<NavKey>`. `ExternalUriNavKey`s never reach the back stack and must not be registered.
- Keys with `requiresLogin = true` are redirected to `LoginRoute(returnTo = key)` by the navigation interceptor in the app shell.
- Adaptive layouts use scene strategies in entry `metadata` (`ListDetailSceneStrategy`, `SupportingPaneSceneStrategy`, `DialogSceneStrategy`).

### Code Style

Tools check part of this: ktlint 2.0 (`android_studio`, `.editorconfig`), detekt with compose-rules (`config/detekt`) and the compiler (Kotlin 2.5 warns about dropped results and mismatched destructuring). Every file a change touches passes all three with no new baseline entry, no unexplained suppression and no new compiler warning; whatever detekt reports in a touched file is fixed, even if it predates the change. A refactor that changes a baselined signature fixes the findings it surfaces instead of re-baselining. The rules below also cover what the tools can't see.

**Kotlin**

- **Visibility**: `private` for file-local, `internal` for module-local, `public` only for what another module uses. Repository implementations and helpers are `internal`; in a feature `impl` only `val <feature>FeatureModule` is public. Use cases and ViewModels are public because other modules inject them; a use case also carries `@HiddenFromObjC`.
- **Formatting** is ktlint's: run `./gradlew ktlintFormat`, never hand-format against it. Lines stay within 100 columns, comments included (ktlint skips comment-only lines). No trailing commas. Every file ends with a single newline.
- **Imports**: explicit and used; an import alias only on a real name clash.
- **Naming**: `const val` and other deeply immutable top-level values are `SCREAMING_SNAKE_CASE`, except Compose tokens (`Dp`, `Color`, `TextUnit`, shapes), which are `PascalCase` (`ReleaseItemContainerHeight`). A `@Composable` that emits UI is a `PascalCase` noun; one that returns a value is `camelCase` (`rememberX()`, `XDefaults.colors()`, `release.localizedName()`).
- A function whose block body is a single `return` uses an expression body instead.
- **No new `!!`**: use `?:`, `requireNotNull(value) { "…" }`, or make the value non-null in the model. No tool reports `!!`; the existing ones are legacy.
- **Destructuring** only for data classes of the project, under their property names. For `Pair` and `Map.Entry` read `first` / `second` or use `(key, value)`; never destructure a `List` (the build runs `-Xname-based-destructuring=name-mismatch`).
- **Results**: don't drop a value the compiler reports as unused; discard one on purpose with `val _ = …`.
- **State with a read-only view** uses an explicit backing field (`val state: StateFlow<T>` with `field = MutableStateFlow(…)`), not a private `_state` twin (the fakes in test-fixtures are legacy).
- **Coroutines**: no `GlobalScope`, `runBlocking` or hard-coded `Dispatchers.*` in shared code; inject `DispatcherProvider`. ViewModels do their work in Orbit's `intent { }` / `subIntent { }`.
- **Errors** cross layers as `Either<AppError, T>`, built with `either { }` and `bind()`. An expected failure is never thrown. Wrap a throwing call in Arrow's `Either.catch { }`, which rethrows `CancellationException`. A raw `catch (e: Exception)` belongs only at a boundary (paging source, converter factory), rethrows `CancellationException` first and carries `@Suppress("TooGenericExceptionCaught")` with the reason. No `runCatching` around suspending calls.
- **No `println`**: log with Kermit (see Development Notes).
- **Comments** only for a non-obvious hack, workaround or ordering constraint: one line within 100 columns, a workaround as `// Workaround: <library and version>: <issue or symptom>`. No KDoc on DTOs, APIs or plain classes. No `TODO` / `FIXME`, build scripts included (detekt only sees `TODO:` in sources).
- **`@Suppress`** sits on the smallest declaration and names only the rules it needs (a ktlint rule and its detekt twin may go together), with the reason next to it. No new `INVISIBLE_REFERENCE` / `INVISIBLE_MEMBER` suppressions: Kotlin 2.5 calls their behaviour unspecified.

**Compose** (with "Composables" above)

- **Signatures**: required parameters, `modifier: Modifier = Modifier`, optional parameters, trailing content lambda. An event lambda (`onClick`, `onValueChange`) is never the trailing parameter, and event lambdas are named in the present tense (`onClick`, not `onClicked`).
- **`modifier`** is applied once, first in the chain, to the root layout; children start from `Modifier`.
- No `Modifier.composed { }`: write a `Modifier.Node` element.
- Primitive state uses `mutableIntStateOf` / `mutableFloatStateOf` / `mutableLongStateOf`. A lambda used inside `LaunchedEffect` or `DisposableEffect` goes through `rememberUpdatedState`.
- **A new `CompositionLocal`** is a design decision: pass a parameter instead, or add it to `CompositionLocalAllowlist` in `config/detekt/detekt.yml` and say why in the change.
- Strings come from `Res`, icons from `AnilibertyIcons`, colors, typography and shapes from `MaterialTheme` under `AnilibertyTheme`. A screen has no hard-coded user-visible text (content descriptions included) and no raw colors, except black/white scrims over video and literals in previews.
- **Strings** go into both `values/strings.xml` and `values-ru/strings.xml` of `:shared-ui:resource`, as `snake_case` keys prefixed by their area (`tab_…`, `label_…`, `preference_<screen>_…`).
- **Language-dependent text** uses the `@Composable` formatter overloads, which read `LocalAppLanguage`; outside composition a `Locale` is passed explicitly. Never `Locale.current` or `LocaleList.current`.
- Use the current Material 3 APIs: the `SliderState` / `RangeSliderState` overloads, and `ListItem(onClick, …) { headline }` where the headline is the trailing lambda. A deprecation warning in a touched file is fixed, not ignored.
- **Previews**: `@AnilibertyPreview` on a `private` function named `<Root>Preview`; the annotation already wraps the theme, shimmer and a `Surface`, so a preview never wraps itself. Domain data comes from fixtures in `:shared:core:test-fixtures`.

**Data and network**

- Every DTO property has an explicit `@SerialName`; a network enum carries `@Serializable(with = …)` via `EnumSerializer.create()`, so an unknown value decodes to `null`.
- An API is created only through its KSP-generated `ktorfit.create<Name>Api()`; `ktorfit.create<T>()` needs the Ktorfit compiler plugin, which is off.
- A new or changed repository method is mirrored in its fake in `:shared:core:test-fixtures`.

**Build scripts**

- A module's build file holds its plugins, targets, dependencies and the settings and tasks unique to it; anything two modules share goes to `build-logic/convention`.
- Plugin order: `android.multiplatform.library`, `aniliberty.kotlin.multiplatform`, then `kotlin.serialization` / `kotlin.ksp` / `ktorfit`, `kotzilla`, `compose.compiler`, `compose.multiplatform`, `koin.compiler`.
- Library and plugin versions live only in `gradle/libs.versions.toml`; the build JDK in `ANILIBERTY_JDK` and the desktop runtime JDK (25) in `jvm-app`; the app version (`1.0.0`) is bumped in `android-app`, `jvm-app` and the `kotzilla { }` block of `shared-ui` together.

**Before a change is done**: `./gradlew ktlintFormat ktlintCheck :detekt` passes, and every touched module compiles: `:<module>:compileKotlinJvm`, plus `:<module>:compileAndroidMain` or `:<module>:compileKotlinIosSimulatorArm64` when its `androidMain` or `iosMain` changed; for the apps `:jvm-app:compileKotlin` and `:android-app:compileDebugKotlin`. The touched files add no compiler warnings.

## Adding Dependencies

All dependencies are declared in `gradle/libs.versions.toml` and consumed via the version catalog (`libs.*`) and type-safe project accessors (`projects.*`). Never hardcode versions directly in `build.gradle.kts`.

### build.gradle.kts Structure

Shared build logic lives in `build-logic/convention` (an included build, as in Kotogram and Now in Android): plugin classes at the top level, `internal` extensions in `com.xbot.aniliberty.convention`, `libs` typed through `DependenciesAccessors`. A module's build file keeps only its plugins, targets and dependencies.

- `aniliberty.kotlin.multiplatform` applies KMP and reacts to what the module declares; it never declares targets. It sets JDK 21, the project's compiler flags (`-Xexpect-actual-classes`, `-Xcontext-sensitive-resolution`, `-Xexplicit-context-arguments`, `-Xcollection-literals`, `-Xname-based-destructuring=name-mismatch`), the `ExperimentalObjCRefinement` opt-in, the default hierarchy plus a `nonAndroid` group (jvm + native), and `commonTest`'s kotlin-test and coroutines-test. By the plugins a module applies it also configures the Android target (namespace `com.xbot` + module path without dashes, compile SDK 37.1, min SDK), Compose (`ui-tooling-preview` in `commonMain`, `ui-tooling` on `androidRuntimeClasspath`, compiler reports with `-Pcompose.compiler.reports=true`) and Kotzilla (see below).
- `aniliberty.kotlin.jvm` (`:jvm-app`) and `aniliberty.android.application` (`:android-app`) do the same for the apps; `aniliberty.lint` (root only) wires ktlint and detekt.

```kotlin
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
    alias(libs.plugins.android.multiplatform.library)
    alias(libs.plugins.aniliberty.kotlin.multiplatform)
    // then, as needed and in this order: kotlin.serialization, kotlin.ksp, ktorfit, kotzilla,
    // compose.compiler, compose.multiplatform, koin.compiler
}

kotlin {
    android {}
    iosArm64()
    iosSimulatorArm64()
    jvm()

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    dependencies {
        // common dependencies go here
    }

    sourceSets {
        androidMain.dependencies {
            // Android-specific dependencies
        }
        iosMain.dependencies {
            // iOS-specific dependencies
        }
        jvmMain.dependencies {
            // Desktop-specific dependencies
        }
    }
}
```

Module-specific settings stay in the module: `android { androidResources { enable = true } }`, an extra `compilerOptions { optIn.add(...) }`, `compose.resources { }`, `kotzilla { versionName }`.

### Rules

- **Common dependencies** go in the top-level `@OptIn(ExperimentalKotlinGradlePluginApi::class) dependencies { }` block inside `kotlin { }`. This makes them available on all targets.
    - **Exception — modules that apply the Kotzilla plugin** (`:shared-ui` and `:shared-ui:feature:*:impl`): declare common dependencies in `sourceSets.commonMain.dependencies { }` instead. Kotzilla reads the module's dependencies when it is applied, which freezes the top-level `dependencies { }` block and fails the build with "The value for property 'implementation' ... is final".
- **Kotzilla goes right after the convention plugin, before the Compose plugins.** Kotzilla 3.0.1's compiler plugin crashes on Kotlin 2.5, so the convention turns `composeInstrumentation` off; Kotzilla wires that compiler plugin as soon as it sees Compose, and the convention fails the build if the Compose compiler came first. Until Kotzilla supports Kotlin 2.5, `@TrackScreen` and nav3 screen tracking record nothing; Koin resolutions, crashes, startup and the R8 mapping upload still work.
- **Platform-specific dependencies** go in the corresponding `sourceSets` block:
    - `androidMain.dependencies { }` — Android only (e.g., OkHttp, Brotli decoder, AndroidContextProvider)
    - `iosMain.dependencies { }` — iOS only (e.g., `ktor-client-darwin`)
    - `jvmMain.dependencies { }` — Desktop only (e.g., `ktor-client-cio`)
- **Ktor engine** is always platform-specific (`:shared:core:network`): `okhttp` for Android, `darwin` for iOS, `cio` for JVM. Never add an engine to common dependencies. The client is built through `createPlatformHttpClient` (expect/actual), which wires certificate pinning into each engine's TLS hook.
- Use `api(...)` only when the dependency's types appear in the module's public API (e.g., `data` exposes `domain` repository interfaces), or when Koin compile safety at the graph entry (`:shared-ui`) must resolve a type of a binding (DataStore in `:shared:core:data`); otherwise `implementation(...)`.
- When adding a new library, always add its version to `[versions]` and its coordinates to `[libraries]` in `libs.versions.toml` first, following the existing grouping structure. A Gradle plugin that build-logic configures also gets a `[libraries]` entry under "Gradle plugins, for build-logic" and a `compileOnly` there, and keeps its `apply false` in the root `build.gradle.kts`.

## Configuration

### Key Versions (`gradle/libs.versions.toml` is authoritative)

- **Kotlin**: 2.5.0 (KSP 2.3.15)
- **Gradle**: 9.9.4
- **Compose Multiplatform**: 1.13.0 (Material 3 1.13.0, adaptive 1.3.0)
- **Android Gradle Plugin**: 9.5.3
- **Navigation 3**: runtime 1.2.2, UI 1.2.0
- **Koin**: 4.2.2 (compiler plugin 1.3.0-Beta1, the first with Kotlin 2.5 support)
- **Orbit MVI**: 12.0.1
- **Ktor**: 3.6.2
- **Ktorfit**: 2.7.5 (its compiler plugin is off: it only serves `create<T>()`, which the project does not use)
- **Coil**: 3.7.0
- **Kotzilla**: 3.0.1 (Compose instrumentation off, see Rules)
- **ktlint**: 2.0.0, **detekt**: 2.0.0-alpha.8 with compose-rules 0.7.0
- **Android SDK**: compile 37.1, target 37, min 24
- **JDK**: 21 for the build and every library; the desktop app runs and packages on JetBrains Runtime 25
- **iOS deployment target**: 18.0

### API Configuration

- **Base URL**: `https://aniliberty.top/api/v1/` is only the canonical address Ktorfit is built with. `EndpointRouting` sends every `/api/v1/` request to the active mirror, and image paths resolve against `Endpoints.images` (`ImageUrlProvider`).
- **Mirrors come from a signed remote config** (`com.xbot.network.endpoint`), resolved in this order: the last state in DataStore (so a cold start never waits), then `EndpointConfig.Bundled`, then `remote-config/endpoints.json` from `main` (raw.githubusercontent, then jsDelivr) refreshed in the background every 6 h, plus `available_api_endpoints` from `app/status`. A connection failure moves API calls to the next mirror, inside the same retry for idempotent methods. The bearer token goes only to hosts listed in the config.
- **Changing URLs**: edit `remote-config/endpoints.payload.json`, run `remote-config/sign.sh` (ECDSA P-256; the private key lives outside the repo, in `~/.config/anilibria-refresh/endpoints-signing-key.pem`), commit both files to `main`. Apps pick it up within the refresh interval; jsDelivr may serve the old copy for up to 12 h. Only a newer `issued_at` is accepted, and the config allows HTTPS origins only.
- **When the bundled defaults change**, re-sign and copy the new `issued_at` into `EndpointConfig.Bundled`; `PublishedEndpointConfigTest` fails until the two match.
- **Rotating the key**: add the new public key to `TrustedEndpointKeys` under a new `key_id`, ship that app version, then sign with the new key (`ENDPOINTS_KEY_ID`, `ENDPOINTS_SIGNING_KEY`) and drop the old entry later.
- **Certificate pinning** (`com.xbot.network.security`): root-CA SPKI pins sit in the `pinning` block of the same signed config (`mode` is `off`, `report` or `enforce`; `expires_at`; `pin_sets`), with `BundledPinning` as the default.
    - Pins are checked on top of OS validation, against the chain the OS validated up to its anchor: Android through an OkHttp network interceptor (`X509TrustManagerExtensions`), before the request is written; iOS through Darwin `handleChallenge` after `SecTrustEvaluateWithError`. Desktop (CIO) is not pinned, because its trust hook never sees the host.
    - Pin only root keys, never leaf or intermediate certificates: Cloudflare and Let's Encrypt rotate those without notice. A mismatch in `enforce` raises `ErrorCode.INSECURE_CONNECTION`, which is never retried and never switches mirrors. `report` only logs to Kotzilla. After `expires_at` pinning switches itself off, so an app that never got a newer config cannot brick itself.
    - GitHub and jsDelivr are deliberately not pinned: the config's signature protects them, and they are the channel for fixing pins without a release.
    - Before switching to `enforce` or after the backend changes CA, run `remote-config/pins.py --check`: it confirms every pinned host's live chain reaches a pinned key. Get new pins with `remote-config/pins.py`, which reads the OS root store, never what a server sends.

## Build & Run

- **Android**: `./gradlew :android-app:assembleDebug`
- **Desktop**: `./gradlew :jvm-app:run`. Release: `./gradlew :jvm-app:runReleaseDistributable` or `:jvm-app:packageReleaseDmg`. The release build obfuscates with ProGuard (rules in `jvm-app/compose-desktop.pro`, mapping in `jvm-app/build/proguard/mapping.txt`) and ships a JDK 25 AOT cache recorded by a training run: the packaged app starts with `-Dcompose.aot.training-run=true` and quits by itself after 10 s, so packaging needs a display. The window uses the experimental `androidx.compose.ui.window.v2` API.
- **iOS**: Standard Xcode build workflow. The `Compile Kotlin Framework` phase runs `./gradlew :shared-ui:embedAndSignAppleFrameworkForXcode`; for a Kotlin-only check use `./gradlew :shared-ui:linkDebugFrameworkIosSimulatorArm64`. See `ios-app/AGENTS.md`.
- **Quick compile check of one module**: `./gradlew :<module path>:compileKotlinJvm`.

### Formatting & static analysis

- **Format**: `./gradlew ktlintFormat` — ktlint 2.0 from its CLI (`android_studio` style, rules in `.editorconfig`). Run it before committing; `ktlintCheck` verifies. Spotless returns once it supports ktlint 2 (diffplug/spotless#3207).
- **Static analysis**: `./gradlew :detekt` — one root-level run over every module's `src/` with the compose-rules plugin, config in `config/detekt/detekt.yml`. A new `CompositionLocal` is added to `CompositionLocalAllowlist` there on purpose, never silenced.
- **Baseline**: existing detekt findings live in the single `config/detekt/baseline.xml`. Fix new findings instead of re-baselining; regenerate with `./gradlew :detektBaseline` only when deliberately accepting debt.
- Suppress a ktlint rule locally with `@Suppress("ktlint:standard:<rule>")` and a comment saying why (e.g. Swift-facing `MainViewController`, KMP actual files named after their common file).

## Development Notes

- **Multiplatform Resources**: Use `Res` object from `:shared-ui:resource` for strings/images.
- **Image Loading**: Use `PosterImage` component (wraps Coil).
- **Icons**: Use `AnilibertyIcons` from `:shared-ui:design-system:icons` (Material Symbols Rounded; brand logos from Simple Icons). Do not add `material-icons-extended`.
- **Design System**: Strict usage of `AnilibertyTheme` and components in `:shared-ui:design-system:*`. Horizontal screen margins come from `LocalMargins`.
- **Storage** (`:shared:core:data`): three files, never one. `settings.preferences_pb` holds user settings, `endpoints.preferences_pb` the signed mirror state, and the session token goes through `SecureTokenStore` only: `EncryptedTokenStore` on Android (DataStore + `datastore-tink` `AeadSerializer`, key in Android Keystore), `KeychainTokenStore` on iOS (`AfterFirstUnlockThisDeviceOnly`) and `KeyringTokenStore` on desktop (java-keyring; without a keyring the session lasts until the app quits). An unreadable session means signed out, never a crash. Android excludes `session.pb` and `session_keyset.xml` from backups (`res/xml/backup_rules.xml`, `data_extraction_rules.xml`): rename them in both places. Files live in `filesDir` (Android), Application Support (iOS) and the per-OS app data dir (desktop). Nobody has installed the app yet, so storage changes ship without data migration.
- **Logging**: Use Kermit's static logger directly — `Logger.withTag("<Area>").i { … }` / `.e(throwable) { … }`. There is no logger abstraction and nothing to inject. Error-level logs are forwarded to Kotzilla by `KotzillaLogWriter` (app shell, registered in `initKoin` via `monitoring { }`), so report unexpected failures with `Logger.e`. New sinks (e.g. Crashlytics) are added as another `LogWriter` there. Never log tokens, credentials or personal data.
- **Error Handling**: one `AppError` class in `:shared:common` carrying an `ErrorCode` (grouped by `ErrorCategory`), returned as `Either<AppError, T>` from use cases. Every layer passes it through as is; branch on `error.code` / `error.category` / `error.isRetryable`, never wrap or re-map it.
    - Only `:shared:core:network` creates errors from failures (`client/AppErrorMapping.kt`): status, backend `code`, `message`/`error`, 422 `errors{}` → `fieldErrors`, `Retry-After` → `retryAfter`. Other layers create one directly when needed (`AppError(ErrorCode.NOT_IMPLEMENTED)`).
    - A new backend business code is a new `ErrorCode` entry named exactly like the backend `code`; unknown codes arrive as `BUSINESS_RULE_VIOLATED` with `serverCode` set.
    - `:shared-ui:formatters` (`Throwable.localizedMessage()`) owns user-facing text: own strings per code, the backend `message` only for validation, credentials and business codes.
    - Retries, timeouts and auth live in `client/AnilibertyHttpClient.kt` + `client/NetworkRetry.kt`: only idempotent methods are retried, on 408/502-504/52x, short `Retry-After` 429s and connection failures. Do not add ad-hoc retry loops elsewhere.
