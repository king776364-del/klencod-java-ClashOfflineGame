# Mythvale Outpost (ClashOfflineGame)

A native Java Android village strategy prototype. All gameplay runs on-device; it uses a custom Canvas renderer and Android framework widgets, with no third-party runtime dependencies, network permission, or copied branded game art.

## Project requirements

- Android Gradle Plugin 8.7.3; included Gradle Wrapper uses Gradle 8.9.
- JDK 17 for Android Gradle Plugin 8.x.
- Android SDK Platform 35 and Build Tools installed.
- Minimum Android API 23; compile/target API 35.

Open this directory in KlenCode IDE (or Android Studio) and allow Gradle sync. Or from this directory run `./gradlew assembleDebug` after installing Android SDK Platform 35 and Build Tools. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Included gameplay

- One `MainActivity` with a hand-drawn, scrollable/zoomable 24×24 isometric-like village canvas. Tap the building buttons, then tap a vacant tile to place a Town Hall, Gold Mine, Elixir Collector, Dark Drill, Storage, Camp, Cannon, Tower, or Wall. Drag to pan and pinch to zoom.
- Five persisted resources (gold, purple elixir, dark elixir, gems, and Shaddat/UC), each initially granted 5,000. Mines, collectors, and drills provide modest elapsed-time production, capped to 12 hours on resume.
- Warriors, Archers, and Giants can be recruited; the local raid simulator selects an opponent from `app/src/main/assets/opponents.json`, computes damage/loss/rewards, and persists results without contacting a server.
- A locally generated 8-digit player ID is shown in the profile/shop and can be copied. Shop price points ($1/$2/$5/$10) are informational only.
- `SoundManager` uses a short system tone as an optional sound fallback; there are no sound files or binary art assets.

## Shop / Jaib integration safety

No payment SDK, checkout, or payment-completion path is implemented. The app does **not** claim a payment was made. Only after obtaining Jaib's official integration instructions, set `jaib_uri_template` (which may include `{player_id}`) and optionally `jaib_package` in `app/src/main/res/values/strings.xml`. The package is intentionally blank; no package name, deep-link scheme, endpoint, or payment recipient is guessed. If the URI is blank, invalid, or no handler is installed, the fallback copies the ID and displays manual-transfer instructions. Verify the provider's URL and package signature before release. Launching a configured URI is only a handoff, not proof of payment; any verified server-side receipt and fulfillment flow must be implemented separately.

## Optional Firebase / Google services (disabled scaffold)

Google Sign-In and Firebase are deliberately **not enabled**: `CloudIntegration.java` is a compile-safe seam with both feature flags false; this project has no Google/Firebase libraries, Google Services Gradle plugin, or network permission, and remains compile-safe/offline. A future Google Sign-In/Firebase implementation requires the app owner's OAuth/Firebase setup and explicit dependencies; for Firebase:

1. Create a Firebase project under the app owner's account and register Android package `com.example.clashoffline` (or change `applicationId` and register the exact new value).
2. Download the real `google-services.json` from Firebase Console. Store it at `app/google-services.json` locally; never commit it, publish it, or include production credentials in a shared ZIP/repository. Add it to `.gitignore` first.
3. Review Firebase's current Android setup documentation, choose only needed Firebase BoM modules, add the Google Services plugin and dependency configuration explicitly, and implement a consent/privacy/security review. Configure API-key restrictions and production signing/package identities.
4. Do not copy a sample JSON with placeholder credentials into `app/` and do not treat Firebase client configuration as authorization or a secret. Firebase client apps require correctly configured Security Rules and server-side validation for any economy or purchase claims.

`app/google-services.json.example` is a placeholder reference only; it is not consumed by Gradle. Replace it with the real Firebase Console file as `app/google-services.json` only when adding the official Firebase plugins and dependencies. See `firebase/README.md` for the intentionally disabled scaffold note.

## Persistence and limitations

SharedPreferences stores the local profile, building placements, troop counts, and resource balances. This is a prototype economy: placement is single-tile, raid results are simulated, and there is no multiplayer, cloud sync, real-money purchase, or server validation. Clearing app data resets the local profile. All art is original primitive/vector-like Canvas drawing; no Clash of Clans trademark assets are used.
