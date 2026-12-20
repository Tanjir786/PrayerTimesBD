# AWWAL (আওয়াল)

A native Android prayer-times application built with Kotlin and Jetpack Compose.

Brand name: **AWWAL**. The app launcher label is AWWAL. Prayer names use the Bengali spelling **যোহর**.

# Prayer Times BD (Android Studio starter)

A Bengali-first Android prayer-time app inspired by the supplied reference screenshot. It includes a district selector for Bangladesh, a live countdown to the end of the current waqt, sunrise/sunset, daily prayer rows, and per-prayer alarms.

## What it does now
- Live countdown: the ring shows the current waqt and ticks every second down to its end.
- Real alarms: toggling a prayer schedules an exact alarm (AlarmManager) for the start of that waqt, firing a high-priority notification with the alarm sound and vibration. Alarms chain to the next day automatically and are rescheduled after a reboot. First run needs the notification permission and the "Alarms & reminders" (exact alarm) permission allowed.
- Asr in both methods: the Asr row shows the Salafi start as the main time (and the alarm time), with the Hanafi start shown underneath.
- Remembers your choices: district and alarm toggles are saved (SharedPreferences) and survive closing the app.
- Real dates: the header shows the actual Hijri date (HijrahDate / Umm al-Qura) and Gregorian date for today — no placeholder text.
- Status-bar safe: the header respects the status-bar inset instead of running underneath it.

## Open and run
1. Install Android Studio (current stable) and Android SDK 35.
2. Open this folder as an existing Gradle project.
3. Let Gradle sync, then run on an Android device/emulator.
4. Build from the command line with JDK 17 (the project pins Java 17; JDK 21 fails the build): `./gradlew assembleDebug` — the debug APK lands in `app/build/outputs/apk/debug/`.

## Important accuracy and production notes
- Bangladesh uses Asia/Dhaka (UTC+6); local prayer times still vary by district.
- This starter calculates approximate solar times locally. Fajr/Isha angles and Asr method can differ by local Islamic authority; validate against a trusted Bangladesh timetable before release.
- District-center coordinates are approximate and should be verified before publishing.
- Hijri dates come from `java.time.chrono.HijrahDate` (Umm al-Qura); confirm against a vetted Hijri calendar source before release.
- For a public release, add calculation-method settings, manual minute offsets, location permission/GPS, offline tests, accessibility, and verification against Bangladesh Islamic Foundation timetables.


## AWWAL brand update (v1.3)
- App label and Android splash screen use the AWWAL identity.
- Adaptive launcher icon now uses the approved AWWAL emblem artwork (without tiny wordmark text).
- Full approved AWWAL logo is retained as `drawable-nodpi/awwal_brand_logo.png`.
- Existing prayer-time calculations, alarms, calendar, and location-selection code are retained from the prior project.

<!-- build retrigger 2026-12-21 -->
