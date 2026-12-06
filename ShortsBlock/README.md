# ShortsBlock

A standalone lightweight Android app project inside CS-MASTER-12. It does not modify the existing Flutter learning app.

## Features
- Strict, event-driven detection of visible YouTube Shorts surfaces.
- One ON/OFF switch.
- Normal YouTube remains available.
- No root, VPN, account sign-in, analytics, or network permission.
- Accessibility events are scoped to the YouTube package.

## Setup
Android requires you to enable the ShortsBlock Accessibility Service manually in system settings. The app cannot silently grant this permission.

1. Install the APK and open ShortsBlock.
2. Turn the switch ON.
3. Enable ShortsBlock in Android Accessibility settings.
4. Return to the app; it should show ACTIVE.
5. Turn OFF at any time to stop blocking.

When OFF, the service ignores events and does not inspect the UI. Android may keep the accessibility connection enabled until you turn it off in system settings; apps cannot revoke that OS permission themselves.

## Build
Open this ShortsBlock directory as a separate Android Studio project. Requires JDK 17 and Android SDK 35. Minimum Android version is 8.0 (API 26).

## Limitations
YouTube changes its interface. Detection relies on visible accessibility labels and URL-like text exposed by YouTube, so it needs real-device testing and may need updates. It cannot modify YouTube internally or guarantee every future interface is detected.

## Privacy
The service only inspects the active YouTube accessibility tree while enabled. It does not collect, store, transmit, or log screen content.
