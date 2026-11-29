# Budget Buddy

A simple, private, offline-first budget tracker for Android.

- **Quick entry**: type a title and an amount, that's it. The keyboard can open as soon as the app starts.
- **Categories fill themselves in** on the device and learn from your corrections. Tap a category to change it.
- **Works fully offline.** Optional sync with your own free [Supabase](https://supabase.com) project keeps several devices in step.
- Current balance, grouped history with daily, monthly and yearly totals.
- Light, dark or system theme. Any currency symbol, or none.
- No ads, no tracking, no account required.

## Cloud sync (optional)

Everything the server side needs is in [`supabase/`](supabase):

| File | What it does |
| --- | --- |
| [`setup.sql`](supabase/setup.sql) | Tables, row level security and the sync function. Paste into Supabase > SQL Editor and run it. Safe to re-run. |
| [`functions/categorize/index.ts`](supabase/functions/categorize/index.ts) | Optional Edge Function that fills in missing categories with Supabase's built-in `gte-small` model (no API key needed). |

The app walks through the whole setup, with copy buttons, under
**Settings > Setup guide**. Sync is last-write-wins per transaction; the app
always reads and writes local data and syncs in the background when online.

## Building

Needs Flutter 3.47 or newer; CI uses the version pinned in
[`.github/workflows/release.yml`](.github/workflows/release.yml).

```sh
flutter build apk --release
```

Release APKs are signed with the key in `android/key.properties`. Without that
file they are left unsigned, so anyone (F-Droid included) can build them and
sign with their own key.

F-Droid builds should leave out the GitHub update checker, since F-Droid
delivers updates itself and signs APKs with its own key:

```sh
flutter build apk --release --dart-define=UPDATE_CHECKER=false
```

After changing dependencies, run `flutter clean` before a local release build:
Flutter can otherwise reuse Dart code compiled against the old versions.

## Releasing

1. Set `version:` in `pubspec.yaml`. The number after `+` is the Android
   versionCode, `major * 10000 + minor * 100 + patch`: 1.2.3 is `1.2.3+10203`.
2. Write the release notes (500 characters at most) in
   `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt`. They become
   the GitHub release notes and F-Droid's "What's new". F-Droid numbers its
   per-ABI APKs `<versionCode>1` to `<versionCode>3`, so link those names to
   the same file:
   ```sh
   cd fastlane/metadata/android/en-US/changelogs
   for n in 1 2 3; do ln -sf 10203.txt 10203$n.txt; done
   ```
3. Set the same version in `update_info.json`, so installed copies hear about it.
4. Push to `main`. CI checks the steps above, runs the tests, builds a signed
   APK and publishes a GitHub release tagged with the version (e.g. `1.2.3`).
   F-Droid picks up new tags by itself.

## F-Droid

The store listing (title, descriptions, icon, screenshots and release notes)
is in [`fastlane/metadata/android/en-US`](fastlane/metadata/android/en-US).
[`fdroid/com.rk.budgetbuddy.yml`](fdroid/com.rk.budgetbuddy.yml) is the build
recipe for [fdroiddata](https://gitlab.com/fdroid/fdroiddata). It builds one
APK per ABI and reads the Flutter version from the release workflow.

## License

Copyright (C) 2025-2026 RK

Budget Buddy is free software: you can redistribute it and/or modify it under
the terms of the GNU General Public License as published by the Free Software
Foundation, either version 3 of the License, or (at your option) any later
version. See [LICENSE](LICENSE).
