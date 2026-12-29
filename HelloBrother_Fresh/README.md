# HelloBrother — Android Screen-Pinning Build

This build does **not** require Device Owner, ADB enrollment, factory reset, Accessibility access, or a special runtime permission.

## Behaviour
- Install the APK normally and open HelloBrother.
- HelloBrother immediately calls Android's public `startLockTask()` API.
- Because the app is not enrolled as Device Owner/Profile Owner, Android uses its built-in **screen pinning** flow and asks the user to approve pinning (depending on the device's screen-pinning settings).
- Once approved, Android keeps HelloBrother in the foreground and blocks ordinary Home/app switching while pinned.
- The app uses immersive full-screen mode on Android 12–16.

## Important limitation (Android-enforced)
This is the strongest supported mode available to an ordinary, non-managed APK. It is **not permanent full-device lockdown**. The phone owner can exit screen pinning using Android's system unpin gesture, and can still access emergency/system recovery functions. An APK cannot grant itself Device Owner, disable Settings, block factory reset, or make itself impossible to uninstall merely by asking for Accessibility or another runtime permission. This project intentionally does not use Accessibility to interfere with system navigation.

## Build with GitHub Actions
1. Upload the contents of this folder to a GitHub repository.
2. Open **Actions** and run **Build HelloBrother APK**.
3. Download the `HelloBrother-APK` artifact; it contains `HelloBrother.apk`.

## Compatibility
- `minSdk 23` (Android 6+); intended to run on Android 12, 13, 14, 15 and 16.
- `compileSdk 35`, `targetSdk 35`.
- Actual pinning confirmation and unpin gestures vary by Android version and manufacturer. Enable **Settings → Security/Privacy → More security settings → App pinning** (wording varies) if the device does not show the pin confirmation.

## Build status
Source changes are provided; this environment has not run an Android Gradle build or tested on physical Android devices. Verify the GitHub Actions build and test on each target manufacturer before deployment.
