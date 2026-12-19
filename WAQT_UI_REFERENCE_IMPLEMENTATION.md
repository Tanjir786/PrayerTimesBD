# WAQT reference UI implementation

The existing Jetpack Compose screen in `app/src/main/java/com/tanjir/prayertimesbd/MainActivity.kt`
has been updated to follow the supplied reference screenshot more closely.

## Changes
- Kept the app's existing prayer-time calculations, district selection, alarm scheduling, sharing and calendar dialogs.
- Kept the existing bundled Bengali Noto Sans fonts and drawable assets.
- Reworked the home screen into three controlled regions: hero/header, five-prayer card, and bottom navigation.
- Reduced lantern and skyline dominance, compacted the location/sunrise/sunset panel, and aligned the five prayer rows.
- Kept the countdown live and driven by the existing prayer segment calculations.
- Retained the immersive status-bar behaviour and made the navigation/gesture area transparent and inset-aware.

## Build note
This environment did not have Gradle or an Android SDK available, so an APK build could not be run here.
Open the project in Android Studio, sync Gradle, then run the `app` configuration on the target device.
