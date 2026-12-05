# Diamond — Dynamic Island for Android

An Android Dynamic-Island-style pill overlay with an owl theme, plus 365 features
spanning notifications, lock screen, control panel, gestures, widgets, themes, privacy,
media, calls, health, automation and more.

## Build

Requires Android Studio (Hedgehog+) with JDK 17 and Android SDK 34.

```bash
# In Android Studio: File → Open → this folder, then Run 'app'
```

Or via command line (with SDK installed):

```bash
./gradlew assembleDebug
```

## Modules

- `:app` — application, navigation, onboarding
- `:core:ui` — theme tokens, `PillState`, animations
- `:core:data` — Room DB, DataStore settings, Hilt modules
- `:feature:pill` — overlay service + pill composables
- `:feature:notifications` — notification listener + stacked list
- `:feature:auth` — PIN/biometric unlock
- (18 more feature modules scaffolded for the remaining feature groups)

## Status

Phase 1 (MVP) scaffolded: pill overlay, charging/music/call/timer pills, notification
listener, PIN unlock, theming, settings store. Phases 2–5 are scaffolded as modules
and tracked in the plan artifact.

## Permissions

Overlay, notification listener, phone state, usage stats, location, camera, mic, POST_NOTIFICATIONS.
See the plan for the full privacy commitments.