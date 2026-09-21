# AGENTS.md

Android food-diary app (дневник питания). Single `:app` module, Kotlin + Jetpack Compose (Material3), package root `com.example.fooddiary`. Hilt + Room via KSP, Retrofit + kotlinx-serialization (OpenFoodFacts API), Navigation Compose, Coroutines.

Product spec (ТЗ) is external. This file records spec-vs-code status so unimplemented spec features aren't mistaken for bugs. Version policy: versions may be newer than the ТЗ (SDK, Retrofit, etc.) — that's fine as long as the build works and dependencies don't conflict; do not downgrade just to match the ТЗ.

## Build & verify (Windows host)
- Use `gradlew.bat`, not `./gradlew`. Gradle 8.13, AGP 8.13.2, Kotlin 2.3.21, JVM target 11, minSdk 27.
- This shell has no `java` on PATH / `JAVA_HOME`; set it to Android Studio's bundled JBR first: `$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"`.
- compileSdk/targetSdk = 36 (the ТЗ says API 34) — see version policy above.
- Compile check: `gradlew.bat :app:assembleDebug` (or `:app:compileDebugKotlin` for a faster Kotlin-only check).
- Unit tests: `gradlew.bat :app:testDebugUnitTest`. Only template `ExampleUnitTest` / `ExampleInstrumentedTest` exist — no real test suite.
- Lint: `gradlew.bat :app:lintDebug`.
- Building requires the Android SDK (`local.properties` is machine-specific and gitignored); without it Gradle fails.

## Architecture
- MVVM: `ui/<feature>/<Feature>Screen.kt` + `<Feature>ViewModel.kt`. ViewModels are `@HiltViewModel` and expose an immutable `StateFlow` built from `MutableStateFlow` + `asStateFlow()` + `update { it.copy(...) }` (pattern used by every ViewModel).
- `data/` splits into `local/` (Room: `FoodDiaryDatabase`, `MealDao`, `MealEntity`) and `remote/` (Retrofit service + `@Serializable` DTOs). `data/MealRepository.kt` is the single entrypoint consumed by ViewModels.
- Hilt modules: `data/DatabaseModule.kt` (Room DB `"food_diary.db"`, version 1, `exportSchema = false`, no migrations — schema changes need a migration or a fresh install) and `data/NetworkModule.kt` (Retrofit base URL `https://world.openfoodfacts.org/`).
- `NetworkModule` defines no OkHttp client: `okhttp-logging` is declared in the catalog and on the classpath but never wired in. Timeouts/logging need a new `@Provides OkHttpClient`.
- Add new dependencies via `gradle/libs.versions.toml` (version catalog); repos are locked to google()/mavenCentral (`FAIL_ON_PROJECT_REPOS`).

## Navigation (hard to guess)
- Routes are hardcoded string literals in `MainActivity.kt`: a nested top-level graph `"main_graph"` holding `"calendar"` and `"timeline"`, plus sibling destinations `"add_meal?date={date}"`, `"day_detail/{date}"`, `"search"`. No route constants exist.
- The bottom `NavigationBar` (Календарь/Хронология) is shown only for top-level destinations (`topLevelDestinations` in `MainActivity.kt`) and hidden on detail screens. Tab switching uses the standard `popUpTo(findStartDestination()) { saveState = true }` + `restoreState` pattern.
- Screen-to-screen data goes through Navigation `savedStateHandle`, not nav arguments: the search screen writes results to `previousBackStackEntry.savedStateHandle` under keys `product_name`, `product_brand`, `product_calories`, `product_image`, and receives its query via key `search_query`. Keep this pattern when wiring new screens.

## Data conventions
- Dates are plain strings `"yyyy-MM-dd"` (e.g. `"2026-05-19"`); meal `time` is `"HH:mm"`; `MealEntity.calories` is `String?` on purpose. Keep these types; don't "improve" them to date/calorie types without a broader plan.
- `MealRepository.searchProducts` catches all exceptions and returns `emptyList()` — a network failure is indistinguishable from "no results", and the `error` branch in `SearchViewModel` never fires for API failures. Don't assume this call throws.

## ТЗ feature status
Implemented:
- Screen 1 Calendar: month grid with prev/next navigation, dot markers under days with meals, FAB "+".
- Screen 2 Add/Edit: date (defaults from calendar) and time (defaults to current time) as plain text fields, meal name with search button, save. Product selection back-fills the form.
- Screen 3 Search: query field, result list (name, brand, kcal), selection returns to the form.
- Screen 5 Day detail: dedicated screen (not BottomSheet) — date header, meal list, FAB "+", long-press → selection mode with delete (🗑).
- Bottom navigation bar switching between Календарь and Хронология (hidden on detail screens).
- Screen 4 Хронология: `ui/timeline/` — meals grouped by date (`date ASC, time ASC`), auto-scrolls to the "Сегодня" section on first open.

Not implemented (ТЗ items — absence is expected, don't treat as bugs):
- DatePicker for the date field and TimePicker for the time field.
- Photo attachment (gallery/camera): no picker/camera code, nothing saved to internal storage. `MealEntity.imageUrl` only stores a network URL string; a local file-path field would need to be added.
- Coil is a declared dependency but used nowhere (no `AsyncImage`/`rememberAsyncImagePainter` in `app/src`). Search result rows also lack the ТЗ-required thumbnail image.

## Requirements to honor (ТЗ)
- User-facing strings belong in `res/values/strings.xml` (currently only `app_name` is there; screens hardcode Russian text inline — new strings should go to `strings.xml`).
- Interactive elements need `contentDescription` for accessibility (currently missing; icon buttons render emoji `Text`).
- Comments and UI copy are Russian. Match that.
- Retrofit is 3.0.0 (catalog; ТЗ says 2.x) — API/package `com.squareup.retrofit2` is unchanged; see version policy above.

## Leftovers
- `MainActivity.kt` carries template debris: unused `Greeting`/`GreetingPreview` composables and a stray `android.R.attr.query` import (`CalendarScreen.kt` has a similar stray `android.R.attr.fontWeight` import). Safe to leave or delete.