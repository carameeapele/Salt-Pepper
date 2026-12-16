# Salt&Pepper

This is a Kotlin Multiplatform project targeting Android, iOS.

* [/composeApp](./composeApp/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
  - [commonMain](./composeApp/src/commonMain/kotlin) is for code that’s common for all targets.
  - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
    For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
    the [iosMain](./composeApp/src/iosMain/kotlin) folder would be the right place for such calls.
    Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./composeApp/src/jvmMain/kotlin)
    folder is the appropriate location.

* [/iosApp](./iosApp/iosApp) contains iOS applications. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

### Shared Drawable Icons

`SaltPepperIcons` in `core/ui` centralizes shared drawable resources. Add assets to
`core/ui/src/commonMain/composeResources/drawable` and expose them as
`DrawableResource` properties in the catalog. Unlike Android's `@DrawableRes Int`,
this type works in shared Android and iOS code without an annotation.

Use `painterResource(SaltPepperIcons.Home)` with the `painter` overload of Compose
`Icon` or `Image`. Existing Material icons use `ImageVector` and remain separate.

### Test Accounts
ilincatestsp@yopmail.com / Parola1234
ceyaqueuvaddo-9785@yopmail.com / Parola1234

### Email-Code Authentication

The mobile app uses the deployed API at `https://getsaltpepper.fr/api` and does not
connect to Supabase directly. Both sign-in and account creation use the same flow:

1. `POST /auth/email/start` with `{"email":"user@example.com"}` sends a code.
2. `POST /auth/email/verify` with the email and received code verifies it.

The API URL is public configuration in the shared client. No Supabase keys or
local secrets file are needed by the mobile app. The verification endpoint's
response returns an access token, its lifetime, the user, and a rotating
`sp_refresh` cookie.

### Persistent Mobile Sessions

The refresh cookie is saved in Android Keystore-encrypted, non-backed-up storage
or iOS Keychain (`AfterFirstUnlockThisDeviceOnly`). Access tokens stay in memory.
On launch, splash calls `POST /auth/refresh` to restore the user and securely save
the rotated cookie before entering Main. Refreshes are serialized, with no
automatic replay of a consumed refresh token.

Main checks the session every 30 seconds while foregrounded. Checks update the
last-use timestamp and refresh access tokens near expiry. After 14 days without
foreground use, or when the cookie expires or the server rejects the session,
sign-in is required. Network failures retain the credential; startup offers a
retry. Logout calls the backend and clears local credentials even if that call
fails; failed remote revocation cannot be guaranteed until the server expires it.

The backend's `refresh_token_days` must be at least 14 to allow the requested
two-week window. Its cookie expiration is always respected, even if earlier.
The local inactivity cutoff is not a replacement for server-side enforcement.
No refreshes run in the background. Existing installs require one successful
sign-in to populate the new secure store.

### Shared Network and Data Architecture

The Android and iOS apps share the same request and repository implementation:

```text
Feature ViewModel -> Repository -> RemoteDataSource -> AppApi -> KtorAppApi -> HttpClient
```

- [`core/network`](./core/network) owns the `AppApi` contract, `KtorAppApi`,
  request/response DTOs, backend error translation, and HTTP configuration.
  Its single client uses OkHttp on Android and Darwin on iOS. Only this module
  performs HTTP requests.
- [`core/session`](./core/session) owns in-memory credentials, serialized session
  coordination, and persistent refresh credentials. Secure storage uses Android
  Keystore or iOS Keychain. It has no dependency on network or data modules;
  the network implementation supplies refresh operations to the session manager.
- [`data/authentication`](./data/authentication) owns sign-in, registration,
  restoration, logout, and observable authentication state.
- [`data/profile`](./data/profile) owns profile details, display-name changes,
  and account deletion.
- [`data/recipe`](./data/recipe) owns personal recipes, favorites, and recipe details.
- [`data/menu`](./data/menu) owns weekly menu loading, generation, and kept meals.
- [`data/application`](./data/application) remains a scaffold for future app-wide
  settings; it does not own HTTP or authentication infrastructure.

Each implemented data module declares its own Koin module, remote data source,
repository interface/implementation, and data models. Repositories map network
DTOs into their own models and expose `Result` failures without swallowing
coroutine cancellation. Local data sources should be added only when actual
local persistence or caching is needed.

The application composes `sessionModule`, `networkModule`,
`authenticationDataModule`, `profileDataModule`, `recipeDataModule`, and `menuDataModule`.
All repositories share one API client and session manager. Session rejection or
successful account deletion updates authentication state even when initiated
outside the authentication repository. HTTP clients and authentication observer
scopes are released when Koin closes.

To add an endpoint, extend `AppApi` and `KtorAppApi`, add its DTOs, then expose it
through the owning data module's remote data source and repository. Features
depend on repository contracts, never on Ktor, transport DTOs, or token storage.

### Profile Setup Preview

After registration, a skippable three-step flow collects household size, dietary
and health preferences, allergies, and preferred cuisines. From Profile, Edit
household instead opens a single vertically scrollable editor with household
members, a Monday-to-Sunday breakfast/lunch/dinner selection table (scrollable
horizontally on narrow screens), weekday cooking time, diets, allergies and goals,
kitchen equipment, and a weekly grocery budget. Time options are 15, 30, 45, 60
minutes or unlimited; budgets are 40, 60, 80, 100 EUR, no budget, or a custom whole
amount from 10 to 1,000 EUR. Changes apply immediately within the session; Done
returns to the previous screen. The registration flow remains a carousel.
The editor is a Profile navigation destination, using the shared navigation top
bar for its title and back action while keeping the Profile tab selected.

Choices are held only in memory for the current signed-in session
and reset on logout, account deletion, or a new sign-in. They are not yet sent
to the household API or used to filter recipes. Backend saving is intentionally
deferred; neither screen saves preferences to the backend yet.

### Profile Recipes

Profile loads the display name and membership date from `GET /me` and
authored/imported recipes from `GET /recipes`. Its Favorite recipes card opens a
dedicated Favorites screen, which loads `GET /recipes/favorites` and displays a
vertical list of recipe cards. Both screens have Loading, Success, and Error
states with retry, and refresh when resumed. Favorites failures do not block
Profile. Empty favorites show guidance and Browse recipes to Home; empty
personal recipes show disabled import/write actions until those features are
implemented.

### Weekly Menu

Tapping a meal card opens a dedicated recipe-details screen using authenticated
`GET /recipes/{recipe_id}`. A side dish's title opens its own recipe; empty meal
cards do not navigate. Details include ingredients, ordered preparation steps,
timing, servings, notes, and nutrition when available, with loading and retryable
error states. The API's optional `image_url` is shown above the title, with an
image-loading indicator and an explicit photo error if loading fails. Absolute
and API-relative image URLs are supported. Back returns to the menu.

Menu and Profile share `WeekDay`, `MealType`, and `MealSlot` from
`core/common/model`. These UI-independent models own backend slot values (such
as `lun_midi`), parsing, and Monday-to-Sunday meal ordering. Localized label
extensions live separately in `core/ui/util/MealLabels.kt`.
The menu repository maps backend slot strings into `MenuItem.slot: MealSlot`
for loading, generation, and keep updates. UI code uses `slot.day` and
`slot.meal` directly; invalid backend slots surface as repository failures.

Menu refreshes on resume using `GET /menu?week=YYYY-MM-DD`, with the current
week's Monday in the device's time zone. The header displays Monday through
Sunday using localized month names. `MenuScreenUiState` exposes explicit
Loading, Empty, Success, and Error stages consumed by the screen.
A missing menu or a menu with no dishes
shows **Plan my menu**; **Plan again** is available in the header's More dropdown
once dishes exist. Both call
`POST /menu/generate` with the displayed week and `refresh=true`.

Each populated meal has a **Keep** toggle backed by
`PATCH /menu/items/{slot}` with `{"locked":true}` (or `false` to release it).
The backend preserves locked meals when generating again. Failed changes keep
the previous menu visible and display an error; actions are serialized so
generation cannot race with a keep update. **Replace** is disabled pending its
implementation. The dropdown's **Household settings** action opens the existing household editor and
returns to Menu; household preferences are still session-only as described above.
Replacement and shopping-list endpoints are not implemented yet.

`SaltPepperDropdownMenu` in `core/ui/component/dropdown` accepts composable
content so screens can provide their own items or dividers.
`SaltPepperDropdownMenuItem` supports text, an optional leading drawable,
a trailing composable, enabled state, and a click action. Menu-specific actions
and dismissal are composed in `MenuActionsDropdownMenu`.

### Account Deletion

The settings icon beside the profile name opens Settings, which contains logout
and permanent account deletion with email confirmation:
`POST /me/delete/code` sends the code, then `POST /me/delete` submits the
six-digit code and `delete_created_recipes`. Both requests use the access token.
Deleting created recipes is opt-in; published video recipes remain public.
Failed requests keep the session and show an error so the user can retry.
After successful deletion, local credentials are cleared and the app returns to
the welcome screen without an additional logout request.

### Build and Run Android Application

To build and run the development version of the Android app, use the run configuration from the run widget
in your IDE’s toolbar or build it directly from the terminal:
- on macOS/Linux
  ```shell
  ./gradlew :composeApp:assembleDebug
  ```
- on Windows
  ```shell
  .\gradlew.bat :composeApp:assembleDebug
  ```

### Build and Run iOS Application

To build and run the development version of the iOS app, use the run configuration from the run widget
in your IDE’s toolbar or open the [/iosApp](./iosApp) directory in Xcode and run it from there.

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…