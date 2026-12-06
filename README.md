# Madii — Android (Dusk · liquid glass)

Complete app: auth, profiles + editing, feed, image/video posts, likes / comments / reposts,
follow graph, search + discovery, real-time messaging, notifications, settings + privacy.

## Run it
1. Android Studio (Ladybug+), JDK 17. Open this folder and sync.
2. Firebase console → project → add Android app `com.madii.app` → replace `app/google-services.json`
   (the bundled one is a placeholder so the project compiles; sign-in won't work until you swap it).
3. Enable **Authentication → Email/Password**, **Firestore**, **Storage**.
4. Deploy the rules and indexes (or paste them in the console):
       firebase deploy --only firestore:rules,firestore:indexes,storage
   (`firestore.rules`, `firestore.indexes.json`, `storage.rules`)
5. Run on a device/emulator (API 26+). Blur works best on API 31+.

## Architecture
Compose screens → ViewModels (StateFlow UI state) → repository interfaces → Firestore (source of truth)
+ Room (offline cache for users and the first feed page). Hilt wires it all; Navigation Compose uses
type-safe routes. Retrofit/OkHttp are configured for server-side extras (link previews, moderation, push tokens).

## Icons & system surfaces
- Adaptive launcher icon (+ themed/monochrome for Android 13) — `res/drawable/ic_launcher_*`, `res/mipmap-anydpi-v26`
- Splash screen using the `ii` mark — `ic_splash`, `Theme.Madii.Starting`
- Notification small icon — `ic_stat_madii`, channel "Activity"
- Launcher long-press shortcut "New post" — `res/xml/shortcuts.xml`

## Known limits (by design, no backend functions)
- Privacy is enforced in the app (feed queries + profile gating), not by security rules.
- Denormalized names/photos on old posts don't update after a profile edit.
- Deleting a post leaves its comments subcollection (needs a Cloud Function to cascade).
- Notifications show while the process is alive; add FCM + a Cloud Function for killed-app delivery.
- Following feed covers you + 30 followed accounts per query (Firestore `in` limit).
